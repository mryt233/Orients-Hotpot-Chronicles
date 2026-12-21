# 作者：mryt233。简中指南：保留可搜索文字和语义块，字宽、下划线及续表由客户端处理。
import html
import re


SHORT = {'0-3': '版本与下载', '1-6': '开吃挑战', '2-8': '绿鳍马面鲀与耗儿鱼',
         '2-18': '橙子树和九种作物', '2-20': '食物能回多少饥饿？', '2-21': '别的食材能用吗？',
         '3-6': '别的小葱、香菜也能放吗？', '4-6': '用龙头接饮料', '5-0': '桌子、菜架与凳子'}
# 各列宽度（游戏坐标），末列使用余下空间。
WIDTHS = {'放上砧板': [36, 28], '食物': [59, 26], '小料': [37, 36], '做这个': [31, 52],
          '锅': [47, 22], '作物': [28, 47], '拿什么': [47, 29], '手里拿着': [47],
          '红汤': [47], '汤底': [47], '喝什么': [47], '凳子': [47], '围裙': [47]}
TOFU = 'mode.detailed_tofu_processing'


def paragraph(raw, **options):
    parts = raw.split('**')
    if len(parts) % 2 != 1:
        raise ValueError('正文强调标记未配对：' + raw)
    result = {'k': 'reading', 't': ''.join(parts), **options}
    if len(parts) > 1:
        result['marks'] = []
        offset = 0
        for i, part in enumerate(parts):
            end = offset + len(part.encode('utf-16-le')) // 2
            if i % 2:
                result['marks'].append([offset, end])
            offset = end
    return result


def plain(markup):
    return ' '.join(html.unescape(re.sub('<[^>]+>', ' ', markup)).split())


def table_blocks(markup):
    rows = [[plain(cell) for cell in re.findall(r'<t[hd][^>]*>(.*?)</t[hd]>', row, re.S)]
            for row in re.findall(r'<tr>(.*?)</tr>', markup, re.S)]
    name = rows[0][0]
    sizes = WIDTHS.get(name, [66] if len(rows[0]) == 2 else [51, 30])
    if name == '放上砧板':
        rows[0][0] = '原料'
    if name == '锅':
        rows[0][1] = '汤底'
    for i, row in enumerate(rows):
        if len(row) != len(sizes) + 1:
            raise ValueError(f'表格列数不一致：{row}')
        cells = []
        for cell in row:
            cell = cell.replace(' / ', '/').replace('（每份三片）', '').replace('（饮用返空桶）', '')
            if name == '放上砧板':
                cell = re.sub(r'(?<=[份个片段块]) +', '', cell)
                cell = re.sub(r'豆腐(块?)（([冷热])）', r'\2豆腐\1', cell)
            if name == '锅' and cell.startswith('圈外'):
                cell = cell.replace('、', '\n')
            if not i and cell in ('生', '熟'):
                cell += '食'
            cells.append(cell)
        block = {'k': 'cells', 't': '\t'.join(cells), 'widths': sizes + [112 - sum(sizes)]}
        if not i:
            block['head'] = True
        if name in ('食物', '做这个', '大小'):
            block['numeric_from'] = 1 if name != '做这个' else 2
        if name == '锅':
            block['center'] = 1
        if name == '放上砧板' and i:
            block['portion'] = True
        yield block


