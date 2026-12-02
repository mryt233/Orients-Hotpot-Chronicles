"""确认食材定稿像素、两套教程图标及芝麻酱 LabPBR 可从源数据复现。作者：mryt233"""
import hashlib
import json
from pathlib import Path
import sys
import tempfile
import unittest

from PIL import Image

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
from gen_batch4_art import SPRITES, export, item_texture
from gen_pbr import generate_pair
from pixkit.paths import ASSETS, MOD, MODID

RGBA = {
    'raw_crispy_pork': '8224daecef812adc1d3aff15e0a8536bb8492171d4029ee7c66f4f14ba22a93d',
    'crispy_pork': '2209daa6d5573e8acb674a1b5a81fe139762e7e0fd45286ae04bd5329d8d0c22',
    'boiled_crispy_pork': '2c2e10b096d92e8289949376d8d11894c4a3fa1e25e3823a0d8d1fb2b3aab271',
    'wide_noodles': '8b35adf5d7a8d5b59484b56eff4f9c7c6da1a76c3b3fd93c88b2420143821758',
    'cooked_wide_noodles': 'd9769264df07e81c8ef47293f9ae73a2c46c3f358288ac09bd2181ee02d54215',
    'sesame_paste': 'e83bbe4bc6d5560c3fb92b71eda80766054dc25d9232a8130662f8ed4753c750',
    'sweet_potato_skin': 'a0b06359cf0fd3c9adc7b865e067b409420a1416482128558c2de2f661afdf91',
    'cooked_sweet_potato_skin': '751c33ced08dd224ff461e664e9fbe4a3384344b2b10b5b033636b1ec0081677',
}


def rgba(path):
    with Image.open(path) as image:
        return image.convert('RGBA')


class FrozenFoodArtTests(unittest.TestCase):
    def test_pixel_source_and_both_installed_icons(self):
        self.assertEqual(SPRITES.keys(), RGBA.keys())
        for name, pin in RGBA.items():
            with self.subTest(name=name):
                drawing = item_texture(name)
                self.assertEqual((16, 16), drawing.size)
                self.assertEqual(hashlib.sha256(drawing.tobytes()).hexdigest(), pin)
                installed = rgba(ASSETS / f'textures/item/{name}.png')
                self.assertEqual((installed.size, installed.tobytes()), (drawing.size, drawing.tobytes()))
                expected = drawing.resize((32, 32), Image.Resampling.NEAREST)
                for folder in ('img/icons', 'site/img/icons'):
                    icon = rgba(MOD / 'tutorial' / folder / f'{MODID}__{name}.png')
                    self.assertEqual((icon.size, icon.tobytes()), (expected.size, expected.tobytes()))

    def test_export_from_empty_directory_is_repeatable(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            export(root / 'assets', root / 'tutorial')
            files = sorted(root.rglob('*.png'))
            self.assertEqual(len(files), len(RGBA) * 3)
            before = [(p.read_bytes(), p.stat().st_mtime_ns) for p in files]
            export(root / 'assets', root / 'tutorial')
            self.assertEqual(before, [(p.read_bytes(), p.stat().st_mtime_ns) for p in files])
            for name in RGBA:
                self.assertEqual((root / f'assets/textures/item/{name}.png').read_bytes(),
                                 (ASSETS / f'textures/item/{name}.png').read_bytes())

    def test_sesame_maps_follow_the_new_bottle(self):
        cfg = json.loads((TOOLS / 'pbr_materials.json').read_bytes())
        self.assertEqual(cfg['textures']['item/sesame_paste'], 'glazed_ceramic')
        tex = ASSETS / 'textures/item'
        computed = generate_pair(tex / 'sesame_paste.png', cfg['presets']['glazed_ceramic'])
        for suffix, expected in zip(('n', 's'), computed):
            installed = rgba(tex / f'sesame_paste_{suffix}.png')
            self.assertEqual((installed.size, installed.tobytes()), (expected.size, expected.tobytes()))
