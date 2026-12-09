"""批 4A 守卫正反测：所有违规样本均在内存或临时目录。作者：mryt233"""
import contextlib
from hashlib import sha256
import io
import json
from pathlib import Path
import shutil
import sys
from tempfile import TemporaryDirectory
import unittest
from unittest.mock import patch

from PIL import Image

TOOLS = Path(__file__).resolve().parents[1]
ROOT = TOOLS.parent
sys.path.insert(0, str(TOOLS))
import check_architecture
import check_models as model
import check_textures
from pixkit import material_contracts as mat, source_guards as src


def face(lo, hi, direction="up", uv=(0, 0, 4, 4), **other):
    texture = {"texture": "#base"}
    if uv is not None:
        texture["uv"] = list(uv)
    return {"from": lo, "to": hi, "faces": {direction: texture}, **other}


def issue_names(elements):
    return {json.loads(sig)[0] for sig in model.mesh_issues(elements)[0]}


class ModelGuardTest(unittest.TestCase):
    def test_accepted_world_has_no_new_issues(self):
        counts, problems = model.check()
        self.assertEqual(problems, [])
        self.assertGreaterEqual(counts[1], 72)
        self.assertGreater(counts[2], 0)

    def test_overlap_counts_area_not_edge_or_depth_difference(self):
        front = face([0, 5, 0], [4, 5, 4])
        touching = face([4, 5, 0], [8, 5, 4])
        distinct = face([1, 5.002, 1], [5, 5.002, 5])
        crossing = face([1, 5, 1], [5, 5, 5])
        self.assertEqual(issue_names([front, touching, distinct]), set())
        self.assertEqual(issue_names([front, crossing]), {"同向共面"})
        self.assertFalse(model.mesh_issues([front])[2])  # 单面薄片不是坏体盒。

    def test_rotation_and_opposite_contacts_have_separate_classifications(self):
        rot = {"origin": [8, 8, 8], "axis": "y", "angle": 45, "rescale": True}
        a = face([1, 5, 1], [5, 5, 5], rotation=rot)
        b = face([2, 5, 1], [6, 5, 5], "down", rotation=rot)
        self.assertEqual(issue_names([a, b]), set())
        self.assertEqual(sum(model.mesh_issues([a, b])[1].values()), 1)
        b["faces"] = {"up": {"texture": "#base", "uv": [0, 0, 4, 4]}}
        self.assertEqual(issue_names([a, b]), {"同向共面"})

    def test_geometry_and_uv_degeneracy_and_implicit_overflow(self):
        self.assertIn("零面积面", issue_names([face([1, 5, 1], [1, 5, 4])]))
        self.assertIn("零面积UV", issue_names([face([0, 5, 0], [4, 5, 4], uv=(3, 2, 3, 6))]))
        self.assertIn("UV越界", issue_names([face([15, 5, 0], [19, 5, 4], uv=None)]))
        self.assertIn("UV越界", issue_names([face([0, 5, 0], [4, 5, 4], uv=(0, -1, 4, 4))]))
        self.assertEqual(issue_names([face([0, 5, 0], [4, 5, 4], uv=(4, 4, 0, 0))]), set())
        self.assertTrue(model.mesh_issues([face([4, 5, 0], [0, 5, 4])])[2])

    def test_old_warning_budget_exactly_matches_issue_location_and_multiplicity(self):
        a = face([0, 5, 0], [4, 5, 4], uv=(0, -1, 4, 4))
        b = face([1, 5, 1], [5, 5, 5], uv=(0, -1, 4, 4))
        previous = model.mesh_issues([a])[0]
        groups = {"g": {model.fingerprint(k): count for k, count in previous.items()}}
        paths = {"model": "g"}
        self.assertEqual(list(model.new_issues({"model": previous}, paths, groups)), [])
        self.assertEqual(list(model.new_issues({"model": {}}, paths, groups)), [])
        for path, elems in (("model", [b]), ("moved_model", [a]), ("model", [a, a])):
            with self.subTest(path=path, elems=elems):
                issues, _, _ = model.mesh_issues(elems)
                self.assertTrue(list(model.new_issues({path: issues}, paths, groups)))

    def test_parent_chain_geometry_and_missing_empty_or_cyclic_overrides(self):
        with TemporaryDirectory() as temp:
            root = Path(temp)
            folder = root / f"common/src/main/resources/assets/{model.NS}/models/block"
            folder.mkdir(parents=True)
            key = model.NS + ":block/pot"
            parent = folder / "pot.json"
            parent.write_text(json.dumps({"elements": [face([0, 1, 0], [4, 1, 4])]}))
            child = folder / "rendition.json"
            child.write_text(json.dumps({"parent": key, "elements": [face([0, 1, 0], [4, 1, 4], uv=(0, 0, 20, 4))]}))
            _, problems, hard, _, _ = model.audit(root, {key})
            self.assertFalse(problems)
            self.assertTrue(hard[child.relative_to(root).as_posix()])
            child.write_text(json.dumps({"parent": key, "elements": []}))
            self.assertTrue(any("空网格" in p for p in model.audit(root, {key})[1]))
            for other, kind in (("rendition", "循环"), ("missing", "缺本模组")):
                parent.write_text(json.dumps({"parent": f"{model.NS}:block/{other}"}))
                self.assertTrue(any(kind in p for p in model.audit(root, {key})[1]))

    def test_collision_sources_and_uses_cannot_become_render_mesh(self):
        frozen = json.loads(model.BASELINE.read_bytes())
        with TemporaryDirectory() as temp:
            root = Path(temp)
            for rel in frozen["collision_sources"]:
                target = root / rel
                target.parent.mkdir(parents=True, exist_ok=True)
                shutil.copyfile(ROOT / rel, target)
                self.assertEqual(model.structural_hash(target), frozen["collision_sources"][rel])
                if target.suffix == ".json":
                    value = json.loads(target.read_bytes())
                    value["open"]["body"][0][0] += .05
                    target.write_text(json.dumps(value))
                else:
                    original = target.read_text(encoding="utf-8")
                    changed = original.replace("{ 1.0, 12.6, 0.0, 15.0, 14.8, 4.5 }", "{ 1.0, 12.6, 0.0, 15.0, 14.8, 0.0 }", 1)
                    self.assertNotEqual(changed, original)
                    target.write_text(changed, encoding="utf-8")
                self.assertNotEqual(model.structural_hash(target), frozen["collision_sources"][rel])
            for name in ("PrepRackBlock", "SauceStationBlock", "SauceStationGeometry"):
                target = root / src.MAIN / f"{name}.java"
                shutil.copyfile(ROOT / src.MAIN / target.name, target)
            self.assertFalse(model.check_collision_routes(root))
            target = root / src.MAIN / "PrepRackBlock.java"
            code = target.read_text(encoding="utf-8")
            target.write_text(code.replace("return PrepRackFrames.get(kind, mountOf(state), state.getValue(FACING));",
                                           "return getShape(state, null, null, CollisionContext.empty());"), encoding="utf-8")
            self.assertIn("frameShape", "\n".join(model.check_collision_routes(root)))

    def test_strict_model_command_reports_error_status(self):
        with patch.object(model, "check", return_value=((2, 1, 0, 0), ["pot.json：同向共面"])), \
                patch.object(sys, "argv", ["check_models.py", "--strict"]), contextlib.redirect_stdout(io.StringIO()) as out:
            self.assertEqual(model.main(), 1)
            self.assertIn("pot.json：同向共面", out.getvalue())


