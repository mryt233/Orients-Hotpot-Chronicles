"""检查实际模型网格和独立碰撞源；历史问题只减不增。作者：mryt233"""
from __future__ import annotations

import argparse
from collections import Counter, defaultdict
from functools import lru_cache
import hashlib
import json
import math
from pathlib import Path
import re
import sys

from pixkit.model_faces import AXES, default_uv
from pixkit.source_guards import MAIN, braces, java_code, tokens

ROOT = Path(__file__).resolve().parents[1]
BASELINE = Path(__file__).with_name("model_guard_baseline.json")
NS = "orients_hotpot_chronicles"
EPS = 1e-6


def canonical(value):
    return json.dumps(value, ensure_ascii=False, sort_keys=True, separators=(",", ":"))


def structural_hash(path):
    if path.suffix == ".json":
        data = canonical(json.loads(path.read_bytes()))
    else:
        text = path.read_text(encoding="utf-8")
        # 固定源只有 Java 盒表和坐标运算；空格和注释不影响结构。
        data = " ".join(re.findall(r"\w+|[^\s\w]", re.sub(r"//[^\n]*|/\*.*?\*/", " ", text, flags=re.S)))
    return hashlib.sha256(data.encode("utf-8")).hexdigest()


def numbers(value, size):
    return isinstance(value, (list, tuple)) and len(value) == size and all(
        type(v) in (int, float) and math.isfinite(v) for v in value)


def area2(poly):
    return sum(x * Y - y * X for (x, y), (X, Y) in zip(poly, poly[1:] + poly[:1]))


def overlap_area(poly, clip):
    if area2(clip) < 0:
        clip = clip[::-1]
    for (x, y), (X, Y) in zip(clip, clip[1:] + clip[:1]):
        if not poly:
            return 0
        def side(p):
            return (X - x) * (p[1] - y) - (Y - y) * (p[0] - x)
        clipped = []
        for p, q in zip(poly[-1:] + poly[:-1], poly):
            a, b = side(p), side(q)
            if (a >= 0) != (b >= 0):
                t = a / (a - b)
                clipped.append(tuple(v + t * (w - v) for v, w in zip(p, q)))
            if b >= 0:
                clipped.append(q)
        poly = clipped
    return abs(area2(poly)) / 2


def transform(rotation):
    if not rotation:
        return lambda xyz: tuple(xyz)
    if (not isinstance(rotation, dict) or rotation.get("axis") not in ("x", "y", "z")
            or not numbers(rotation.get("origin"), 3) or not numbers((rotation.get("angle"),), 1)
            or rotation["angle"] not in (-45, -22.5, 0, 22.5, 45)
            or type(rotation.get("rescale", False)) is not bool):
        raise ValueError("元素旋转参数不合法")
    angle = math.radians(rotation["angle"])
    sin, cos = math.sin(angle), math.cos(angle)
    scale = 1 / cos if rotation.get("rescale") else 1
    a = "xyz".index(rotation["axis"])
    b, c = (a + 1) % 3, (a + 2) % 3
    origin = rotation["origin"]

    def rotate(xyz):
        out = list(xyz)
        x, y = xyz[b] - origin[b], xyz[c] - origin[c]
        out[b] = origin[b] + scale * (cos * x - sin * y)
        out[c] = origin[c] + scale * (sin * x + cos * y)
        return tuple(out)
    return rotate


def rounded(values):
    return tuple(0 if abs(value) < EPS / 2 else round(value, 6) for value in values)


