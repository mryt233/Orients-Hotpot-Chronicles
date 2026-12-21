"""生成 1.21.1 双端条件切配、砧板演进模型、桌面菜品和双向炉灶标签。作者：mryt233"""
from pixkit.io import write_json
from pixkit.paths import MODID, RES

DATA = RES / "data"
FD = "farmersdelight"
COOKERY = "kaleidoscope_cookery"

# mryt233 改：两端单格菜品的并集。跨格菜品各部分支撑可能不同，不做单格平移。
TABLE_DISHES = (
    "apple_platter", "bamboo_tube_rice", "baozi_plate", "berry_platter", "blaze_lamb_chop",
    "braised_fish", "brown_mushroom_pot_soup", "buddha_jumps_over_the_wall", "candied_potato",
    "chorus_fried_egg", "chorus_fruit_platter", "cold_style_sashimi", "crimson_fungus_pot_soup",
    "crystal_lamb_chop", "dark_cuisine", "desert_style_sashimi", "dongpo_pork", "dough_drop_soup",
    "end_style_sashimi", "fondant_pie", "fondant_spider_eye", "four_joy_meatball_soup",
    "fried_caterpillar", "fried_spring_roll", "frost_lamb_chop", "golden_salad",
    "nether_style_sashimi", "numbing_spicy_chicken", "pan_seared_knight_steak", "qingtuan_plate",
    "red_mushroom_pot_soup", "shengjian_mantou_plate", "slime_ball_meal", "spicy_blood_stew",
    "spicy_chicken", "spicy_rabbit_head", "stargazy_pie", "sticky_candy_plate",
    "sticky_rice_cake_plate", "stuffed_tiger_skin_pepper", "suspicious_stir_fry",
    "sweet_and_sour_ender_pearls", "tomato_platter", "tundra_style_sashimi",
    "warped_fungus_pot_soup", "watermelon_platter", "yakitori", "zongzi_plate",
)


def table_dishes():
    root = DATA / MODID / "tags/block"
    write_json(root / "cookery_dishes.json", {"replace": False, "values": [
        {"id": f"{COOKERY}:{dish}", "required": False} for dish in TABLE_DISHES
    ]})

CUTS = (
    ("cold_tofu", "cold_tofu_cube", 3, 1),
    ("hot_tofu", "hot_tofu_cube", 3, 1),
    ("lotus_root", "lotus_root_slice", 3, 3),
    ("chili_pepper", "millet_chili", 2, 1),
    ("shrimp", "peeled_shrimp", 1, 1),
    ("crab", "crab_meat", 1, 1),
    ("filefish", "peeled_filefish", 1, 1),  # mryt233 改：去头剥皮只接受生整鱼。
    ("zhe_er_gen", "zhe_er_gen_slice", 3, 1),
    ("beef_loin", "beef_loin_slice", 3, 1),
    ("ham_sausage", "ham_sausage_slice", 3, 1),
    ("raw_squid", "squid_roll", 3, 1),
    ("chicken_feet", "boneless_chicken_feet", 1, 1),
)


def conditions(mod):
    # 各加载器只读取各自字段；缺少序列化器时必须在配方解析前短路。
    return {
        "fabric:load_conditions": [{"condition": "fabric:all_mods_loaded", "values": [mod]}],
        "neoforge:conditions": [{"type": "neoforge:mod_loaded", "modid": mod}],
    }


def tags():
    table_dishes()
    write_json(DATA / MODID / "tags/block/heat_sources.json", {"replace": False, "values": [
        "minecraft:campfire", "minecraft:soul_campfire",
        {"id": f"#{FD}:heat_sources", "required": False},
        {"id": f"{FD}:stove", "required": False},
        {"id": f"{COOKERY}:stove", "required": False},
    ]})
    write_json(DATA / MODID / "tags/block/external_cookware.json", {"replace": False, "values": [
        {"id": v, "required": False} for v in (
            f"{FD}:cooking_pot", f"{FD}:skillet", f"{COOKERY}:pot", f"{COOKERY}:stockpot")
    ]})
    stove_tops = [f"{MODID}:{block}" for block in ("brick_stove", "tall_brick_stove_top")]
    write_json(DATA / FD / "tags/block/heat_sources.json", {
        "replace": False, "values": [stove_tops[0], f"{MODID}:tall_brick_stove", stove_tops[1]],
    })
    # mryt233 改：厨锅在非原生炉面使用自己的托架模型；这里不把高灶下半截当成可摆放面。
    write_json(DATA / FD / "tags/block/tray_heat_sources.json", {"replace": False, "values": stove_tops})
    for mod, name in ((FD, "tools/knives"), (COOKERY, "kitchen_knife")):
        write_json(DATA / mod / f"tags/item/{name}.json", {
            "replace": False, "values": [f"{MODID}:iron_kitchen_knife"],
        })


def chopping_model(raw, output, count, stage):
    """mryt233 改：用现有食材贴图平铺到砧板上，从原料逐刀变成成品。"""
    item = raw if stage == 0 else output
    shown = 1 if stage == 0 else min(stage, count)
    size = 8 if stage == 0 else (5 if count > 1 else 7)
    elements = []
    for index in range(shown):
        x = 8 + (index - (shown - 1) / 2) * 3.5
        z = 8 + (1 - index % 2) * 1.5 if shown > 1 else 8
        # 原生渲染器已抬高 2 px；只把食材画在板面上，不重复抬高或挡住砧板。
        y = 0.15 + index * 0.05
        elements.append({
            "from": [x - size / 2, y, z - size / 2],
            "to": [x + size / 2, y, z + size / 2],
            "faces": {"up": {"uv": [0, 0, 16, 16], "texture": "#food"}},
        })
    return {
        "ambientocclusion": False,
        "textures": {"food": f"{MODID}:item/{item}", "particle": "#food"},
        "elements": elements,
    }


def recipes():
    root = DATA / MODID / "recipe/compat"
    models = RES / "assets" / COOKERY / "models/chopping_board" / MODID
    for raw, output, count, cuts in CUTS:
        # mryt233 改：两个外部砧板和原生切虾共用精确的生虾聚合标签。
        source = {"tag": f"{MODID}:ingredients/{raw}"} if raw in ("shrimp", "crab") else {"item": f"{MODID}:{raw}"}
        result = {"id": f"{MODID}:{output}", "count": count}
        write_json(root / FD / f"cutting_{raw}.json", {
            **conditions(FD), "type": f"{FD}:cutting", "ingredients": [source],
            "tool": {"tag": f"{FD}:tools/knives"}, "result": [{"item": result}],
        })
        # Fabric 的厨艺此字段是物品栈，NeoForge 可读栈或列表。两端用单个物品栈。
        # 旧 Fabric 固定使用厨艺命名空间，新 NeoForge 使用 model_id 原值；目录带本模组 ID，不覆盖原生模型。
        write_json(root / COOKERY / f"chopping_{raw}.json", {
            **conditions(COOKERY), "type": f"{COOKERY}:chopping_board", "ingredient": source,
            "cut_count": cuts, "model_id": f"{COOKERY}:{MODID}/{raw}", "result": result,
        })
        for stage in range(cuts + 1):
            write_json(models / raw / f"{stage}.json", chopping_model(raw, output, count, stage))


if __name__ == "__main__":
    tags()
    recipes()
