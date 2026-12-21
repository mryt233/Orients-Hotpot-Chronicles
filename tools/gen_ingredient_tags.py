"""生成公共物品标签和本模组聚合标签，内外单向引用，不依赖其他模组。作者：mryt233"""
from collections import defaultdict
import re

from gen_content_manifest import CONTENT_JAVA, food_items
from ingredient_tags import GROUPS, MODID, ingredient, tag_path
from pixkit.io import write_json
from pixkit.paths import RES

DATA_ROOT = RES / "data"

CROPS = ("scallion", "cilantro", "soybean", "garlic", "tomato", "chili_pepper", "peanut", "greens", "zhe_er_gen", "lotus_root")
VEGETABLES = ("tomato", "chili_pepper", "scallion", "cilantro", "garlic", "greens", "zhe_er_gen", "lotus_root", "enoki_mushroom")
JUICES = ("orange_drink", "plant_protein_drink", "orient_cola", "orange_drink_cup", "plant_protein_drink_cup", "orient_cola_cup")
DRINKS = (*JUICES, "water_cup", "milk_cup", "soymilk_bucket")
SAUCES_WITH_FOOD = ("oyster_sauce", "sesame_paste")
RAW_MEATS = {
    "beef": ("beef_loin", "beef_loin_slice", "fatty_beef_roll", "tripe", "beef_meatball", "cilantro_beef_meatball"),
    "pork": ("minced_pork", "raw_ham_sausage", "raw_crispy_pork", "pork_meatball", "cilantro_pork_meatball"),
    "mutton": ("mutton_roll", "mutton_meatball", "cilantro_mutton_meatball"),
    "chicken": ("chicken_feet", "boneless_chicken_feet"),
}
COOKED_MEATS = {
    "beef": tuple(f"cooked_{name}" for name in RAW_MEATS["beef"]),
    "pork": ("ham_sausage", "ham_sausage_slice", "cooked_ham_sausage_slice", "crispy_pork", "boiled_crispy_pork",
             "cooked_pork_meatball", "cooked_cilantro_pork_meatball"),
    "mutton": tuple(f"cooked_{name}" for name in RAW_MEATS["mutton"]),
    "chicken": tuple(f"cooked_{name}" for name in RAW_MEATS["chicken"]),
}
RAW_SHRIMP = ("shrimp", "peeled_shrimp", "shrimp_paste")
RAW_SQUID = ("raw_squid", "squid_roll")
# mryt233 改：新鲜马面鲀不是公共标签中需要从捣制扣除的旧加工品。
RAW_FILEFISH = ("filefish", "peeled_filefish")
CRABS = ("crab", "crab_meat", "cooked_crab", "cooked_crab_meat")
SEAFOOD = (*RAW_SHRIMP, *RAW_SQUID, *RAW_FILEFISH,
           *(f"cooked_{item}" for item in (*RAW_SHRIMP, "squid_roll", *RAW_FILEFISH)))
RAW_FISH = (*RAW_SHRIMP, *RAW_SQUID, "fish_ball", "cilantro_fish_ball")
COOKED_FISH = (*(item for item in SEAFOOD if item.startswith("cooked_")), "cooked_fish_ball", "cooked_cilantro_fish_ball")


def edible_items() -> set[str]:
    # 固定营养用注册助手清单；实际有食用逻辑的汤、瓶杯饮品和酱料另核对，不靠贴图名猜。
    bowls = CONTENT_JAVA.with_name("SoupBase.java").read_text(encoding="utf-8")
    ids = set(re.findall(r'^\s*[A-Z_]+\("soup\.[a-z0-9_]+",\s*"([a-z0-9_]+)"', bowls, re.M))
    assert len(ids) == 6, "汤碗登记结构已变更，请核对可食用标签"
    return food_items(CONTENT_JAVA.read_text(encoding="utf-8")) | ids | {"soup_bowl", *JUICES, *SAUCES_WITH_FOOD}


