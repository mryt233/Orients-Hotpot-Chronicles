"""八项定稿食材的 16 像素原图与教程图标。作者：mryt233"""
from io import BytesIO

from PIL import Image

from pixkit.canvas import from_rows
from pixkit.paths import ASSETS, MOD, MODID, RES, SOURCE_RES


SPRITES = {
    "raw_crispy_pork": (
        "7a3e36 ac544a ce7064 d0aa60 e8988a ecce86 f6e8d6",
        (
            "................",
            "........AAAA....",
            "......AAFFFFA...",
            ".....AFFEEGGFA..",
            "....AFFECCEEDA..",
            "...AFFECGGCDA...",
            "..AFFECCCBDA....",
            "..ADDDCCBAA.....",
            "...AAAAADA..AAA.",
            "......AA..AAFFFA",
            "........AAFFEEFA",
            ".......AFFECGGDA",
            "......AFFECCBDA.",
            ".....AFFECCBDA..",
            ".....ADDDCBDA...",
            "......AAAAAA....",
        ),
    ),
    "crispy_pork": (
        "4e2212 6e3812 864814 a6621c d08e2e ecb64a fada7e",
        (
            "................",
            "........BBBB....",
            "......BBGFFFB...",
            ".....BGFGFEEFB..",
            "....BGFEFCEEDB..",
            "...BGFEAEFEDB...",
            "..BGFFEECEDDB...",
            "..BDDEECDDDB....",
            "...BBBBBB...BBB.",
            "..........BBGFFB",
            "........BBGFFEFB",
            ".......BGFEFCEDB",
            "......BGFEEFAEDB",
            ".....BGFEECEDB..",
            ".....BDDEECDB...",
            "......BBBBBB....",
        ),
    ),
    "boiled_crispy_pork": (
        "4e2212 663418 7e4420 92562c b87a40 d69e5c eec282",
        (
            "................",
            ".......BBBBB....",
            ".....BBGGFFFB...",
            "....BGGFFEEFFB..",
            "...BGFFEECEEDB..",
            "..BGFFEAEEEDDB..",
            "..BFFFEECEDDDB..",
            "..BDDDEEDDDBB...",
            "...BBBBBBB.BBBB.",
            ".........BBGFFFB",
            ".......BBGGFFEFB",
            "......BGFFEECEDB",
            ".....BGFFEECEDDB",
            "....BGFFEEEDDBB.",
            "....BDDDEEDDDB..",
            ".....BBBBBBBB...",
        ),
    ),
    "wide_noodles": (
        "664022 6c6258 906034 ac7844 d09e64 c0bab0 eac28a e8e4dc fae4ba fcfaf5",
        (
            "................",
            "................",
            "................",
            ".........AAAA...",
            "........AIGDGA..",
            ".......BIGDGEA..",
            ".....ABJEDGECA..",
            "....AGJJHDECA...",
            "...AIIDHHFBA....",
            "..AIGDEDFB......",
            "..AEDEECB.......",
            "..ACCECA........",
            "...ACCA.........",
            "....AA..........",
            "................",
            "................",
        ),
    ),
    "cooked_wide_noodles": (
        "7a6040 bea072 dec69a f2e2be fcf4de fffff8",
        (
            "................",
            "................",
            "................",
            "........AAAA....",
            ".....AAAFBECA...",
            "...AAEEECBEBEA..",
            "..AEEDCBBECBEDA.",
            ".AECBBBEECBEDCA.",
            ".ACBEEDCBBFDCA..",
            ".ABFDCBBEEDDBA..",
            "..ADBBEEDDCBA...",
            "...ABFDCCBAA....",
            "....AAAAAA......",
            "................",
            "................",
            "................",
        ),
    ),
    "sesame_paste": (
        "42281c 761e14 9e2c1c 943622 906030 cc4830 b8864c deb274 b6c6d0 dac69e f6eacc ecf4f8",
        (
            "................",
            ".....AAAAAA.....",
            "....AFFFCCBA....",
            "....ACCCCCBA....",
            ".....AAAAAA.....",
            "....ALLIIIIA....",
            "...ALHHGGGEIA...",
            "..ALHHGGGGGEIA..",
            "..ALKKKKKJJJIA..",
            "..ALKKDDKJJJIA..",
            "..ALKKDDDJJJIA..",
            "..ALHGGGGGGEIA..",
            "..ALGGGGGGEEIA..",
            "..ALGGEEEEEEIA..",
            "...AAAAAAAAAA...",
            "................",
        ),
    ),
    "sweet_potato_skin": (
        "685e4e 968c76 b2a890 ccc2aa e4dcc6 f6f0e0",
        (
            "................",
            "........AAA.....",
            ".......AFFFA....",
            ".....AAFEEFEA...",
            "....AFEEDDEEFA..",
            "...AFEEDCDDEFEA.",
            "...AEEDCDDEFEEA.",
            "..AEEDCDDEFEEDA.",
            ".ADEECDDEFEEDCA.",
            "ADEEDDDEFEEDCA..",
            ".ABEEDDEFEEDA...",
            "..ABEEDEEEDA....",
            "...ABBDDDDA.....",
            "....ABBDDA......",
            ".....ABAA.......",
            "......A.........",
        ),
    ),
    "cooked_sweet_potato_skin": (
        "7e6442 a68c5e c0a876 dac492 eedeb2 faf2d6 fffef6",
        (
            "................",
            "........AAA.....",
            ".......AFFFA....",
            ".....AAFGFFEA...",
            "....AFGFFDFFEA..",
            "...AFFFGDFFEEDA.",
            "...AFFGDFFEEGFA.",
            "..AFFDDFFEEGFEA.",
            ".AFEEDFFEEGFEDA.",
            "AFEEDDFEEGFEDA..",
            ".ABEEDEEGFEDA...",
            "..ABEEDEFEDA....",
            "...ABBDDCDA.....",
            "....ABBDDA......",
            ".....ABAA.......",
            "......A.........",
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
