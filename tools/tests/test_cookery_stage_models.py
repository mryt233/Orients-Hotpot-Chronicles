"""双加载器的联动配方、砧板模型与灶面支撑契约。作者：mryt233"""
import json
from pathlib import Path
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
from gen_compat_cookery import COOKERY, CUTS, FD, MODID
from pixkit.paths import SOURCE_RES


def read_json(path):
    return json.loads(path.read_text(encoding="utf-8"))


class CookeryCompatTest(unittest.TestCase):
    def test_generated_cuts_reference_all_baked_stages_and_existing_textures(self):
        recipes = SOURCE_RES / "data" / MODID / "recipe/compat" / COOKERY
        for raw, output, count, cuts in CUTS:
            with self.subTest(raw=raw):
                recipe = read_json(recipes / f"chopping_{raw}.json")
                self.assertEqual(recipe["cut_count"], cuts)
                namespace, model_dir = recipe["model_id"].split(":", 1)
                self.assertEqual((namespace, model_dir), (COOKERY, f"{MODID}/{raw}"))
                for stage in range(cuts + 1):
                    model = read_json(SOURCE_RES / "assets" / namespace / "models/chopping_board"
                                      / model_dir / f"{stage}.json")
                    uses_raw = stage == 0
                    texture = raw if uses_raw else output
                    self.assertEqual(model["textures"]["food"], f"{MODID}:item/{texture}")
                    self.assertTrue((SOURCE_RES / "assets" / MODID / "textures/item" / f"{texture}.png").is_file())
                    self.assertEqual(len(model["elements"]), 1 if uses_raw else min(stage, count))
                    self.assertTrue(all("up" in e["faces"] and e["from"][1] == e["to"][1] for e in model["elements"]))

    def test_tray_support_only_exposes_the_two_real_stove_surfaces(self):
        tray = read_json(SOURCE_RES / "data" / FD / "tags/block/tray_heat_sources.json")
        self.assertEqual(tray, {"replace": False, "values": [f"{MODID}:brick_stove", f"{MODID}:tall_brick_stove_top"]})
