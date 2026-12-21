# 作者：mryt233
"""校验联动资源仅声明实际确认的端点与双端条件。"""
import json
from pathlib import Path
import unittest

MOD = Path(__file__).resolve().parents[2]
DATA = MOD/'common/src/main/resources/data'
NS = 'orients_hotpot_chronicles'


def read(path):
    return json.loads(path.read_text('utf-8'))


class CompatCookeryTest(unittest.TestCase):
    def test_single_block_dishes_are_optional_table_decorations(self):
        # mryt233 改：不将跨格菜品拆开抬升，保留桌面架和原版摆件。
        root = DATA/NS/'tags/block'
        decor = read(root/'table_decorations.json')['values']
        self.assertEqual(1, decor.count(f'#{NS}:cookery_dishes'))
        self.assertIn(f'{NS}:desktop_prep_rack', decor)
        self.assertIn('minecraft:cake', decor)
        dishes = read(root/'cookery_dishes.json')
        self.assertFalse(dishes['replace'])
        ids = {row['id'] for row in dishes['values']}
        self.assertEqual(len(ids), len(dishes['values']))
        self.assertTrue(all(row['required'] is False for row in dishes['values']))
        self.assertTrue(all(key.startswith('kaleidoscope_cookery:') for key in ids))
        for dish in ('braised_fish', 'four_joy_meatball_soup', 'tomato_platter'):
            self.assertIn('kaleidoscope_cookery:' + dish, ids)
        for dish in ('oil_splashed_fish', 'cold_roasted_meat', 'braised_pork_ribs', 'cold_cut_ham_slices'):
            self.assertNotIn('kaleidoscope_cookery:' + dish, ids)

    def test_foreign_cutting_resources_always_have_both_load_conditions(self):
        for foreign in ('farmersdelight','kaleidoscope_cookery'):
            with self.subTest(foreign=foreign):
                recipes = list((DATA/NS/'recipe/compat'/foreign).glob('*.json'))
                self.assertEqual(12, len(recipes))  # mryt233 改：增加整蟹切配。
                for file in recipes:
                    body = read(file)
                    self.assertTrue(body['type'].startswith(foreign+':'))
                    self.assertEqual([{'condition':'fabric:all_mods_loaded','values':[foreign]}], body['fabric:load_conditions'])
                    self.assertEqual([{'type':'neoforge:mod_loaded','modid':foreign}], body['neoforge:conditions'])
                    ingredient = body['ingredients'][0] if 'ingredients' in body else body['ingredient']
                    if file.name.endswith(('_shrimp.json', '_crab.json')):
                        self.assertEqual(ingredient, {'tag': NS + ':ingredients/' + file.stem.split('_')[-1]})
                    else:
                        self.assertTrue(ingredient['item'].startswith(NS+':'))
                    self.assertNotIn(b'\r', file.read_bytes())

    def test_heat_bridge_and_external_ignition_distinguish_optional_ids(self):
        block = DATA/NS/'tags/block'
        foreign = read(block/'external_cookware.json')['values']
        self.assertEqual({'farmersdelight:cooking_pot','farmersdelight:skillet',
                          'kaleidoscope_cookery:pot','kaleidoscope_cookery:stockpot'}, {row['id'] for row in foreign})
        self.assertTrue(all(row['required'] is False for row in foreign))
        ours = read(DATA/'farmersdelight/tags/block/heat_sources.json')['values']
        self.assertEqual({f'{NS}:{name}' for name in ('brick_stove','tall_brick_stove','tall_brick_stove_top')},set(ours))
        self.assertFalse((DATA/'kaleidoscope_cookery/tags/block/heat_source_blocks_without_lit.json').exists())

    def test_outbound_knives_do_not_reference_inbound_groups(self):
        for path in ('farmersdelight/tags/item/tools/knives.json','kaleidoscope_cookery/tags/item/kitchen_knife.json'):
            self.assertEqual([f'{NS}:iron_kitchen_knife'],read(DATA/path)['values'])
        hang = read(DATA/NS/'tags/item/rack_hangables.json')['values']
        for name in ('#farmersdelight:tools/knives','#kaleidoscope_cookery:kitchen_knife'):
            self.assertIn({'id':name,'required':False},hang)


if __name__=='__main__':
    unittest.main()
