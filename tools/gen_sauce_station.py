"""双款蘸料台：美术、几何、模型与游戏数据共用同一布局。作者：mryt233"""
import argparse
import json
import math
import random

from PIL import Image
from pixkit.io import save_png, write_legacy_json as write
from pixkit.manifest import declare_merge
from pixkit.materials import ids
from pixkit.model_faces import trim
from pixkit.paths import ASSETS, MODID, RES

# mryt233 改：定稿美术函数（只迁移调料、瓷、铜和瓷勺）。
# 作者：mryt233
# 按定稿逐像素实现；无外部读取、导入或运行时依赖。
def blend(first, last, fraction):
    return tuple(channel(a + (b - a) * fraction) for a, b in zip(first, last))


def channel(value):
    return max(0, min(255, round(value)))


def painted(pixel):
    im = Image.new("RGBA", (16, 16))
    im.putdata([(*pixel(x, y), 255) for y in range(16) for x in range(16)])
    return im


def dabs(im, points):
    for x, y, color in points:
        im.putpixel((x, y), (*color, 255))
    return im


def arc(im, color, points):
    return dabs(im, [(x, y, blend(im.getpixel((x, y))[:3], color, amount)) for x, y, amount in points])


def liquid(mid, edge, shine, boost, specks=()):
    def pixel(x, y):
        tint = blend(mid, edge, min(1, math.hypot(x - 7.8, y - 8.2) / 10.2))
        return tuple(channel(v + boost) for v in tint) if 4.4 < math.hypot(x - 8.2, y - 8.5) < 5.3 else tint
    im = painted(pixel)
    arc(im, shine, [(3, 4, .85), (4, 3, 1), (5, 3, .95), (6, 3, .65), (3, 5, .55), (4, 4, .5)])
    return dabs(im, specks)


def make_chili_oil():
    return liquid((206, 44, 20), (128, 18, 10), (255, 168, 112), 14, [
        (8, 5, (118, 16, 10)), (9, 5, (148, 22, 12)), (11, 7, (112, 14, 10)),
        (6, 9, (124, 18, 10)), (7, 10, (146, 24, 14)), (10, 11, (110, 14, 10)),
        (5, 11, (132, 20, 12)), (12, 10, (126, 16, 10)), (9, 7, (244, 226, 184)),
        (6, 7, (236, 212, 162)), (11, 9, (242, 222, 176)), (8, 12, (232, 206, 154)),
    ])


def make_oyster_sauce():
    return liquid((88, 46, 28), (44, 22, 14), (192, 146, 118), 10)


def make_sesame_paste():
    def pixel(x, y):
        dx, dy = x - 7.5, y - 7.5
        r = math.hypot(dx, dy)
        swirl = .5 + .5 * math.sin(r * 1.65 - math.atan2(dy, dx))
        tint = blend((176, 128, 72), (214, 168, 104), swirl)
        return blend(tint, (134, 92, 48), min(1, r / 9.5) * .45)
    return arc(painted(pixel), (246, 224, 178), [(4, 4, .65), (5, 3, .75), (6, 3, .55), (9, 7, .45), (10, 8, .35)])


def grain(seed, middle, edge, spread):
    rnd = random.Random(seed)

    def pixel(x, y):
        base = blend(middle, edge, min(1, math.hypot(x - 7.5, y - 7.5) / 10.5 * spread))
        if seed == 21:
            step = rnd.choice([-8, -4, 0, 0, 5, 10])
            return tuple(channel(v + step) for v in base)
        return tuple(channel(v + rnd.choice([-12, -5, 0, 6, 12])) for v in base)
    return painted(pixel)


def make_sugar():
    im = grain(21, (248, 243, 232), (218, 210, 196), .85)
    return dabs(im, [(x, y, (255, 254, 248)) for x, y in [(4, 4), (7, 3), (10, 5), (5, 8), (8, 7), (11, 9), (9, 12)]])


