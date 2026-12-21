"""生成可选的 Diet 与生存饮水数据标签；不依赖目标模组类。作者：mryt233"""
from gen_ingredient_tags import COOKED_FISH, COOKED_MEATS, CRABS, JUICES, RAW_FILEFISH, RAW_FISH, RAW_MEATS, edible_items
from ingredient_tags import MODID
from pixkit.io import write_json
from pixkit.paths import RES

DIET_GROUPS = ("proteins", "grains", "vegetables", "fruits", "sugars")
# 豆浆桶自己处理饮用和营养；水杯和照原版清效果的牛奶杯都不补饱食度。
NUTRITIOUS_CUPS = frozenset({"soymilk_bucket"})
NON_NUTRITIOUS = frozenset({"water_cup", "milk_cup", "glass_cup", "dipping_sauce", "brine_bottle"})


def diet_values() -> dict[str, set[str]]:
    # 肉馅属于配料标签，但实际注册为不可直接吃的普通物品，不属于 Diet 食物。
    # mryt233 改：两种生马面鲀和熟鱼都计蛋白质，保持标签覆盖所有可吃的鱼。
    meat = set().union(*RAW_MEATS.values(), *COOKED_MEATS.values(), RAW_FISH, RAW_FILEFISH, COOKED_FISH, CRABS) - {"minced_pork"}
    plant_protein = {
        "soybean", "peanut", "crushed_peanuts", "sesame_paste", "cold_tofu", "hot_tofu",
        "cold_tofu_cube", "hot_tofu_cube", "dried_tofu", "cooked_dried_tofu", "tofu_skin",
        "cooked_tofu_skin", "plant_protein_drink", "plant_protein_drink_cup",
    }
    # 成品按主要配料重叠分组；通用汤碗的汤底存在组件里，固定标签以默认汤碗归类。
    groups = {
        "proteins": meat | plant_protein | NUTRITIOUS_CUPS | {"egg_fried_rice", "rich_stock_bowl", "three_fresh_soup_bowl"},
        "grains": {"egg_fried_rice", "wide_noodles", "cooked_wide_noodles"},
        "vegetables": {
            "potato_slice", "cooked_potato_slice", "sweet_potato_skin", "cooked_sweet_potato_skin", "oyster_sauce",
            "tomato", "chili_pepper", "millet_chili", "scallion", "cilantro", "garlic", "garlic_paste",
            "greens", "cooked_greens", "enoki_mushroom", "cooked_enoki_mushroom", "cooked_kelp",
            "lotus_root", "lotus_root_slice", "cooked_lotus_root_slice", "zhe_er_gen", "zhe_er_gen_slice",
            "minced_zhe_er_gen", "cooked_zhe_er_gen_slice", "clear_broth_bowl", "mushroom_broth_bowl",
            "spicy_red_broth_bowl", "three_fresh_soup_bowl", "tomato_soup_bowl", "soup_bowl",
        },
        "fruits": {"orange", "orange_drink", "orange_drink_cup"},
        "sugars": set(JUICES),
    }
    assert tuple(groups) == DIET_GROUPS
    expected = edible_items() | NUTRITIOUS_CUPS
    actual = set().union(*groups.values())
    if actual != expected or actual & NON_NUTRITIOUS:
        raise ValueError(f"营养清单漂移：未分类={sorted(expected-actual)}，多出={sorted(actual-expected)}")
    return groups


def thirst_values() -> dict[int, set[str]]:
    # 1.21.1 源码的分档标签：奶类参照牛奶桶，水杯和汽水用普通饮水档，橙饮参照常见果汁档。
    # 这是数据包分类，不改变本体营养、饥饿或牛奶解毒逻辑。
    return {
        2: {"milk_cup", "soymilk_bucket", "plant_protein_drink", "plant_protein_drink_cup"},
        3: {"water_cup", "orient_cola", "orient_cola_cup"},
        6: {"orange_drink", "orange_drink_cup"},
    }


def generate() -> None:
    data = RES / "data"

    def write(path, members):
        write_json(data / path, {"replace": False, "values": [f"{MODID}:{item}" for item in sorted(members)]})

    for group, members in diet_values().items():
        write(f"diet/tags/item/{group}.json", members)
    for amount, drinks in thirst_values().items():
        write(f"toughasnails/tags/item/thirst/{amount}_thirst_drinks.json", drinks)


if __name__ == "__main__":
    generate()
