"""丸类裸物品模型与立体表面的采样区域。作者：mryt233"""
import json
from pathlib import Path
import unittest

from PIL import Image


MOD = Path(__file__).resolve().parents[2]
NAMESPACE = "orients_hotpot_chronicles"
ASSETS = MOD / "common/src/main/resources/assets" / NAMESPACE
FOOD_BALLS = tuple(
    f"{cooked}{cilantro}{base}"
    for cooked in ("", "cooked_")
    for cilantro in ("", "cilantro_")
    for base in ("beef_meatball", "pork_meatball", "mutton_meatball", "fish_ball")
) + ("shrimp_paste", "cooked_shrimp_paste")


class FoodBallModelsTest(unittest.TestCase):
    def test_all_bare_items_use_generated_models(self):
        self.assertEqual(18, len(set(FOOD_BALLS)))
        for item in FOOD_BALLS:
            with self.subTest(item=item):
                model = json.loads((ASSETS / "models/item" / f"{item}.json").read_text(encoding="utf-8"))
                self.assertEqual({
                    "parent": "minecraft:item/generated",
                    "textures": {"layer0": f"{NAMESPACE}:item/{item}"},
                }, model)

    def test_center_of_each_texture_is_fully_opaque(self):
        for item in FOOD_BALLS:
            with self.subTest(item=item), Image.open(ASSETS / "textures/item" / f"{item}.png") as image:
                self.assertEqual((16, 16), image.size)
                alpha = image.convert("RGBA").getchannel("A")
                self.assertEqual((255, 255), alpha.crop((5, 5, 11, 11)).getextrema())
