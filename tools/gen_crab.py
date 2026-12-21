"""螃蟹切配、热源和物品定稿图。作者：mryt233"""
from io import BytesIO
from PIL import Image
from pixkit.io import write_json
from pixkit.paths import ASSETS, DATA, MODID, MOD, RES, SOURCE_RES
from ingredient_tags import ingredient

# 16 格手绘底稿。钳尖留白，甲壳与腹缘分色，拆出的肉保留一条红边。
SHELL = """
................
..1..........1..
.151.1....1.141.
.15413....31431.
.14531....13421.
..122111111221..
...1356644431...
.11356445543211.
1324554443332231
1.134443332221.1
.14233322222131.
1431127888711231
1..1311111121..1
..13........21..
..1..........1..
................
"""
MEAT = """
................
................
.........1111...
.......1145541..
......14666531..
.....145586531..
....1458875431..
...13587786531..
...1357865531...
..13568654321...
..1387654311....
..12875431......
..1274321.......
...11111........
................
................
"""
COLORS = {
    "crab": "1f2528 2b4147 39605e 568078 84a189 b6c79b 99765b e4c493",
    "cooked_crab": "4c1c1c 792823 b53a21 e35520 f58838 ffc96b d58145 ffe1a0",
    "crab_meat": "49343c 794d55 a6696a c89085 e8b7a2 ffddbd d6c8b7 fff4df",
    # mryt233 改：#260 仅熟蟹肉选 02，其余三张保留 01。
    "cooked_crab_meat": "5f281b 99371b be3c22 e86a3a f89660 fec496 e8c99f fff5d8",
}


def sprite(name, palette=None):
    colors = [(0, 0, 0, 0)] + [tuple(bytes.fromhex(code + "ff")) for code in (palette or COLORS[name]).split()]
    rows = (MEAT if name.endswith("meat") else SHELL).strip().splitlines()
    assert len(rows) == 16 and all(len(row) == 16 for row in rows)
    image = Image.new("RGBA", (16, 16))
    image.putdata([colors[0 if c == "." else int(c)] for row in rows for c in row])
    return image


def generate():
    for name in COLORS:
        target = ASSETS / f"textures/item/{name}.png"
        png = BytesIO()
        image = sprite(name)
        image.save(png, format="PNG")
        target.write_bytes(png.getvalue())
        if RES == SOURCE_RES:
            image.resize((32, 32), Image.Resampling.NEAREST).save(MOD / f"tutorial/img/icons/{MODID}__{name}.png")
        write_json(ASSETS / f"models/item/{name}.json", {
            "parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/{name}"}})
    recipes = DATA / "recipe"
    write_json(recipes / "crab_meat_from_stonecutting.json", {
        "type": "minecraft:stonecutting", "ingredient": ingredient("crab"),
        "result": {"id": f"{MODID}:crab_meat", "count": 1}})
    for raw in ("crab", "crab_meat"):
        result = {"id": f"{MODID}:cooked_{raw}"}
        # 只在锅内聚合外部原料，避免接管第三方自身的烧炼配方。
        write_json(recipes / f"pot_boiling/{raw}.json", {
            "type": f"{MODID}:pot_boiling", "ingredient": ingredient(raw), "result": result})
        for kind, suffix, ticks in (("smelting", "", 200), ("smoking", "_from_smoking", 100),
                                    ("campfire_cooking", "_from_campfire_cooking", 600)):
            write_json(recipes / f"cooked_{raw}{suffix}.json", {
                "type": f"minecraft:{kind}", "category": "food", "ingredient": {"item": f"{MODID}:{raw}"},
                "result": result, "experience": 0.35, "cookingtime": ticks})


if __name__ == "__main__":
    generate()
