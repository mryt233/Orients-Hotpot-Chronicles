"""0.3.1-alpha Phase 2：独立橙子树与 9 种独立作物（及野生植株）资产与数据包生成脚本。

用法：
    python mod/tools/gen_botanicals.py          # 生成 16x16 预览图版 tools/out/botanicals/sheet.png
    python mod/tools/gen_botanicals.py --install-growth  # 只安装前三档和野生株的 36 张游戏贴图
    python mod/tools/gen_botanicals.py --install-ripe  # 仅安装九张成熟株、更新教程图与预览板
    python mod/tools/gen_botanicals.py install  # 写入 common/ 与 neoforge/ 全部贴图、模型、方块状态、战利品表、世界生成、标签与配方
    python mod/tools/gen_botanicals.py --wild-worldgen-only --root <目录>  # 只在隔离目录生成九种野生植株 JSON
    python mod/tools/gen_botanicals.py --install-wild-worldgen  # 只刷新项目内对应 JSON 及生成物登记

说明：不改动 tools/gen_tables.py 等已登记哈希的 mineable/axe.json；橙木靠加入 minecraft:logs_that_burn
自动继承原版 #minecraft:logs 的斧头挖掘与木炭烧炼规则。
作者：mryt233
"""
from __future__ import annotations

import hashlib
import io
import json
import math
import sys
from pathlib import Path
from PIL import Image
from pixkit.manifest import start_session

TOOLS = Path(__file__).resolve().parent
MOD = TOOLS.parent
MODID = "orients_hotpot_chronicles"
RES = MOD / "common/src/main/resources"
ASSETS = RES / "assets" / MODID
DATA = RES / "data" / MODID
MC_DATA = RES / "data/minecraft"
NEO_DATA = MOD / "neoforge/src/main/resources/data" / MODID
OUT = TOOLS / "out/botanicals"

T = (0, 0, 0, 0)
# mryt233 改：树叶镂空像素在 alpha=0 下填充深林荫绿 RGB，防止高品质 Mipmap 黑边并让原版流畅(Fast)不透明模式呈现自然深绿树荫底。
LEAF_HOLE_RGBA = (18, 48, 14, 0)
ORANGE_LEAVES_STYLE = "azalea"  # 可选 "azalea"（方案A 杜鹃叶风 ~23%透明） / "jungle"（方案B 丛林叶风 ~31%透明）

CROPS = [
    "scallion",
    "cilantro",
    "soybean",
    "garlic",
    "tomato",
    "chili_pepper",
    "peanut",
    "greens",
    "zhe_er_gen",
]

# mryt233 改：按作物生成挂载标签与放置参数；温度及排除规则由双端共用的 WildCropEcology 执行。
SAVANNAS = ("savanna", "savanna_plateau", "windswept_savanna")
BIRCH_FORESTS = ("birch_forest", "old_growth_birch_forest")
WILD_WORLDGEN = {
    # 作物: (base_chance, tries, 原版群系, 可选外部标签)
    "scallion": (60, 20, ("plains", "sunflower_plains", "meadow"), ("c:is_plains",)),
    "greens": (64, 20, ("plains", "sunflower_plains", "flower_forest"), ("c:is_flower_forest",)),
    "soybean": (60, 24, ("forest", *BIRCH_FORESTS), ("minecraft:is_forest",)),
    "cilantro": (52, 24, ("flower_forest", *BIRCH_FORESTS, "river"), ()),
    "garlic": (48, 24, ("taiga", "old_growth_pine_taiga", "old_growth_spruce_taiga", "meadow", "cherry_grove",
                        "windswept_forest"), ("c:is_tree/coniferous",)),
    "tomato": (56, 22, SAVANNAS, ()),
    "chili_pepper": (52, 22, ("jungle", "bamboo_jungle", "wooded_badlands"), ()),
    "peanut": (52, 20, (*SAVANNAS, "sparse_jungle"), ()),
    "zhe_er_gen": (44, 24, ("swamp", "mangrove_swamp", "dark_forest", "jungle", "bamboo_jungle", "river"),
                  ("c:is_swamp", "c:is_wet/overworld")),
}


def blank() -> Image.Image:
    return Image.new("RGBA", (16, 16), T)


