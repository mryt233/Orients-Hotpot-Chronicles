"""Beta 生态标签、营养覆盖与排除边界检查。作者：mryt233"""
import json
from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from check_unused import item_tag_language_keys
from gen_ecosystem_nutrition import DIET_GROUPS, NON_NUTRITIOUS, NUTRITIOUS_CUPS, diet_values, thirst_values
from gen_ingredient_tags import DRINKS, edible_items
from ingredient_tags import MODID
from pixkit.paths import SOURCE_RES

DATA = SOURCE_RES / "data"


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def values(namespace, path):
    return read(DATA / namespace / "tags/item" / (path + ".json"))["values"]


class EcosystemBetaTest(unittest.TestCase):
    def test_verified_aliases_only_and_raw_food_boundary(self):
        accepted = {
            "tomato": ["tomatoes"], "chili_pepper": ["chile_peppers", "crops/chile_pepper"],
            "scallion": ["greenonions", "vegetables/greenonion"], "soybean": ["soybeans"],
            "peanut": ["peanuts"], "orange": ["oranges"], "greens": ["vegetables/cabbage"],
            "tofu": ["tofu"], "shrimp": ["shrimp"],
        }
        for group, aliases in accepted.items():
            inbound = values(MODID, f"ingredients/{group}")
            for alias in aliases:
                with self.subTest(group=group, alias=alias):
                    self.assertIn({"id": f"#c:{alias}", "required": False}, inbound)
                    self.assertTrue(all(v.startswith(f"{MODID}:") for v in values("c", alias)))
        for group, mixed_alias in (("garlic", "garlic"), ("chili_pepper", "chilepepper"),
                                  ("greens", "vegetables"), ("greens", "cabbage"), ("orange", "orange")):
            self.assertNotIn({"id": f"#c:{mixed_alias}", "required": False}, values(MODID, f"ingredients/{group}"))
        self.assertEqual([f"{MODID}:cold_tofu"], values("c", "tofu"))
        self.assertNotIn(f"{MODID}:hot_tofu", values("c", "tofu"))
        self.assertFalse((DATA / "c/tags/item/foods/vegetables.json").exists(), "NeoForge 1.21.1 弃用的复数分类不要发布")
        self.assertEqual([f"{MODID}:shrimp"], values("c", "shrimp"))
        for alias in ("buckets/soymilk", "soy_milk", "soy_milks"):
            self.assertEqual([f"{MODID}:soymilk_bucket"], values("c", alias))
        for path in (DATA / "c/tags/item").rglob("*.json"):
            if "milk" in path.stem and "soy" not in path.stem:
                self.assertNotIn(f"{MODID}:soymilk_bucket", read(path)["values"])

    def test_millet_stonecutter_preserves_original_precise_input(self):
        p = DATA / MODID / "recipe/millet_chili_from_stonecutting.json"
        recipe = read(p)
        self.assertEqual("minecraft:stonecutting", recipe["type"])
        self.assertEqual({"item": f"{MODID}:chili_pepper"}, recipe["ingredient"])
        self.assertEqual({"id": f"{MODID}:millet_chili", "count": 2}, recipe["result"])

    def test_only_declared_item_tags_get_language_key_exemptions(self):
        names = item_tag_language_keys(DATA)
        self.assertIn("tag.item.c.crops.lettuce", names)
        self.assertIn(f"tag.item.{MODID}.ingredients.tomato", names)
        self.assertNotIn("tag.item.c.this_does_not_exist", names)
        self.assertNotIn(f"tag.item.{MODID}.heat_sources", names)

    def test_diet_covers_edible_registry_and_excludes_empty_or_nonfood(self):
        expected = diet_values()
        self.assertEqual(tuple(expected), DIET_GROUPS)
        self.assertEqual(edible_items() | NUTRITIOUS_CUPS, set().union(*expected.values()))
        self.assertFalse(set().union(*expected.values()) & (NON_NUTRITIOUS | {"minced_pork"}))
        for key, members in expected.items():
            self.assert_tag(DATA / f"diet/tags/item/{key}.json", members)
        self.assertIn("egg_fried_rice", expected["proteins"] & expected["grains"])
        self.assertIn("orange_drink_cup", expected["fruits"] & expected["sugars"])
        self.assertIn("soymilk_bucket", expected["proteins"])

    def test_thirst_uses_only_verified_and_non_overlapping_levels(self):
        expected = thirst_values()
        self.assertEqual({2, 3, 6}, set(expected))
        self.assertEqual(set(DRINKS), set().union(*expected.values()))
        self.assertEqual(len(DRINKS), sum(len(ids) for ids in expected.values()))
        for level, members in expected.items():
            self.assert_tag(DATA / f"toughasnails/tags/item/thirst/{level}_thirst_drinks.json", members)

    def assert_tag(self, path, members):
        self.assertEqual({"replace": False, "values": [f"{MODID}:{item}" for item in sorted(members)]}, read(path))
        self.assertNotIn(b"\r", path.read_bytes())