def mesh_issues(elements):
    """显式与隐式 UV 均检查；允许法向厚度为 0、但面内有面积的绘制切片。"""
    warnings, contacts, malformed = Counter(), Counter(), []
    planes = defaultdict(list)
    if not isinstance(elements, list):
        return warnings, contacts, ["elements 必须为数组"]
    for i, e in enumerate(elements, 1):
        if not isinstance(e, dict) or not numbers(e.get("from"), 3) or not numbers(e.get("to"), 3):
            malformed.append(f"元素 {i} 端点无效")
            continue
        lo, hi = e["from"], e["to"]
        if any(a > b for a, b in zip(lo, hi)) or min(lo) < -16 - EPS or max(hi) > 32 + EPS:
            malformed.append(f"元素 {i} 端点逆序或超出原版 [-16,32]")
            continue
        try:
            xf = transform(e.get("rotation"))
        except ValueError as exc:
            malformed.append(f"元素 {i}：{exc}")
            continue
        faces = e.get("faces")
        if not isinstance(faces, dict) or not faces:
            malformed.append(f"元素 {i} 无有效 faces")
            continue
        start = xf((0, 0, 0))
        for direction, face in faces.items():
            if direction not in AXES or not isinstance(face, dict) or not isinstance(face.get("texture"), str):
                malformed.append(f"元素 {i} 面 {direction} 无效")
                continue
            uv = face.get("uv", default_uv(direction, lo, hi))
            turn = face.get("rotation", 0)
            if not numbers(uv, 4) or type(turn) is not int or turn not in (0, 90, 180, 270):
                malformed.append(f"元素 {i} 面 {direction} UV 参数无效")
                continue
            axis, sign, u, v = AXES[direction]
            coord = (hi if sign > 0 else lo)[axis]
            w, h = hi[u] - lo[u], hi[v] - lo[v]
            U, V = abs(uv[2] - uv[0]), abs(uv[3] - uv[1])
            pts = []
            for x, y in ((lo[u], lo[v]), (hi[u], lo[v]), (hi[u], hi[v]), (lo[u], hi[v])):
                p = [0] * 3
                p[axis], p[u], p[v] = coord, x, y
                pts.append(xf(p))
            ident = (direction, sorted(rounded(p) for p in pts), face["texture"])
            if any(t < -EPS or t > 16 + EPS for t in uv):
                warnings[canonical(("UV越界", ident, uv))] += 1
            if min(w, h) <= EPS:
                warnings[canonical(("零面积面", ident))] += 1
                continue
            if min(U, V) <= EPS:
                warnings[canonical(("零面积UV", ident, uv))] += 1
            else:
                u_width, v_height = (V, U) if turn in (90, 270) else (U, V)
                ratio = (w / h) / (u_width / v_height)
                if max(ratio, 1 / ratio) >= 3 - EPS:
                    warnings[canonical(("UV拉伸≥3", ident, uv, turn))] += 1
            basis = [0] * 3
            basis[axis] = sign
            nx = tuple(a - b for a, b in zip(xf(basis), start))
            length = math.hypot(*nx)
            normal = rounded(n / length for n in nx)
            drop = max(range(3), key=lambda j: abs(normal[j]))
            orientation = 1 if normal[drop] > 0 else -1
            plane_normal = tuple(n * orientation for n in normal)
            plane_offset = sum(a*b for a, b in zip(plane_normal, pts[0]))
            proj = tuple(tuple(t for j, t in enumerate(p) if j != drop) for p in pts)
            xs, ys = zip(*proj)
            bound = (min(xs), min(ys), max(xs), max(ys))
            planes[plane_normal].append((plane_offset, proj, bound, orientation, ident, i))
    for faces in planes.values():
        faces.sort(key=lambda face: face[0])
        for index, (offset, p, a, op, pi, i) in enumerate(faces):
            for jndex in range(index + 1, len(faces)):
                other, q, b, oq, qi, j = faces[jndex]
                if other - offset > EPS:
                    break
                if min(a[2], b[2]) - max(a[0], b[0]) <= EPS or min(a[3], b[3]) - max(a[1], b[1]) <= EPS:
                    continue
                if overlap_area(p, q) <= EPS:
                    continue
                pair = sorted((pi, qi))
                if op == oq:
                    warnings[canonical(("同向共面", pair))] += 1
                elif i != j:
                    # 正反面贴合不等于两张外露正面；既有反向接缝冻结，不允许添新点位。
                    contacts[canonical(("反向贴合", pair))] += 1
    return warnings, contacts, malformed


def load_models(root):
    models, problems = {}, []
    for module in (root / "common", root / "fabric", root / "neoforge", *(root / "framework").glob("*")):
        for folder in sorted(module.glob("src/*/resources/assets/*/models")):
            for p in sorted(folder.rglob("*.json")):
                key = f"{folder.parent.name}:{p.relative_to(folder).with_suffix('').as_posix()}"
                rel = p.relative_to(root).as_posix()
                try:
                    doc = json.loads(p.read_bytes())
                    if not isinstance(doc, dict):
                        raise ValueError("模型应为对象")
                    if "parent" in doc and (not isinstance(doc["parent"], str) or not doc["parent"]):
                        raise ValueError("parent 无效")
                except (OSError, ValueError) as exc:
                    problems.append(f"{rel}：{exc}")
                    continue
                if key in models:
                    problems.append(f"{rel}：本工程有重复的模型 ID {key}")
                models[key] = (rel, doc)
    return models, problems


def normalize_parent(value):
    return value if ":" in value else "minecraft:" + value