class MaterialGuardTest(unittest.TestCase):
    TEX = check_textures.TEX

    def test_accepted_material_contracts(self):
        matrix = json.loads((TOOLS / "pbr_materials.json").read_bytes())
        self.assertEqual(mat.check_materials(self.TEX, check_textures.MODELS, check_textures.MODID, matrix), [])

    def test_changed_and_missing_hash_pins_fail(self):
        with TemporaryDirectory() as temp:
            root = Path(temp)
            (root / "item").mkdir()
            for file in ("a.png", "b_n.png", "b_s.png"):
                (root / "item" / file).write_bytes(b"accepted")
            digest = sha256(b"accepted").hexdigest()
            self.assertEqual(mat.locked_failures(root, {"a": digest}), [])
            self.assertEqual(mat.retained_failures(root, {"item/b_n.png": digest, "item/b_s.png": digest}), [])
            (root / "item/a.png").write_bytes(b"changed")
            (root / "item/b_n.png").write_bytes(b"incomplete")
            (root / "item/b_s.png").unlink()
            self.assertEqual(mat.locked_failures(root, {"a": digest}), ["item/a"])
            self.assertEqual(mat.retained_failures(root, {"item/b_n.png": digest, "item/b_s.png": digest}), ["item/b_n.png", "item/b_s.png"])

    def test_matte_exact_normal_and_both_specular_alpha_classes(self):
        base = Image.new("RGBA", (2, 1), (70, 70, 70, 255))
        base.putpixel((1, 0), (0, 0, 0, 0))
        normal = Image.new("RGBA", base.size, mat.NEUTRAL)
        spec = Image.new("RGBA", base.size, (48, 5, 18, 255))
        spec.putpixel((1, 0), (0, 0, 0, 255))
        self.assertFalse(mat.matte_failures(base, normal, spec))
        for position, rgba in (((0, 0), (49, 5, 18, 255)), ((0, 0), (48, 6, 18, 255)),
                               ((0, 0), (48, 5, 18, 0)), ((1, 0), (0, 0, 0, 0)), ((1, 0), (0, 1, 0, 255))):
            bad = spec.copy()
            bad.putpixel(position, rgba)
            self.assertIn("_s", " ".join(mat.matte_failures(base, normal, bad)))
        normal.putpixel((1, 0), (128, 128, 252, 255))
        self.assertIn("_n", " ".join(mat.matte_failures(base, normal, spec)))

    def test_missing_pair_and_non_rgba_are_rejected(self):
        with TemporaryDirectory() as temp:
            root = Path(temp)
            for suffix in ("", "_n"):
                Image.new("RGBA", (16, 16)).save(root / f"foo{suffix}.png")
            with self.assertRaises(OSError):
                mat.load_pair(root, "foo")
            Image.new("RGB", (16, 16)).save(root / "foo_s.png")
            with self.assertRaisesRegex(ValueError, "RGBA|有效通道"):
                mat.load_pair(root, "foo")

    def test_liquid_leak_or_missing_even_with_correct_count_is_rejected(self):
        n = Image.new("RGBA", (32, 32), mat.NEUTRAL)
        reference = Image.new("RGBA", (32, 32), (80, 14, 4, 255))
        for f0 in (8, 9):
            s = reference.copy()
            s.paste((140, f0, 110, 255), (16, 0, 22, 6))
            self.assertEqual(mat.liquid_failures(n, s, n, reference, f0), [])
            pixel = s.getpixel((16, 0))
            s.putpixel((16, 0), reference.getpixel((16, 0)))
            s.putpixel((22, 0), pixel)
            self.assertTrue(mat.liquid_failures(n, s, n, reference, f0))

    def test_fire_off_sentinel_and_steady_normals(self):
        base, normal, spec = mat.load_pair(self.TEX, "block/stove_front_lit")
        rule = mat.FIRE["block/stove_front_lit"]
        self.assertFalse(mat.fire_failures(base, normal, spec, rule))
        for x,y in ((0,0), next((x,y) for y in range(spec.height) for x in range(spec.width) if spec.getpixel((x,y))[3] != 255)):
            bad = spec.copy()
            r,g,b,a = spec.getpixel((x,y))
            bad.putpixel((x,y), (r,g,b,254 if a == 255 else 255))
            self.assertIn("哨兵", " ".join(mat.fire_failures(base, normal, bad, rule)))
        normal.putpixel((0, 16), (128,128,251,255))
        self.assertIn("跨帧", " ".join(mat.fire_failures(base, normal, spec, rule)))
        s = Image.new("RGBA", (2, 1), (0, 0, 0, 255))
        self.assertFalse(mat.emission_failures(s))
        s.putpixel((1, 0), (0, 0, 0, 0))
        self.assertTrue(mat.emission_failures(s))

    def test_protected_error_cannot_be_downgraded_by_warning_allowlist(self):
        issue = ("item/test", check_textures.ERR, "locked_base", "定稿指纹不符")
        with patch.object(check_textures, "scan", return_value=[issue]), \
                patch.object(check_textures, "load_allow", return_value={"item/test": {"locked_base": "旧例"}}), \
                contextlib.redirect_stdout(io.StringIO()) as out:
            self.assertEqual(check_textures.main(["--strict"]), 1)
            self.assertIn("定稿指纹不符", out.getvalue())


