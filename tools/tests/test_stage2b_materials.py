"""批次 2B 阶段 2 材质约束。作者：mryt233"""
import hashlib
import json
import sys
from pathlib import Path
import tempfile
import unittest
from unittest.mock import patch
from PIL import Image

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
import gen_pbr
from pixkit.approved_items import APPROVED

CFG = json.loads(gen_pbr.CFG_PATH.read_bytes())
ROOT = gen_pbr.TEX_ROOT


def pair(name):
    return gen_pbr.generate_pair(ROOT / (name+'.png'), CFG['presets'][CFG['textures'][name]])


class Stage2BMaterialsTest(unittest.TestCase):
    def test_labpbr_emission_increases_and_never_uses_the_disabled_byte(self):
        mask=dict(uv_rect=[0,0,1,1], min_r=100, min_warmth=20, emissive_range=[0,255])
        values=[gen_pbr._emission_code(r,mask) for r in range(100,256)]
        self.assertEqual((values[0],values[-1]),(0,254))
        self.assertEqual(values,sorted(values))
        test=Image.new('RGBA',(2,1)); test.putdata([(255,160,40,255),(30,30,30,255)])
        _,s=gen_pbr._render_frame(test,dict(f0=5,smoothness=[10,24],emissive_mask=mask))
        self.assertEqual([s.getpixel((x,0))[3] for x in range(2)],[254,255])

    def test_milk_and_plant_drink_have_exact_liquid_masks(self):
        for name,want in [('milk',8),('plant_protein_drink',9)]:
            mode='block/cup_'+name
            base=ROOT/(mode+'.png')
            n,s=pair(mode)
            baseline_n,baseline=gen_pbr.generate_pair(base,CFG['presets']['glass_vessel'])
            self.assertEqual(n.tobytes(),baseline_n.tobytes())
            changed=[]
            for y in range(s.height):
                for x in range(s.width):
                    if s.getpixel((x,y)) != baseline.getpixel((x,y)): changed.append((x,y))
                    if 16<=x<=21 and y<=5: self.assertEqual(s.getpixel((x,y))[1],want)
            self.assertEqual(changed,[(x,y) for y in range(6) for x in range(16,22)])

    def test_animating_fire_does_not_perturb_brick_height_or_ao(self):
        n,s=pair('block/stove_front_lit')
        frames=n.height//16
        self.assertGreater(frames,1)
        original=n.crop((0,0,16,16)).tobytes()
        for k in range(1,frames):
            self.assertEqual(original,n.crop((0,16*k,16,16*(k+1))).tobytes())
        for x in range(16):
            for y in range(16):
                column=[s.getpixel((x,16*f+y)) for f in range(frames)]
                if all(el[3]==255 for el in column):
                    self.assertEqual(len(set(column)),1,(x,y))
                else:
                    self.assertEqual(n.getpixel((x,y)),(128,128,255,255))
        self.assertLess(s.getchannel('A').getextrema()[0],255)

    def test_all_flat_items_are_covered_without_replacing_existing_materials(self):
        protected = {"item/" + n for n in (
            "bamboo_chopsticks", "brine_bottle", "oyster_sauce", "sesame_paste",
            "soymilk_bucket", "three_fresh_soup_bucket", "tomato_soup_bucket",
        )}
        actual = set()
        for path in (ROOT.parent / "models/item").glob("*.json"):
            model = json.loads(path.read_bytes())
            layer = model.get("textures", {}).get("layer0", "")
            if model.get("parent") in ("minecraft:item/generated", "item/generated") and layer.startswith("orients_hotpot_chronicles:item/"):
                actual.add(layer.split(":", 1)[1])
        final = {key for key, preset in CFG["textures"].items() if preset == "flat_item_matte"}
        self.assertEqual(len(final), 95)  # mryt233 改：旧 91 组和耗儿鱼四组
        self.assertEqual(final | protected, actual)
        self.assertFalse(final & protected)
        self.assertEqual(len(APPROVED), 25)
        for name, digest in APPROVED.items():
            self.assertEqual(hashlib.sha256((ROOT / f"item/{name}.png").read_bytes()).hexdigest(), digest, name)

    def test_final_flat_pairs_are_nonempty_exact_and_the_generator_never_writes_base(self):
        final = sorted(key for key, preset in CFG["textures"].items() if preset == "flat_item_matte")
        self.assertEqual(len(final), 95)  # mryt233 改：旧 91 组和耗儿鱼四组
        with tempfile.TemporaryDirectory() as temp:
            target = Path(temp)
            for name in final:
                rel = name + ".png"
                dst = target / rel
                dst.parent.mkdir(parents=True, exist_ok=True)
                dst.write_bytes((ROOT / rel).read_bytes())
            with patch.object(gen_pbr, "TEX_ROOT", target):
                self.assertEqual(gen_pbr.run(textures=final), 0)
            for name in final:
                with self.subTest(name=name):
                    rel = name + ".png"
                    self.assertEqual((target / rel).read_bytes(), (ROOT / rel).read_bytes())
                    paths = [f"{name}_{suffix}.png" for suffix in ("n", "s")]
                    for path in paths:
                        self.assertEqual((target / path).read_bytes(), (ROOT / path).read_bytes())
                    with Image.open(target / rel) as base_image, Image.open(target / paths[0]) as norm, Image.open(target / paths[1]) as spec:
                        base = base_image.convert("RGBA")
                        self.assertEqual(base.size, norm.size)
                        self.assertEqual(base.size, spec.size)
                        self.assertIsNotNone(base.getbbox())
                        self.assertGreater(spec.getchannel("R").getextrema()[1], 0)
                        self.assertEqual(norm.getextrema(), ((128,128),(128,128),(255,255),(255,255)))
                        for y in range(base.height):
                            for x in range(base.width):
                                xy = x,y
                                if base.getpixel(xy)[3] == 0:
                                    self.assertEqual(spec.getpixel(xy), (0,0,0,255), xy)
                                else:
                                    r,g,_,a = spec.getpixel(xy)
                                    self.assertLessEqual(r, 48)
                                    self.assertEqual((g,a), (5,255))


if __name__=='__main__':
    unittest.main()
