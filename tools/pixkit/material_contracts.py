"""已验收 LabPBR 材质的像素和保护合同。作者：mryt233"""
from hashlib import sha256
import json
from pathlib import Path

from PIL import Image
from .approved_items import APPROVED

BASELINE = Path(__file__).resolve().parents[1] / "texture_guard_baseline.json"
NEUTRAL = (128, 128, 255, 255)
OFF = 255  # LabPBR 1.3：0..254 为有效线性码，255 不发光。
LIQUIDS = {"block/cup_milk": 8, "block/cup_plant_protein_drink": 9}
# 逐帧按像素中心判断范围，与已验收材料相同，不接受靠改配置把漏发光定义成正常。
FIRE = {
    "block/stove_front_lit": ((.25, .625, .75, .9375), 160, 45, (132, 245), True),
    "block/stove_socket_lit": ((.25, .25, .75, .75), 120, 40, (108, 232), False),
}


def pixels(image):
    return image.get_flattened_data() if hasattr(image, "get_flattened_data") else image.getdata()


def file_digest(path):
    return sha256(path.read_bytes()).hexdigest() if path.is_file() else None


def locked_failures(tex, expected=APPROVED):
    return [f"item/{name}" for name, digest in sorted(expected.items())
            if file_digest(tex / f"item/{name}.png") != digest]


def retained_failures(tex, expected):
    return [rel for rel, digest in sorted(expected.items()) if file_digest(tex / rel) != digest]


def rgba(path, *, base=False):
    with Image.open(path) as image:
        if image.format != "PNG" or (not base and image.mode != "RGBA"):
            raise ValueError(f"{path.name} 必须是包含有效通道的 PNG")
        return image.convert("RGBA")


def load_pair(tex, rel):
    images = [rgba(tex / f"{rel}{suffix}.png", base=not suffix) for suffix in ("", "_n", "_s")]
    if any(im.size != images[0].size for im in images[1:]):
        raise ValueError("底图和副图尺寸不同")
    return images


def matte_failures(base, normal, spec):
    if base.size != normal.size or base.size != spec.size:
        return ["底图和副图尺寸不同"]
    out = []
    if normal.getextrema() != ((128, 128), (128, 128), (255, 255), (255, 255)):
        out.append("_n 整图必须是 (128,128,255,255)")
    bad_s = sum(s != (0, 0, 0, OFF) if b[3] == 0 else (s[0] > 48 or s[1] != 5 or s[3] != OFF)
                for b, s in zip(pixels(base), pixels(spec), strict=True))
    if bad_s:
        out.append(f"_s 有 {bad_s} 像素偏离透明边或不透明哑光约束")
    if not base.getchannel("A").getbbox() or (spec.getchannel("R").getextrema()[1] == 0):
        out.append("定稿底图/材质数据不能为空")
    return out


def liquid_failures(normal, spec, reference_normal, reference_spec, f0):
    if len({im.size for im in (normal, spec, reference_normal, reference_spec)}) != 1:
        return ["杯子材质与玻璃参考尺寸不同"]
    liquid = {(x, y) for y in range(6) for x in range(16, 22)}
    width, height = spec.size
    changed, right_f0 = set(), set()
    for y in range(height):
        for x in range(width):
            point = x, y
            actual = spec.getpixel(point)
            if actual != reference_spec.getpixel(point):
                changed.add(point)
            if point in liquid and actual[1] == f0 and actual[3] == OFF:
                right_f0.add(point)
    out = []
    if changed != liquid or right_f0 != liquid:
        out.append(f"液面必须只改变 (16,0)..(21,5) 的 36 像素，G={f0}，A=255")
    if normal.tobytes() != reference_normal.tobytes():
        out.append("液面掩码不能改变杯子法线/高度")
    return out


def fire_failures(base, normal, spec, rule):
    if base.size != normal.size or base.size != spec.size:
        return ["底图和副图尺寸不同"]
    (l, t, r, b), minimum, warmth, (lo, hi), animated = rule
    width, height = base.size
    frames, rem = divmod(height, width)
    if rem or (frames > 1) != animated:
        return ["炉火副图帧尺寸或帧数不符"]
    out = []
    if any(normal.crop((0, width*k, width, width*(k+1))).tobytes() != normal.crop((0, 0, width, width)).tobytes()
           for k in range(1, frames)):
        out.append("炉火 _n 法线/AO/高度跨帧不稳")
    emitted = set()
    diff = 0
    for y in range(height):
        for x in range(width):
            point = x, y % width
            red, _, blue, alpha = base.getpixel((x, y))
            u, v = (x + .5)/width, (point[1] + .5)/width
            warm = bool(alpha and l <= u <= r and t <= v <= b and red >= minimum and red - blue >= warmth)
            if warm:
                emitted.add(point)
            expected = min(254, round(lo + (hi-lo)*(red-minimum)/(255-minimum))) if warm else OFF
            diff += spec.getpixel((x,y))[3] != expected
    if diff or not emitted:
        out.append(f"炉火 _s.A 有 {diff} 像素不合线性发光/关闭哨兵，或掩码没有火焰")
    if any(normal.getpixel(point) != NEUTRAL for point in emitted):
        out.append("火焰经过的格点必须始终用中性法线/AO/高度")
    if any(len({spec.getpixel((x, y + width*k)) for k in range(frames)}) != 1
           for y in range(width) for x in range(width) if (x,y) not in emitted):
        out.append("不发光的炉砖像素不能随帧改变")
    return out


