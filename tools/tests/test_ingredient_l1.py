# 作者：mryt233
"""验证实际资源中的双向标签、冷切配边界、显示和放置结构。"""
import json
from pathlib import Path
import sys
import unittest

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
from gen_ingredient_tags import tag_values
from ingredient_tags import GROUPS, MODID, language_entries, recipe_icons, tag_path

MOD = TOOLS.parent
RES = MOD / "common/src/main/resources"
DATA = RES / "data"
RECIPE = DATA / MODID / "recipe"


def read(path):
    return json.loads(path.read_text(encoding="utf-8"))


def values(ref):
    ns, path = ref.split(":", 1)
    return read(DATA / ns / "tags/item" / (path + ".json"))["values"]


def flat(ref, path=()):
    if ref in path:
        raise ValueError(" -> ".join((*path, ref)))
    out = set()
    for entry in values(ref):
        value = entry["id"] if isinstance(entry, dict) else entry
        if value.startswith("#"):
            out.update(flat(value[1:], (*path, ref)))
        else:
            out.add(value)
    return out


def ingredient_refs(body):
    if isinstance(body, dict):
        if isinstance(body.get("tag"), str):
            yield body["tag"]
        for item in body.values():
            yield from ingredient_refs(item)
    elif isinstance(body, list):
        for item in body:
            yield from ingredient_refs(item)


