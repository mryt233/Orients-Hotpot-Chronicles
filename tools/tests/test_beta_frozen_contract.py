"""已发布内容的增量兼容与缺项负对照。作者：mryt233"""
import io
import json
from pathlib import Path
import sys
import unittest
from unittest.mock import Mock
import zipfile

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import check_beta_contract as gate


class FrozenResourceTest(unittest.TestCase):
    recipe = f"data/{gate.MODID}/recipe/"
    old = recipe + "millet_chili_from_stonecutting.json"
    beta = recipe + "compat/farmersdelight/cutting_shrimp.json"
    tag = "data/c/tags/item/shrimps.json"
    base = {old: {"type": "minecraft:stonecutting"}}
    added = {beta: {"type": "farmersdelight:cutting", "neoforge:conditions": [{"modid": "farmersdelight"}]}, tag: {"values": []}}

    def report(self, frozen, tree):
        with zipfile.ZipFile(io.BytesIO(), "w") as jar:
            for path, value in frozen.items():
                jar.writestr(path, json.dumps(value))
            files = {p: Mock(read_bytes=lambda v=v: json.dumps(v).encode()) for p, v in tree.items()}
            return gate.resource_check(jar, files)

    def test_missing_one_beta_recipe_fails_even_with_same_number_of_recipes(self):
        frozen = self.base | self.added
        files = {p: v for p, v in frozen.items() if p != self.beta}
        files[self.recipe + "optional.json"] = self.added[self.beta]
        self.assertTrue(self.report(self.base, files)["pass"])
        report = self.report(frozen, files)
        self.assertFalse(report["pass"])
        self.assertEqual([self.beta], report["missing_paths"])

    def test_adding_optional_resource_does_not_break_either_baseline(self):
        frozen = self.base | self.added
        files = frozen | {self.recipe + "optional.json": {"type": "minecraft:crafting_shapeless"}}
        for baseline in (self.base, frozen):
            self.assertTrue(self.report(baseline, files)["pass"])

    def test_changing_serializer_or_removing_conditional_load_fails(self):
        report = self.report(self.added, self.added | {self.beta: {"type": "minecraft:stonecutting"}})
        self.assertFalse(report["pass"])
        self.assertEqual([self.beta], report["changed_recipe_types"])
        self.assertEqual([self.beta + ":neoforge:conditions"], report["changed_load_conditions"])

    def test_missing_beta_tag_is_not_hidden_by_other_loader(self):
        report = self.report(self.added, {self.beta: self.added[self.beta]})
        self.assertFalse(report["pass"])
        self.assertEqual([self.tag], report["missing_paths"])

    def test_unknown_archive_is_rejected_before_comparison(self):
        archive = Mock(read_bytes=lambda: b"not the released bytes")
        with self.assertRaisesRegex(ValueError, "SHA-256"):
            gate.check(archive)

    def test_optional_registry_addition_is_not_a_source_break(self):
        old = 'r.items().register(HotPot.id("shrimp"), item);'
        extra = 'r.items().register(HotPot.id("new_food"), optional);'
        frozen = gate.registration_inputs("HotPotContent", old)
        self.assertEqual({("items", "shrimp")}, frozen)
        self.assertTrue(frozen <= gate.registration_inputs("HotPotContent", old + extra))
        self.assertFalse(frozen <= gate.registration_inputs("HotPotContent", extra + " // " + old))

    def test_changing_table_wire_codec_is_not_a_cosmetic_source_edit(self):
        reg = 'r.components().register(HotPot.id("table_materials"), DataComponentType.<TableMaterialData>builder()\n.persistent(TableMaterialData.CODEC).networkSynchronized(TableMaterialData.STREAM_CODEC).build());'
        original = gate.codec_inputs("HotPotContent", reg)
        self.assertTrue(original)
        self.assertEqual(original, gate.codec_inputs("HotPotContent", reg.replace("\n", "  ")))
        self.assertNotEqual(original, gate.codec_inputs("HotPotContent", reg.replace(".STREAM_CODEC", ".OTHER_CODEC")))
