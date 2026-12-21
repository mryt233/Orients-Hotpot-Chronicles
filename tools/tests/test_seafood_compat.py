"""批 4C 海鲜数据合同，不依赖安装第三方模组。作者：mryt233"""
import json
from pathlib import Path
import sys
import unittest

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
from pixkit.paths import DATA, MODID
from gen_ingredient_tags import tag_values
from build_tutorial import is_pounding_fish_compat


def get(path):
    return json.loads((DATA / (path + '.json')).read_bytes())


class SeafoodCompatTest(unittest.TestCase):
    def test_crab_cuts_only_whole_raw_crabs(self):
        tag = {'tag': f'{MODID}:ingredients/crab'}
        output = {'id': f'{MODID}:crab_meat', 'count': 1}
        fd = get('recipe/compat/farmersdelight/cutting_crab')
        kc = get('recipe/compat/kaleidoscope_cookery/chopping_crab')
        stone = get('recipe/crab_meat_from_stonecutting')
        self.assertIn('#' + tag['tag'], get('tags/item/cuttable')['values'])
        self.assertNotIn(f'#{MODID}:ingredients/crab_meat', get('tags/item/cuttable')['values'])
        for source, result in [(stone['ingredient'], stone['result']), (kc['ingredient'], kc['result']),
                               (fd['ingredients'][0], fd['result'][0]['item'])]:
            self.assertEqual((tag, output), (source, result))

    def test_crab_boils_by_tag_but_preserves_external_furnace_recipes(self):
        outward, inward = tag_values()
        self.assertEqual(outward["crabs"], {"crab"})
        self.assertIn({"id": "naturalist:crab_meat", "required": False}, inward["ingredients/crab_meat"])
        self.assertNotIn("ecologics:crab_meat", str(inward))
        for raw in ('crab', 'crab_meat'):
            tag = f'{MODID}:ingredients/{raw}'
            values = get(f'tags/item/ingredients/{raw}')['values']
            self.assertEqual(values[0], f'{MODID}:{raw}')
            self.assertTrue(all(not v['required'] and 'cooked' not in v['id'] for v in values[1:]))
            self.assertIn('#' + tag, get('tags/item/ingredients/not_pounding_raw_fish')['values'])
            pot = get('recipe/pot_boiling/' + raw)
            self.assertEqual(pot['ingredient'], {'tag': tag})
            self.assertEqual(pot['result'], {'id': f'{MODID}:cooked_{raw}'})
            for suffix in ('', '_from_smoking', '_from_campfire_cooking'):
                recipe = get('recipe/cooked_' + raw + suffix)
                self.assertEqual(recipe['ingredient'], {'item': f'{MODID}:{raw}'})
                self.assertEqual(recipe['result'], pot['result'])

    def test_both_external_boards_cut_same_raw_shrimp_tag(self):
        fd = get('recipe/compat/farmersdelight/cutting_shrimp')
        kc = get('recipe/compat/kaleidoscope_cookery/chopping_shrimp')
        source = {'tag': f'{MODID}:ingredients/shrimp'}
        self.assertEqual(fd['ingredients'], [source])
        self.assertEqual(kc['ingredient'], source)
        self.assertEqual(fd['result'][0]['item'], kc['result'])
        self.assertEqual(kc['result'], {'id': f'{MODID}:peeled_shrimp', 'count': 1})

    def test_peeled_and_unpeeled_are_separate(self):
        _, inward = tag_values()
        values = inward['ingredients/peeled_shrimp']
        self.assertEqual(values[0], f'{MODID}:peeled_shrimp')
        self.assertEqual(set((tag['id'], tag['required']) for tag in values[1:]),
                         {('#c:foods/peeled_shrimp', False), ('#c:foods/raw_peeled_shrimp', False)})
        self.assertEqual(get('recipe/pounding/peeled_shrimp')['ingredient'], {'tag': f'{MODID}:ingredients/peeled_shrimp'})
        self.assertNotIn(f'{MODID}:peeled_shrimp', inward['ingredients/shrimp'])

    def test_public_raw_fish_difference_preserves_originals_and_excludes_harmful_cases(self):
        cod, salmon = [get(f'recipe/pounding/{fish}') for fish in ('cod','salmon')]
        self.assertEqual(cod['ingredient'], {'item': 'minecraft:cod'})
        self.assertEqual(salmon['ingredient'], {'item': 'minecraft:salmon'})
        for loader, field in (('fabric', 'fabric:type'), ('neoforge','type')):
            recipe = f'pounding/zz_public_raw_fish_{loader}'
            self.assertTrue(is_pounding_fish_compat(recipe))
            body = get(f'recipe/{recipe}')
            self.assertEqual(body['ingredient'], {field: f'{loader}:difference', 'base': {'tag': f'{MODID}:ingredients/pounding_raw_fish'},
                'subtracted': {'tag': f'{MODID}:ingredients/not_pounding_raw_fish'}})
            for key in ('result', 'stage1', 'stage2'):
                self.assertEqual(cod[key], salmon[key])
                self.assertEqual(cod[key], body[key])
        _, inward = tag_values()
        self.assertEqual(inward['ingredients/pounding_raw_fish'], ['#minecraft:fishes', {'id': '#c:foods/raw_fish', 'required': False}])
        excluded = inward['ingredients/not_pounding_raw_fish']
        for p in ('minecraft:cooked_cod', 'minecraft:pufferfish', 'minecraft:tropical_fish', f'{MODID}:fish_ball', f'{MODID}:shrimp', f'{MODID}:raw_squid'):
            self.assertIn(p, excluded)
        self.assertFalse(is_pounding_fish_compat('pounding/cod'))


if __name__ == '__main__':
    unittest.main()
