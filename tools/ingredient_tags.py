"""双向食材标签的分类与代表物品。作者：mryt233"""
from dataclasses import dataclass

MODID = "orients_hotpot_chronicles"


@dataclass(frozen=True)
class IngredientGroup:
    representative: str
    community: tuple[str, ...]
    labels: tuple[str, str, str]  # 简体、英文、繁体


# mryt233 改：兼容 Croptopia 1.21.1 的干净复数别名与豆腐工艺的普通豆腐标签。
# 平铺单数 garlic/cabbage/lettuce 在部分包里混入种子；不把它们作为配方输入。
GROUPS = {
    "tomato": IngredientGroup("tomato", ("crops/tomato", "vegetables/tomato", "tomatoes"),
                              ("任意番茄", "Any Tomato", "任意番茄")),
    "chili_pepper": IngredientGroup("chili_pepper", ("crops/chilipepper", "crops/chili", "vegetables/chilipepper",
                                                      "crops/chile_pepper", "chile_peppers"),
                                    ("任意辣椒", "Any Chili Pepper", "任意辣椒")),
    "scallion": IngredientGroup("scallion", ("crops/greenonion", "crops/scallion", "crops/onion", "vegetables/onion",
                                             "vegetables/greenonion", "greenonions"),
                                ("通用葱类", "Scallion or Onion", "通用蔥類")),
    "cilantro": IngredientGroup("cilantro", ("crops/cilantro", "crops/coriander"), ("任意香菜", "Any Cilantro", "任意香菜")),
    "garlic": IngredientGroup("garlic", ("crops/garlic", "vegetables/garlic"), ("任意大蒜", "Any Garlic", "任意大蒜")),
    "soybean": IngredientGroup("soybean", ("crops/soybean", "crops/soy", "vegetables/soybean", "soybeans"),
                               ("任意黄豆", "Any Soybean", "任意黃豆")),
    "peanut": IngredientGroup("peanut", ("crops/peanut", "peanuts"), ("任意花生", "Any Peanut", "任意花生")),
    "greens": IngredientGroup("greens", ("crops/cabbage", "foods/leafy_green", "crops/lettuce", "vegetables/lettuce",
                                          "vegetables/cabbage"), ("任意叶菜", "Any Leafy Green", "任意葉菜")),
    "orange": IngredientGroup("orange", ("fruits/orange", "crops/orange", "oranges"), ("任意橙子", "Any Orange", "任意柳橙")),
    "tofu": IngredientGroup("cold_tofu", ("foods/tofu", "tofu"), ("任意豆腐", "Any Tofu", "任意豆腐")),
    "lotus_root": IngredientGroup("lotus_root", ("crops/lotus_root",), ("任意莲藕", "Any Lotus Root", "任意蓮藕")),
    "shrimp": IngredientGroup("shrimp", ("foods/raw_shrimp", "foods/shrimp", "shrimp"), ("任意生虾", "Any Raw Shrimp", "任意生蝦")),
    # mryt233 改：繁中配方图和游戏标签使用同一组定稿名称。
    "crab": IngredientGroup("crab", ("foods/raw_crab", "raw_crab", "crabs"), ("生整蟹", "Raw Whole Crab", "生整蟹")),
    "crab_meat": IngredientGroup("crab_meat", ("foods/raw_crab_meat", "raw_crab_meat"), ("生蟹肉", "Raw Crab Meat", "生蟹肉")),
    "zhe_er_gen": IngredientGroup("zhe_er_gen", ("crops/zhe_er_gen",),
                                  ("任意整根折耳根", "Any Whole Fish Mint", "任意整根折耳根")),
    "tools/knives": IngredientGroup("iron_kitchen_knife", ("tools/knife", "tools/knives"),
                                     ("任意菜刀", "Any Kitchen Knife", "任意菜刀")),
}


def tag_path(group: str) -> str:
    if group not in GROUPS:
        raise ValueError(f"未登记食材组：{group}")
    return group if group.startswith("tools/") else f"ingredients/{group}"


def tag_ref(group: str) -> str:
    return f"#{MODID}:{tag_path(group)}"


def ingredient(group: str) -> dict[str, str]:
    return {"tag": tag_ref(group)[1:]}


# mryt233 改：只用于当前配方图，不额外生成游戏语言键。
RECIPE_ONLY_ICONS = {
    "peeled_shrimp": (f"{MODID}:peeled_shrimp", ("生虾仁", "Raw Peeled Shrimp", "生蝦仁")),
    "pounding_raw_fish": ("minecraft:cod", ("生鱼候选", "Raw Fish Candidates", "生魚候選")),
    # 原版鳕鱼由自己的固定配方处理，是外部差集明确扣除的一员。
    "not_pounding_raw_fish": ("minecraft:cod", ("不走公共生鱼配方", "Not a Fallback Fish", "不走共用生魚配方")),
}


def recipe_icons(lang: str) -> dict[str, tuple[str, str]]:
    index = {"zh_cn": 0, "en_us": 1, "zh_tw": 2}.get(lang, 1)
    canonical = {f"{MODID}:{tag_path(key)}": (f"{MODID}:{group.representative}", group.labels[index])
                 for key, group in GROUPS.items()}
    canonical.update({f"{MODID}:ingredients/{key}": (item, labels[index]) for key, (item, labels) in RECIPE_ONLY_ICONS.items()})
    return canonical


LEGACY_TAG_NAMES = {
    "c.crops.lettuce": ("生菜类作物", "Lettuce Crops", "生菜類作物"),
    "c.vegetables.lettuce": ("生菜类蔬菜", "Leaf Lettuce", "生菜類蔬菜"),
    "c.raw_beef": ("生牛肉", "Raw Beef", "生牛肉"),
    "c.raw_pork": ("生猪肉", "Raw Pork", "生豬肉"),
    "c.raw_mutton": ("生羊肉", "Raw Mutton", "生羊肉"),
    "c.raw_chicken": ("生鸡肉", "Raw Chicken", "生雞肉"),
    "c.cooked_beef": ("熟牛肉", "Cooked Beef", "熟牛肉"),
    "c.cooked_pork": ("熟猪肉", "Cooked Pork", "熟豬肉"),
    "c.cooked_mutton": ("熟羊肉", "Cooked Mutton", "熟羊肉"),
    "farmersdelight.tools.knives": ("农夫乐事菜刀", "Farmer's Delight Knives", "農夫樂事菜刀"),
    "kaleidoscope_cookery.kitchen_knife": ("森罗厨艺菜刀", "Kaleidoscope Cookery Knives", "森羅廚藝菜刀"),
}


def language_entries(lang: str) -> dict[str, str]:
    index = {"zh_cn": 0, "en_us": 1, "zh_tw": 2}.get(lang, 1)
    names = {f"tag.item.{ref.replace(':', '.').replace('/', '.')}": label
             for ref, (_, label) in recipe_icons(lang).items()
             if ref.rsplit("/", 1)[-1] not in RECIPE_ONLY_ICONS}
    names.update({f"tag.item.{key}": labels[index] for key, labels in LEGACY_TAG_NAMES.items()})
    return names


def aggregate_values(values, *groups: str) -> list:
    """保留外来追加项和顺序；把同组旧精确条目归并成标签。"""
    replacements = {f"{MODID}:{GROUPS[key].representative}": tag_ref(key) for key in groups}
    result = []
    for entry in [*values, *replacements.values()]:
        if isinstance(entry, str):
            entry = replacements.get(entry, entry)
        if entry not in result:
            result.append(entry)
    return result
