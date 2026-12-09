"""历史生成入口不得回滚正式食材贴图。作者：mryt233"""
import io
import sys
import tempfile
import unittest
from contextlib import redirect_stdout
from pathlib import Path
from unittest.mock import patch

from PIL import Image

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
from pixkit.approved_items import APPROVED, verify_approved
from pixkit.paths import MOD, MODID, SOURCE_RES

TEX = SOURCE_RES / 'assets' / MODID / 'textures/item'
# 仅本地保留的旧安装器不会随公开源码分发。
HAS_LEGACY = all((TOOLS / (name + '.py')).is_file() for name in ('gen_r137_meats_tofu', 'gen_r137_veggies_seafood'))


class ApprovedItemTests(unittest.TestCase):
    @unittest.skipUnless(HAS_LEGACY, '仅本地历史安装器存在时验证其写入入口')
    def test_no_legacy_writer_touches_approved_pngs(self):
        import gen_garden as garden
        import gen_ingredients as ing
        import gen_r137_meats_tofu as meat
        import gen_r137_veggies_seafood as veg
        ing_names = set(ing.POTATO) | {'soybean'} | set(ing.TOFU)
        all_names = veg.ITEMS.keys() | {name for name, _ in meat.ITEMS} | garden.ITEMS.keys() | ing_names
        with (patch.object(veg.io, 'save_png') as save, patch.object(veg.io, 'write_json'),
              patch.object(garden, 'write_json'), patch.object(ing, 'write'), redirect_stdout(io.StringIO())):
            veg.install()
            meat.main()
            garden.install()
            ing.main()
        self.assertEqual({call.args[1].stem for call in save.call_args_list}, all_names - APPROVED.keys())
        self.assertTrue({'enoki_mushroom', 'cooked_enoki_mushroom', 'cooked_squid_roll', 'raw_squid',
                         'peanut', 'tofu_skin', 'cooked_tofu_skin',
                         'chili_pepper', 'orange', 'soybean', 'lotus_root_slice', 'cooked_lotus_root_slice'}
                        <= APPROVED.keys() <= all_names)

    def test_locked_textures_match_tutorial_icons(self):
        verify_approved(TEX, APPROVED)
        for name in APPROVED:
            with self.subTest(name=name), Image.open(TEX / f'{name}.png') as src, Image.open(
                    MOD / f'tutorial/img/icons/{MODID}__{name}.png') as icon:
                self.assertEqual(icon.size, (32, 32))
                expected = src.convert('RGBA').resize(icon.size, Image.Resampling.NEAREST)
                self.assertEqual(expected.tobytes(), icon.convert('RGBA').tobytes())

    @unittest.skipUnless(HAS_LEGACY, '公开源码没有本地批量安装入口')
    def test_missing_or_stale_texture_stops_install_before_writing(self):
        import gen_r137_veggies_seafood as veg
        with tempfile.TemporaryDirectory(dir=MOD / 'build') as temp:
            assets = Path(temp)
            tex = assets / 'textures/item'
            tex.mkdir(parents=True)
            for name in APPROVED:
                (tex / f'{name}.png').write_bytes((TEX / f'{name}.png').read_bytes())
            damaged = tex / 'enoki_mushroom.png'
            damaged.unlink()
            with patch.object(veg, 'ASSETS', assets), patch.object(veg.io, 'save_png') as save, patch.object(veg.io, 'write_json') as model:
                for case in ('缺图', '旧图'):
                    with self.subTest(case=case), self.assertRaisesRegex(ValueError, 'enoki_mushroom'):
                        veg.install()
                    veg.enoki_mushroom().save(damaged)
                save.assert_not_called()
                model.assert_not_called()