def audit(root, hard_keys):
    models, problems = load_models(root)
    for key in sorted(hard_keys - models.keys()):
        problems.append(f"{key}：2A 已验收模型缺失")

    @lru_cache(None)
    def resolved(key):
        rel, doc = models[key]
        chain = []
        current = key
        source = None
        while current in models:
            if current in chain:
                raise ValueError("模型父链循环：" + " → ".join(chain + [current]))
            chain.append(current)
            node = models[current][1]
            if source is None and "elements" in node:
                source = current
            parent = node.get("parent")
            if parent is None:
                break
            current = normalize_parent(parent)
            if current.startswith(NS + ":") and current not in models:
                raise ValueError(f"缺本模组父模型 {current}")
        return source, any(k in hard_keys for k in chain)

    @lru_cache(None)
    def geometry(source):
        return mesh_issues(models[source][1]["elements"])

    legacy, hard, contact_baseline = {}, {}, {}
    for key, (rel, doc) in models.items():
        try:
            source, strict = resolved(key)
        except ValueError as exc:
            problems.append(f"{rel}：{exc}")
            continue
        if source is None:
            if key in hard_keys:
                problems.append(f"{rel}：2A 模型没有可绘制网格")
            continue
        warnings, contacts, malformed = geometry(source)
        if strict and not models[source][1]["elements"]:
            problems.append(f"{rel}：2A 模型声明空网格，遮盖了有效几何")
        if key != source and not strict:
            # 非定稿家族由写入 elements 的源文件负责，不按继承别名重复立项。
            continue
        problems.extend(f"{rel}：{msg}" for msg in malformed)
        if strict:
            hard[rel] = Counter({sig: count for sig, count in warnings.items()
                                 if not sig.startswith('["UV拉伸≥3",')})
            warnings = warnings - hard[rel]
        if key == source:
            if contacts:
                contact_baseline[rel] = contacts
            if warnings:
                legacy[rel] = warnings
    return len(models), problems, hard, legacy, contact_baseline


def fingerprint(issue):
    return hashlib.sha256(issue.encode("utf-8")).hexdigest()


def new_issues(current, paths, groups):
    for path, issues in current.items():
        budget = groups[paths[path]] if path in paths else {}
        for issue, count in issues.items():
            n = count - budget.get(fingerprint(issue), 0)
            if n > 0:
                problem, detail, *_ = json.loads(issue)
                yield f"{path}：{problem} ×{n}，面 {canonical(detail)}"


def check_collision_routes(root):
    expected = {
        "PrepRackBlock": {
            "frameShape": "return PrepRackFrames.get(kind, mountOf(state), state.getValue(FACING));",
            "raisedFrame": "var frame = frameShape(state); return lift == 0 ? frame : frame.move(0, lift, 0);",
            "getCollisionShape": "return raisedFrame(state, TableDecor.liftOf(world, pos, state));",
        },
        "SauceStationBlock": {
            "getCollisionShape": "return geometry().collision(state.getValue(FACING), false);",
        },
        "SauceStationGeometry": {
            "collision": "FacingShapes s = shapes[facing.get2DDataValue()]; return upper ? s.upperCollision() : s.lowerCollision();",
        },
    }
    problems = []
    for clazz, methods in expected.items():
        rel = f"{MAIN}/{clazz}.java"
        try:
            code = java_code((root / rel).read_text(encoding="utf-8"))
        except (OSError, UnicodeError) as exc:
            problems.append(f"{rel}：无法核对独立碰撞接线：{exc}")
            continue
        for name, body in methods.items():
            match = re.search(r"\bVoxelShape\s+" + name + r"\s*\([^(){};]*\)\s*\{", code)
            actual = braces(code, match.end()) if match else None
            if actual is None or tokens(actual) != tokens(body):
                problems.append(f"{rel}：{name} 不再沿用独立碰撞接线")
    return problems


def check(root=ROOT, baseline_path=BASELINE):
    frozen = json.loads(baseline_path.read_bytes())
    keys = set(frozen["strict_models"])
    if len(keys) != 72 or len(frozen["collision_sources"]) != 2:
        raise ValueError("模型冻结基线缺少 72 个定稿模型或两份独立碰撞源")
    count, problems, hard, legacy, contacts = audit(root, keys | set(frozen["strict_derivatives"]))
    problems.extend(new_issues(hard, {}, {}))
    problems.extend(new_issues(legacy, frozen["legacy"], frozen["signatures"]))
    problems.extend(new_issues(contacts, frozen["contacts"], frozen["signatures"]))
    for rel, digest in frozen["collision_sources"].items():
        try:
            if structural_hash(root / rel) != digest:
                problems.append(f"{rel}：独立碰撞源结构漂移；不可用渲染切片替换体盒")
        except (OSError, ValueError) as exc:
            problems.append(f"{rel}：无法读取独立碰撞源：{exc}")
    problems.extend(check_collision_routes(root))
    return (count, len(hard), sum(sum(c.values()) for c in legacy.values()),
            sum(sum(c.values()) for c in contacts.values())), problems


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("--strict", action="store_true")
    args = cli.parse_args()
    try:
        counts, problems = check()
    except (OSError, KeyError, ValueError) as exc:
        counts, problems = (0, 0, 0, 0), [f"模型冻结基线无效：{exc}"]
    total, strict, legacy, contacts = counts
    print(f"模型 {total} 份；2A 定稿源/派生 {strict} 份；历史问题 {legacy} 项、反向贴合 {contacts} 对；新增错误 {len(problems)} 项")
    for problem in problems:
        print("  ! " + problem)
    return int(args.strict and bool(problems))


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    raise SystemExit(main())