def content(key, page, item_name, pages):
    white = False
    lines = page['reading']
    chips = re.search(r'<div class="chips">(.*?)</div>', page['html'], re.S)
    icons = re.findall(r'data-k="icon:([^"]+)"', chips[1]) if chips else []
    # 筷架只由摆放生成，没有可渲染的物品栈。
    icons = [i for i in icons if not i.endswith(':chopstick_rest')]
    if key == '2-7':
        yield paragraph(lines[0])
        for icon in icons:
            yield {'k': 'tr', 'icon': icon, 't': item_name(icon)}
        yield {'k': 'break'}
        lines = lines[1:]
    elif icons:
        yield {'k': 'icons', 'ids': icons}
    # 网页首页的快捷跳转表在游戏中由分类目录替代。
    tables = iter([] if key == '0-0' else page['tables'])
    # 按正文中每次引用的位置展开，不把中途的配方全挪到段落之后。
    outputs = iter(re.findall(r'<div class="rtitle"><img [^>]*data-k="icon:([^"]+)"', page['html']))
    detailed = rack = False
    for raw in lines:
        if raw.startswith('@图') or raw == '@轮换':
            continue
        if raw in ('@表', '@作物'):
            yield from table_blocks(next(tables))
            if key == '2-20':  # 网页为窄屏分组，游戏按实际栏高重印表头。
                for part in tables:
                    rows = table_blocks(part)
                    next(rows)
                    yield from rows
            continue
        if raw == '@配方':
            item = next(outputs)
            block = {'k': 'recipes', 'ids': [item]}
            if key == '0-4':
                block.update(compact=True, recipe_id=item)
            if key == '2-10' and not item.endswith(':cold_tofu'):
                block['requires_flag'] = TOFU
            if key == '4-4' and item.endswith(':cloth_apron'):
                block['recipe_id'] = item if not white else item.replace(':cloth_apron', ':apron_cloth_apron_recolor')
                white = True
            yield block
            continue
        if raw.startswith('@'):
            raw = {'@首页': '第一次玩，点上方的「' + pages['0-4']['title'] + '」。',
                   '@安装': '安装方法看网页教程的「' + pages['8-0']['title'] + '」。',
                   '@火候': '想一起下菜？先放丸子，最后涮毛肚。',
                   '@炉火': '要查锅里的时间，看「锅内涮煮」。'}[raw]
        if key == '0-4' and raw.startswith(('2. ', '4. ', '6. ')):
            yield {'k': 'break'}
        if key == '2-10' and raw.startswith('## '):
            detailed = raw in ('## 先磨豆浆', '## 再点卤、压豆腐')
        if key == '5-5':
            rack = raw.startswith(('## 给架子换材质', '拿实心方块'))
        condition = {}
        if (detailed and not raw.startswith('野外能采到黄豆')) or key == '6-8':
            condition['requires_flag'] = TOFU
        elif rack:
            condition['requires_flag'] = 'mode.rack_swap_materials'
        elif key == '1-6' and not raw.startswith('按 G 没反应'):
            condition['requires_flag'] = 'mode.minigames_enabled'
        elif key == '1-3' and raw.startswith('锅底没有火'):
            condition['requires_flag'] = 'mode.penalties_enabled'
        if raw.startswith('## '):
            yield {'k': 'sub', 't': raw[3:], **condition}
        elif raw.startswith('> '):
            note = raw[2:]
            if key == '2-7':
                note = re.sub(r'([。、])(?=.)', r'\1\n', note)
            yield paragraph(note, minor=True, **condition)
        else:
            yield paragraph(raw, **condition)
    if key == '0-0':
        yield paragraph('左边选分类，上面选条目。找不到时，点右上角的指南针。', minor=True)
    if next(tables, None) or next(outputs, None):
        raise ValueError(f'{key} 存在未排入指南的表或配方')


def boiling_rows(variants):
    # mryt233 改：和网页使用同一行原料及实际秒数。热豆腐从变热开始另计，海带不补猜测值。
    def seconds(v):
        return float(v['note'].split()[0]) if v['note'][0].isdigit() else float('inf')

    for v in sorted(variants, key=seconds):
        icon, name = v['mat'][:2]
        row = {'k': 'tr', 'icon': icon.removeprefix('icon:'), 't': name, 'result': v['out'][1]}
        if seconds(v) == float('inf'):
            row['t'] += '：' + v['note']
        else:
            row['time'] = v['note']
        yield row


def apply(cats, pages, item_name):
    for ci, cat in enumerate(cats):
        for ei, entry in enumerate(cat['entries']):
            key = f'{ci}-{ei}'
            entry['title'] = SHORT.get(key, pages[key]['title'])
        for ei, entry in enumerate(cat['entries']):
            key = f'{ci}-{ei}'
            blocks = list(content(key, pages[key], item_name, pages))
            if key == '6-9':
                blocks.extend(boiling_rows(pages[key]['boiling']))
            elif ci == 6:
                for b in entry['blocks']:
                    if b.get('go') or b['k'] == 'p' or b.get('t') == '本章目录':
                        continue
                    if ei == 11 and b['k'] == 'tr':
                        b['t'] = b['t'].split('　')[0]
                    if ei == 10 and b['k'] == 'tr':
                        b['t'] = b['t'].replace('　', '\n')
                        b['heat'] = True
                    if b['k'] == 'note':
                        b = paragraph(''.join(b['b']), **{k: b[k] for k in ('requires_flag', 'expected') if k in b})
                    blocks.append(b)
            if not ei:
                blocks.append({'k': 'sub', 't': '本章目录'})
                for i, target in enumerate(cat['entries'][1:], 1):
                    blocks.append({'k': 'tr', 't': target['title'], 'icon': target['icon'], 'go': [ci, i]})
            for b in blocks:
                if b['k'] == 'tr':
                    b['reading'] = True
                if b['k'] == 'recipes' and b['ids'] == ['orients_hotpot_chronicles:cold_tofu']:
                    # 精简时优先两颗黄豆；完整工艺按同步的条件回落到大木桶。
                    b['recipe_id'] = b['ids'][0] + '_simple'
            entry['blocks'] = blocks