class IngredientL1Test(unittest.TestCase):
    def test_two_layers_are_generated_optional_and_acyclic(self):
        outward, inward = tag_values()
        # mryt233 改：用途隔离只约束本模组，不重写其他模组的公共标签。
        extra = {'ingredients/peeled_shrimp', 'ingredients/pounding_raw_fish', 'ingredients/not_pounding_raw_fish',
                 'not_scallion', 'keep_pot_ingredient'}
        self.assertEqual(inward['keep_pot_ingredient'], [])
        # mryt233 改：公共洋葱标签即为原料依据，默认没有按模组或食材名排除的例外。
        self.assertEqual(inward['not_scallion'], [])
        self.assertIn({'id': '#c:crops/onion', 'required': False}, inward['ingredients/scallion'])
        self.assertIn({'id': '#c:crops/cabbage', 'required': False}, inward['ingredients/greens'])
        self.assertEqual(set(inward), {tag_path(group) for group in GROUPS} | extra)
        for path in extra:
            body = read(DATA / f"{MODID}/tags/item/{path}.json")
            self.assertFalse(body["replace"])
            self.assertEqual(body["values"], inward[path])
            self.assertTrue(all(entry["required"] is False for entry in body["values"] if isinstance(entry, dict)))
        for path, ids in outward.items():
            body = read(DATA / f"c/tags/item/{path}.json")
            self.assertFalse(body["replace"])
            self.assertEqual(body["values"], [f"{MODID}:{item}" for item in sorted(ids)])
            self.assertTrue(all(not item.startswith("#") for item in body["values"]))
        for group, spec in GROUPS.items():
            path = tag_path(group)
            body = read(DATA / f"{MODID}/tags/item/{path}.json")
            self.assertFalse(body["replace"])
            self.assertEqual(body["values"], inward[path])
            self.assertEqual(f"{MODID}:{spec.representative}", body["values"][0])
            permitted = {"#c:"} if group != "tools/knives" else {"#c:", "#farmersdelight:", "#kaleidoscope_cookery:"}
            # mryt233 改：砧板和挂架共用同一个仅含精确外部刀具 ID 的叶标签。
            butchery = f"#{MODID}:ingredients/butchery_knives"
            optional_items = {"crab": {"croptopia:crab"},
                              "crab_meat": {"naturalist:crab_meat"}}
            self.assertTrue(all((any(entry["id"].startswith(ns) for ns in permitted)
                                 or entry["id"] in optional_items.get(group, ())
                                 or group == "tools/knives" and entry["id"] == butchery)
                                and entry["required"] is False for entry in body["values"][1:]))
            self.assertIn(f"{MODID}:{spec.representative}", flat(f"{MODID}:{path}"))
        self.assertNotIn("bell_pepper", " ".join(outward))
        self.assertNotIn("black_pepper", " ".join(outward))
        self.assertNotIn("bellpepper", " ".join(outward))

    def test_hot_tofu_stays_food_without_entering_the_cold_cut(self):
        cold = f"{MODID}:cold_tofu"
        hot = f"{MODID}:hot_tofu"
        self.assertEqual({cold}, flat("c:foods/tofu"))
        self.assertEqual({cold}, flat(f"{MODID}:ingredients/tofu"))
        self.assertIn(hot, flat("c:foods"))
        self.assertNotIn(f"{MODID}:glass_cup", flat("c:foods"))
        self.assertNotIn(f"{MODID}:dipping_sauce", flat("c:foods"))
        self.assertEqual({f"{MODID}:soymilk_bucket"}, flat("c:buckets/soymilk"))
        self.assertEqual({f"{MODID}:shrimp"}, flat("c:foods/shrimp"))
        self.assertEqual({"tag": f"{MODID}:ingredients/tofu"},
            read(RECIPE / "cold_tofu_cube_from_stonecutting.json")["ingredient"])
        self.assertEqual({"item": hot}, read(RECIPE / "hot_tofu_cube_from_stonecutting.json")["ingredient"])

    def test_recipe_inputs_and_generated_lf(self):
        expected = {
            "tomato_hotpot_base": "tomato", "orange_drink": "orange", "plant_protein_drink": "soybean",
            "egg_fried_rice": "scallion", "cold_tofu": "soybean", "cold_tofu_simple": "soybean",
            "cilantro_beef_meatball": "cilantro", "cilantro_pork_meatball": "cilantro", "cilantro_mutton_meatball": "cilantro",
            "cilantro_fish_ball": "cilantro",
            "cold_tofu_cube_from_stonecutting": "tofu", "lotus_root_slice_from_stonecutting": "lotus_root",
            "peeled_shrimp": "shrimp", "pounding/garlic": "garlic", "pounding/peanut": "peanut",
            "stone_mill/soymilk": "soybean", "stone_mill/crushed_peanuts": "peanut",
            "stone_mill/garlic_paste": "garlic", "stone_mill/millet_chili": "chili_pepper",
        }
        for path, group in expected.items():
            file = RECIPE / (path + ".json")
            self.assertIn(f"{MODID}:ingredients/{group}", set(ingredient_refs(read(file))))
            self.assertNotIn(b"\r", file.read_bytes(), path)
        for file in RECIPE.glob("*shrimp*.json"):
            self.assertNotIn(b"\r", file.read_bytes(), file.name)
        self.assertIn(f"#{MODID}:ingredients/chili_pepper", values(f"{MODID}:not_pot_ingredient"))
        self.assertIn(f"#{MODID}:ingredients/lotus_root", values(f"{MODID}:cut_piece_by_piece"))
        self.assertNotIn(f"#{MODID}:ingredients/chili_pepper", values(f"{MODID}:cut_piece_by_piece"))

    def test_placed_filters_match_every_crop(self):
        crops = "scallion cilantro soybean garlic tomato chili_pepper peanut greens zhe_er_gen".split()
        for crop in crops:
            recipe = read(DATA / f"{MODID}/worldgen/placed_feature/wild_{crop}.json")
            # mryt233 改：各作物仍先认原配置键；稀有度移入同一个过滤器。
            gate, *following = recipe["placement"]
            self.assertEqual((f"{MODID}:wild_crop_config", crop), (gate["type"], gate["crop"]))
            self.assertGreater(gate["base_chance"], 0)
            self.assertFalse(any(step["type"] == "minecraft:rarity_filter" for step in following))

    def test_three_language_labels_and_icon_files(self):
        for lang in ("zh_cn", "en_us", "zh_tw"):
            actual = read(RES / f"assets/{MODID}/lang/{lang}.json")
            for key, label in language_entries(lang).items():
                self.assertEqual(label, actual[key])
            for icon, label in recipe_icons(lang).values():
                self.assertTrue((MOD / "tutorial/img/icons" / (icon.replace(":", "__") + ".png")).is_file(), icon)
                self.assertTrue(label.strip())


if __name__ == "__main__":
    unittest.main()
