"""核验定稿资源与真实投影，防止旧绘图或重复居中造成漂移。作者：mryt233"""
import hashlib
from pathlib import Path
import sys
import unittest

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from export_batch2_art import BOWLS, center_bowl
from gen_botanicals import tex_orange_leaves
from gen_garden import three_fresh_hotpot_base, tomato_hotpot_base
from pixkit.paths import ASSETS, MOD, MODID

ICONS = MOD / 'tutorial/img/icons'
BOWL_ORIGINALS = {
    'clear_broth_bowl': '3d7d75222e491c6a4c4ebd5b51a71a0363840b4c4b7da6024e87951e5715dddb',
    'rich_stock_bowl': '9ebfed391f498ad90e743b7bfc161e2af3a80f5f4c61d433af769cb27305a361',
    'mushroom_broth_bowl': 'cecbebf5d7df66d400cb7b466117bf1f0dee2111fe419dfec9eb8f451fdaf586',
    'spicy_red_broth_bowl': '54fbd3b67eb206171737ef440fc401ed0c9d690ec1421a3b199e5e9479ce479b',
    'tomato_soup_bowl': 'f73e37ff506d3a3f66c0e4fc652fbb938298d868ed848ece1ccab1089ba67eb0',
    'three_fresh_soup_bowl': 'ffe44009ac703a382edd16a973d60099afbec5de7562960fde343385c22c08c1',
}


def rgba(path):
    with Image.open(path) as image:
        return image.convert('RGBA')


def digest(image):
    return hashlib.sha256(image.tobytes()).hexdigest()


class ApprovedArtTests(unittest.TestCase):
    def test_stage_two_only_changes_six_fruit_and_eleven_rim_pixels(self):
        image = rgba(ASSETS / 'textures/block/orange_leaves_stage2.png')
        self.assertEqual(image.tobytes(), tex_orange_leaves(2).tobytes())
        self.assertEqual(image.getchannel('A').histogram()[0], 60)
        for current, old, positions in [
            ((182,215,56), (154,206,52), [(5,1),(3,3),(11,6),(9,8),(4,11),(2,13)]),
            ((18,50,16), (26,68,18), [(4,0),(2,2),(6,2),(4,4),(8,7),(12,7),(10,9),(3,10),(1,12),(5,12),(3,14)])
        ]:
            for pos in positions:
                self.assertEqual(image.getpixel(pos), (*current, 255))
                image.putpixel(pos, (*old, 255))
        self.assertEqual(digest(image), '7d9dec1e5d6f0f2e06403e5bb1f76dcf7d6d13838bf085a1e4d71b36c11ddae1')

    def test_base_sprites_match_approved_pixels_and_flat_icons(self):
        for name, draw, expected in [
            ('tomato_hotpot_base', tomato_hotpot_base, 'de4fc54a487408372ae3127564f47e467a7e03dcdd13ec313815ce4c7cff4981'),
            ('three_fresh_hotpot_base', three_fresh_hotpot_base, 'e4d0da392ae261abc061abf4394b5807073500f4ca3fac47b4d3d26de2d87aeb'),
        ]:
            with self.subTest(name=name):
                sprite = rgba(ASSETS / f'textures/item/{name}.png')
                self.assertEqual(digest(sprite), expected)
                self.assertEqual(sprite.tobytes(), draw().tobytes())
                self.assertEqual(digest(sprite.getchannel('A')), '1df9687e9de7faec8371f48667edd4a9780f13b50a6b4a5697e4ea034953a83a')
                self.assertEqual(sum(1 for _, pixel in sprite.getcolors() if pixel[3]), 15)
                icon = rgba(ICONS / f'{MODID}__{name}.png')
                self.assertEqual(icon.tobytes(), sprite.resize((32, 32), Image.Resampling.NEAREST).tobytes())

    def test_six_bowls_restore_original_pixels_after_reverse_shift(self):
        self.assertEqual(set(BOWLS), set(BOWL_ORIGINALS))
        for name in BOWLS:
            with self.subTest(name=name):
                icon = rgba(ICONS / f'{MODID}__{name}.png')
                self.assertEqual(icon.size, (96, 96))
                self.assertEqual(icon.getbbox(), (9, 23, 87, 74))
                source = icon.crop((0, -3, 96, 93))
                self.assertEqual(digest(source), BOWL_ORIGINALS[name])
                self.assertEqual(center_bowl(source).tobytes(), icon.tobytes())
                self.assertEqual(center_bowl(icon).tobytes(), icon.tobytes())
