"""生成独立模组 Butchery 的可选砧板与刀具标签。作者：mryt233"""
import json

from pixkit.io import write_json
from pixkit.manifest import declare_merge
from pixkit.paths import MODID, RES

MOD = "butchery"
CUTTABLE_WRITERS = ["tools/gen_cutting.py", "tools/gen_butchers_delight_compat.py", "tools/gen_butchery_compat.py"]
CUTTABLE_MERGE_REASON = "保留原砧板食材，以及屠夫乐事与独立 Butchery 两套可选食材。"
KNIFE_TAG = {"id": f"#{MODID}:ingredients/butchery_knives", "required": False}
# 5.3.1 的三份精确肉类标签。其他肉类保留其烟熏、营火与备菜架食物规则，
# 不把内脏、完整猎物或成品香肠当普通肉块，也不替代对方的灌肠流程。
RAW_CUTS = {
    f"{MOD}:raw_beef_mince": ("raw_rump_steak", "raw_chuck_steak", "raw_sirloin_steak", "raw_ribeye_steak", "raw_tbone_steak"),
    f"{MOD}:raw_lamb_mince": ("raw_lamb_shoulder", "raw_lamb_loin", "raw_lamb_rib", "raw_leg_of_lamb", "raw_lamb_sirloin"),
    f"{MODID}:minced_pork": ("raw_ham", "raw_pork_belly", "raw_pork_loin", "raw_pork_shoulder", "raw_pork_leg"),
}
KNIVES = tuple(f"{material}_{tool}" for material in ("bone", "copper", "iron", "gold", "diamond", "netherite")
               for tool in ("cleaver", "skinning_knife"))


def merge_tag(path, wanted, writers, reason):
    """mryt233 改：仅修正本入口负责的同 ID 项，保留其他条目、顺序和可选性。"""
    tag = json.loads(path.read_bytes())
    target = wanted["id"] if isinstance(wanted, dict) else wanted
    values = []
    found = False
    for entry in tag["values"]:
        if (entry.get("id") if isinstance(entry, dict) else entry) != target:
            values.append(entry)
        elif not found:
            values.append(wanted)
            found = True
    if not found:
        values.append(wanted)
    tag["values"] = values
    declare_merge(path, writers, reason)
    write_json(path, tag)


def generate():
    data = RES / "data" / MODID
    cuts = []
    for result, members in RAW_CUTS.items():
        for path in members:
            raw = f"{MOD}:{path}"
            cuts.append(raw)
            external = [raw] + ([result] if result.startswith(MOD + ":") else [])
            write_json(data / f"recipe/compat/{MOD}/cut_{path}.json", {
                "fabric:load_conditions": [
                    {"condition": "fabric:all_mods_loaded", "values": [MOD]},
                    {"condition": "fabric:registry_contains", "registry": "minecraft:item", "values": external},
                ],
                "neoforge:conditions": [
                    {"type": "neoforge:mod_loaded", "modid": MOD},
                    *({"type": "neoforge:item_exists", "item": id_} for id_ in external),
                ],
                "type": "minecraft:stonecutting",
                "ingredient": {"item": raw},
                "result": {"id": result, "count": 1},
            })
    for tag, values in (("butchery_cuts", cuts), ("butchery_knives", [f"{MOD}:{knife}" for knife in KNIVES])):
        write_json(data / f"tags/item/ingredients/{tag}.json", {
            "replace": False, "values": [{"id": value, "required": False} for value in sorted(values)],
        })
    tags = data / "tags/item"
    merge_tag(tags / "cuttable.json", f"#{MODID}:ingredients/butchery_cuts", CUTTABLE_WRITERS, CUTTABLE_MERGE_REASON)
    for path, base in (("rack_hangables.json", "gen_phase4_furniture.py"), ("tools/knives.json", "gen_ingredient_tags.py")):
        merge_tag(tags / path, KNIFE_TAG, [f"tools/{base}", "tools/gen_butchery_compat.py"],
                  "保留原有刀具，独立追加 Butchery 剁刀与剥皮刀的可选标签。")


if __name__ == "__main__":
    generate()