def make_garlic_paste():
    im = grain(33, (236, 220, 164), (192, 168, 110), .75)
    for x, y in [(3, 4), (7, 3), (11, 5), (5, 7), (9, 8), (4, 11), (8, 11), (11, 10)]:
        dabs(im, [(x, y, (250, 242, 204)), (x + 1, y, (242, 228, 178)), (x, y + 1, (176, 152, 98))])
    return im


def speckled(seed, palette):
    rnd = random.Random(seed)
    return painted(lambda _x, _y: rnd.choice(palette))


def make_crushed_peanuts():
    im = speckled(44, [(174, 130, 74), (188, 144, 84), (160, 116, 64)])
    for x, y, light, shade in [
        (3, 3, (236, 198, 128), (154, 108, 56)), (7, 2, (228, 184, 112), (144, 98, 50)),
        (11, 4, (242, 206, 138), (156, 110, 58)), (4, 7, (224, 178, 106), (140, 94, 46)),
        (8, 6, (240, 204, 136), (150, 106, 56)), (11, 8, (226, 182, 110), (142, 96, 48)),
        (3, 11, (234, 188, 122), (148, 102, 52)), (7, 10, (232, 176, 104), (140, 94, 46)),
        (10, 12, (222, 170, 100), (134, 88, 42)),
    ]:
        dabs(im, [(x, y, light), (x + 1, y, blend(light, shade, .35)), (x, y + 1, shade)])
    return dabs(im, [(x, y, (158, 74, 48)) for x, y in [(6, 5), (10, 7), (5, 10), (9, 11)]])


def make_millet_chili():
    im = speckled(55, [(136, 24, 18), (152, 28, 20), (120, 20, 16)])
    for x, y in [(3, 3), (9, 3), (6, 7), (11, 8), (4, 11), (9, 11)]:
        dabs(im, [(x + dx, y + dy, (236, 44, 30) if min(dx, dy) == 0 else (196, 26, 20))
                  for dx in range(3) for dy in range(3) if (dx, dy) != (1, 1)])
        dabs(im, [(x + 1, y + 1, (248, 212, 102))])
    return dabs(im, [(x, y, (84, 146, 52)) for x, y in [(7, 4), (4, 6), (11, 10)]])


def make_zhe_er_gen():
    im = speckled(66, [(158, 146, 130), (146, 134, 118), (168, 156, 140)])
    for x, y, horizontal in [(3, 3, True), (8, 2, False), (11, 5, True), (4, 7, False), (9, 8, True),
                             (11, 9, False), (5, 11, True), (9, 12, True)]:
        dabs(im, [(x + k * horizontal, y + k * (not horizontal), (238, 232, 216) if k < 2 else (178, 106, 102))
                  for k in range(3)])
    return dabs(im, [(x, y, (102, 142, 74)) for x, y in [(6, 5), (12, 9), (7, 11)]])


def make_refined_sesame_oil():
    return liquid((214, 152, 44), (146, 86, 20), (252, 226, 148), 12)


def make_refined_vinegar():
    return liquid((118, 48, 26), (54, 20, 12), (214, 150, 120), 16)


def make_refined_honey():
    def pixel(x, y):
        r = math.hypot(x - 7.8, y - 7.8)
        swirl = .5 + .5 * math.sin(r * 1.7)
        return blend(blend((232, 154, 28), (254, 204, 72), swirl), (194, 112, 14), min(1, r / 11) * .4)
    return arc(painted(pixel), (255, 248, 206), [(3, 4, .8), (4, 3, 1), (5, 3, .85), (11, 10, .5)])


def make_refined_sweet_sour():
    im = liquid((212, 88, 52), (156, 46, 26), (252, 178, 148), 8)
    for x, y in [(3, 6), (9, 4), (11, 8), (6, 10), (10, 12)]:
        dabs(im, [(x, y, (232, 34, 52)), (x + 1, y, (176, 18, 34)), (x, y + 1, (140, 12, 26)),
                  (x + 1, y + 1, (255, 118, 122))])
    return im


