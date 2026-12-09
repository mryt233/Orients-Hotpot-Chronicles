"""批五定稿食材（辣椒、橙子、黄豆、生/熟藕片）的 16 像素原图与教程图标。作者：mryt233"""
from io import BytesIO

from PIL import Image

from pixkit.canvas import from_rows
from pixkit.paths import ASSETS, MOD, MODID, RES, SOURCE_RES


SPRITES = {
    "chili_pepper": (
        "44060c 7a1016 a81519 d01e17 eb341c fd663a ffb48e 1e4812 3c8622 72cc3c",
        (
            "................",
            "................",
            "...........JH...",
            "..........HI....",
            "........BHJIH...",
            ".......BFEIIH...",
            ".......BFGFDA...",
            ".......BFEECA...",
            "......BEEDCA....",
            "......BFEECA....",
            ".....BFEDCA.....",
            "....BFEECA......",
            "...BFEDAA.......",
            "...BDAA.........",
            "....A...........",
            "................",
        ),
    ),
    "orange": (
        "6a2604 9e4008 c8580a e47412 f6961e ffba42 ffe088 1e4c14 387e22 6ec03c 5c3818",
        (
            "................",
            "..........HH....",
            ".....HH..HJIH...",
            "....HIJHKHIIH...",
            "....BBHKKHHB....",
            "..BBDEFEDDBB....",
            ".BDFGGFEDEDBA...",
            ".BEFFEDEFDCCA...",
            ".BDEFEDDDCECA...",
            ".BDEDCDEDDECA...",
            ".BCDCDCECCDEA...",
            ".BCCDDCCCDDCA...",
            "..BCCCBCBDCA....",
            "...AACCCCAA.....",
            ".....AAAAA......",
            "................",
        ),
    ),
    "soybean": (
        "6a4814 966c22 bc9232 d8b448 ecd068 f8e692 a67a28",
        (
            "................",
            "................",
            ".......BBBB.....",
            "......BFEEDB....",
            ".....BFEEDDCB...",
            ".....BFEDDGCA...",
            "..BBBBBDCCAA....",
            ".BFEEDBAAAA.....",
            "BFEEDDCBBBB.....",
            "BFEDDGCAFEFB....",
            "BDCCCAAFEEDCB...",
            ".BAAA.BFEDDGCA..",
            "......BDCCCCA...",
            ".......AAAAA....",
            "................",
            "................",
        ),
    ),
    "lotus_root_slice": (
        "442616 6a4228 8e6446 b89680 ceb6ab dfc8b8 ecdcd0 f7ece2 fffaf0 c2a498",
        (
            "................",
            ".......BBBB.....",
            ".....BBFEFFBA...",
            "....BFE.EJ.FDB..",
            "....BEDFGE.FDA..",
            "...BBBBA.EJ.DA..",
            "..BBHIHFFAAECA..",
            ".BHG.HGH.GFAA...",
            ".BHIGG.GFGFA....",
            ".BGF.FGE.JDA....",
            ".BFEEFJGFDCA....",
            "..BDFE.FJDCA....",
            "...BCDDJBAA.....",
            ".....AAAA.......",
            "................",
            "................",
        ),
    ),
    "cooked_lotus_root_slice": (
        "32140a 582816 7a3e24 a26246 ba7a5e d09272 dfa682 ebb88c fae0be 905238",
        (
            "................",
            ".......BBBB.....",
            ".....BBFCFFBA...",
            "....BFE.EJ.FDB..",
            "....BEDFCH.FDA..",
            "...BBBBA.EJ.DA..",
            "..BBHCHFHAAECA..",
            ".BHG.HGH.GFAA...",
            ".BHIGC.GFGFA....",
            ".BGF.FGE.JDA....",
            ".BFEEFCGFDCA....",
            "..BDFE.FJDCA....",
            "...BCDDJBAA.....",
            ".....AAAA.......",
            "................",
            "................",
        ),
    ),
}


def item_texture(name):
    colors, rows = SPRITES[name]
    palette = {chr(65 + i): (*bytes.fromhex(rgb), 255) for i, rgb in enumerate(colors.split())}
    return from_rows(rows, palette, w=16, h=16)


def save_changed(image, target):
    buffer = BytesIO()
    image.save(buffer, format="PNG")
    data = buffer.getvalue()
    if target.is_file() and target.read_bytes() == data:
        return
    target.parent.mkdir(parents=True, exist_ok=True)
    target.write_bytes(data)


def export(assets, tutorial):
    for name in SPRITES:
        image = item_texture(name)
        save_changed(image, assets / "textures/item" / (name + ".png"))
        icon = image.resize((32, 32), Image.Resampling.NEAREST)
        for folder in (tutorial / "img/icons", tutorial / "site/img/icons"):
            save_changed(icon, folder / f"{MODID}__{name}.png")


if __name__ == "__main__":
    tutorial = MOD / "tutorial" if RES == SOURCE_RES else RES.with_name(RES.name + "-tutorial")
    export(ASSETS, tutorial)