class SourceGuardTest(unittest.TestCase):
    def test_accepted_source_and_public_credits(self):
        self.assertEqual(src.check_regressions(ROOT), [])
        count, issues = src.check_public_credits(ROOT)
        self.assertGreater(count, 1000)
        self.assertEqual(issues, [])

    def test_isolation_rejects_world_alias_dynamic_delegate_and_missing(self):
        load = (ROOT / src.MAIN / "PrepRackBlock.java").read_text(encoding="utf-8")
        for statement in ("return 0;", "return world.getBlockEntity(pos) == null ? 0 : 1;",
                          "var level = world; return level.getBlockState(pos).getLightEmission();",
                          "return getShape(state, world, pos, CollisionContext.empty()).isEmpty() ? 0 : 1;"):
            changed = load.replace("return 0;", statement, 1)
            self.assertEqual(bool(src.light_contract(changed)), statement != "return 0;")
        self.assertTrue(src.light_contract(load.replace("getLightBlock(", "unusedLightBlock(")))
        self.assertFalse(src.light_contract(load.replace("return 0;", "/* world.getBlockEntity(pos) */ return 0;", 1)))

    def test_methods_must_be_real_enabled_and_junit_recognizable(self):
        name = "protectedCheck"
        clazz = "ExampleTest"
        header = "import org.junit.jupiter.api.Test;\n"
        test = "@Test void protectedCheck() { assertEquals(1, real()); }"
        def untested(header_, c, method):
            return src.java_test_contract(header_ + c + " { " + method + " }", clazz, (name,))
        self.assertFalse(untested(header, f"final class {clazz}", test))
        for bad in (f"/* {test} */", f'private String code = "{test}";', test.removeprefix("@Test "),
                    test.replace("@Test", "@Disabled @Test"), test.replace("assertEquals(1, real());", "/* pretend */")):
            self.assertEqual(untested(header, f"class {clazz}", bad), [name])
        self.assertEqual(untested(header, f"@Disabled class {clazz}", test), [name])
        self.assertEqual(untested("", f"class {clazz}", test), [name])
        self.assertFalse(untested("", f"class {clazz}", test.replace("@Test", "@org.junit.jupiter.api.Test")))
        for method, expected in (("def test_w(self): self.assertTrue(check())", True),
                                 ("def test_w(self): pass", False), ("# def test_w(self): self.assertTrue(check())", False),
                                 ("@unittest.skip('no')\n    def test_w(self): self.assertTrue(check())", False)):
            text = "class Bench(unittest.TestCase):\n    marker = 1\n    " + method + "\n"
            self.assertEqual(src.python_test_contract(text,"test_w"), expected)

    def test_credit_has_only_functional_exceptions_and_checks_untracked_sources(self):
        name = "Clau" + "de"
        model_name = "gpt-" + "image"
        api_name = "Open" + "AI"
        self.assertEqual(list(src.credit_violations(f"作者：{name}\nwritten by {name}\n由 {name} 生成", "tools/new.py")), [1, 2, 3])
        self.assertEqual(list(src.credit_violations(f"模型 ID：{model_name}-1\n兼容 {api_name} API。作者：mryt233", "tools/gen_image.py")), [])
        self.assertEqual(list(src.credit_violations(f"生成记录：用 {api_name} 编写", "tools/TEXTURE_PROMPTS.md")), [1])
        self.assertEqual(list(src.credit_violations(f"作者：{model_name}", "tools/gen_image.py")), [1])
        self.assertEqual(list(src.credit_violations(f"读取 {name} 日志。作者：mryt233", "tools/local.py", True)), [])
        self.assertEqual(list(src.credit_violations(f"\\n作者：{name}", "tools/local.py", True)), [1])
        self.assertEqual(list(src.credit_violations("普通实体 AI。作者：mryt233。作者：第三方原始作者", "common/Mob.java")), [])
        self.assertEqual(list(src.credit_violations("作者：A" + "I", "DEV_LOG.md")), [1])
        with TemporaryDirectory() as temp:
            root = Path(temp)
            path = root / "viewer" / "new.js"
            path.parent.mkdir()
            path.write_text(f"// 作者：{name}", encoding="utf-8")
            self.assertEqual(src.check_public_credits(root), (1, ["viewer/new.js:1：公开文本含不允许的工具名或署名"]))

    def test_architecture_strict_exit_is_nonzero_for_failed_contract(self):
        with patch.object(check_architecture, "check_regressions", return_value=["PrepRackBlock.java：访问世界"]), \
                patch.object(check_architecture, "check_public_credits", return_value=(2, [])), \
                patch.object(sys, "argv", ["check_architecture.py", "--strict"]), contextlib.redirect_stdout(io.StringIO()) as out:
            self.assertEqual(check_architecture.main(), 1)
            self.assertIn("PrepRackBlock.java", out.getvalue())


if __name__ == "__main__":
    unittest.main()