def make_refined_msg():
    im = speckled(77, [(212, 216, 226), (204, 208, 220), (220, 224, 234)])
    for x, y, horizontal in [(2, 3, True), (8, 2, False), (11, 5, True), (4, 7, False),
                              (8, 8, True), (3, 12, True), (10, 11, True)]:
        for k in range(3):
            px, py = x + k * horizontal, y + k * (not horizontal)
            dabs(im, [(px, py, (255, 255, 255) if k == 0 else (244, 248, 255)),
                      (px + (not horizontal), py + horizontal, (168, 174, 190))])
    return im


def make_clean_porcelain(outer=True):
    def pixel(_x, y):
        if outer:
            return (244, 243, 238) if y < 4 else (235, 234, 229) if y < 11 else (222, 221, 216)
        return (212, 211, 206) if y < 8 else (202, 201, 196)
    return painted(pixel)


def make_brass_tex():
    return painted(lambda x, y: (228, 192, 98) if (x + y) % 3 == 0 else
                   (164, 126, 46) if (x + y) % 5 == 0 else (206, 168, 76))


def make_spoon_tex():
    return Image.new("RGBA", (16, 16), (238, 234, 224, 255))

GARNISH = {"chopped_scallion", "minced_cilantro"}
SAUCES = ["msg", "chili_oil", "sweet_sour_sauce", "honey", "sesame_oil", "vinegar", "sugar",
          "chopped_scallion", "minced_cilantro"]
