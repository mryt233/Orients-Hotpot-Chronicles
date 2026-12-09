"""只重建批一定稿的两张物品底图与五张教程图标。作者：mryt233"""
from PIL import Image
from gen_garden import garlic_paste
from gen_ingredients import soybean_texture
from gen_phase4_furniture import _draw_tutorial_icon
from gen_processing import icon_wooden_vat
from pixkit.approved_items import APPROVED, verify_approved
from pixkit.io import save_png
from pixkit.paths import ASSETS, MOD, MODID


def export():
    icons = MOD / 'tutorial/img/icons'
    items = {'soybean': soybean_texture(), 'garlic_paste': garlic_paste()}
    verify_approved(ASSETS / 'textures/item', items)
    models = {n: _draw_tutorial_icon(n) for n in ('hotpot_table', 'tall_hotpot_table')}
    models['wooden_vat'] = icon_wooden_vat()
    for name, image in items.items():
        if name in APPROVED:
            continue
        save_png(image, ASSETS / f'textures/item/{name}.png')
        save_png(image.resize((32, 32), Image.Resampling.NEAREST), icons / f'{MODID}__{name}.png')
    for name, image in models.items():
        save_png(image, icons / f'{MODID}__{name}.png')


if __name__ == '__main__':
    export()
