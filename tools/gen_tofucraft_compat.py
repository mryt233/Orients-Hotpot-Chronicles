"""生成豆腐工艺的可选替代合成；不覆盖上游配方。作者：mryt233"""
from pixkit.io import write_json
from pixkit.paths import MODID, RES

MOD = "tofucraft"


def item(item_id):
    return {"item": item_id}


def recipe(output, ingredients, *external_inputs):
    result = f"{MOD}:{output}"
    external = [result, *external_inputs]
    return {
        "fabric:load_conditions": [
            {"condition": "fabric:all_mods_loaded", "values": [MOD]},
            {"condition": "fabric:registry_contains", "registry": "minecraft:item", "values": external},
        ],
        "neoforge:conditions": [
            {"type": "neoforge:mod_loaded", "modid": MOD},
            *({"type": "neoforge:item_exists", "item": key} for key in external),
        ],
        "type": "minecraft:crafting_shapeless",
        "category": "misc",
        "ingredients": ingredients,
        "result": {"id": result, "count": 1},
    }


def main():
    target = RES / "data" / MODID / "recipe" / "compat" / MOD
    rice = f"{MOD}:onigiri"
    bowl = f"{MOD}:ceramic_bowl"
    write_json(target / "ricetofu.json", recipe("ricetofu", [
        item(rice), [item(f"{MODID}:cold_tofu"), item(f"{MODID}:hot_tofu")], item(bowl),
    ], rice, bowl))
    # 豆浆桶的物品定义已经声明合成后退空桶，不扩大共用豆浆或牛奶标签。
    write_json(target / "soymilk_apple.json", recipe("soymilk_apple", [
        item(f"{MODID}:soymilk_bucket"), item("minecraft:glass_bottle"), item("minecraft:apple"),
    ]))


if __name__ == "__main__":
    main()