SURFACES = {
    "msg": make_refined_msg,
    "chili_oil": make_chili_oil,
    "sweet_sour_sauce": make_refined_sweet_sour,
    "honey": make_refined_honey,
    "sesame_oil": make_refined_sesame_oil,
    "vinegar": make_refined_vinegar,
    "sugar": make_sugar,
    "garlic_paste": make_garlic_paste,
    "oyster_sauce": make_oyster_sauce,
    "sesame_paste": make_sesame_paste,
    "crushed_peanuts": make_crushed_peanuts,
    "millet_chili": make_millet_chili,
    "minced_zhe_er_gen": make_zhe_er_gen,
}
WOODS = ids("woods")
BODIES = [*WOODS, "iron"]
LAYOUTS = {
    "cabinet": ([11.0, 14.5, 18.0], [(0.8, 5.4), (5.4, 10.2), (10.2, 15.0)], 1.2, 1.55),
    "open": ([10.3, 13.6, 16.9], [(0.8, 5.4), (5.5, 10.3), (10.4, 15.1)], 1.0, 1.85),
}
WALL = 0.45
ROT = {"north": 0, "east": 90, "south": 180, "west": 270}
DISPLAY = {
    "gui": {"rotation": [30, 225, 0], "translation": [0, -1.15, 0], "scale": [0.5, 0.5, 0.5]},
    "ground": {"rotation": [0, 0, 0], "translation": [0, 3, 0], "scale": [0.25, 0.25, 0.25]},
    "fixed": {"rotation": [0, 0, 0], "translation": [0, 0, 0], "scale": [0.5, 0.5, 0.5]},
    "thirdperson_righthand": {"rotation": [75, 135, 0], "translation": [0, 2.5, 0], "scale": [0.375, 0.375, 0.375]},
    "firstperson_righthand": {"rotation": [0, 135, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
    "firstperson_lefthand": {"rotation": [0, 315, 0], "translation": [0, 0, 0], "scale": [0.4, 0.4, 0.4]},
}


def station_id(body, style):
    return f"{body}{'_open' if style == 'open' else ''}_sauce_station"


def model_box(bounds, texture, hidden=()):
    x0, y0, z0, x1, y1, z1 = bounds
    off = 16 if y0 >= 16 else 0
    v0, v1 = 16 - (y1 - off), 16 - (y0 - off)
    uv = {"north": [16 - x1, v0, 16 - x0, v1], "south": [x0, v0, x1, v1],
          "east": [16 - z1, v0, 16 - z0, v1], "west": [z0, v0, z1, v1],
          "up": [x0, z0, x1, z1], "down": [x0, 16 - z1, x1, 16 - z0]}
    if texture in {"porcelain", "porcelain_in", "copper", "spoon"}:
        for side in uv:
            uv[side] = [0, 0, 16, 16]
    # mryt233 改：竖向部件（桌腿、背柱、柜门竖框）保持原版 1:1 横纹 UV，不再强行 rotation:90 造成像素压扁拉伸。
    return {"from": list(bounds[:3]), "to": list(bounds[3:]), "faces": {
        side: {"texture": f"#{texture}", "uv": coords}
        for side, coords in uv.items() if side not in hidden}}


def boxes(bounds, texture, hidden=()):
    x0, y0, z0, x1, y1, z1 = bounds
    hidden = set(hidden)
    if y0 < 16 < y1:
        return [model_box((x0, y0, z0, x1, 16, z1), texture, hidden | {"up"}),
                model_box((x0, 16, z0, x1, y1, z1), texture, hidden | {"down"})]
    return [model_box(bounds, texture, hidden)]


FACE_AXES = {"west": (0, 0), "east": (0, 1), "down": (1, 0), "up": (1, 1),
             "north": (2, 0), "south": (2, 1)}


def subtract_rectangle(patches, cover):
    x0, y0, x1, y1 = cover
    remaining = []
    for a, b, c, d in patches:
        u, v, U, V = max(a, x0), max(b, y0), min(c, x1), min(d, y1)
        if u >= U or v >= V:
            remaining.append((a, b, c, d))
            continue
        remaining.extend((l, t, r, s) for l, t, r, s in (
            (a, b, u, d), (U, b, c, d), (u, b, U, v), (u, V, U, d),
        ) if l < r and t < s)
    return remaining


def exposed_body(parts):
    """mryt233 改：只烘焙开放架实体并集的外表面，接缝保留局部坐标 UV。"""
    faces = set(FACE_AXES)
    for i, (bounds, texture) in enumerate(parts):
        full = set()
        partial = []
        for face, (axis, positive) in FACE_AXES.items():
            plane = bounds[axis + 3 * positive]
            a, b = (n for n in range(3) if n != axis)
            whole = (bounds[a], bounds[b], bounds[a + 3], bounds[b + 3])
            patches = [whole]
            for j, (other, _) in enumerate(parts):
                if j == i or not other[axis] <= plane <= other[axis + 3]:
                    continue
                outward = other[axis + 3] > plane if positive else other[axis] < plane
                # 相邻／穿过当前面者遮挡；同向外表面重叠时，靠前的部件保留纹理。
                if outward or j < i:
                    patches = subtract_rectangle(patches, (other[a], other[b], other[a + 3], other[b + 3]))
            if patches == [whole]:
                full.add(face)
                continue
            for x0, y0, x1, y1 in patches:
                rect = list(bounds)
                rect[axis] = rect[axis + 3] = plane
                rect[a], rect[b], rect[a + 3], rect[b + 3] = x0, y0, x1, y1
                partial.extend(boxes(rect, texture, faces - {face}))
        if full:
            yield from boxes(bounds, texture, faces - full)
        yield from partial


def bowl_data(style, i):
    tops, z_bounds, pad, height = LAYOUTS[style]
    tier, col = 2 - i // 3, i % 3  # 北面看过去从最高层起，从左（东）到右。
    z0, z1 = z_bounds[tier]
    cell = (16 - 2 * pad) / 3
    cx, cz = 16 - pad - cell * (col + 0.5), (z0 + z1) / 2
    hw, hd = (cell - 0.65) / 2, (z1 - z0 - 0.85) / 2
    y0 = tops[tier] - (0.7 if style == "cabinet" else 0)
    rim = y0 + height
    floor = y0 + (0.35 if style == "cabinet" else 0.70)
    # 四层必须落在新瓷盒的内腔内；保留原先错位的 UV 和旋转。
    garnish = [[round(floor + (rim - floor) * amount, 6), u0, v0, u1, v1, turns]
               for amount, u0, v0, u1, v1, turns in (
                   (0.16, 2, 2, 14, 14, 0), (0.38, 0, 4, 12, 16, 1),
                   (0.60, 4, 0, 16, 12, 2), (0.82, 3, 3, 13, 13, 3))]
    return {"bounds": [round(v, 6) for v in (cx - hw, y0, cz - hd, cx + hw, rim, cz + hd)],
            "inner": [round(v, 6) for v in (cx - hw + WALL, cz - hd + WALL, cx + hw - WALL, cz + hd - WALL)],
            "floor": round(floor, 6), "surface": [round(rim - 0.35, 6), 2, 2, 14, 14, 0], "garnish": garnish}


def cup_elements(bowl, freestanding, spoon):
    x0, y0, z0, x1, rim, z1 = bowl["bounds"]
    a, b, c, d = bowl["inner"]
    floor = bowl["floor"]
    elements = []
    if freestanding:
        dx, dz = (x1 - x0) * 0.16, (z1 - z0) * 0.16
        elements += boxes((x0 + dx, y0, z0 + dz, x1 - dx, y0 + 0.35, z1 - dz), "porcelain")
    elements += boxes((x0, floor - 0.35, z0, x1, floor, z1), "porcelain_in")
    for bounds in ((x0, floor, z0, x1, rim, b), (x0, floor, d, x1, rim, z1),
                   (x0, floor, b, a, rim, d), (c, floor, b, x1, rim, d)):
        elements += boxes(bounds, "porcelain")
    if spoon:
        # 露头小勺柄；底端埋到碗内，避免空碗时露出悬空断面。
        elements += boxes((c - 0.75, floor, d - 0.65, c - 0.25, rim + 1.05, d - 0.20), "spoon")
    return elements


def body_elements(style, bowls):
    elements, body, open_parts = [], [], []

    def add(bounds, tex):
        rect = tuple(round(v, 6) for v in bounds)
        if style == "open":
            open_parts.append((rect, tex))
        else:
            elements.extend(boxes(rect, tex))
        return rect

    def solid(bounds, tex):
        body.append(add(bounds, tex))

    def shelf_holes(tier, x0, x1, z0, z1, y0, y1):
        # 嵌入瓷盒不是藏在整块石板里：整齐沿碗外缘开槽，碗壁和底板自己封孔。
        rects = sorted(b["bounds"] for i, b in enumerate(bowls) if 2 - i // 3 == tier)
        left = x0
        for a, _, b, c, _, d in rects:
            add((left, y0, z0, a, y1, z1), "stone")
            add((a, y0, z0, c, y1, b), "stone")
            add((a, y0, d, c, y1, z1), "stone")
            left = c
        add((left, y0, z0, x1, y1, z1), "stone")

    # mryt233 改：只合并连续实体；柜门小件共用下层柜身的命中面，不把台沿延伸到底。
    # 首层薄护板、侧护板、开放架边梁及背柱保持实形，不能用包围盒把镂空封死。
    tops, spans, *_ = LAYOUTS[style]
    if style == "cabinet":
        solid((0.6, 0, 0.6, 15.4, 1.5, 15.4), "side")
        solid((0.5, 1.5, 0.8, 15.5, 9.0, 15.5), "side")
        for x0, x1 in ((0.4, 1.6), (14.4, 15.6), (7.6, 8.4)):
            add((x0, 1.5, 0.4, x1, 9.0, 0.8), "vertical")
        for x0, x1 in ((1.6, 7.6), (8.4, 14.4)):
            for y0, y1 in ((1.5, 2.5), (8.0, 9.0)):
                add((x0, y0, 0.4, x1, y1, 0.8), "side")
        for x0, x1 in ((6.4, 7.1), (8.9, 9.6)):
            add((x0, 4.9, 0.15, x1, 6.2, 0.55), "copper")
        solid((0.1, 9.0, 0.1, 15.9, 9.9, 15.9), "side")
        for tier, (top, (z0, z1)) in enumerate(zip(tops, spans)):
            add((1.0, 9.9, z0, 15.0, top - 0.8, z1), "side")
            shelf_holes(tier, 1.0, 15.0, z0, z1, top - 0.8, top)
            body.append((1.0, 9.9, z0, 15.0, top, z1))
        for x0, x1 in ((0.1, 1.0), (15.0, 15.9)):
            for z0, z1, y1 in ((0.6, 5.4, 12.1), (5.4, 10.2, 15.6), (10.2, 15.6, 19.4)):
                solid((x0, 9.9, z0, x1, y1, z1), "side")
        solid((1.0, 9.9, 15.0, 15.0, 19.4, 15.8), "side")
        solid((1.0, 11.0, 0.4, 15.0, 11.45, 0.9), "side")
    else:
        deck_bottom, first_top = 9.5, tops[0]
        # mryt233 改：全架与三层黑板统一左右前后齐平 0.6..15.4；背柱与阶梯在 z=14.8 分界，零重叠共面。
        deck_min, deck_max = 0.6, 15.4
        split = spans[1][0]  # 第 2 层箱体从这里起，前段石板到此收边。
        post_z0 = 14.8
        for x0, x1 in ((deck_min, 2.4), (13.6, deck_max)):
            for z0, z1 in ((deck_min, 2.4), (13.6, deck_max)):
                solid((x0, 0, z0, x1, deck_bottom, z1), "vertical")
        # mryt233 改：底板保留原样，储物由方块实体展示，不烘焙装饰备碗。
        solid((1.2, 2.4, 1.2, 14.8, 3.3, 14.8), "side")
        for z0, z1 in ((deck_min, 2.0), (14.0, deck_max)):
            solid((deck_min, 8.2, z0, deck_max, deck_bottom, z1), "side")
        for x0, x1 in ((deck_min, 2.0), (14.0, deck_max)):
            solid((x0, 8.2, 2.0, x1, deck_bottom, 14.0), "side")
        deck = (deck_min, deck_bottom, deck_min, deck_max, first_top, deck_max)
        add((*deck[:5], split), "stone")
        add((*deck[:2], split, *deck[3:]), "side")
        body.append(deck)
        add((deck_min, first_top, split, deck_max, 12.9, post_z0), "side")
        add((deck_min, 12.9, split, deck_max, tops[1], 10.3), "stone")
        add((deck_min, 12.9, 10.3, deck_max, tops[1], post_z0), "side")
        body.append((deck_min, first_top, split, deck_max, tops[1], 15.2))
        add((deck_min, tops[1], 10.4, deck_max, 16.2, post_z0), "side")
        add((deck_min, 16.2, 10.4, deck_max, tops[2], post_z0), "stone")
        add((1.6, first_top, post_z0, 14.4, 16.2, 15.2), "side")
        add((1.6, 16.2, post_z0, 14.4, tops[2], 15.2), "stone")
        body.append((deck_min, tops[1], 10.4, deck_max, tops[2], 15.2))
        for x0, x1 in ((deck_min, 1.6), (14.4, deck_max)):
            solid((x0, first_top, post_z0, x1, 18.4, deck_max), "vertical")
        solid((deck_min, 18.4, post_z0, deck_max, 19.2, deck_max), "side")
        elements.extend(exposed_body(open_parts))
    # mryt233 改：已裁开放架仍用原绘制结果；证明碗底遮挡要看未裁的实体。
    volume = [e for bounds, tex in open_parts for e in boxes(bounds, tex)] if style == "open" else elements
    return elements, body, volume


def build_geometry(style):
    bowls = [bowl_data(style, i) for i in range(9)]
    elements, body, body_volume = body_elements(style, bowls)
    porcelain = []
    fills = []
    for i, b in enumerate(bowls):
        porcelain.extend(cup_elements(b, style == "open", i in {1, 3, 5, 6}))
        a, d, c, f = b["inner"]
        for y, u0, v0, u1, v1, turns in b["garnish"] if SAUCES[i] in GARNISH else [b["surface"]]:
            fills.append({"from": [a, y - 0.01, d], "to": [c, y, f], "faces": {
                "up": {"texture": f"#s{i}", "uv": [u0, v0, u1, v1],
                       **({"rotation": turns * 90} if turns else {})}}})
    solids = body_volume + porcelain
    opaque = [i for i,e in enumerate(solids) if all(f["texture"] != "#spoon" for f in e["faces"].values())]
    # 勺柄独立保留；刀口大小的外露窄边不做部分裁切。
    mesh = trim(solids, opaque=opaque,
                selected=lambda i, side, face: face["texture"] != "#spoon"
                and (style == "cabinet" or i >= len(body_volume)))
    if style == "open":
        assert mesh[:len(body_volume)] == body_volume
        elements = elements + mesh[len(body_volume):]
    else:
        elements = mesh
    layout = {"tiers": LAYOUTS[style][0], "body": body, "bowls": bowls}
    if style == "open":
        # 板顶 y=3.3、石台底 y=9.5，四腿内缘 x/z 2.4～13.6。
        layout["shelf"] = {"x0": 2.4, "floor": 3.3, "z0": 2.4, "x1": 13.6, "ceiling": 9.5, "z1": 13.6}
    return layout, elements, fills


def template_id(style, filled):
    return f"template/{'open_' if style == 'open' else ''}sauce_station_{'full' if filled else 'empty'}"


def game_files(geometry_only=False, models_only=False):
    layout = {"credit": "作者：mryt233"}
    for style in LAYOUTS:
        layout[style], bare, fills = build_geometry(style)
        if geometry_only:
            continue
        for filled in (False, True):
            write(ASSETS / f"models/block/{template_id(style, filled)}.json", {
                "credit": "作者：mryt233；mryt233 改：批 2B", "parent": "minecraft:block/block",
                "elements": bare + fills if filled else bare,
            }, ensure_ascii=False)
        if models_only:
            continue
        for body in BODIES:
            ident = station_id(body, style)
            material = "minecraft:block/iron_block" if body == "iron" else f"minecraft:block/{body}_planks"
            tex = {"side": material, "vertical": material, "particle": material,
                   "stone": "minecraft:block/polished_deepslate", "porcelain": f"{MODID}:block/sauce_porcelain_outer",
                   "porcelain_in": f"{MODID}:block/sauce_porcelain_inner", "spoon": f"{MODID}:block/sauce_porcelain_spoon"}
            if style == "cabinet":
                tex["copper"] = f"{MODID}:block/sauce_copper_handle"
            for filled in (False, True):
                model_tex = dict(tex)
                if filled:
                    model_tex.update({f"s{i}": f"{MODID}:block/{s if s in GARNISH else 'sauce_' + s}"
                                      for i, s in enumerate(SAUCES)})
                write(ASSETS / f"models/block/{ident}{'' if filled else '_empty'}.json", {
                    "parent": f"{MODID}:block/{template_id(style, filled)}", "textures": model_tex})
            write(ASSETS / f"blockstates/{ident}.json", {"variants": {
                f"facing={facing}": {"model": f"{MODID}:block/{ident}_empty", **({"y": y} if y else {})}
                for facing, y in ROT.items()}})
            write(ASSETS / f"models/item/{ident}.json", {"parent": f"{MODID}:block/{ident}", "display": DISPLAY})
            data = RES / "data" / MODID
            write(data / f"loot_table/blocks/{ident}.json", {"type": "minecraft:block", "pools": [{
                "rolls": 1.0, "bonus_rolls": 0.0, "conditions": [{"condition": "minecraft:survives_explosion"}],
                "entries": [{"type": "minecraft:item", "name": f"{MODID}:{ident}"}]}]})
            write(data / f"recipe/{ident}.json", recipe(body, style))
    if models_only:
        return
    write(ASSETS / "geometry/sauce_stations.json", layout, ensure_ascii=False)
    if geometry_only:
        return
    write(ASSETS / "models/block/sauce_station_top.json", {"textures": {"particle": "minecraft:block/oak_planks"}})
    write(ASSETS / "blockstates/sauce_station_top.json", {"variants": {"": {"model": f"{MODID}:block/sauce_station_top"}}})


def recipe(body, style):
    plank = "minecraft:iron_ingot" if body == "iron" else f"minecraft:{body}_planks"
    key = {"B": {"item": "minecraft:bowl"}, "P": {"item": plank}}
    if style == "open":
        key["F"] = {"item": "minecraft:iron_bars" if body == "iron" else f"minecraft:{body}_fence"}
    return {"type": "minecraft:crafting_shaped", "group": f"{MODID}:{station_id('', style).lstrip('_')}",
            "category": "misc", "pattern": ["BBB", "PPP", "F F"] if style == "open" else ["  B", " BP", "BPP"],
            "key": key, "result": {"id": f"{MODID}:{station_id(body, style)}", "count": 1}}


def mining_tags():
    for tool, bodies, writers in (
        ("axe", WOODS, ("benches", "cutting", "sauce_station", "tables", "tall")),
        ("pickaxe", ["iron"], ("yuanyang", "sauce_station", "stone_tables", "tall")),
    ):
        path = RES / f"data/minecraft/tags/block/mineable/{tool}.json"
        tag = json.loads(path.read_bytes()) if path.exists() else {"replace": False, "values": []}
        for ident in [*(station_id(body, style) for style in LAYOUTS for body in bodies), "sauce_station_top"]:
            entry = f"{MODID}:{ident}"
            if entry not in tag["values"]:
                tag["values"].append(entry)
        declare_merge(path, [f"tools/gen_{name}.py" for name in writers],
                      "各脚本保留完整已有标签/资源后补本脚本内容，独立重生成的最终字节一致。")
        write(path, tag)


# 这张桌上混合蘸料的灰度底图保持原有算法；不参与两款蘸料台的白瓷改造。
def bowl_surface_texture():
    im = Image.new("RGBA", (16, 16))
    px = im.load()
    for y in range(16):
        for x in range(16):
            d = ((x - 7.5) ** 2 + (y - 7.5) ** 2) ** 0.5
            v = 235 - d * 7
            if 5.2 < d < 6.2:
                v += 12                                   # 波纹
            px[x, y] = (int(v), int(v), int(v), 255)
    for x, y in [(4, 5), (5, 4), (6, 4), (7, 3), (5, 5)]:
        px[x, y] = (255, 255, 255, 255)                   # 反光
    return im


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--out", help="隔离资源目录")
    parser.add_argument("--geometry-only", action="store_true", help="只生成碰撞及瞄准布局")
    parser.add_argument("--models-only", action="store_true", help="只生成两款蘸料台的四份共享模型")
    args = parser.parse_args()
    if args.geometry_only or args.models_only:
        game_files(geometry_only=args.geometry_only, models_only=args.models_only)
        return
    for name, draw in SURFACES.items():
        save_png(draw(), ASSETS / f"textures/block/sauce_{name}.png")
    for name, image in {"porcelain_outer": make_clean_porcelain(), "porcelain_inner": make_clean_porcelain(False),
                        "copper_handle": make_brass_tex(), "porcelain_spoon": make_spoon_tex()}.items():
        save_png(image, ASSETS / f"textures/block/sauce_{name}.png")
    save_png(bowl_surface_texture(), ASSETS / "textures/misc/sauce_surface.png")
    game_files()
    mining_tags()
    print("sauce station: 24 models, crafting recipes and drops")


if __name__ == "__main__":
    main()
