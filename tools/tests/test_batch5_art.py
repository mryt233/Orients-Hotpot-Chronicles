"""确认批五定稿食材像素与两套教程图标可从源数据复现。作者：mryt233"""
import hashlib
from pathlib import Path
import sys
import tempfile
import unittest

from PIL import Image

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
from gen_batch5_art import SPRITES, export, item_texture
from pixkit.paths import ASSETS, MOD, MODID

RGBA = {
    'chili_pepper': '2450581454f9fedf1e16db0a574ea290e311637940717f2b57841dd093862fa7',
    'orange': '1b0d02d775d9a57e772e881f85ed2be86a84486efe899c493690fb02d6038eef',
    'soybean': '0e9e5476b97069379be98654f7e42e569edcd81464ee9bea7cd90e68291aab6e',
    'lotus_root_slice': 'cdc1331e44847ec0965b17f1cd30a70e55cbb7057d9e3eb445213c1cce273fd7',
    'cooked_lotus_root_slice': '9932c487d2e629fd83fb874bb8f501b87b52c0f3dc5b4b78cf88a4370826e576',
}


def rgba(path):
    with Image.open(path) as image:
        return image.convert('RGBA')


class FrozenBatch5ArtTests(unittest.TestCase):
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