def emission_failures(spec):
    return ["非发光材质 _s.A 必须全为 255（含透明像素）"] if spec.getchannel("A").getextrema() != (OFF, OFF) else []


def flat_model_layers(models, namespace):
    result = set()
    for path in (models / "item").rglob("*.json"):
        model = json.loads(path.read_bytes())
        layer = model.get("textures", {}).get("layer0", "")
        if model.get("parent") in ("minecraft:item/generated", "item/generated") and layer.startswith(namespace + ":item/"):
            result.add(layer.split(":", 1)[1])
    return result


def check_materials(tex, models, namespace, cfg, baseline_path=BASELINE):
    from gen_pbr import generate_pair

    frozen = json.loads(baseline_path.read_bytes())
    flat, retained = set(frozen["flat"]), frozen["retained"]
    kept = {p[:-6] for p in retained}
    # mryt233 改：新四组必须是定稿耗儿鱼，不能用无关物品充数。
    filefish = {"item/" + name for name in ("filefish", "cooked_filefish", "peeled_filefish", "cooked_peeled_filefish")}
    if (len(APPROVED) != 25 or len(flat) != 95 or not filefish <= flat
            or len(retained) != 14 or len(kept) != 7 or flat & kept):
        raise ValueError("材质基线必须含 25 锁图、95 组定稿（含四种耗儿鱼）和 7 组既有副图")
    if set(retained) != {f"{rel}_{s}.png" for rel in kept for s in "ns"}:
        raise ValueError("保留副图清单不是完整的 7 组配对")
    problems = []

    def issue(rel, code, message):
        problems.append((rel, code, message))

    for rel in locked_failures(tex):
        issue(rel, "locked_base", "已验收底图缺失或 SHA-256 不符")
    for rel in retained_failures(tex, retained):
        issue(rel, "retained_pbr", "已验收保留副图缺失或 SHA-256 不符")
    # mryt233 改：开发中的四张蟹图同样逐像素验证，不写入历史定稿基线。
    flat.update({"item/crab", "item/cooked_crab", "item/crab_meat", "item/cooked_crab_meat"})
    for rel in sorted(flat ^ {path for path, preset in cfg["textures"].items() if preset == "flat_item_matte"}):
        issue(rel, "matte_pbr", "平面物品与 PBR 预设分配不符")
    for rel in sorted((flat | kept) ^ flat_model_layers(models, namespace)):
        issue(rel, "matte_pbr", "哑光及保留清单与平面物品模型的实际图层不符")

    for rel, kind in [(p, "matte_pbr") for p in sorted(flat)] + [(p, "liquid_pbr") for p in LIQUIDS] + [(p, "fire_pbr") for p in FIRE]:
        try:
            base, normal, spec = load_pair(tex, rel)
            if rel in LIQUIDS:
                nref, sref = generate_pair(tex / f"{rel}.png", cfg["presets"]["glass_vessel"])
                msgs = liquid_failures(normal, spec, nref, sref, LIQUIDS[rel])
            elif rel in FIRE:
                msgs = fire_failures(base, normal, spec, FIRE[rel])
            else:
                msgs = matte_failures(base, normal, spec)
            for msg in msgs:
                issue(rel, kind, msg)
        except (OSError, ValueError) as exc:
            issue(rel, kind, f"不能读取有效副图：{exc}")
    for path in sorted(tex.rglob("*_s.png")):
        rel = path.relative_to(tex).as_posix()[:-6]
        if rel in FIRE or rel in flat or rel in LIQUIDS:
            continue
        try:
            for msg in emission_failures(rgba(path)):
                issue(rel, "pbr_sentinel", msg)
        except (OSError, ValueError) as exc:
            issue(rel, "pbr_sentinel", f"不能读取有效副图：{exc}")
    return problems
