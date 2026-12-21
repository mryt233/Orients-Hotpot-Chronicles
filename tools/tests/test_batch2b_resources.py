"""批 2B 的录音、模型布局与兼容资源回归。作者：mryt233"""
import json
from pathlib import Path
import re
import struct
import subprocess
import sys
import tempfile
import unittest

from PIL import Image

MOD = Path(__file__).resolve().parents[2]
TOOLS = MOD / "tools"
sys.path.insert(0, str(TOOLS))
from gen_sauce_station import BODIES, LAYOUTS, SURFACES, station_id
from gen_hotpot_sounds import EVENT_TRACKS, PUBLIC_PROVENANCE, sound_index

RES = MOD / "common/src/main/resources"
NS = "orients_hotpot_chronicles"
ASSETS = RES / "assets" / NS
DATA = RES / "data" / NS


def read(path):
    return json.loads(path.read_bytes())


class Batch2BResourcesTest(unittest.TestCase):
    def test_only_two_custom_events_are_registered(self):
        # mryt233 改：单独检查事件与原有两组音轨，不能把引用原版的别名计为新录音。
        sounds = sound_index()
        java = (MOD / "common/src/main/java/cn/blockforge/generated/orientshotpotchronicles/hotpot/HotPotSounds.java").read_text(encoding="utf-8")
        ids = re.findall(r'= (?:sound|cue)\("([a-z_]+)"', java)
        self.assertCountEqual(ids, sounds.keys())
        self.assertEqual(set(sounds), {"board_pound", "cup_cheers"})

    def test_two_recorded_events_three_mono_tracks_and_all_subtitles(self):
        index = read(ASSETS / "sounds.json")
        self.assertEqual(index, sound_index())
        sounds = {key: index[key] for key in EVENT_TRACKS}
        english = read(ASSETS / "lang/en_us.json")
        chinese = read(ASSETS / "lang/zh_cn.json")
        # mryt233 改：干净检出的测试只读取公开游戏音轨和来源记录。
        provenance = read(PUBLIC_PROVENANCE)
        self.assertEqual(set(provenance), {"license_policy", "audio_format", "ingame_sfx"})
        traces = {x["event_suggested"]: x for x in provenance["ingame_sfx"]}
        self.assertEqual(set(traces), set(sounds))
        tracks = set()
        for name, event in sounds.items():
            key = f"subtitles.{NS}.{name}"
            self.assertEqual(event["subtitle"], key)
            self.assertNotEqual(chinese[key], english[key])
            self.assertEqual(event["sounds"], [f"{NS}:{s}" for s in EVENT_TRACKS[name]])
            self.assertEqual(traces[name]["files"], [f"sfx_ingame/{s}.ogg" for s in EVENT_TRACKS[name]])
            tracks.update(EVENT_TRACKS[name])
        # mryt233 改：只允许试听定稿的三个文件与两个精确的杯声散列。
        from hashlib import sha256
        self.assertEqual(len(tracks), 3)
        self.assertEqual(set(sounds), {"board_pound", "cup_cheers"})
        self.assertEqual({p.stem for p in (ASSETS / "sounds").glob("*.ogg")}, tracks)
        cheers_sha = ["c9f9539852ab37398bdc1413db8a3804dba04d4bd74a0ee3eb223d7aacad971f",
                      "483194a463b52c8a445ec8e12d9c1e15e6d4fc9ac0df4914c7bfd5eb2a0e1c9d"]
        for i, digest in enumerate(cheers_sha, 1):
            self.assertEqual(sha256((ASSETS / f"sounds/cup_cheers_{i}.ogg").read_bytes()).hexdigest(), digest)
            self.assertEqual(traces["cup_cheers"]["sources"][i-1]["sha256"], digest)
        for name in tracks:
            path = ASSETS / f"sounds/{name}.ogg"
            data = path.read_bytes()
            self.assertTrue(data.startswith(b"OggS"), path)
            offset = data.index(b"\x01vorbis")
            self.assertEqual(struct.unpack_from("<BI", data, offset + 11), (1, 44100), path)
        source_info = [source for group in traces.values() for source in group["sources"]]
        self.assertTrue(all(s["license"] == "CC0 1.0 Universal" for s in source_info))
        subtitles = {s["subtitle"] for s in index.values() if "subtitle" in s}
        self.assertEqual(len(subtitles), 2)
        for lang in (ASSETS / "lang").glob("*.json"):
            values = read(lang)
            self.assertEqual({key for key in values if key.startswith(f"subtitles.{NS}.")}, subtitles, lang.stem)
            self.assertTrue(all(values.get(key) for key in subtitles), lang.stem)

    def test_twenty_four_distinct_blocks_recipes_drops_and_mining(self):
        axe = read(RES / "data/minecraft/tags/block/mineable/axe.json")["values"]
        pickaxe = read(RES / "data/minecraft/tags/block/mineable/pickaxe.json")["values"]
        seen = set()
        for body in BODIES:
            for style in LAYOUTS:
                name = station_id(body, style)
                id_ = f"{NS}:{name}"
                seen.add(id_)
                block = read(ASSETS / f"blockstates/{name}.json")["variants"]
                self.assertEqual([block[f"facing={d}"].get("y", 0) for d in ("north", "east", "south", "west")],
                                 [0, 90, 180, 270])
                self.assertTrue(all(v["model"] == f"{NS}:block/{name}_empty" for v in block.values()))
                recipe = read(DATA / f"recipe/{name}.json")
                self.assertEqual(recipe["type"], "minecraft:crafting_shaped")
                self.assertEqual(recipe["result"], {"id": id_, "count": 1})
                if style == "open":
                    expected = "iron_bars" if body == "iron" else f"{body}_fence"
                    self.assertEqual(recipe["key"]["F"]["item"], f"minecraft:{expected}")
                    self.assertEqual(recipe["pattern"], ["BBB", "PPP", "F F"])
                else:
                    self.assertEqual(recipe["pattern"], ["  B", " BP", "BPP"])
                drops = read(DATA / f"loot_table/blocks/{name}.json")
                self.assertEqual(drops["pools"][0]["entries"][0]["name"], id_)
                self.assertEqual((pickaxe if body == "iron" else axe).count(id_), 1)
                self.assertNotIn(id_, axe if body == "iron" else pickaxe)
                model = read(ASSETS / f"models/block/{name}.json")
                material = "iron_block" if body == "iron" else f"{body}_planks"
                self.assertEqual(model["textures"]["side"], f"minecraft:block/{material}")
                self.assertEqual(model["textures"]["vertical"], f"minecraft:block/{material}")
                self.assertEqual(model["textures"]["stone"], "minecraft:block/polished_deepslate")
                self.assertTrue(model["textures"]["porcelain"].endswith(":block/sauce_porcelain_outer"))
        self.assertEqual(len(seen), 24)
        self.assertIn(NS + ":sauce_station_top", axe)
        self.assertIn(NS + ":sauce_station_top", pickaxe)

    def test_model_layers_and_runtime_agree_and_do_not_intersect_shelves(self):
        geometry = read(ASSETS / "geometry/sauce_stations.json")
        for style, tops in [("cabinet", [11.0, 14.5, 18.0]), ("open", [10.3, 13.6, 16.9])]:
            prefix = "open_" if style == "open" else ""
            folder = ASSETS / "models/block/template"
            empty = read(folder / f"{prefix}sauce_station_empty.json")["elements"]
            full = read(folder / f"{prefix}sauce_station_full.json")["elements"]
            self.assertEqual(geometry[style]["tiers"], tops)
            # mryt233 改：限制台身盒数，不能靠封死镂空追求更小的数字。
            self.assertLessEqual(len(geometry[style]["body"]), {"cabinet": 14, "open": 15}[style])
            self.assertEqual(full[:len(empty)], empty)
            # mryt233 改：竖向部件保持原版 1:1 横纹 UV，禁止未换宽高的 rotation:90 压扁拉伸。
            vertical_sides = [(e, s, f) for e in empty for s, f in e["faces"].items()
                              if f["texture"] == "#vertical" and s not in {"up", "down"}]
            self.assertTrue(vertical_sides)
            for e, s, f in vertical_sides:
                self.assertNotIn("rotation", f)
                u0, v0, u1, v1 = f["uv"]
                span = e["to"][0] - e["from"][0] if s in {"north", "south"} else e["to"][2] - e["from"][2]
                self.assertAlmostEqual(u1 - u0, span, places=5)
                self.assertAlmostEqual(v1 - v0, e["to"][1] - e["from"][1], places=5)
            for e in full:
                self.assertFalse(e["from"][1] < 16 < e["to"][1])
                self.assertTrue(all(all(0 <= uv <= 16 for uv in f["uv"]) for f in e["faces"].values()))
            for i, b in enumerate(geometry[style]["bowls"]):
                x0, z0, x1, z1 = b["inner"]
                match = [e for e in full[len(empty):] if e["faces"]["up"]["texture"] == f"#s{i}"]
                expected = b["garnish"] if i in (7, 8) else [b["surface"]]
                self.assertEqual(len(match), len(expected))
                for e, (y, u0, v0, u1, v1, turns) in zip(match, expected):
                    self.assertEqual(e["to"], [x1, y, z1])
                    self.assertEqual(e["from"][::2], [x0, z0])
                    self.assertEqual(e["faces"]["up"]["uv"], [u0, v0, u1, v1])
                    self.assertEqual(e["faces"]["up"].get("rotation", 0), turns * 90)
                    self.assertLess(b["floor"], y)
                    self.assertLess(y, b["bounds"][4])
                    probe = [(x0+x1)/2, y, (z0+z1)/2]
                    self.assertFalse(any(all(lo < p < hi for lo, p, hi in zip(g["from"], probe, g["to"]))
                                         for g in empty), (style, i, y))
        self.assertEqual(len(SURFACES), 13)
        for sauce in SURFACES:
            with Image.open(ASSETS / f"textures/block/sauce_{sauce}.png") as image:
                self.assertEqual((image.mode, image.size), ("RGBA", (16, 16)))

    # mryt233 改：全架与三层黑板统一左右齐平 0.6..15.4；首层前石后木／铁、UV 交界及可见面和物理盒彼此独立。
    def test_open_first_deck_is_split_visually_but_has_one_body_box(self):
        g = read(ASSETS / "geometry/sauce_stations.json")["open"]
        self.assertEqual(len(g["body"]), 15)
        self.assertEqual([b for b in g["body"] if b[1] == 9.5], [[.6, 9.5, .6, 15.4, 10.3, 15.4]])
        self.assertEqual(g["shelf"], {"x0": 2.4, "z0": 2.4, "floor": 3.3,
                                      "x1": 13.6, "z1": 13.6, "ceiling": 9.5})
        for filled in ("empty", "full"):
            with self.subTest(template=filled):
                elements = read(ASSETS / f"models/block/template/open_sauce_station_{filled}.json")["elements"]
                front, rear = (e for e in elements if e["from"][1] == 9.5 and e["to"][1] == 10.3)
                self.assertEqual((front["from"], front["to"]), ([.6, 9.5, .6], [15.4, 10.3, 5.5]))
                self.assertEqual((rear["from"], rear["to"]), ([.6, 9.5, 5.5], [15.4, 10.3, 15.4]))
                self.assertEqual({f["texture"] for f in front["faces"].values()}, {"#stone"})
                self.assertEqual({f["texture"] for f in rear["faces"].values()}, {"#side"})
                self.assertEqual(set(front["faces"]), {"north", "west", "east", "up"})
                self.assertEqual(set(rear["faces"]), {"south", "west", "east"})
                for side, (a, b) in (("west", (2, 0)), ("east", (0, 2))):
                    self.assertEqual(front["faces"][side]["uv"][a], rear["faces"][side]["uv"][b])
                self.assertFalse(any(e["to"][2] > 5.5 and any(f["texture"] == "#stone" for f in e["faces"].values())
                                     for e in elements if e["from"][1] >= 9.5 and e["to"][1] <= 10.3))
                # 三层主黑板左右外沿全部严格对齐 0.6..15.4。
                for tier_top in (10.3, 13.6, 16.9):
                    main_stone = [e for e in elements if e["to"][1] == tier_top and e["from"][1] < tier_top
                                  and any(f["texture"] == "#stone" for f in e["faces"].values())
                                  and e["from"][2] < 14.8]
                    self.assertEqual(len(main_stone), 1, tier_top)
                    self.assertEqual((main_stone[0]["from"][0], main_stone[0]["to"][0]), (0.6, 15.4), tier_top)

                def horizontal(y, x, z):
                    return [(face, e["faces"][face]["texture"]) for e in elements
                            if e["from"][0] < x < e["to"][0] and e["from"][2] < z < e["to"][2]
                            for face, edge in (("up", "to"), ("down", "from"))
                            if e[edge][1] == y and face in e["faces"]]

                for x, z, expected in ((8, 3, [("down", "#stone")]), (8, 8, [("down", "#side")]),
                                       (8, 1, []), (2.2, 2.2, [])):
                    self.assertEqual(horizontal(9.5, x, z), expected, (x, z))
                for x, z, expected in ((8, 8, []), (1.1, 15.1, []), (8, 15.3, [("up", "#side")])):
                    self.assertEqual(horizontal(10.3, x, z), expected, (x, z))

    def test_open_body_has_no_coincident_faces_and_retains_exposed_back_edges(self):
        axes = {"west": (0, "from"), "east": (0, "to"), "down": (1, "from"), "up": (1, "to"),
                "north": (2, "from"), "south": (2, "to")}
        for state in ("empty", "full"):
            model = read(ASSETS / f"models/block/template/open_sauce_station_{state}.json")
            planes = {}
            for e in model["elements"]:
                for face, f in e["faces"].items():
                    if f["texture"] not in {"#side", "#vertical", "#stone"}:
                        continue
                    axis, edge = axes[face]
                    a, b = (i for i in range(3) if i != axis)
                    x0, y0, x1, y1 = e["from"][a], e["from"][b], e["to"][a], e["to"][b]
                    plane = e[edge][axis]
                    existing = planes.setdefault((axis, plane), [])
                    for u0, v0, u1, v1, _, _ in existing:
                        self.assertFalse(max(u0, x0) < min(u1, x1) and max(v0, y0) < min(v1, y1),
                                         (state, face, plane, e))
                    existing.append((x0, y0, x1, y1, face, f["texture"]))
                    self.assertNotIn("rotation", f)
                    u0, v0, u1, v1 = f["uv"]
                    self.assertTrue(all(0 <= coord <= 16 for coord in f["uv"]))
                    width, height = (y1-y0, x1-x0) if axis == 0 else (x1-x0, y1-y0)
                    self.assertAlmostEqual(u1-u0, width)
                    self.assertAlmostEqual(v1-v0, height)

            def at(axis, plane, x, y):
                return [(face, tex) for x0, y0, x1, y1, face, tex in planes.get((axis, plane), ())
                        if x0 < x < x1 and y0 < y < y1]

            self.assertEqual(at(2, 14.8, 8, 15), [])  # 阶梯和背板的内接面。
            self.assertEqual(at(2, 14.8, 1.1, 17.5), [("north", "#vertical")])
            self.assertEqual(at(2, 15.2, 8, 16.55), [("south", "#stone")])
            self.assertEqual(at(1, 12.9, 8, 8), [])
            self.assertEqual(at(1, 16.2, 8, 15), [])
            self.assertEqual(at(1, 18.4, 1.1, 15.1), [])
            self.assertEqual(at(1, 18.4, 8, 15.1), [("down", "#side")])

    def test_isolated_regeneration_keeps_unrelated_tags_and_stable_manifest(self):
        with tempfile.TemporaryDirectory() as tmp:
            scratch = Path(tmp) / "res"
            tags = scratch / "data/minecraft/tags/block/mineable"
            tags.mkdir(parents=True)
            for tool in ("axe", "pickaxe"):
                (tags / f"{tool}.json").write_text('{"replace": false, "values": ["minecraft:oak_log"]}')
            command = [sys.executable, str(TOOLS / "gen_sauce_station.py"), "--out", str(scratch)]
            subprocess.run(command, cwd=MOD, check=True, capture_output=True)
            manifest_path = scratch.with_name(scratch.name + "-generated_manifest.json")
            before = manifest_path.read_bytes()
            tags_before = {p.name: p.read_bytes() for p in tags.glob("*.json")}
            subprocess.run(command, cwd=MOD, check=True, capture_output=True)
            self.assertEqual(before, manifest_path.read_bytes())
            self.assertEqual(tags_before, {p.name: p.read_bytes() for p in tags.glob("*.json")})
            manifest = read(manifest_path)
            for tool in ("axe", "pickaxe"):
                self.assertEqual(read(tags / f"{tool}.json")["values"][0], "minecraft:oak_log")
                key = f"common/src/main/resources/data/minecraft/tags/block/mineable/{tool}.json"
                self.assertIn("tools/gen_sauce_station.py", manifest["merges"][key]["order"])


if __name__ == "__main__":
    unittest.main()
