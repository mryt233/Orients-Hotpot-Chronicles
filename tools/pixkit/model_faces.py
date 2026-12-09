"""轴对齐模型的绘制面裁剪；输入的实体盒只读。作者：mryt233"""

# 平面轴、朝向、面上两轴；面上坐标保持世界方向，不等同于 UV 方向。
AXES = {"down": (1, -1, 0, 2), "up": (1, 1, 0, 2),
        "north": (2, -1, 0, 1), "south": (2, 1, 0, 1),
        "west": (0, -1, 1, 2), "east": (0, 1, 1, 2)}
EPS = 1e-7


def default_uv(side, lo, hi):
    x, y, z = lo
    X, Y, Z = hi
    return {"down": [x, 16 - Z, X, 16 - z], "up": [x, z, X, Z],
            "north": [16 - X, 16 - Y, 16 - x, 16 - y], "south": [x, 16 - Y, X, 16 - y],
            "west": [z, 16 - Y, Z, 16 - y], "east": [16 - Z, 16 - Y, 16 - z, 16 - y]}[side]


def _subtract(patches, cover):
    x, y, X, Y = cover
    for a, b, c, d in patches:
        l, t, r, s = max(a, x), max(b, y), min(c, X), min(d, Y)
        if r - l <= EPS or s - t <= EPS:
            yield (a, b, c, d)
        else:
            for i, j, I, J in ((a, b, l, d), (r, b, c, d), (l, b, r, t), (l, s, r, d)):
                if I - i > EPS and J - j > EPS:
                    yield (i, j, I, J)


def _rect(element, u, v):
    lo, hi = element["from"], element["to"]
    return lo[u], lo[v], hi[u], hi[v]


def _parallel(element):
    return not element.get("rotation", {}).get("angle", 0)


def _solid(element):
    return _parallel(element) and all(b - a > EPS for a, b in zip(element["from"], element["to"]))


def _slice(element, side, face, plane, patch):
    axis, _, u, v = AXES[side]
    lo, hi = list(element["from"]), list(element["to"])
    frame = default_uv(side, lo, hi)
    lo[axis] = hi[axis] = plane
    lo[u], lo[v], hi[u], hi[v] = patch
    sample = default_uv(side, lo, hi)
    frac = [(sample[i] - frame[i % 2]) / (frame[i % 2 + 2] - frame[i % 2]) for i in range(4)]
    a, b, c, d = frac
    # FaceBakery 按角点循环读 UV，旋转要先在原面归一化，再裁切到新的同向矩形。
    a, b, c, d = {0: (a, b, c, d), 90: (b, 1-c, d, 1-a),
                  180: (1-c, 1-d, 1-a, 1-b), 270: (1-d, a, 1-b, c)}[face.get("rotation", 0)]
    U, V, W, H = face.get("uv", frame)
    uv = [round(s, 9) for s in (U+a*(W-U), V+b*(H-V), U+c*(W-U), V+d*(H-V))]
    return {**element, "from": lo, "to": hi, "faces": {side: {**face, "uv": uv}}}


def trim(elements, *, opaque=(), selected=lambda i, side, face: True,
         duplicates=False, priority=None):
    """删除被不透明盒完全盖住的面，或切分正面积共面；不重建未改的面。

    opaque 明确给出确有实体、不会透视的盒索引；透明几何可只去共面。
    priority 按先保留后裁切排序；缺省保留源序靠前的外向面。
    """
    ranks = {i: rank for rank, i in enumerate(range(len(elements)) if priority is None else priority)}
    assert set(ranks) == set(range(len(elements)))
    volumes = [(i, elements[i]) for i in sorted(opaque) if _solid(elements[i])]
    out = []
    for i, e in enumerate(elements):
        untouched = {}
        pieces = []
        for side, face in e["faces"].items():
            axis, sign, u, v = AXES[side]
            limit = "to" if sign > 0 else "from"
            plane = e[limit][axis]
            whole = _rect(e, u, v)
            if not _parallel(e) or not selected(i, side, face) or min(whole[2]-whole[0], whole[3]-whole[1]) <= EPS:
                untouched[side] = face
                continue
            patches = [whole]
            for j, other in volumes:
                if i == j:
                    continue
                lo, hi = other["from"][axis], other["to"][axis]
                blocked = (lo <= plane + EPS and hi > plane + EPS if sign > 0
                           else lo < plane - EPS and hi >= plane - EPS)
                if blocked:
                    patches = list(_subtract(patches, _rect(other, u, v)))
                    if not patches:
                        break
            # 部分盖住但并不同向共面的外表面不拆，避免增加 AO 接缝。
            if patches:
                patches = [whole]
            if duplicates:
                for j, other in enumerate(elements):
                    if not patches:
                        break
                    if (ranks[j] < ranks[i] and _parallel(other) and side in other["faces"]
                            and abs(plane - other[limit][axis]) <= EPS):
                        patches = list(_subtract(patches, _rect(other, u, v)))
            if patches == [whole]:
                untouched[side] = face
            else:
                pieces.extend(_slice(e, side, face, plane, p) for p in patches)
        if untouched:
            out.append({**e, "faces": untouched})
        out.extend(pieces)
    return out
