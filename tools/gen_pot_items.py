"""装着汤底的锅物品模型：锅身 + 对应汤面，给掉在地上 / 物品栏里的锅显示汤（r94）。

生成 models/item/<铁|铜>_hot_pot_<汤底>.json，并在 <铁|铜>_hot_pot.json 里写好 overrides：
谓词 orients_hotpot_chronicles:soup = (汤底编号 + 1) / 10（客户端 HotPotClient 注册），
自定义模型数据 1（分类页图标）放在最后、优先级最高。两份资源（assets 和内置资源包）一起写。
作者：mryt233
"""
import json

# mryt233 改（2026-11-10）：材质名单与输出目录统一。
from pixkit.materials import ids
from pixkit.paths import RES
from pixkit.io import write_legacy_json
import os
import sys

ROOT = str(RES)
COPIES = [os.path.join(ROOT, 'assets', 'orients_hotpot_chronicles')]
NS = 'orients_hotpot_chronicles'
SOUPS = ids("soups")   # 顺序 = SoupBase 编号
METALS = ['iron', 'copper']


def load(base, rel):
    with open(os.path.join(base, rel), encoding='utf-8') as f:
        return json.load(f)


def save(base, rel, data):
    write_legacy_json(os.path.join(base, rel), data, ensure_ascii=False, trailing=False)


# mryt233 改：汤面与锅壳使用同源网格；只重生模型时不写主物品的既有条件表。
def main(models_only=False):
    for base in COPIES:
        for metal in METALS:
            item_rel = f'models/item/{metal}_nine_grid_hotpot.json'   # 物品 ID（r102 改）；汤底变体模型名没改
            item = load(base, item_rel)
            shell = load(base, f'models/block/{metal}_hot_pot_shell.json')
            overrides = []
            for i, soup in enumerate(SOUPS):
                surface = load(base, f'models/block/standalone_soup_{soup}.json')
                textures = dict(shell['textures'])
                textures['soup'] = surface['textures']['soup']
                model = {
                    'credit': "Orient's Hotpot Chronicles",
                    'texture_size': shell.get('texture_size', [16, 16]),
                    'textures': textures,
                    'elements': shell['elements'] + surface['elements'],
                    'display': item['display'],
                }
                name = f'{metal}_hot_pot_{soup}'
                save(base, f'models/item/{name}.json', model)
                overrides.append({'predicate': {f'{NS}:soup': round((i + 1) / 10, 2)},
                                  'model': f'{NS}:item/{name}'})
            if metal == 'iron':
                overrides.append({'predicate': {'custom_model_data': 1},
                                  'model': f'{NS}:item/iron_hot_pot_tab_icon'})
            item['overrides'] = overrides
            if not models_only:
                save(base, item_rel, item)
    print('ok')


if __name__ == "__main__":
    main(models_only="--models-only" in sys.argv[1:])
