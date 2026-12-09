"""将无元素旋转的箱体物品模型按自身 GUI 变换投影至教程图标。作者：mryt233"""
import json
import math
from functools import lru_cache
from PIL import Image
from gui_center import rot
from pixkit.paths import ASSETS, MODID, VANILLA


ROOTS = {MODID: ASSETS, 'minecraft': VANILLA}
SHADE = {'up': 1, 'down': .5, 'east': .6, 'west': .6, 'north': .8, 'south': .8}


def asset(ref, folder, suffix):
    namespace, name = ref.split(':') if ':' in ref else ('minecraft', ref)
    return ROOTS[namespace] / folder / (name + suffix)


def model(ref):
    path = asset(ref, 'models', '.json')
    data = json.loads(path.read_text(encoding='utf-8'))
    elements, textures, gui = model(data['parent']) if 'parent' in data else ([], {}, {})
    return data.get('elements', elements), textures | data.get('textures', {}), data.get('display', {}).get('gui', gui)


@lru_cache(maxsize=128)
def texture(ref):
    with Image.open(asset(ref, 'textures', '.png')) as source:
        return source.convert('RGBA')


def face_geometry(side, lo, hi):
    x, y, z = lo
    X, Y, Z = hi
    # 外侧观察时的左上、右上、左下三个角，以及 JSON 省略 uv 时的原版坐标。
    return {
        'north': ((X,Y,z), (x,Y,z), (X,y,z), (16-X,16-Y,16-x,16-y)),
        'south': ((x,Y,Z), (X,Y,Z), (x,y,Z), (x,16-Y,X,16-y)),
        'east': ((X,Y,Z), (X,Y,z), (X,y,Z), (16-Z,16-Y,16-z,16-y)),
        'west': ((x,Y,z), (x,Y,Z), (x,y,z), (z,16-Y,Z,16-y)),
        'up': ((x,Y,z), (X,Y,z), (x,Y,Z), (x,z,X,Z)),
        'down': ((x,y,Z), (X,y,Z), (x,y,z), (x,16-Z,X,16-z)),
    }[side]


def render_icon(ref, size=96):
    elements, bindings, gui = model(ref)
    if not elements or not gui:
        raise ValueError(f'{ref} 没有可投影的物品几何或 GUI 变换')
    rotation = gui.get('rotation', [0, 0, 0])
    scale = gui.get('scale', [1, 1, 1])
    tx, ty, tz = gui.get('translation', [0, 0, 0])
    n = size * 2
    image = Image.new('RGBA', (n, n))
    pixels = image.load()
    depth = [float('-inf')] * (n*n)

    def project(point):
        x, y, z = rot([(a-8)*s for a, s in zip(point, scale)], rotation)
        return (8+x+tx)*n/16, (8-y-ty)*n/16, z+tz

    for element in elements:
        if element.get('rotation', {}).get('angle'):
            raise ValueError(f'{ref} 使用了未支持的元素旋转')
        for side, face in element['faces'].items():
            if face.get('rotation', 0) not in (0, 90, 180, 270):
                raise ValueError(f'{ref} 使用了未支持的贴面旋转')
            tl, tr, bl, default_uv = face_geometry(side, element['from'], element['to'])
            x, y, z = project(tl)
            ax, ay, az = (v-w for v, w in zip(project(tr), (x,y,z)))
            bx, by, bz = (v-w for v, w in zip(project(bl), (x,y,z)))
            det = ax*by-ay*bx
            if det < 1e-8:
                continue
            key = face['texture']
            for _ in range(len(bindings)+1):
                if not key.startswith('#'):
                    break
                key = bindings[key[1:]]
            tex = texture(key)
            # mryt233 改：贴面按原版顺时针旋转；不改变没有旋转的旧图标。
            u, v, U, V = face.get('uv', default_uv)
            corners = [(u, v), (U, v), (U, V), (u, V)]
            turns = (face.get('rotation', 0) // 90) % 4
            u0, v0 = corners[-turns % 4]
            u1, v1 = corners[(1 - turns) % 4]
            u2, v2 = corners[(3 - turns) % 4]
            shade = SHADE[side] if element.get('shade', True) else 1
            xs = (x, x+ax, x+bx, x+ax+bx)
            ys = (y, y+ay, y+by, y+ay+by)
            for iy in range(max(0, math.floor(min(ys))), min(n, math.ceil(max(ys)))):
                for ix in range(max(0, math.floor(min(xs))), min(n, math.ceil(max(xs)))):
                    dx, dy = ix+.5-x, iy+.5-y
                    a, b = (dx*by-dy*bx)/det, (dy*ax-dx*ay)/det
                    d = z+a*az+b*bz
                    at = iy*n+ix
                    if 0 <= a < 1 and 0 <= b < 1 and d > depth[at]:
                        rgb = tex.getpixel((int((u0+a*(u1-u0)+b*(u2-u0))*tex.width/16) % tex.width,
                                            int((v0+a*(v1-v0)+b*(v2-v0))*tex.width/16) % tex.width))
                        if rgb[3]:
                            pixels[ix,iy] = tuple(round(c*shade) for c in rgb[:3]) + (rgb[3],)
                            depth[at] = d
    return image.resize((size, size), Image.Resampling.BOX)
