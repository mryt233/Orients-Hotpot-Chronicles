"""生成屠夫乐事食材扩展的可选砧板配方。作者：mryt233"""
import json

from gen_butchery_compat import CUTTABLE_MERGE_REASON, CUTTABLE_WRITERS
from pixkit.io import write_json
from pixkit.manifest import declare_merge
from pixkit.paths import MODID, RES


FOODS = "butchersdelightfoods"
DATA = RES / "data" / MODID
TAG = f"#{MODID}:ingredients/butchers_delight_cuts"
# 对照 1.21.1 Food 扩展的切配主产物；砧板只出主产物，不额外掉骨头。
CUTS = {
    "beefribs": ("beef", 10), "beeftenderloin": ("beef", 20), "legcow": ("beef", 5),
    "ham": ("porkchop", 10), "porkloin": ("porkchop", 15), "porkribs": ("porkchop", 10),
    "sheeploin": ("mutton", 20), "sheeprack": ("mutton", 5), "sheepshank": ("mutton", 5),
    "goat_loin": ("mutton", 5), "goatrack": ("mutton", 5), "goat_shank": ("mutton", 5),
    "llama_leg": ("mutton", 5), "llama_loin": ("mutton", 5), "llamma_ribs": ("mutton", 5),
}


def main():
    for path, (output, count) in CUTS.items():
        item = f"{FOODS}:{path}"
        write_json(DATA / f"recipe/compat/butchersdelightfoods/cut_{path}.json", {
            "fabric:load_conditions": [
                {"condition": "fabric:all_mods_loaded", "values": [FOODS]},
                {"condition": "fabric:registry_contains", "registry": "minecraft:item", "values": [item]},
            ],
            "neoforge:conditions": [
                {"type": "neoforge:mod_loaded", "modid": FOODS},
                {"type": "neoforge:item_exists", "item": item},
            ],
            "type": "minecraft:stonecutting",
            "ingredient": {"item": item},
            "result": {"id": f"minecraft:{output}", "count": count},
        })
    write_json(DATA / "tags/item/ingredients/butchers_delight_cuts.json", {
        "replace": False, "values": [{"id": f"{FOODS}:{item}", "required": False} for item in CUTS],
    })
    cuttable = DATA / "tags/item/cuttable.json"
    current = json.loads(cuttable.read_bytes())
    if TAG not in current["values"]:
        current["values"].append(TAG)
    # mryt233 改：无论哪组兼容后运行，清单保留完整的三个写入入口。
    declare_merge(cuttable, CUTTABLE_WRITERS, CUTTABLE_MERGE_REASON)
    write_json(cuttable, current)


if __name__ == "__main__":
    main()
