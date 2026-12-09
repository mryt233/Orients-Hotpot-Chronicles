# 作者：mryt233
"""野生植株的生成合同；不运行 install、不写项目资源。"""
import json
from pathlib import Path
import sys
import tempfile
import unittest

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
import gen_botanicals as gen

EXPECTED = {
    'scallion': (60, 20, ('plains', 'sunflower_plains', 'meadow'), ('c:is_plains',)),
    'greens': (64, 20, ('plains', 'sunflower_plains', 'flower_forest'), ('c:is_flower_forest',)),
    'soybean': (60, 24, ('forest', 'birch_forest', 'old_growth_birch_forest'), ('minecraft:is_forest',)),
    'cilantro': (52, 24, ('flower_forest', 'birch_forest', 'old_growth_birch_forest', 'river'), ()),
    'garlic': (48, 24, ('taiga', 'old_growth_pine_taiga', 'old_growth_spruce_taiga', 'meadow', 'cherry_grove', 'windswept_forest'), ('c:is_tree/coniferous',)),
    'tomato': (56, 22, ('savanna', 'savanna_plateau', 'windswept_savanna'), ()),
    'chili_pepper': (52, 22, ('jungle', 'bamboo_jungle', 'wooded_badlands'), ()),
    'peanut': (52, 20, ('savanna', 'savanna_plateau', 'windswept_savanna', 'sparse_jungle'), ()),
    'zhe_er_gen': (44, 24, ('swamp', 'mangrove_swamp', 'dark_forest', 'jungle', 'bamboo_jungle', 'river'), ('c:is_swamp', 'c:is_wet/overworld')),
}


class WildWorldgenTest(unittest.TestCase):
    def test_only_target_assets_and_exact_reproduction(self):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            c = gen.DATA.relative_to(gen.MOD)
            n = gen.NEO_DATA.relative_to(gen.MOD)
            for out in ('a', 'b'):
                gen.write_wild_worldgen(root / out / c, root / out / n)
            a = root / 'a'
            b = root / 'b'
            files = {p.relative_to(a) for p in a.rglob('*') if p.is_file()}
            self.assertEqual(36, len(files))
            self.assertEqual(files, {p.relative_to(b) for p in b.rglob('*') if p.is_file()})
            for f in files:
                self.assertEqual((a / f).read_bytes(), (b / f).read_bytes(), str(f))
                self.assertEqual((a / f).read_bytes(), (gen.MOD / f).read_bytes(), str(f))

    def test_nine_exact_profiles_single_draw_and_retired_groups(self):
        ns = gen.MODID
        read = lambda root, rel: json.loads((root / rel).read_bytes())
        all_tags = set((gen.DATA / 'tags/worldgen/biome').glob('has_wild_*.json'))
        all_modifiers = set((gen.NEO_DATA / 'neoforge/biome_modifier').glob('add_wild_*.json'))
        self.assertEqual({f'has_wild_{c}' for c in EXPECTED}, {p.stem for p in all_tags})
        self.assertEqual({f'add_wild_{c}' for c in EXPECTED}, {p.stem for p in all_modifiers})
        self.assertEqual(set(gen.CROPS), set(EXPECTED))
        for crop, (chance, tries, biomes, external) in EXPECTED.items():
            with self.subTest(crop=crop):
                f = f'{ns}:wild_{crop}'
                placed = read(gen.DATA, f'worldgen/placed_feature/wild_{crop}.json')
                self.assertEqual(f, placed['feature'])
                self.assertEqual([{'type': f'{ns}:wild_crop_config', 'crop': crop, 'base_chance': chance},
                                  {'type': 'minecraft:in_square'}, {'type': 'minecraft:heightmap', 'heightmap': 'WORLD_SURFACE_WG'},
                                  {'type': 'minecraft:biome'}], placed['placement'])
                cfg = read(gen.DATA, f'worldgen/configured_feature/wild_{crop}.json')['config']
                self.assertEqual((tries, 5, 2), tuple(cfg[k] for k in ('tries', 'xz_spread', 'y_spread')))
                tag = read(gen.DATA, f'tags/worldgen/biome/has_wild_{crop}.json')
                self.assertFalse(tag['replace'])
                self.assertEqual([f'minecraft:{b}' for b in biomes] + [{'id': f'#{t}', 'required': False} for t in external], tag['values'])
                mod = read(gen.NEO_DATA, f'neoforge/biome_modifier/add_wild_{crop}.json')
                self.assertEqual({'type': f'{ns}:wild_crop_ecology', 'crop': crop, 'feature': f}, mod)
        orange = read(gen.DATA, 'worldgen/placed_feature/orange_tree_checked.json')
        self.assertIn({'type': 'minecraft:rarity_filter', 'chance': 24}, orange['placement'])