def tag_values() -> tuple[dict[str, set[str]], dict[str, list]]:
    outward = defaultdict(set)
    inward = {}
    for key, group in GROUPS.items():
        extra = (("farmersdelight:tools/knives", "kaleidoscope_cookery:kitchen_knife")
                 if key == "tools/knives" else ())
        aliases = [f"c:{name}" for name in group.community] + list(extra)
        inward[tag_path(key)] = [f"{MODID}:{group.representative}", *(
            {"id": f"#{foreign}", "required": False} for foreign in aliases)]
        if key == "tools/knives":
            # mryt233 改：只接受 Butchery 两类真实刀具，不纳入其他屠宰工具。
            inward[tag_path(key)].append({"id": f"#{MODID}:ingredients/butchery_knives", "required": False})
        for path in group.community:
            outward[path].add(group.representative)
    # 豆腐的内向标签用于切冷豆腐块，热豆腐仅列入通用食品，不广播回冷切配。
    outward["foods"].update(edible_items())
    outward["crops"].update(CROPS)
    outward["foods/vegetable"].update(VEGETABLES)
    # mryt233 改：广义蔬菜只向外发布；NeoForge 1.21.1 将 foods/vegetables 标为旧名。
    outward["vegetables"].update(VEGETABLES)
    outward["mushrooms"].add("enoki_mushroom")
    outward["fruits"].add("orange")
    outward["foods/fruit"].add("orange")
    outward["buckets/soymilk"].add("soymilk_bucket")
    # Croptopia / 豆腐工艺各自已有的豆浆别名；不写入泛奶类或豆腐工艺的 milk/* 分类。
    outward["soy_milk"].add("soymilk_bucket")
    outward["soy_milks"].add("soymilk_bucket")
    outward["drinks"].update(DRINKS)
    for stage, meats in (("raw", RAW_MEATS), ("cooked", COOKED_MEATS)):
        for species, ids in meats.items():
            outward[f"foods/{stage}_{species}"].update(ids)
            outward[f"foods/{stage}_meat"].update(ids)
            # 森罗厨艺 1.21.1 Fabric 的老肉类标签，NeoForge 新版直接使用 foods/ 下的标签。
            if species != "chicken" or stage == "raw":
                outward[f"{stage}_{species}"].update(ids)
    outward["foods/seafood"].update(SEAFOOD)
    # mryt233 改：整蟹与净肉分开，避开含熟食的泛海鲜标签及非食材蟹钳。
    outward["foods/seafood"].update(CRABS)
    for raw in ("crab", "crab_meat"):
        outward[f"foods/cooked_{raw}"].add(f"cooked_{raw}")
    inward["ingredients/crab"].append({"id": "croptopia:crab", "required": False})
    # Naturalist 的 crab_meat 是生肉，Ecologics 同名物品则是熟制结果。
    inward["ingredients/crab_meat"].append({"id": "naturalist:crab_meat", "required": False})
    outward["foods/raw_fish"].update((*RAW_FISH, *RAW_FILEFISH))
    outward["foods/cooked_fish"].update(COOKED_FISH)
    outward["foods/squid"].update(RAW_SQUID + ("cooked_squid_roll",))
    # 公共生虾别名是剥壳入口；已剥、已熟、虾滑不广播回同一个可剥标签。
    # mryt233 改：剥好的虾仁只能进入捣制，不回接带壳虾；公共鱼标签内的加工品须另行排除。
    def optional(*names):
        return [{"id": "#" + name, "required": False} for name in names]
    inward["ingredients/peeled_shrimp"] = [f"{MODID}:peeled_shrimp", *optional("c:foods/peeled_shrimp", "c:foods/raw_peeled_shrimp")]
    inward["ingredients/pounding_raw_fish"] = ["#minecraft:fishes", *optional("c:foods/raw_fish")]
    inward["ingredients/not_pounding_raw_fish"] = [
        *("minecraft:" + item for item in ("cod", "salmon", "cooked_cod", "cooked_salmon", "pufferfish", "tropical_fish")),
        *(f"{MODID}:{item}" for item in (*RAW_FISH, *COOKED_FISH)),
        *optional("c:foods/cooked_fish", "c:foods/poisonous_fish", "c:foods/venomous_fish"),
        f"#{MODID}:ingredients/crab", f"#{MODID}:ingredients/crab_meat",
        *optional("c:foods/cooked_crab", "c:foods/cooked_crab_meat"),
    ]
    # mryt233 改：遵循物品登记和公共原料标签，不内置韭菜特例；保留整合包自定义排除入口。
    inward["not_scallion"] = []
    inward["keep_pot_ingredient"] = []
    return outward, inward


def generate() -> None:
    outward, inward = tag_values()
    for base, values in sorted(outward.items()):
        write_json(DATA_ROOT / f"c/tags/item/{base}.json", {
            "replace": False, "values": [f"{MODID}:{item}" for item in sorted(values)]})
    write_json(DATA_ROOT / "minecraft/tags/item/fishes.json", {
        "replace": False, "values": [f"{MODID}:{item}" for item in RAW_FILEFISH]})
    for base, values in sorted(inward.items()):
        write_json(DATA_ROOT / f"{MODID}/tags/item/{base}.json", {"replace": False, "values": values})


def previously_handwritten_recipes() -> None:
    """明确接管无生成入口的三种合成，保留配方 ID、数量及糖与空瓶。"""
    extra = {
        "tomato_hotpot_base": [{"item": "minecraft:sugar"}],
        "orange_drink": [{"item": "minecraft:glass_bottle"}, {"item": "minecraft:sugar"}],
        "plant_protein_drink": [{"item": "minecraft:glass_bottle"}, {"item": "minecraft:sugar"}],
    }
    for output, crop in (("tomato_hotpot_base", "tomato"), ("orange_drink", "orange"), ("plant_protein_drink", "soybean")):
        tail = extra[output]
        ingredients = tail[:-1] + [ingredient(crop)] * 3 + tail[-1:]
        write_json(DATA_ROOT / f"{MODID}/recipe/{output}.json", {
            "type": "minecraft:crafting_shapeless", "category": "misc", "ingredients": ingredients,
            "result": {"id": f"{MODID}:{output}", "count": 1}})


if __name__ == "__main__":
    generate()
    previously_handwritten_recipes()
