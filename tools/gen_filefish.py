"""由作者 V3 方案 2 的精确像素表生成耗儿鱼资源。作者：mryt233"""
from hashlib import sha256
from io import BytesIO
from PIL import Image
from pixkit.io import write_json
from pixkit.paths import MODID, RES

PIXELS = {
    "filefish": (
        "d0219999729146826a4014267e30669e54ad3f1424d1df34b76c782b2f92d640",
        "00000000 12161dff 4a3f3aff 4e5b55ff 6d5e55ff 6e7f76ff 75675fff 8ea89aff 9b8d84ff 9e9084ff c0b4acff e2dad4ff",
        """0000000000000000
0000000090000000
0000000004222200
0000007266862200
000007268AAB1220
00007268BBBA8662
000268AABBBA8620
000268AABBAA8620
00268AABBAA86200
00288ABAA8862000
002868AA86827000
0022868862270000
0335286227000000
3355822000000000
0355300000000000
0033000000000000"""),
    "cooked_filefish": (
        "e4b40be73ab20fa23af8633355803f4f07857b0efe1fc53462dc5143a5512400",
        "00000000 20130cff 4a2410ff 5b3014ff 6a391aff 7e451eff 8c5225ff b26b2eff b87a42ff c28441ff d6944dff f0c382ff",
        """0000000000000000
0000000080000000
0000000004222200
0000009255752200
000009257AAB1220
00009257BBBA7552
000257AABBBA7520
000257AABBAA7520
00257AABBAA75200
00277ABAA7752000
002757AA75729000
0022757752290000
0336275229000000
3366722000000000
0366300000000000
0033000000000000"""),
    "peeled_filefish": (
        "c9ab6f99ad5e685cb4ef0938bece435a4e5ac270d1f57714e80dc864747569b6",
        "00000000 564843ff 7a6a64ff 7b6b71ff 9b8b90ff b7a8aeff cbbdc2ff d4b6bdff e3d9dcff f0e7eaff faf5f7ff",
        """0000000000000000
0000000000333000
00000000339A5300
0000000359AA5300
000000359A753000
00000359A7A85300
00003597A8885300
00003597A8888530
0000357A88885530
0000356A88855300
0000336465533000
0011236463300000
0112263330000000
0012210000000000
0001100000000000
0000000000000000"""),
    "cooked_peeled_filefish": (
        "ba2a07d6aa80cd8ae97770638f72648810ba427f04509c56be57646d3a4e4e81",
        "00000000 593c29ff 7c5b42ff 7d583eff 9f7b5eff c2a082ff d5b89aff d7bb9eff eddfcbff f6ecdcff fdf6eaff",
        """0000000000000000
0000000000222000
00000000229A5200
0000000259AA5200
000000259A652000
00000259A6A85200
00002596A8885200
00002596A8888520
0000256A88885520
0000257A88855200
0000227475522000
0011327472200000
0113372220000000
0013310000000000
0001100000000000
0000000000000000"""),
}


def texture_png(name):
    digest, palette, rows = PIXELS[name]
    rgba = [bytes.fromhex(color) for color in palette.split()]
    rows = rows.splitlines()
    if len(rows) != 16 or any(len(row) != 16 for row in rows):
        raise ValueError(f"{name} 定稿像素表不是 16×16")
    im = Image.frombytes("RGBA", (16, 16), b"".join(rgba[int(p, 16)] for row in rows for p in row))
    out = BytesIO()
    im.save(out, format="PNG")
    png = out.getvalue()
    if sha256(png).hexdigest() != digest:
        raise ValueError(f"{name} 重生的 PNG 不等于作者定稿")
    return png


def generate():
    assets = RES / "assets" / MODID
    recipes = RES / "data" / MODID / "recipe"
    textures = {name: texture_png(name) for name in PIXELS}
    for name, png in textures.items():
        target = assets / "textures/item" / f"{name}.png"
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_bytes(png)
        write_json(assets / "models/item" / f"{name}.json", {
            "parent": "minecraft:item/generated", "textures": {"layer0": f"{MODID}:item/{name}"}})
    for raw in ("filefish", "peeled_filefish"):
        for kind, suffix, ticks in (("smelting", "", 200), ("smoking", "_from_smoking", 100),
                                    ("campfire_cooking", "_from_campfire_cooking", 600)):
            write_json(recipes / f"cooked_{raw}{suffix}.json", {
                "type": f"minecraft:{kind}", "category": "food", "ingredient": {"item": f"{MODID}:{raw}"},
                "result": {"id": f"{MODID}:cooked_{raw}"}, "experience": 0.35, "cookingtime": ticks})
    write_json(recipes / "peeled_filefish_from_stonecutting.json", {
        "type": "minecraft:stonecutting", "ingredient": {"item": f"{MODID}:filefish"},
        "result": {"id": f"{MODID}:peeled_filefish", "count": 1}})


if __name__ == "__main__":
    generate()
