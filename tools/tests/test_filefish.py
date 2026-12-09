"""正式耗儿鱼资源和定稿合同。作者：mryt233"""
from pathlib import Path
from hashlib import sha256
import json
import sys
import unittest

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
from gen_filefish import PIXELS, texture_png
from pixkit.material_contracts import matte_failures, load_pair
from pixkit.paths import ASSETS, DATA, MODID, RES


def body(path):
    return json.loads(path.read_bytes())


class FilefishTest(unittest.TestCase):
    def test_approved_pixels_and_matte_pair(self):
        for key, (expected, _, _) in PIXELS.items():
            with self.subTest(key=key):
                texture = ASSETS/'textures'/f'item/{key}.png'
                self.assertEqual(sha256(texture.read_bytes()).hexdigest(), expected)
                self.assertEqual(texture.read_bytes(), texture_png(key))
                self.assertEqual([], matte_failures(*load_pair(ASSETS/'textures', f'item/{key}')))

    def test_recipes_and_shared_fish_classes(self):
        ids = {f'{MODID}:{key}' for key in PIXELS}
        raw = {f'{MODID}:filefish', f'{MODID}:peeled_filefish'}
        cooked = ids - raw
        for namespace, key in [('minecraft','fishes'),('c','foods/raw_fish'),('c','foods/cooked_fish')]:
            values = body(RES/'data'/namespace/f'tags/item/{key}.json')['values']
            self.assertEqual(ids & set(values), cooked if key.endswith('cooked_fish') else raw)
        blocked = body(DATA/'tags/item/ingredients/not_pounding_raw_fish.json')['values']
        self.assertTrue(cooked <= {key for key in blocked if isinstance(key, str)})
        self.assertFalse(raw & {key for key in blocked if isinstance(key, str)})
        self.assertEqual({f'{MODID}:filefish'}, ids & set(body(DATA/'tags/item/cuttable.json')['values']))
        for key in ('filefish','peeled_filefish'):
            for suffix in ('','_from_smoking','_from_campfire_cooking'):
                entry = body(DATA/f'recipe/cooked_{key}{suffix}.json')
                self.assertEqual(entry['ingredient'], {'item': f'{MODID}:{key}'})
                self.assertEqual(entry['result'], {'id': f'{MODID}:cooked_{key}'})
        for side in ('farmersdelight/cutting','kaleidoscope_cookery/chopping'):
            recipe = body(DATA/f'recipe/compat/{side}_filefish.json')
            item = recipe.get('ingredients', [recipe.get('ingredient')])[0]
            self.assertEqual(item, {'item': f'{MODID}:filefish'})
            if 'cut_count' in recipe:
                self.assertEqual(recipe['cut_count'], 1)
