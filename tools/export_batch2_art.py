"""定向导出青果叶、锅底料和已批准居中的六款汤碗教程图。作者：mryt233"""
from argparse import ArgumentParser
from pathlib import Path

from PIL import Image

from gen_botanicals import tex_orange_leaves
from gen_garden import three_fresh_hotpot_base, tomato_hotpot_base
from pixkit.io import save_png
from pixkit.paths import ASSETS, MOD, MODID

BOWLS = ('clear_broth_bowl', 'rich_stock_bowl', 'mushroom_broth_bowl', 'spicy_red_broth_bowl',
         'tomato_soup_bowl', 'three_fresh_soup_bowl')


def center_bowl(image):
    """在 96 像素投影内定位，不连续对已居中的图再做相对平移。"""
    image = image.convert('RGBA')
    box = image.getbbox()
    if image.size != (96, 96) or box is None:
        raise ValueError('汤碗需要非空的 96×96 模型投影')
    left, top, right, bottom = box
    target_y = (image.height - (bottom - top) + 1) // 2
    dy = target_y - top
    result = image.crop((0, -dy, image.width, image.height - dy))
    if result.getbbox() != (left, target_y, right, bottom + dy):
        raise ValueError('移动后汤碗轮廓不完整')
    return result


def export(projection_dir=None):
    icons = MOD / 'tutorial/img/icons'
    source = projection_dir or icons
    outputs = {}
    for name in BOWLS:
        file = f'{MODID}__{name}.png'
        with Image.open(source / file) as image:
            outputs[icons / file] = center_bowl(image)
    outputs[ASSETS / 'textures/block/orange_leaves_stage2.png'] = tex_orange_leaves(2)
    for name, draw in [('tomato_hotpot_base', tomato_hotpot_base), ('three_fresh_hotpot_base', three_fresh_hotpot_base)]:
        item = draw()
        outputs[ASSETS / f'textures/item/{name}.png'] = item
        outputs[icons / f'{MODID}__{name}.png'] = item.resize((32, 32), Image.Resampling.NEAREST)
    for target, image in outputs.items():
        if target.is_file():
            with Image.open(target) as installed:
                if installed.size == image.size and installed.convert('RGBA').tobytes() == image.tobytes():
                    continue
        save_png(image, target)


if __name__ == '__main__':
    parser = ArgumentParser(description=__doc__)
    parser.add_argument('--bowl-projections', type=Path, help='六款汤碗的原始 96px 投影目录；默认使用当前教程图标')
    export(parser.parse_args().bowl_projections)
