"""成熟株生成和引用回归。作者：mryt233"""
import json
from pathlib import Path
import shutil
import sys
import tempfile
import unittest
from unittest.mock import patch

from PIL import Image

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import gen_botanicals as gen


class RipeCropTest(unittest.TestCase):
    def test_installed_and_generated_crops(self):
        originals = gen.ripe_sources()
        assets = gen.ASSETS
        textures = assets / 'textures/block'
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            with patch.multiple(gen, MOD=root, ASSETS=root/'assets'):
                gen.install_ripe()
                self.assertEqual({p.name for p in (gen.ASSETS/'textures/block').iterdir()},
                                 {f'{crop}_stage3.png' for crop in originals})
                gen.generate_assets()
                generated = gen.ASSETS / 'textures/block'
                for crop, raw in originals.items():
                    self.assertEqual((textures/f'{crop}_stage3.png').read_bytes(), raw)
                    for name in [f'{crop}_stage{s}' for s in range(4)] + [f'wild_{crop}']:
                        with Image.open(generated/f'{name}.png') as actual, Image.open(textures/f'{name}.png') as current:
                            self.assertEqual((actual.mode, actual.size), ('RGBA', (16, 16)))
                            self.assertEqual(actual.tobytes(), current.tobytes(), name)
                    states = json.loads((assets/f'blockstates/{crop}_crop.json').read_text(encoding='utf-8'))
                    for age, stage in enumerate((0, 0, 1, 1, 2, 2, 2, 3)):
                        name = f'{crop}_stage{stage}'
                        model = f'{gen.MODID}:block/{name}'
                        self.assertEqual(states['variants'][f'age={age}']['model'], model)
                        data = json.loads((assets/f'models/block/{name}.json').read_text(encoding='utf-8'))
                        self.assertEqual(data['textures']['crop'], model)

    # mryt233 改：定向安装只动 27 张生长图、9 张野生图；全量生成另核教程图标。
    def test_growth_install_matches_sources_without_touching_mature(self):
        names = {f'{crop}_stage{s}' for crop in gen.CROPS for s in range(3)}
        names.update(f'wild_{crop}' for crop in gen.CROPS)
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            with patch.multiple(gen, MOD=root, ASSETS=root/'assets'):
                gen.install_growth()
            generated = root/'assets/textures/block'
            self.assertEqual({p.stem for p in generated.iterdir()}, names)
            for name in names:
                source = gen.GROWTH/f'{name}.png'
                for directory in (generated, gen.ASSETS/'textures/block'):
                    self.assertEqual((directory/source.name).read_bytes(), source.read_bytes(), name)
            self.assertFalse((root/'tutorial').exists())
            with patch.multiple(gen, MOD=root, ASSETS=root/'assets'):
                gen.generate_assets()
            for crop in gen.CROPS:
                icon = root/'tutorial/img/icons'/f'{gen.MODID}__wild_{crop}.png'
                with Image.open(gen.GROWTH/f'wild_{crop}.png') as wild, Image.open(icon) as actual:
                    expected = wild.resize((32, 32), Image.NEAREST)
                    self.assertEqual(actual.size, expected.size)
                    self.assertEqual(actual.tobytes(), expected.tobytes(), icon)

    def test_invalid_wild_source_prevents_all_growth_writes(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            growth = shutil.copytree(gen.GROWTH, root/'growth')
            last = growth/f'wild_{gen.CROPS[-1]}.png'
            last.write_bytes(last.read_bytes() + b'!')
            with patch.multiple(gen, MOD=root, ASSETS=root/'assets', GROWTH=growth):
                with self.assertRaisesRegex(ValueError, last.stem):
                    gen.install_growth()
            self.assertFalse((root/'assets').exists())
            self.assertFalse((root/'tutorial').exists())

    def test_bad_last_source_cannot_install_partial_set(self):
        with tempfile.TemporaryDirectory() as folder:
            root = Path(folder)
            ripe = shutil.copytree(gen.RIPE, root / 'ripe')
            last = ripe / f'{gen.CROPS[-1]}.png'
            last.write_bytes(last.read_bytes() + b'!')
            with patch.multiple(gen, MOD=root, ASSETS=root/'assets', RIPE=ripe):
                with self.assertRaisesRegex(ValueError, gen.CROPS[-1]):
                    gen.install_ripe()
            self.assertFalse((root/'assets').exists())
