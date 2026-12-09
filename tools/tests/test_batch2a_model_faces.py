"""批次 2A 的绘制面、原实体盒与 UV 投影契约。作者：mryt233"""
import itertools
import json
import sys
import unittest
from pathlib import Path

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
from gen_cup import KINDS, model
from gen_phase4_furniture import _hanging_parts
from gen_pot_on_campfire import legs, lowered
from gen_sauce_station import build_geometry, template_id
from gen_tall import LIFT, lifted
from gen_yuanyang import SHAPES, shell_model
from pixkit.model_faces import AXES, trim
from pixkit.paths import ASSETS


def rectangle(element, side):
    axis, sign, u, v = AXES[side]
    lo, hi = element['from'], element['to']
    return (hi if sign>0 else lo)[axis], (lo[u],lo[v],hi[u],hi[v])


def coplanar(elements):
    result=[]
    for a,b in itertools.combinations(elements,2):
        for side in a['faces'].keys() & b['faces'].keys():
            ap,(u,v,U,V)=rectangle(a,side)
            bp,(s,t,S,T)=rectangle(b,side)
            if abs(ap-bp)<1e-7 and min(U,S)-max(u,s)>1e-7 and min(V,T)-max(v,t)>1e-7:
                result.append((side,ap))
    return result


class Batch2AModelFacesTest(unittest.TestCase):
    def test_opaque_only_full_coverage_and_preserved_projection(self):
        surface={'from':[0,0,4], 'to':[8,8,4], 'shade':False,
                 'faces':{'north':{'texture':'#side', 'uv':[0,0,8,8], 'rotation':90, 'cullface':'north'}}}
        trim_box={'from':[0,0,4], 'to':[4,8,4], 'faces':{'north':{'texture':'#side'}}}
        a,b=trim([trim_box,surface], duplicates=True)
        self.assertEqual(a,trim_box)
        self.assertEqual((b['from'],b['to'],b['shade']),([4,0,4],[8,8,4],False))
        self.assertEqual(b['faces']['north'],{'texture':'#side','uv':[0,4,8,8],'rotation':90,'cullface':'north'})
        solid=dict(trim_box, **{'from':[0,0,0],'to':[8,8,4]})
        self.assertIn(surface,trim([solid,surface]))
        self.assertNotIn(surface,trim([solid,surface],opaque=[0]))
        self.assertEqual(surface['faces']['north']['uv'],[0,0,8,8])

    def test_six_cups_keep_bottom_extent_without_fighting(self):
        for drink in (None,*KINDS):
            with self.subTest(drink=drink):
                result=model('cup',drink)['elements']
                self.assertFalse(coplanar(result))
                bottoms=[e for e in result if 'down' in e['faces']]
                area=sum((r[2]-r[0])*(r[3]-r[1]) for _,r in (rectangle(e,'down') for e in bottoms))
                self.assertAlmostEqual(area,15.44)
                self.assertEqual(sum(e['faces'].get('up',{}).get('uv')==[8,0,11,3] for e in result),int(bool(drink)))

    def test_hanging_shapes_use_original_solid_parts(self):
        for mount, parts in zip(('wall','ceiling'),_hanging_parts(),strict=True):
            model_path=ASSETS/f'models/block/hanging_prep_rack_{mount}.json'
            elems=json.loads(model_path.read_bytes())['elements']
            self.assertFalse(coplanar(elems))
            self.assertTrue(all(all(a<b for a,b in zip(e['from'],e['to'])) for e in parts))
            for axis in range(3):
                self.assertEqual(min(e['from'][axis] for e in elems),min(e['from'][axis] for e in parts))
                self.assertEqual(max(e['to'][axis] for e in elems),max(e['to'][axis] for e in parts))

    def test_inherited_pot_shells_are_the_same_geometry_at_each_height(self):
        for shape, key in [(None, ""), *((shape, key + "_") for shape, key, *_ in SHAPES)]:
            for metal in ("iron", "copper"):
                with self.subTest(shape=shape, metal=metal):
                    folder = ASSETS / 'models/block'
                    name = f'{metal}_{key}hot_pot_shell'
                    base = json.loads((folder / f'{name}.json').read_bytes())
                    low = json.loads((folder / f'stove_{name}.json').read_bytes())
                    tall = json.loads((folder / f'tall_stove_{name}.json').read_bytes())
                    under = json.loads((folder / f'{name}_on_campfire.json').read_bytes())
                    self.assertEqual(base, shell_model('', metal, shape))
                    self.assertEqual(low, shell_model('stove_', metal, shape))
                    self.assertEqual(tall, lifted(low, LIFT))
                    self.assertEqual(under['elements'], lowered(base)['elements'] + legs())
                    self.assertFalse(coplanar(base['elements']))
                    self.assertFalse(coplanar(low['elements']))
                    self.assertEqual(base['elements'][1]['faces']['up']['texture'], '#pot_empty')

    def test_station_models_do_not_feed_collision_or_bowl_layout(self):
        frozen = json.loads((ASSETS / 'geometry/sauce_stations.json').read_bytes())
        for style, count in (('cabinet',14),('open',15)):
            layout, empty, fills = build_geometry(style)
            self.assertEqual(frozen[style],json.loads(json.dumps(layout)))
            self.assertEqual(len(layout['body']),count)
            self.assertEqual(len(layout['bowls']),9)
            for filled, expected in ((False,empty),(True,empty+fills)):
                model = json.loads((ASSETS / f'models/block/{template_id(style,filled)}.json').read_bytes())
                self.assertEqual(model['elements'],expected)
                self.assertFalse(coplanar(expected))


if __name__=='__main__':
    unittest.main()
