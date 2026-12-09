"""作者：mryt233；mryt233 改（2026-11-11）：锅专用煮法、捣制及禁止下锅标签。"""
import json
from ingredient_tags import GROUPS, ingredient, tag_ref
from pixkit.paths import DATA, MODID


def own(name):
    return f"{MODID}:{name}"


def write(path, data):
    path.parent.mkdir(parents=True, exist_ok=True)
    data = {"_说明": "作者：mryt233", **data}
    path.write_text(json.dumps(data, ensure_ascii=False, indent=2) + "\n", encoding="utf-8", newline="\n")


def generate():
    boiling = {
        "kelp": ("minecraft:kelp", "cooked_kelp", {}),
        "cold_tofu": (own("cold_tofu"), "hot_tofu", {
            "cook_ticks": 200, "overcook_result": {"id": own("hot_tofu_cube")}, "overcook_ticks": 600}),
        "crispy_pork": (own("crispy_pork"), "boiled_crispy_pork", {}),
        "zhe_er_gen_slice": (own("zhe_er_gen_slice"), "cooked_zhe_er_gen_slice", {}),
    }
    for name, (raw, result, extra) in boiling.items():
        write(DATA / f"recipe/pot_boiling/{name}.json", {
            "type": own("pot_boiling"), "ingredient": {"item": raw}, "result": {"id": own(result)}, **extra})
    pounding = [
        ("beef", "minecraft:beef", "beef_meatball", 3, 1),
        ("porkchop", "minecraft:porkchop", "pork_meatball", 3, 3),
        ("mutton", "minecraft:mutton", "mutton_meatball", 3, 5),
        ("cod", "minecraft:cod", "fish_ball", 3, 7),
        ("salmon", "minecraft:salmon", "fish_ball", 3, 7),
        ("garlic", own("garlic"), "garlic_paste", 2, None),
        ("peeled_shrimp", own("peeled_shrimp"), "shrimp_paste", 1, None),
        ("peanut", own("peanut"), "crushed_peanuts", 2, None),
        ("zhe_er_gen", own("zhe_er_gen"), "minced_zhe_er_gen", 2, None),
    ]
    for name, raw, result, count, model in pounding:
        if model is None:
            stages = {"stage2": {"id": own(result)}}
        else:
            stages = {"stage1": {"id": own("pounded_meat"), "components": {"minecraft:custom_model_data": model}},
                      "stage2": {"id": own("pounded_meat"), "components": {"minecraft:custom_model_data": model + 1}}}
        key = raw.removeprefix(MODID + ":")
        source = ingredient(key) if raw != key and key in GROUPS else {"item": raw}
        if name == "peeled_shrimp":
            source = {"tag": own("ingredients/peeled_shrimp")}
        write(DATA / f"recipe/pounding/{name}.json", {
            "type": own("pounding"), "ingredient": source,
            "result": {"id": own(result), "count": count}, **stages})
    # mryt233 改：保留鳕鱼、鲑鱼各自的精确原配方；外部兼容采用加载器实际支持的差集。
    # 两个加载器只读各自的条件键，双向屏蔽不认识的序列化器。
    neo = {"type": "neoforge:mod_loaded", "modid": "neoforge"}
    for target, fabric_mod, gate in (("fabric", "fabric-api", {"type": "neoforge:not", "value": neo}),
                                     ("neoforge", "neoforge", neo)):
        write(DATA / f"recipe/pounding/zz_public_raw_fish_{target}.json", {
            "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": [fabric_mod]}],
            "neoforge:conditions": [gate], "type": own("pounding"),
            "ingredient": {("fabric:type" if target == "fabric" else "type"): f"{target}:difference",
                           "base": {"tag": own("ingredients/pounding_raw_fish")},
                           "subtracted": {"tag": own("ingredients/not_pounding_raw_fish")}},
            "result": {"id": own("fish_ball"), "count": 3},
            **{f"stage{i - 6}": {"id": own("pounded_meat"), "components": {"minecraft:custom_model_data": i}} for i in (7, 8)},
        })
    write(DATA / "recipe/zhe_er_gen_slice_from_stonecutting.json", {
        "type": "minecraft:stonecutting", "ingredient": ingredient("zhe_er_gen"),
        "result": {"id": own("zhe_er_gen_slice"), "count": 3}})
    write(DATA / "tags/item/not_pot_ingredient.json", {"replace": False, "values": [
        own(name) for name in ("bamboo_chopsticks", "millet_chili", "oyster_sauce",
            "sesame_paste", "crushed_peanuts", "raw_squid", "egg_fried_rice", "minced_zhe_er_gen")
    ] + [tag_ref(name) for name in ("chili_pepper", "peanut", "lotus_root", "zhe_er_gen")] + ["#" + own("cloth_aprons")]})


if __name__ == "__main__":
    generate()
