"""核对五张定案资产与各自的生成源。作者：mryt233"""
import hashlib
import sys
import unittest
from pathlib import Path
from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from gen_phase4_furniture import _draw_tutorial_icon
from gen_processing import icon_wooden_vat
from pixkit.paths import ASSETS, MOD, MODID


class ApprovedIconsTest(unittest.TestCase):
    def test_flat_items_shift_one_pixel_without_losing_any(self):
        # mryt233 改：soybean 已于批五升级为手绘新图（见 gen_batch5_art.py / test_batch5_art.py），此处保留核对 garlic_paste。
        expected = {'garlic_paste': '7b342c9f5dcb5480cbd7d922cf5d3c25d7f87877c23fc0281924f0043cc51904'}
        for name, digest in expected.items():
            with self.subTest(name=name), Image.open(ASSETS / f'textures/item/{name}.png') as image:
                restored = image.crop((0, -1, 16, 15))
                self.assertEqual(hashlib.sha256(restored.tobytes()).hexdigest(), digest)
                self.assertEqual(image.getbbox()[3], 15)
                with Image.open(MOD / f'tutorial/img/icons/{MODID}__{name}.png') as icon:
                    self.assertEqual(icon.tobytes(), image.resize((32, 32), Image.Resampling.NEAREST).tobytes())

    def test_furniture_icons_come_from_current_item_models(self):
        for name in ('hotpot_table', 'tall_hotpot_table', 'wooden_vat'):
            with self.subTest(name=name), Image.open(MOD / f'tutorial/img/icons/{MODID}__{name}.png') as icon:
                expected = icon_wooden_vat() if name == 'wooden_vat' else _draw_tutorial_icon(name)
                self.assertEqual(icon.size, (96, 96))
                self.assertEqual(icon.tobytes(), expected.tobytes())
                self.assertGreater(len(icon.getcolors(96 * 96)), 16)
                x, y, r, b = icon.getbbox()
                self.assertTrue(0 < x < r < 96 and 0 < y < b < 96)