def write_json(path: Path, obj: dict | list) -> None:
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_text(json.dumps(obj, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")


# ------------------------------------------------------------------ 橙木与树叶 / 树苗贴图（mryt233 改：写实柑橘果树风格全面重绘）
def tex_orange_log() -> Image.Image:
    """光滑暖灰褐柑橘树皮（浅竖向皮孔与细润青灰地衣纹理，区分橡木粗裂纹）。"""
    im = Image.new("RGBA", (16, 16))
    px = im.load()
    bark = [
        (72, 62, 50, 255),
        (92, 80, 66, 255),
        (110, 96, 80, 255),
        (128, 114, 96, 255),
        (100, 96, 74, 255),  # 浅橄榄苔斑点缀
    ]
    for y in range(16):
        for x in range(16):
            h = (x * 11 + y * 5 + (x // 3) * 7) % 13
            idx = 1 if h < 4 else (2 if h < 9 else (3 if h < 12 else 0))
            if (x in (2, 7, 13)) and (y + x) % 6 in (0, 1):
                idx = 0
            elif (x in (4, 9, 14)) and (y + x * 2) % 7 == 0:
                idx = 4
            elif x % 5 == 1 and y % 5 in (1, 2):
                idx = 3
            px[x, y] = bark[idx]
    return im


def tex_orange_log_top() -> Image.Image:
    """柑橘原木端面：外圈光滑灰褐树皮 + 温润浅蜜色细密年轮心材。"""
    im = Image.new("RGBA", (16, 16))
    px = im.load()
    bark_out = (72, 62, 50, 255)
    bark_in = (104, 90, 74, 255)
    rings = [
        (232, 206, 154, 255),
        (214, 184, 128, 255),
        (194, 160, 106, 255),
        (168, 134, 86, 255),
    ]
    for y in range(16):
        for x in range(16):
            d = max(abs(x - 7.5), abs(y - 7.5))
            if d > 6.6:
                px[x, y] = bark_out if (x + y) % 3 else bark_in
            elif d > 5.6:
                px[x, y] = bark_in
            elif d > 4.2:
                px[x, y] = rings[0] if (x + y) % 4 else rings[1]
            elif d > 2.8:
                px[x, y] = rings[2] if (x * y) % 3 else rings[1]
            elif d > 1.3:
                px[x, y] = rings[0]
            else:
                px[x, y] = rings[3]
    return im


def tex_stripped_orange_log() -> Image.Image:
    """去皮橙木侧面：细腻柔滑的浅蜜金柑橘边材。"""
    im = Image.new("RGBA", (16, 16))
    px = im.load()
    wood = [
        (192, 160, 108, 255),
        (210, 178, 122, 255),
        (226, 196, 140, 255),
        (238, 212, 160, 255),
    ]
    for y in range(16):
        for x in range(16):
            streak = (x * 5 + y * 3 + (x % 4)) % 9
            idx = 1 if streak < 4 else (2 if streak < 7 else (0 if streak == 7 else 3))
            if x % 5 == 2 and y % 4 != 1:
                idx = 3
            px[x, y] = wood[idx]
    return im


def tex_stripped_orange_log_top() -> Image.Image:
    im = tex_orange_log_top()
    px = im.load()
    edge = (192, 160, 108, 255)
    edge_hi = (212, 180, 124, 255)
    for y in range(16):
        for x in range(16):
            if max(abs(x - 7.5), abs(y - 7.5)) > 5.6:
                px[x, y] = edge if (x + y) % 2 == 0 else edge_hi
    return im


# mryt233 改（2026-11-22）：参考原版杜鹃叶(~23%透明)与丛林叶(~31%透明)重绘双方案高透明橙叶。
_AZALEA_GRID = [
    "1.0233210..21..2",
    "2..12321.1232..1",
    "0.233201223210.1",
    "2232102.232101.0",
    "21.12....12.21..",
    "...22...01..3221",
    "210.01232210.232",
    "321..02332101221",
    "0..1233211021.22",
    "1202332212101.11",
    "23210.221..21.23",
    "1..01231...232.1",
    ".012012.232210.1",
    ".23210.233210101",
    "2321010..120232.",
    "12012..0...01231",
]

_JUNGLE_GRID = [
    "..22.23.3321.12.",
    "2211.2323321.012",
    "3221..232.....12",
    "1321..10...232.1",
    "221.1232..12332.",
    "2..2101....2321.",
    "..2321..123.2212",
    "..1220.2321.0231",
    ".12332212...012.",
    "123.321102..1.0.",
    "2321.2321..12321",
    "21.1..2321.1231.",
    "20..12.232...022",
    "12..21...1..1.21",
    "02.1212...2321.1",
    "1.0.1232.332211.",
]

_CITRUS_LEAF_PALETTE = {
    ".": LEAF_HOLE_RGBA,
    "0": (30, 78, 22, 255),
    "1": (48, 114, 34, 255),
    "2": (74, 148, 46, 255),
    "3": (110, 182, 60, 255),
}


def _citrus_leaf_base(style: str = ORANGE_LEAVES_STYLE) -> Image.Image:
    """高透明无缝柑橘树叶底图：支持杜鹃叶风('azalea')与丛林叶风('jungle')。"""
    grid = _JUNGLE_GRID if style == "jungle" else _AZALEA_GRID
    im = blank()
    px = im.load()
    for y, row in enumerate(grid):
        for x, ch in enumerate(row):
            px[x, y] = _CITRUS_LEAF_PALETTE[ch]
    return im


def tex_orange_leaves(stage: int, style: str = ORANGE_LEAVES_STYLE) -> Image.Image:
    """四阶段橙叶（0 绿叶 / 1 五瓣雪白橘花 / 2 饱满青橘 / 3 圆润大颗金熟橙），保留高透明树荫缝隙。"""
    im = _citrus_leaf_base(style)
    px = im.load()
    leaf_dk = (30, 78, 22, 255)
    is_jungle = style == "jungle"

    if stage == 1:
        blossoms = [(3, 2), (10, 1), (4, 8), (12, 10)] if is_jungle else [(4, 2), (11, 2), (5, 8), (11, 13)]
        for bx, by in blossoms:
            px[bx % 16, by % 16] = (248, 208, 66, 255)
            for dx, dy in [(-1, 0), (1, 0), (0, -1), (0, 1)]:
                px[(bx + dx) % 16, (by + dy) % 16] = (255, 255, 252, 255)
            for dx, dy in [(-1, -1), (1, 1)]:
                nx, ny = (bx + dx) % 16, (by + dy) % 16
                if px[nx, ny][3] > 0:
                    px[nx, ny] = (242, 240, 228, 255)
    elif stage == 2:
        # mryt233 改：提高青橘幼果黄绿高光与暗叶环对比度，避免和树叶混在一起。
        transition = (154, 206, 52, 255) if is_jungle else (182, 215, 56, 255)
        grid = [
            [(228, 250, 132, 255), (190, 232, 82, 255), transition],
            [(190, 232, 82, 255), (168, 218, 64, 255), (110, 162, 30, 255)],
            [transition, (110, 162, 30, 255), (82, 132, 24, 255)],
        ]
        rim = (26, 68, 18, 255) if is_jungle else (18, 50, 16, 255)
        fruits = [(2, 1), (10, 4), (4, 9)] if is_jungle else [(3, 1), (9, 6), (2, 11)]
        for fx, fy in fruits:
            for ox, oy in ((fx + 1, fy - 1), (fx + 1, fy + 3), (fx - 1, fy + 1), (fx + 3, fy + 1)):
                if 0 <= ox < 16 and 0 <= oy < 16 and px[ox, oy][3] > 0:
                    px[ox, oy] = rim
            for dy in range(3):
                for dx in range(3):
                    px[(fx + dx) % 16, (fy + dy) % 16] = grid[dy][dx]
    elif stage == 3:
        hi = (255, 224, 118, 255)
        lit = (252, 176, 46, 255)
        mid = (242, 134, 18, 255)
        sh = (196, 76, 8, 255)
        dk = (144, 48, 6, 255)
        fruit_map = [
            [(1, 0, leaf_dk), (2, 0, lit)],
            [(0, 1, lit), (1, 1, hi), (2, 1, mid), (3, 1, sh)],
            [(0, 2, mid), (1, 2, lit), (2, 2, sh), (3, 2, dk)],
            [(1, 3, sh), (2, 3, dk)],
        ]
        fruits = [(1, 0), (11, 3), (3, 8)] if is_jungle else [(2, 0), (8, 6), (2, 10)]
        for fx, fy in fruits:
            for row in fruit_map:
                for dx, dy, col in row:
                    if 0 <= fx + dx < 16 and 0 <= fy + dy < 16:
                        px[fx + dx, fy + dy] = col
    return im


def _sprite(rows: list[str], pal: dict[str, tuple[int, int, int, int]]) -> Image.Image:
    assert len(rows) == 16 and all(len(r) == 16 for r in rows), "Invalid 16x16 sprite grid"
    im = blank()
    px = im.load()
    for y, row in enumerate(rows):
        for x, ch in enumerate(row):
            if ch != ".":
                px[x, y] = pal[ch]
    return im


def tex_orange_sapling() -> Image.Image:
    """仿原版橡树苗剪影的分叉柑橘果苗：暖灰褐幼干 + 杜鹃风镂空叶簇 + 零星橘花小果（根部贴齐 y=15）。"""
    pal = {
        "t": (70, 58, 46, 255),
        "T": (96, 82, 66, 255),
        "b": (122, 106, 86, 255),
        "d": (36, 98, 30, 255),
        "m": (52, 126, 38, 255),
        "l": (78, 156, 46, 255),
        "h": (98, 180, 56, 255),
        "w": (236, 240, 224, 255),
        "W": (248, 250, 242, 255),
        "o": (222, 116, 18, 255),
        "O": (248, 178, 52, 255),
        "R": (182, 74, 10, 255),
    }
    grid = [
        "................",
        "................",
        "......hlm.......",
        ".....hlmdd......",
        "....hl.md.hlm...",
        "...hmlm..hlmmd..",
        "...md.Oomdm.wW..",
        "....dmoR.md.d...",
        "..hl..Tbm.dm....",
        ".hlmd.tT.mmd....",
        "..mdd.tTbT......",
        "...d..bTt.......",
        "......tT........",
        "......tT........",
        ".....btTt.......",
        ".....ttTtb......",
    ]
    return _sprite(grid, pal)


# mryt233 改：#259 成熟株与 #261 前三档、野生株都按定稿原字节生成。
RIPE = MOD / "content/crops/ripe"
GROWTH = MOD / "content/crops/growth"


def _verified_sources(folder: Path, entries: dict, names: list[str]) -> dict[str, bytes]:
    """写入前校验整批 PNG 和 RGBA（含透明像素），不对定稿重新编码。"""
    if set(entries) != set(names):
        raise ValueError(f"作物清单与预期贴图不匹配：{folder.name}")
    sources = {}
    for name in names:
        raw = (folder / f"{name}.png").read_bytes()
        entry = entries[name]
        with Image.open(io.BytesIO(raw)) as im:
            if (im.format != "PNG" or im.mode != "RGBA" or im.size != (16, 16)
                    or hashlib.sha256(raw).hexdigest() != entry["sha256"]
                    or hashlib.sha256(im.tobytes()).hexdigest() != entry["rgba_sha256"]
                    or {alpha for _, alpha in im.getchannel("A").getcolors()} != {0, 255}):
                raise ValueError(f"作物与定稿不符：{name}")
        sources[name] = raw
    return sources


def ripe_sources() -> dict[str, bytes]:
    manifest = json.loads((RIPE / "manifest.json").read_text(encoding="utf-8"))
    if manifest["stage"] != 3:
        raise ValueError("成熟株清单的阶段应为 3")
    return _verified_sources(RIPE, manifest["crops"], CROPS)


def growth_sources() -> dict[str, bytes]:
    manifest = json.loads((GROWTH / "manifest.json").read_text(encoding="utf-8"))
    names = [f"{crop}_stage{s}" for crop in CROPS for s in range(3)]
    names.extend(f"wild_{crop}" for crop in CROPS)
    return _verified_sources(GROWTH, manifest["textures"], names)


def install_growth(icons: Path | None = None) -> None:
    sources = growth_sources()
    block = ASSETS / "textures/block"
    block.mkdir(parents=True, exist_ok=True)
    for name, raw in sources.items():
        (block / f"{name}.png").write_bytes(raw)
        if icons is not None and name.startswith("wild_"):
            with Image.open(io.BytesIO(raw)) as im:
                im.resize((32, 32), Image.NEAREST).save(icons / f"{MODID}__{name}.png")


def install_ripe() -> None:
    sources = ripe_sources()
    block = ASSETS / "textures/block"
    block.mkdir(parents=True, exist_ok=True)
    # 教程按 CROPS 顺序分三行，直接取定稿像素，不写物品图标。
    board = Image.new("RGBA", (60, 60))
    for i, (crop, raw) in enumerate(sources.items()):
        (block / f"{crop}_stage3.png").write_bytes(raw)
        with Image.open(io.BytesIO(raw)) as im:
            board.paste(im, (i % 3 * 20 + 2, i // 3 * 20 + 2))
    img = MOD / "tutorial/img"
    img.mkdir(parents=True, exist_ok=True)
    board.resize((480, 480), Image.NEAREST).save(img / "crops_ripe.png")


def generate_assets(style: str = ORANGE_LEAVES_STYLE) -> dict[str, list[str]]:
    summary = {"textures": [], "blockstates": [], "block_models": [], "item_models": []}

    def save_png(rel: str, im: Image.Image) -> None:
        p = ASSETS / "textures" / f"{rel}.png"
        p.parent.mkdir(parents=True, exist_ok=True)
        im.save(p)
        summary["textures"].append(rel)

    def save_bs(name: str, data: dict) -> None:
        write_json(ASSETS / "blockstates" / f"{name}.json", data)
        summary["blockstates"].append(name)

    def save_bm(name: str, data: dict) -> None:
        write_json(ASSETS / "models/block" / f"{name}.json", data)
        summary["block_models"].append(name)

    def save_im(name: str, data: dict) -> None:
        write_json(ASSETS / "models/item" / f"{name}.json", data)
        summary["item_models"].append(name)

    # 橙子树方块贴图/模型/方块状态
    log_im = tex_orange_log()
    slog_im = tex_stripped_orange_log()
    leaves3_im = tex_orange_leaves(3, style)
    sapling_im = tex_orange_sapling()
    save_png("block/orange_log", log_im)
    save_png("block/orange_log_top", tex_orange_log_top())
    save_png("block/stripped_orange_log", slog_im)
    save_png("block/stripped_orange_log_top", tex_stripped_orange_log_top())
    save_png("block/orange_sapling", sapling_im)
    for stage in range(4):
        save_png(f"block/orange_leaves_stage{stage}", tex_orange_leaves(stage, style))

    # 32x32 教程图标
    icons_dir = MOD / "tutorial/img/icons"
    icons_dir.mkdir(parents=True, exist_ok=True)
    for icon_id, src_im in [
        ("orange_log", log_im),
        ("orange_wood", log_im),
        ("stripped_orange_log", slog_im),
        ("stripped_orange_wood", slog_im),
        ("orange_leaves", leaves3_im),
        ("orange_sapling", sapling_im),
    ]:
        src_im.resize((32, 32), Image.NEAREST).save(icons_dir / f"{MODID}__{icon_id}.png")

    for name, tex_side, tex_end in [
        ("orange_log", "block/orange_log", "block/orange_log_top"),
        ("stripped_orange_log", "block/stripped_orange_log", "block/stripped_orange_log_top"),
    ]:
        save_bm(name, {"parent": "minecraft:block/cube_column",
                       "textures": {"end": f"{MODID}:{tex_end}", "side": f"{MODID}:{tex_side}"}})
        save_bm(f"{name}_horizontal", {"parent": "minecraft:block/cube_column_horizontal",
                                       "textures": {"end": f"{MODID}:{tex_end}", "side": f"{MODID}:{tex_side}"}})
        save_bs(name, {"variants": {
            "axis=x": {"model": f"{MODID}:block/{name}_horizontal", "x": 90, "y": 90},
            "axis=y": {"model": f"{MODID}:block/{name}"},
            "axis=z": {"model": f"{MODID}:block/{name}_horizontal", "x": 90},
        }})
        save_im(name, {"parent": f"{MODID}:block/{name}"})

    for name, tex in [("orange_wood", "block/orange_log"), ("stripped_orange_wood", "block/stripped_orange_log")]:
        save_bm(name, {"parent": "minecraft:block/cube_all", "textures": {"all": f"{MODID}:{tex}"}})
        save_bs(name, {"variants": {
            "axis=x": {"model": f"{MODID}:block/{name}", "x": 90, "y": 90},
            "axis=y": {"model": f"{MODID}:block/{name}"},
            "axis=z": {"model": f"{MODID}:block/{name}", "x": 90},
        }})
        save_im(name, {"parent": f"{MODID}:block/{name}"})

    for stage in range(4):
        save_bm(f"orange_leaves_stage{stage}", {
            "parent": "minecraft:block/leaves",
            "textures": {"all": f"{MODID}:block/orange_leaves_stage{stage}"},
        })
    save_bs("orange_leaves", {
        "variants": {f"stage={s}": {"model": f"{MODID}:block/orange_leaves_stage{s}"} for s in range(4)}
    })
    save_im("orange_leaves", {"parent": f"{MODID}:block/orange_leaves_stage0"})

    save_bm("orange_sapling", {"parent": "minecraft:block/cross", "textures": {"cross": f"{MODID}:block/orange_sapling"}})
    save_bs("orange_sapling", {"variants": {"": {"model": f"{MODID}:block/orange_sapling"}}})
    save_im("orange_sapling", {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:block/orange_sapling"}})

    # 9 种耕地作物 & 野生植株
    age_to_stage = {0: 0, 1: 0, 2: 1, 3: 1, 4: 2, 5: 2, 6: 2, 7: 3}
    install_growth(icons_dir)
    install_ripe()
    for crop in CROPS:
        for stage in range(4):
            summary["textures"].append(f"block/{crop}_stage{stage}")
            save_bm(f"{crop}_stage{stage}", {
                "parent": "minecraft:block/crop",
                "textures": {"crop": f"{MODID}:block/{crop}_stage{stage}"},
            })
        save_bs(f"{crop}_crop", {
            "variants": {f"age={age}": {"model": f"{MODID}:block/{crop}_stage{st}"} for age, st in age_to_stage.items()}
        })

        wild_id = f"wild_{crop}"
        summary["textures"].append(f"block/{wild_id}")
        save_bm(wild_id, {"parent": "minecraft:block/cross", "textures": {"cross": f"{MODID}:block/{wild_id}"}})
        save_bs(wild_id, {"variants": {"": {"model": f"{MODID}:block/{wild_id}"}}})
        save_im(wild_id, {"parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:block/{wild_id}"}})

    return summary


# ------------------------------------------------------------------ 数据包：战利品表 / 世界生成 / 标签 / 配方
def silk_or_shears_condition() -> dict:
    return {
        "condition": "minecraft:any_of",
        "terms": [
            {
                "condition": "minecraft:match_tool",
                "predicate": {"items": "minecraft:shears"},
            },
            {
                "condition": "minecraft:match_tool",
                "predicate": {
                    "predicates": {
                        "minecraft:enchantments": [
                            {"enchantments": "minecraft:silk_touch", "levels": {"min": 1}}
                        ]
                    }
                },
            },
        ],
    }


def self_drop_loot(block_id: str) -> dict:
    return {
        "type": "minecraft:block",
        "pools": [
            {
                "rolls": 1,
                "bonus_rolls": 0,
                "conditions": [{"condition": "minecraft:survives_explosion"}],
                "entries": [{"type": "minecraft:item", "name": f"{MODID}:{block_id}"}],
            }
        ],
    }


def orange_leaves_loot() -> dict:
    fortune_sapling = {
        "condition": "minecraft:table_bonus",
        "enchantment": "minecraft:fortune",
        "chances": [0.05, 0.0625, 0.083333336, 0.1],
    }
    fortune_stick = {
        "condition": "minecraft:table_bonus",
        "enchantment": "minecraft:fortune",
        "chances": [0.02, 0.022222223, 0.025, 0.033333335, 0.1],
    }
    silk = silk_or_shears_condition()
    not_silk = {"condition": "minecraft:inverted", "term": silk}
    return {
        "type": "minecraft:block",
        "pools": [
            {
                "rolls": 1,
                "bonus_rolls": 0,
                "entries": [
                    {
                        "type": "minecraft:alternatives",
                        "children": [
                            {"type": "minecraft:item", "name": f"{MODID}:orange_leaves", "conditions": [silk]},
                            {
                                "type": "minecraft:item",
                                "name": f"{MODID}:orange_sapling",
                                "conditions": [{"condition": "minecraft:survives_explosion"}, fortune_sapling],
                            },
                        ],
                    }
                ],
            },
            {
                "rolls": 1,
                "bonus_rolls": 0,
                "conditions": [not_silk],
                "entries": [
                    {
                        "type": "minecraft:item",
                        "name": "minecraft:stick",
                        "conditions": [fortune_stick],
                        "functions": [
                            {
                                "function": "minecraft:set_count",
                                "count": {"type": "minecraft:uniform", "min": 1, "max": 2},
                                "add": False,
                            },
                            {"function": "minecraft:explosion_decay"},
                        ],
                    }
                ],
            },
            {
                "rolls": 1,
                "bonus_rolls": 0,
                "conditions": [
                    not_silk,
                    {
                        "condition": "minecraft:block_state_property",
                        "block": f"{MODID}:orange_leaves",
                        "properties": {"stage": "3"},
                    },
                ],
                "entries": [
                    {
                        "type": "minecraft:item",
                        "name": f"{MODID}:orange",
                        "functions": [
                            {
                                "function": "minecraft:set_count",
                                "count": {"type": "minecraft:uniform", "min": 1, "max": 2},
                                "add": False,
                            },
                            {"function": "minecraft:explosion_decay"},
                        ],
                    }
                ],
            },
            {
                "rolls": 1,
                "bonus_rolls": 0,
                "conditions": [
                    not_silk,
                    {
                        "condition": "minecraft:block_state_property",
                        "block": f"{MODID}:orange_leaves",
                        "properties": {"stage": "2"},
                    },
                    {"condition": "minecraft:random_chance", "chance": 0.25},
                ],
                "entries": [
                    {
                        "type": "minecraft:item",
                        "name": f"{MODID}:orange",
                        "functions": [{"function": "minecraft:explosion_decay"}],
                    }
                ],
            },
        ],
    }


def crop_loot(crop_id: str) -> dict:
    mature = {
        "condition": "minecraft:block_state_property",
        "block": f"{MODID}:{crop_id}_crop",
        "properties": {"age": "7"},
    }
    return {
        "type": "minecraft:block",
        "pools": [
            {
                "rolls": 1,
                "bonus_rolls": 0,
                "entries": [{"type": "minecraft:item", "name": f"{MODID}:{crop_id}"}],
            },
            {
                "rolls": 1,
                "bonus_rolls": 0,
                "conditions": [mature],
                "entries": [
                    {
                        "type": "minecraft:item",
                        "name": f"{MODID}:{crop_id}",
                        "functions": [
                            {
                                "function": "minecraft:set_count",
                                "count": {"type": "minecraft:uniform", "min": 1, "max": 3},
                                "add": False,
                            }
                        ],
                    }
                ],
            },
        ],
        "functions": [{"function": "minecraft:explosion_decay"}],
    }


def wild_crop_loot(crop_id: str) -> dict:
    silk = silk_or_shears_condition()
    return {
        "type": "minecraft:block",
        "pools": [
            {
                "rolls": 1,
                "bonus_rolls": 0,
                "entries": [
                    {
                        "type": "minecraft:alternatives",
                        "children": [
                            {"type": "minecraft:item", "name": f"{MODID}:wild_{crop_id}", "conditions": [silk]},
                            {
                                "type": "minecraft:item",
                                "name": f"{MODID}:{crop_id}",
                                "conditions": [{"condition": "minecraft:survives_explosion"}],
                                "functions": [
                                    {
                                        "function": "minecraft:set_count",
                                        "count": {"type": "minecraft:uniform", "min": 1, "max": 2},
                                        "add": False,
                                    }
                                ],
                            },
                        ],
                    }
                ],
            }
        ],
    }


def write_wild_placements(data: Path = DATA) -> None:
    for crop, (chance, _, _, _) in WILD_WORLDGEN.items():
        write_json(data / "worldgen/placed_feature" / f"wild_{crop}.json", {
            "feature": f"{MODID}:wild_{crop}",
            "placement": [
                {"type": f"{MODID}:wild_crop_config", "crop": crop, "base_chance": chance},
                {"type": "minecraft:in_square"},
                {"type": "minecraft:heightmap", "heightmap": "WORLD_SURFACE_WG"},
                {"type": "minecraft:biome"},
            ]})


def generate_datapack() -> None:
    # 战利品表
    for b in ("orange_log", "orange_wood", "stripped_orange_log", "stripped_orange_wood", "orange_sapling"):
        write_json(DATA / "loot_table/blocks" / f"{b}.json", self_drop_loot(b))
    write_json(DATA / "loot_table/blocks/orange_leaves.json", orange_leaves_loot())
    for crop in CROPS:
        write_json(DATA / "loot_table/blocks" / f"{crop}_crop.json", crop_loot(crop))
        write_json(DATA / "loot_table/blocks" / f"wild_{crop}.json", wild_crop_loot(crop))

    # 橙木相关配方
    for stripped in (False, True):
        log_id = "stripped_orange_log" if stripped else "orange_log"
        wood_id = "stripped_orange_wood" if stripped else "orange_wood"
        write_json(DATA / "recipe" / f"{wood_id}.json", {
            "type": "minecraft:crafting_shaped",
            "category": "building",
            "group": "bark",
            "pattern": ["##", "##"],
            "key": {"#": {"item": f"{MODID}:{log_id}"}},
            "result": {"id": f"{MODID}:{wood_id}", "count": 3},
        })
    write_json(DATA / "recipe/oak_planks_from_orange_logs.json", {
        "type": "minecraft:crafting_shapeless",
        "category": "building",
        "group": "planks",
        "ingredients": [{"tag": f"{MODID}:orange_logs"}],
        "result": {"id": "minecraft:oak_planks", "count": 4},
    })

    # 标签（仅新建与不冲突的标签；不动由其他脚本哈希锁定的 mineable/axe.json）
    orange_logs = [
        f"{MODID}:orange_log",
        f"{MODID}:orange_wood",
        f"{MODID}:stripped_orange_log",
        f"{MODID}:stripped_orange_wood",
    ]
    write_json(DATA / "tags/block/orange_logs.json", {"replace": False, "values": orange_logs})
    write_json(DATA / "tags/item/orange_logs.json", {"replace": False, "values": orange_logs})
    write_json(MC_DATA / "tags/block/logs_that_burn.json", {"replace": False, "values": [f"#{MODID}:orange_logs"]})
    write_json(MC_DATA / "tags/item/logs_that_burn.json", {"replace": False, "values": [f"#{MODID}:orange_logs"]})
    write_json(MC_DATA / "tags/block/leaves.json", {"replace": False, "values": [f"{MODID}:orange_leaves"]})
    write_json(MC_DATA / "tags/item/leaves.json", {"replace": False, "values": [f"{MODID}:orange_leaves"]})
    write_json(MC_DATA / "tags/block/saplings.json", {"replace": False, "values": [f"{MODID}:orange_sapling"]})
    write_json(MC_DATA / "tags/item/saplings.json", {"replace": False, "values": [f"{MODID}:orange_sapling"]})
    write_json(MC_DATA / "tags/block/mineable/hoe.json", {"replace": False, "values": [f"{MODID}:orange_leaves"]})
    crop_blocks = [f"{MODID}:{crop}_crop" for crop in CROPS]
    wild_blocks = [f"{MODID}:wild_{crop}" for crop in CROPS]
    write_json(MC_DATA / "tags/block/crops.json", {"replace": False, "values": crop_blocks})
    write_json(MC_DATA / "tags/block/bee_growables.json", {"replace": False, "values": crop_blocks})
    # mryt233 加：野生植株补充原版草花类标签，确保按标签识别的光影包与蜂类交互正常生效。
    write_json(MC_DATA / "tags/block/small_flowers.json", {"replace": False, "values": wild_blocks})

    # 世界生成：橙子树
    write_json(DATA / "worldgen/configured_feature/orange_tree.json", {
        "type": "minecraft:tree",
        "config": {
            "ignore_vines": True,
            "force_dirt": False,
            "dirt_provider": {"type": "minecraft:simple_state_provider", "state": {"Name": "minecraft:dirt"}},
            "trunk_provider": {
                "type": "minecraft:simple_state_provider",
                "state": {"Name": f"{MODID}:orange_log", "Properties": {"axis": "y"}},
            },
            "foliage_provider": {
                "type": "minecraft:weighted_state_provider",
                "entries": [
                    {"weight": 5, "data": {"Name": f"{MODID}:orange_leaves",
                                           "Properties": {"distance": "7", "persistent": "false", "waterlogged": "false", "stage": "0"}}},
                    {"weight": 2, "data": {"Name": f"{MODID}:orange_leaves",
                                           "Properties": {"distance": "7", "persistent": "false", "waterlogged": "false", "stage": "1"}}},
                    {"weight": 2, "data": {"Name": f"{MODID}:orange_leaves",
                                           "Properties": {"distance": "7", "persistent": "false", "waterlogged": "false", "stage": "2"}}},
                    {"weight": 3, "data": {"Name": f"{MODID}:orange_leaves",
                                           "Properties": {"distance": "7", "persistent": "false", "waterlogged": "false", "stage": "3"}}},
                ],
            },
            "trunk_placer": {"type": "minecraft:straight_trunk_placer", "base_height": 2, "height_rand_a": 0, "height_rand_b": 0},
            "foliage_placer": {
                "type": f"{MODID}:orange_foliage_placer",
                "radius": 1,
                "offset": 0,
                "height": 2,
                "top_leaf_chance": 0.65,
                "upper_corner_skip_chance": 0.45,
            },
            "minimum_size": {"type": "minecraft:two_layers_feature_size", "limit": 1, "lower_size": 0, "upper_size": 1},
            "decorators": [],
        },
    })
    write_json(DATA / "worldgen/placed_feature/orange_tree_checked.json", {
        "feature": f"{MODID}:orange_tree",
        "placement": [
            {"type": "minecraft:rarity_filter", "chance": 24},
            {"type": "minecraft:in_square"},
            {"type": "minecraft:surface_water_depth_filter", "max_water_depth": 0},
            {"type": "minecraft:heightmap", "heightmap": "OCEAN_FLOOR"},
            {"type": "minecraft:biome"},
            {
                "type": "minecraft:block_predicate_filter",
                "predicate": {
                    "type": "minecraft:would_survive",
                    "state": {"Name": f"{MODID}:orange_sapling", "Properties": {"stage": "0"}},
                },
            },
        ],
    })

    write_wild_worldgen(DATA, NEO_DATA)

    # 橙树群系标签：保持旧生态、频率及两端挂载不变。
    write_json(DATA / "tags/worldgen/biome/has_orange_tree.json", {
        "replace": False,
        "values": [
            "minecraft:forest",
            "minecraft:flower_forest",
            "minecraft:plains",
            "minecraft:meadow",
            "minecraft:sparse_jungle",
            "minecraft:jungle",
        ],
    })

    # NeoForge biome modifiers
    write_json(NEO_DATA / "neoforge/biome_modifier/add_orange_tree.json", {
        "type": "neoforge:add_features",
        "biomes": f"#{MODID}:has_orange_tree",
        "features": f"{MODID}:orange_tree_checked",
        "step": "vegetal_decoration",
    })


def write_wild_worldgen(data: Path, neo_data: Path) -> None:
    write_wild_placements(data)
    for crop, (_, tries, biomes, extra_tags) in WILD_WORLDGEN.items():
        feature = f"{MODID}:wild_{crop}"
        plant = {"Name": feature}
        write_json(data / "worldgen/configured_feature" / f"wild_{crop}.json", {
            "type": "minecraft:random_patch",
            "config": {
                "tries": tries,
                "xz_spread": 5,
                "y_spread": 2,
                "feature": {
                    "feature": {
                        "type": "minecraft:simple_block",
                        "config": {"to_place": {"type": "minecraft:simple_state_provider", "state": plant}},
                    },
                    "placement": [{
                        "type": "minecraft:block_predicate_filter",
                        "predicate": {
                            "type": "minecraft:all_of",
                            "predicates": [
                                {"type": "minecraft:matching_blocks", "blocks": "minecraft:air"},
                                {"type": "minecraft:would_survive", "state": plant},
                            ],
                        },
                    }],
                },
            },
        })
        write_json(data / "tags/worldgen/biome" / f"has_wild_{crop}.json", {
            "replace": False,
            "values": [*(f"minecraft:{name}" for name in biomes),
                       *({"id": f"#{name}", "required": False} for name in extra_tags)],
        })
        write_json(neo_data / "neoforge/biome_modifier" / f"add_wild_{crop}.json", {
            "type": f"{MODID}:wild_crop_ecology",
            "crop": crop,
            "feature": feature,
        })


def sheet(style: str = ORANGE_LEAVES_STYLE) -> None:
    OUT.mkdir(parents=True, exist_ok=True)
    tiles: list[tuple[str, Image.Image]] = [
        ("orange_log", tex_orange_log()),
        ("orange_log_top", tex_orange_log_top()),
        ("stripped_orange_log", tex_stripped_orange_log()),
        ("stripped_orange_log_top", tex_stripped_orange_log_top()),
        ("orange_sapling", tex_orange_sapling()),
    ]
    tiles += [(f"orange_leaves_s{s}", tex_orange_leaves(s, style)) for s in range(4)]
    ripe = ripe_sources()
    growth = growth_sources()
    for crop in CROPS:
        for s in range(3):
            tiles.append((f"{crop}_s{s}", Image.open(io.BytesIO(growth[f"{crop}_stage{s}"]))))
        tiles.append((f"{crop}_s3", Image.open(io.BytesIO(ripe[crop]))))
        tiles.append((f"wild_{crop}", Image.open(io.BytesIO(growth[f"wild_{crop}"]))))

    cols = 10
    rows = (len(tiles) + cols - 1) // cols
    scale = 4
    cell = 16 * scale + 8
    out = Image.new("RGBA", (cols * cell + 8, rows * cell + 8), (112, 118, 126, 255))
    for i, (_, im) in enumerate(tiles):
        r, c = divmod(i, cols)
        out.alpha_composite(im.resize((16 * scale, 16 * scale), Image.NEAREST), (8 + c * cell, 8 + r * cell))
    out.save(OUT / "sheet.png")
    print(f"preview sheet: {OUT / 'sheet.png'} ({len(tiles)} tiles)")


def main() -> int:
    args = sys.argv[1:]
    if args == ["--install-growth"]:
        start_session(MOD, RES)
        install_growth()
        return 0
    if args == ["--install-ripe"]:
        start_session(MOD, RES)
        install_ripe()
        sheet()
        return 0
    if args == ["--install-wild-worldgen"]:
        start_session(MOD, RES)
        write_wild_worldgen(DATA, NEO_DATA)
        return 0
    if args and args[0] == "--wild-worldgen-only":
        if len(args) != 3 or args[1] != "--root":
            raise SystemExit("用法：gen_botanicals.py --wild-worldgen-only --root <隔离目录>")
        root = Path(args[2]).resolve()
        if root == MOD:
            raise SystemExit("隔离生成不能覆盖主工程，请改用 --install-wild-worldgen")
        write_wild_worldgen(root / DATA.relative_to(MOD), root / NEO_DATA.relative_to(MOD))
        return 0
    if args == ["--wild-placements-only"]:
        start_session(MOD, RES)
        write_wild_placements()
        return 0
    if "install" in sys.argv:
        start_session(MOD, RES)
    style = ORANGE_LEAVES_STYLE
    if "--style" in sys.argv:
        idx = sys.argv.index("--style")
        if idx + 1 < len(sys.argv):
            style = sys.argv[idx + 1]
    sheet(style)
    if "install" in sys.argv:
        summary = generate_assets(style)
        generate_datapack()
        print(
            f"installed botanicals (style={style}): textures={len(summary['textures'])}, "
            f"blockstates={len(summary['blockstates'])}, "
            f"block_models={len(summary['block_models'])}, "
            f"item_models={len(summary['item_models'])}"
        )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
