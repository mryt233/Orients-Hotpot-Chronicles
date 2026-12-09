"""豆腐工艺合成只在模组和配方外部物品齐备时加载。作者：mryt233"""
import json
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[2]
NS = "orients_hotpot_chronicles"
DATA = ROOT / "common/src/main/resources/data" / NS / "recipe/compat/tofucraft"


class TofucraftCompatTest(unittest.TestCase):
    def check_recipe(self, output, ingredients, other_items):
        recipe = json.loads((DATA / f"{output}.json").read_text(encoding="utf-8"))
        result = f"tofucraft:{output}"
        self.assertEqual(recipe["type"], "minecraft:crafting_shapeless")
        self.assertEqual(recipe["result"], {"id": result, "count": 1})
        self.assertEqual(recipe["ingredients"], ingredients)
        required = [result, *other_items]
        self.assertEqual(recipe["fabric:load_conditions"], [
            {"condition": "fabric:all_mods_loaded", "values": ["tofucraft"]},
            {"condition": "fabric:registry_contains", "registry": "minecraft:item", "values": required},
        ])
        self.assertEqual(recipe["neoforge:conditions"], [
            {"type": "neoforge:mod_loaded", "modid": "tofucraft"},
            *({"type": "neoforge:item_exists", "item": value} for value in required),
        ])

    def test_rice_only_substitutes_our_cold_or_hot_tofu(self):
        rice, bowl = "tofucraft:onigiri", "tofucraft:ceramic_bowl"
        self.check_recipe("ricetofu", [
            {"item": rice}, [{"item": f"{NS}:cold_tofu"}, {"item": f"{NS}:hot_tofu"}], {"item": bowl},
        ], [rice, bowl])

    def test_apple_soymilk_only_substitutes_our_bucket(self):
        self.check_recipe("soymilk_apple", [
            {"item": f"{NS}:soymilk_bucket"}, {"item": "minecraft:glass_bottle"}, {"item": "minecraft:apple"},
        ], [])
