"""核对 Butchery 的可选切配、刀具注册防护和架位标签。作者：mryt233"""
import hashlib
import json
from pathlib import Path
import subprocess
import sys
import tempfile
import unittest

NS = "orients_hotpot_chronicles"
DATA = Path(__file__).resolve().parents[2] / "common/src/main/resources/data" / NS


def read(path):
    return json.loads((DATA / path).read_text(encoding="utf-8"))


class ButcheryCompatTest(unittest.TestCase):
    def test_cut_only_verified_common_raw_cuts_one_to_one(self):
        groups = {
            "butchery:raw_beef_mince": "raw_rump_steak raw_chuck_steak raw_sirloin_steak raw_ribeye_steak raw_tbone_steak",
            "butchery:raw_lamb_mince": "raw_lamb_shoulder raw_lamb_loin raw_lamb_rib raw_leg_of_lamb raw_lamb_sirloin",
            f"{NS}:minced_pork": "raw_ham raw_pork_belly raw_pork_loin raw_pork_shoulder raw_pork_leg",
        }
        mapped = {f"butchery:{item}": result for result, inputs in groups.items() for item in inputs.split()}
        recipes = DATA / "recipe/compat/butchery"
        self.assertEqual({f"cut_{s.split(':')[1]}" for s in mapped}, {p.stem for p in recipes.glob("*.json")})
        self.assertEqual([{"id": s, "required": False} for s in sorted(mapped)],
                         read("tags/item/ingredients/butchery_cuts.json")["values"])
        for src, dst in mapped.items():
            with self.subTest(src=src):
                recipe = read(f"recipe/compat/butchery/cut_{src.split(':')[1]}.json")
                self.assertEqual(recipe["type"], "minecraft:stonecutting")
                self.assertEqual(recipe["ingredient"], {"item": src})
                self.assertEqual(recipe["result"], {"id": dst, "count": 1})
                required = [src] + ([dst] if dst.startswith("butchery:") else [])
                self.assertEqual(recipe["fabric:load_conditions"], [
                    {"condition": "fabric:all_mods_loaded", "values": ["butchery"]},
                    {"condition": "fabric:registry_contains", "registry": "minecraft:item", "values": required},
                ])
                self.assertEqual(recipe["neoforge:conditions"], [
                    {"type": "neoforge:mod_loaded", "modid": "butchery"},
                    *({"type": "neoforge:item_exists", "item": item} for item in required),
                ])
        values = read("tags/item/cuttable.json")["values"]
        self.assertIn(f"#{NS}:ingredients/butchery_cuts", values)
        self.assertIn(f"#{NS}:ingredients/butchers_delight_cuts", values)

    def test_only_butchery_cleavers_and_skinning_knives_are_added(self):
        material = ("bone", "copper", "iron", "gold", "diamond", "netherite")
        values = read("tags/item/ingredients/butchery_knives.json")["values"]
        self.assertEqual({f"butchery:{m}_{t}" for m in material for t in ("cleaver", "skinning_knife")}, {v["id"] for v in values})
        self.assertTrue(all(v["required"] is False for v in values))
        for location in ("tools/knives", "rack_hangables"):
            self.assertIn({"id": f"#{NS}:ingredients/butchery_knives", "required": False},
                          read(f"tags/item/{location}.json")["values"])

    def test_parent_generators_and_both_compat_passes_are_repeatable(self):
        mod = DATA.parents[5]
        parents = {
            "cuttable.json": ("gen_cutting.py", "--tags-only"),
            "rack_hangables.json": ("gen_phase4_furniture.py", "--hangables-only"),
            "tools/knives.json": ("gen_ingredient_tags.py",),
        }
        compat = ("gen_butchers_delight_compat.py", "gen_butchery_compat.py")
        with tempfile.TemporaryDirectory() as tmp:
            out = Path(tmp) / "resources"
            out.mkdir()  # 真正从空资源根生成，不复制当前已经完整的标签。
            tags = out / "data" / NS / "tags/item"

            def run(script, *args):
                subprocess.run([sys.executable, str(mod / "tools" / script), *args, "--out", str(out)],
                               cwd=mod, check=True, capture_output=True)

            def snapshot():
                return {name: (tags / name).read_bytes() for name in parents}

            for script in parents.values():
                run(*script)
            for script in compat:
                run(script)
            stable = snapshot()
            for script in parents.values():
                run(*script)
            for script in reversed(compat):
                run(script)
            self.assertEqual(stable, snapshot())

            manifest = json.loads((out.parent / "resources-generated_manifest.json").read_bytes())
            values = {name: json.loads(content)["values"] for name, content in stable.items()}
            for name, content in stable.items():
                with self.subTest(tag=name):
                    key = f"common/src/main/resources/data/{NS}/tags/item/{name}"
                    entry = manifest["merges"][key]
                    writers = [parents[name][0], *compat] if name == "cuttable.json" else [parents[name][0], compat[1]]
                    self.assertEqual(["tools/" + writer for writer in writers], entry["order"])
                    self.assertEqual(hashlib.sha256(content).hexdigest(), entry["sha256"])
                    ids = [value["id"] if isinstance(value, dict) else value for value in values[name]]
                    self.assertEqual(len(ids), len(set(ids)))
            self.assertIn(f"#{NS}:ingredients/butchers_delight_cuts", values["cuttable.json"])
            self.assertIn(f"#{NS}:ingredients/butchery_cuts", values["cuttable.json"])
            self.assertIn({"id": "butchersdelight:cleaver", "required": False}, values["rack_hangables.json"])
            self.assertIn({"id": "#c:tools/knife", "required": False}, values["tools/knives.json"])
            self.assertIn({"id": "#c:tools/knives", "required": False}, values["tools/knives.json"])
            for name in ("rack_hangables.json", "tools/knives.json"):
                self.assertIn({"id": f"#{NS}:ingredients/butchery_knives", "required": False}, values[name])

            # 模拟之前的手写条目及串跑误加的重复项；只规范自身条目，不吞其他兼容项。
            sentinel = {"id": "other:knife", "required": False}
            for name, content in stable.items():
                tag = json.loads(content)
                tag["values"].extend([sentinel, next(value for value in tag["values"] if "ingredients/butchery_" in str(value))])
                (tags / name).write_text(json.dumps(tag), encoding="utf-8")
            run(compat[1])
            merged = snapshot()
            run(compat[1])
            self.assertEqual(merged, snapshot())
            for name in parents:
                self.assertEqual([*values[name], sentinel], json.loads(merged[name])["values"])
