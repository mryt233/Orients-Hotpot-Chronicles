"""屠夫乐事可选切配、刀具与标签资源合同。作者：mryt233"""
import json
from pathlib import Path
import unittest


NS = "orients_hotpot_chronicles"
FOODS = "butchersdelightfoods"
DATA = Path(__file__).resolve().parents[2] / "common/src/main/resources/data"
BASE = DATA / NS


def read(relative):
    return json.loads((BASE / relative).read_text(encoding="utf-8"))


class ButchersDelightCompatTest(unittest.TestCase):
    def test_all_verified_raw_cuts_have_optional_tag_and_conditioned_recipe(self):
        expected = {
            "beefribs", "beeftenderloin", "legcow", "ham", "porkloin", "porkribs",
            "sheeploin", "sheeprack", "sheepshank", "goat_loin", "goatrack", "goat_shank",
            "llama_leg", "llama_loin", "llamma_ribs",
        }
        recipes = BASE / "recipe/compat/butchersdelightfoods"
        self.assertEqual(expected, {p.stem.removeprefix("cut_") for p in recipes.glob("*.json")})
        values = read("tags/item/ingredients/butchers_delight_cuts.json")["values"]
        self.assertEqual({f"{FOODS}:{path}" for path in expected}, {v["id"] for v in values})
        self.assertTrue(all(v["required"] is False for v in values))
        self.assertIn(f"#{NS}:ingredients/butchers_delight_cuts", read("tags/item/cuttable.json")["values"])
        for path in expected:
            with self.subTest(cut=path):
                item = f"{FOODS}:{path}"
                recipe = read(f"recipe/compat/butchersdelightfoods/cut_{path}.json")
                self.assertEqual("minecraft:stonecutting", recipe["type"])
                self.assertEqual({"item": item}, recipe["ingredient"])
                self.assertEqual({"condition": "fabric:all_mods_loaded", "values": [FOODS]}, recipe["fabric:load_conditions"][0])
                self.assertEqual([item], recipe["fabric:load_conditions"][1]["values"])
                self.assertEqual({"type": "neoforge:mod_loaded", "modid": FOODS}, recipe["neoforge:conditions"][0])
                self.assertEqual({"type": "neoforge:item_exists", "item": item}, recipe["neoforge:conditions"][1])
                self.assertIn(recipe["result"]["id"], {"minecraft:beef", "minecraft:porkchop", "minecraft:mutton"})
                self.assertIn(recipe["result"]["count"], {5, 10, 15, 20})

    def test_cleaver_joins_hanging_rule_and_shared_knife_tag(self):
        self.assertIn({"id": "butchersdelight:cleaver", "required": False}, read("tags/item/rack_hangables.json")["values"])
        self.assertIn({"id": "#c:tools/knife", "required": False}, read("tags/item/tools/knives.json")["values"])
        self.assertIn(f"#{NS}:rack_hangables", read("prep_rack_rules/hanging_goods.json")["tag"])
