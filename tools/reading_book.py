# 作者：mryt233。简中正文和表格共源；图标、材料、配方和版本目录从本次构建取，不读取成品。
import html
import json
import re
from pathlib import Path


def apply(chapters, content, images):
    source = Path(content) / 'reading.json'
    copy = json.loads(source.read_text('utf8'))['entries']
    entries = {f'{i}-{j}': e for i, c in enumerate(chapters) for j, e in enumerate(c['entries'])}
    if entries.keys() != copy.keys():
        raise ValueError(f'简中书稿与目录不匹配：{entries.keys() ^ copy.keys()}')
    old = {k: e['html'] for k, e in entries.items()}
    oldtitle = {k: e['title'] for k, e in entries.items()}
    titles=dict(oldtitle);titles.update({'1-4':'用营火煮','0-4':'第一锅涮牛肉','1-6':'开吃挑战：连打和音游','2-18':'橙子树和九种作物','2-20':'食物能回多少饥饿？','2-21':'别的模组的食材能用吗？','2-22':'换把刀，换口锅','1-9':'别的炉子也能煮吗？','4-6':'装了龙头怎么接饮料？','3-6':'别的小葱、香菜也能放吗？'})
    def text(h):return ' '.join(html.unescape(re.sub(r'<[^>]+>',' ',h)).split())
    def title(s):return re.sub('<span class="tag since">.*?</span>','',s)
    esc=html.escape

    def link(k,label=None):
        return '<a href="#" data-go="'+k.replace('-',',')+',">'+esc(label or titles[k])+'</a>'

    def pic(k,name):
        if ':' not in k:k='orients_hotpot_chronicles:'+k
        assert 'icon:'+k in images,k
        return f'<span class="it" title="{esc(k)}"><img class="ic" data-k="icon:{esc(k)}" alt="" width="32" height="32"><span>{esc(name)}</span></span>'

    def external(k,labels):
        urls=re.findall(r'<a [^>]*href="(https://[^"]+)"',old[k]);assert len(urls)==len(labels)
        return '　'.join(f'<a href="{esc(url)}" rel="noopener" target="_blank">{esc(name)}</a>' for url,name in zip(urls,labels))

    # 保护完整的按键、时间、刀数和数量；绝不改写配方 JSON、图片或链接属性。
    def rich(t):
        t=esc(t);t=re.sub(r'\*\*(.+?)\*\*',r'<strong>\1</strong>',t)
        return re.sub(r'(?<![\w.])(?:Shift\s*[+＋]\s*右键|\d+(?:\.\d+)?\s*(?:秒|分钟|点|刀|圈|片|份|格|步|颗|下|层|桶|块|次|样|个))'.replace(r'[\w.]',r'[a-zA-Z0-9_.]'),r'<span class="measure">\g<0></span>',t)

    def table(rows,cls='',nums=()):
        def tr(row,tag):
            return '<tr>'+''.join('<'+tag+(' class="number"' if i in nums else '')+'>'+x+'</'+tag+'>' for i,x in enumerate(row))+'</tr>'
        return '<table class="readtable '+cls+'"><thead>'+tr(rows[0],'th')+'</thead><tbody>'+''.join(tr(r,'td') for r in rows[1:])+'</tbody></table>'

    def groups(k):return [json.loads(html.unescape(q)) for q in re.findall('data-g="(.*?)"',old[k])]

    def bygroup(k):
        for g in groups(k):
            for v in g['v']:
                raw=v.get('note','')
                for item in [v.get('mat'),*v['cells']]:
                    if item and item[0]=='icon:orients_hotpot_chronicles:crab':item[1]='螃蟹'
                if k=='6-9':v['note']=raw.replace('锅内基准 · ','').replace('锅内涮煮（时间依配方或设置而定）','看海带煮熟再捞').replace('锅内再煮 20 秒后碎裂','再煮 20 秒就会碎')
                if k=='6-5' and v['out'][1]=='豆干':v['note']='用切石机，别用砧板'
                if k=='6-6':v['note']='用擀面杖捣 3 下'
                if k=='6-7' and '需加水' in raw:v['note']='两颗黄豆，加水推 4 圈'
            yield g

    def tabdata(k):
        result=[]
        for raw in re.findall(r'<table>(.*?)</table>',old[k],re.S):
            result.append([re.findall('<t[dh]>(.*?)</t[dh]>',r,re.S) for r in re.findall('<tr>(.*?)</tr>',raw,re.S)])
        return result

    # mryt233 改：同种汤的涮菜、喝汤共用风味效果，红汤按各自辣度结算。
    soup_effects=[['清汤','跑得快，稍微顶饿，还能解反胃'],['高汤','挨打少掉血，还会多一层护盾'],['菌汤','慢慢回血'],['红汤','跑得快、力气大。特辣起能抗火，也更容易饿'],['番茄汤','挖得快，还能解反胃'],['三鲜汤','能在水下多待一会儿，运气也会变好']]

    def tab(k):
        data=tabdata(k)
        if k=='1-1':return []  # 燃料改成短句，不再放倍率表
        if k=='2-4':
            rows=[['放上砧板','刀数','切出来']]
            for r in data[0][1:]:rows.append([r[0],r[1].split('（')[0],r[2].replace('（已是熟食）','')])
            for i in bygroup('6-5'):
                for v in i['v']:
                    if v['out'][1] in ['生蟹肉','耗儿鱼']:
                        rows.append([pic(v['cells'][0][0][5:],v['cells'][0][1]),'1 刀','1 份 '+pic(v['out'][0][5:],v['out'][1])])
            return [table(rows,nums=[1])]
        if k=='2-20':
            # 续表短分组，让生、熟两列在每一组都能找到。
            a=[]
            for row in data[0][1:]:
                name,x,y=map(text,row)
                if name.startswith('豆腐'):name=name.split('（')[0];x=x[0];y=y[0]
                if name=='豆浆桶':x='2'
                if name.startswith('生酥肉'):a.extend([['酥肉','1','4'],['煮酥肉','—','6']]);continue
                if name.startswith(('莲藕 /','生鱿鱼 /','折耳根 /')):
                    a.append([name.split(' / ')[0],x[0],'—']);name=name.split(' / ')[1];x=x[-1]
                if ' / 熟' in name or name.startswith('生火腿肠'):name=name.split(' / ')[0].removeprefix('生')
                names=name.split(' / ')
                for i,food in enumerate(names):a.append([food,*[z.split(' / ')[i] if ' / ' in z else z for z in (x,y)]])
            return [''.join(table([['食物','生','熟']]+a[j:j+9],'hunger') for j in range(0,len(a),9))]
        if k=='1-2':return [
            table([['拿什么','汤底','涮得多快']]+[[r[0],r[1],speed] for r,speed in zip(data[1][1:],['适中','最慢','偏快','最快','偏快','适中'])]),
            table([['红汤','吃完会怎样'],['微辣','力气大，跑得快'],['中辣','力量更强，效果更久'],['特辣','还能抗火，但容易饿'],['变态辣','抗火更久，嘴边会冒火']]),
            table([['汤底','吃了这锅菜']]+soup_effects,'soup'),
            table([['手里拿着','右键锅'],['生食材','放进选中的格子'],['一盘或一碗菜','只倒入能下锅的菜，放不下的留下'],['筷子夹生菜','把菜下到这一格'],['筷子夹熟菜','吃掉这口菜'],['空竹筷','夹起一份熟菜'],['竹筷，按住 Shift','打开火锅界面'],['空桶','清空这一边的汤'],['空碗','先盛熟菜，再盛汤'],['空手','捞熟菜，小心烫手'],['空手，按住 Shift','连汤带菜收起锅']])]
        if k=='1-7':
            # 依 PotLayout.sideAt 与 ensureSlots 复算。圆形、方形的中心均为 9，外圈不同。
            rows=[['锅','汤底数','能放几份']]
            for name,_,sides,capacity in data[0][1:]:
                if text(name)=='方心鸳鸯锅':capacity='圈外 56、圈里 9'
                rows.append([name,sides,capacity])
            return [table(rows)]
        if k=='2-12':return [table([r[:3] for r in data[0]])]
        if k=='3-2':
            for r in data[0][1:]:r[2]=re.sub(r'(?: I)?\s*\d+ 秒','',r[2]).replace('只提味，没有效果','提味')
        if k=='4-1':return [table(data[0]),table([[r[0],r[2]] for r in data[1]]),table([['手里拿着','右键盘子'],['食物','放进盘子'],['空竹筷','夹起最后放进去的菜'],['空手','端走整盘'],['空手，按住 Shift','只拿最后放进去的菜']])]
        if k=='4-2':return [table([['喝什么','有什么用']]+soup_effects,'soup')]
        if k=='4-3':return [table([['喝什么','有什么用'],['橙子饮料','解辣，跑得快'],['植物蛋白饮料','解辣、解反胃'],['之晗可乐','解辣，跑得快、挖得快']])]
        if k=='5-6':return [table([['凳子','配哪种桌'],['板凳','矮桌'],['条凳','高桌']])]
        if k=='4-4':return [table([['围裙','怎么认'],['米白布围裙','米白色'],['蓝印花布围裙','蓝底白花'],['棕边布围裙','棕色滚边，前面有口袋']])]
        return [table(t) for t in data]

    versions=[('v043','0.4.3-beta','钓上来的螃蟹能整只煮，也能拆肉。土豆和莲藕要切完第三刀才出片。手里拿的铁菜刀也转对了方向。简中指南把操作步骤和用量放在一起，切菜和涮煮时间更好查了。火锅指南的长标题按语句换行，避免问号单独占一行。指南沿用游戏字体。界面设为 3 倍时，汉字的粗细更均匀，其他界面不变。漏斗装不下时，锅里的熟菜不会变生。盛碗和取菜先结算，再触发进度。'),('v042','0.4.2-beta','蘸料台下层能收东西。锅里、盘里的丸子和虾滑也更圆了。'),('v041','0.4.1-beta','砧板右边能插一把铁菜刀。'),('v040','0.4.0-beta','挂架有了左右两个钩子，摆菜和挂厨具都方便了。'),('v032','0.3.2-alpha','备菜架不只放菜，也能摆碗盘、挂厨具。'),('v031','0.3.1-alpha','能种橙子树、磨豆浆、压豆腐。嫌工序多，可以选精简模式。'),('v030','0.3.0-alpha','围着锅回血、吃冷锅反胃和碰杯的效果都能调了。'),('v022','0.2.2-alpha','红汤能调辣度。穿上围裙，再试试和朋友碰杯。'),('v021','0.2.1-alpha','放宽了 NeoForge 的版本要求，玩法没变。'),('v020','0.2.0-alpha','猪排可以剁成肉末，拿来做火腿肠。'),('v014','0.1.4-alpha','能钓虾、捣虾滑，也能把饮料倒进杯子里。游戏里有了红皮指南。'),('v013','0.1.3-alpha-hotfix1','能切吊龙，也能用鸳鸯锅和田字锅同时煮几种汤。'),('v012','0.1.2-alpha','有了蘸料台，能自己配小料。'),('v011','0.1.1-alpha','碗能装菜、盛汤，桌上还能放饮料。'),('v010','0.1.0-alpha.1','第一口火锅。搭灶、架锅、倒汤，用竹筷夹菜吃。')]

    def extra(k,tag):
        if tag=='@作物':return table([['作物','去哪找','成熟时看这里'],['小葱','平原、草甸','露出葱白'],['香菜','桦木林、花林、河岸','叶丛分叉'],['黄豆','森林、桦木林','金褐色豆荚'],['大蒜','无雪针叶林、草甸、樱花林','叶尖外弯，外叶发黄'],['番茄','稀树草原','圆红果'],['辣椒','丛林、竹林、疏林恶地','细长红果'],['花生','稀树草原、稀疏丛林','矮叶丛开黄花'],['青菜','平原、花林','浅色叶柄聚成一棵'],['折耳根','沼泽、红树林、温润林地、河岸','心形叶间开白花']])
        if tag=='@首页':return '<p class="reading">第一次玩，翻到'+link('0-4')+'。</p>'+table([['想做什么','翻到这里'],['找不到材料',link('2-0')],['看看怎么切',link('2-4')],['钓到了螃蟹',link('2-7')],['不知道涮多久',link('6-9')],['锅没热，菜不熟',link('8-6')],['还没装好',link('8-0')]])
        if tag=='@下载':return '<p class="reading">'+external('8-2',['CurseForge','MC 百科','GitHub 下载页'])+'</p>'
        if tag=='@反馈':return table(tabdata(k)[0]).replace('>https://github.com/mryt233/Orients-Hotpot-Chronicles</a>','>项目主页</a>')
        if tag=='@加载器':return '<p class="reading minor">安装入口：'+external(k,['Fabric','Fabric API','NeoForge','Forge 1.20.1','Forge 1.16.5'])+'</p>'
        lines={'@安装':link('8-2')+'　'+link('8-3')+'　'+link('8-4'),'@下载入口':link('8-2'),'@轮换':'图换得太快？点一下下面的材料，配方就停住了。再点一下，接着换。','@炉火':'要查锅里的时间，看'+link('6-9')+'。','@火候':'想一起下菜？先放丸子，最后涮毛肚。'}
        return '<p class="reading">'+lines[tag]+'</p>'

    def recipe(oldhtml):
        return oldhtml.replace('烹饪（熔炉 / 烟熏炉 / 营火；火锅里按烟熏炉的时间算）','熔炉、烟熏炉或营火').replace('合成（无序，随便摆） · 仅精简模式（关闭细致豆腐时）','精简模式下，材料随便摆').replace('开口大木桶（倒入豆浆 + 点卤 + 盖木压板，仅完整/细致豆腐模式） · 4 秒','完整模式：豆浆加卤水，盖木压板').replace('合成（无序，随便摆）','合成，材料随便摆')

    def summary(rows):
        for t in rows:
            if not t.startswith(('@','##','>')):
                t=re.sub('^\\d+\\. *','',t.replace('**',''));t=re.split('(?<=[。？！])',t)[0]
                if len(t)<=33:return t
                return re.sub('[a-zA-Z0-9. ]+$','',t[:32]).rstrip('，、：；')+'…'
        return ''


    # 拍摄说明只交给取景人，书里留玩家能用的图注。
    captions={'1-1':'高灶台要留两格高，添煤点下半截的砖。','2-18':['橙子长成橙色就能摘，不用砍树。','上排：小葱、香菜、黄豆。中排：大蒜、番茄、辣椒。下排：花生、青菜、折耳根。'],'3-1':'点上面的小碗调蘸料，点下面的柜门或搁板存东西。','4-1':'一张桌上能混摆好几种盘子，盘沿别重叠。','4-3':'两边都要端满杯，装的饮料可以不同。','4-4':'米白、蓝印花、棕边，三款围裙防烫的效果一样。','5-1':'让矮桌围着矮灶台，桌面正好和灶台齐平。','5-2':'高桌挨着灶口，隔着桌子也能看见火。','5-3':'桌面和底座可以分开换。','5-5':'落地架摆盘子，桌上放饮料。刀和围裙挂在手边。','5-6':'板凳配矮桌，条凳配高桌。条凳叠起来还能爬。'}

    def render(k,lines,copy):
        v=old[k];head=title(v.split('</header>')[0]).replace('class="ehead"','class="ehead readcopy"').replace(oldtitle[k],titles[k])+'</header>'
        result=[head];recipes=[recipe(x) for x in re.findall('<div class="recipes">[^\\n]+',v)];tabs=tab(k) if int(k[0]) in range(1,6) else []
        chips=re.findall('<div class="chips">(.*?)</div>',v)
        tiles=[b for a in chips for b in re.findall('<span class="it".*?</span></span>',a)]
        if k=='2-4':tiles=[pic('cutting_board','砧板'),pic('iron_kitchen_knife','铁菜刀'),pic('lotus_root','莲藕'),pic('lotus_root_slice','藕片')]
        if k=='0-0':tiles=[pic('brick_stove','灶台'),pic('iron_nine_grid_hotpot','铁制九宫格火锅'),pic('bamboo_chopsticks','竹筷')]
        if k in ('2-0','5-0','8-7'):tiles=[]
        tiles=list(dict.fromkeys(tiles))
        if k in ('2-12','2-13'):tiles=tiles[::2] if k=='2-12' else [tiles[j] for j in (0,2,5,8)]
        if k=='2-18':tiles=tiles[-2:]
        if k=='4-4':
            assert recipes[0]==recipes[1]
            first,rest=recipes[0].split('<div class="rcp">',1);dye,wool=rest.split('<div class="rcp">');recipes[:2]=[first+'<div class="rcp">'+wool,first+'<div class="rcp">'+dye+'</div>']
        if tiles:result.append('<div class="chips">'+''.join(tiles[:5])+'</div>')
        steps=False
        for t in lines:
            t=t.strip()
            if not t:continue
            numbered=re.match(r'^(\d+)[.、．]\s*(.*)',t)
            if numbered:
                if not steps:result.append(f'<ol class="steps" start="{numbered[1]}">');steps=True
                result.append(f'<li value="{numbered[1]}">'+rich(numbered[2])+'</li>');continue
            if steps:result.append('</ol>');steps=False
            if t.startswith('@图'):
                caption=captions.get(k,t[2:].strip(' ：'))
                if isinstance(caption,list):caption=caption[sum('class="shot"' in item for item in result)]
                result.append('<figure class="shot"><div class="space">光影实拍预留</div><figcaption>'+esc(caption)+'</figcaption></figure>')
            elif t.startswith('@配方'):
                assert recipes,(k,t)
                result.append(recipes.pop(0))
            elif t.startswith('@表'):
                assert tabs,(k,t)
                result.append(tabs.pop(0))
            elif t=='@版本摘记':
                for a,name,changes in versions:
                    result.append(f'<h2 class="section-title" id="{a}">{name}</h2><p class="reading">{changes}</p>')
                    if a=='v020':result.append(recipes.pop(0))
                    if a=='v014':
                        for anchor,subject,count in [('shrimp','虾仁和虾滑',2),('cola','可乐和玻璃杯',2),('drinks','两种饮料',2),('base','锅底料和汤底桶',3),('yuanyang','方心鸳鸯锅',1),('stone','石料桌和金属桌',0),('guide','火锅指南',1)]:
                            result.append(f'<h2 class="section-title" id="{anchor}">{subject}</h2>')
                            for _ in range(count):result.append(recipes.pop(0))
                            if not count:result.append('<p class="reading">现在可以直接给'+link('5-3','桌面和底座换材质')+'。</p>')
            elif t.startswith('@'):result.append(extra(k,t))
            elif t.startswith('##'):result.append('<h2 class="section-title">'+rich(t.lstrip('# '))+'</h2>')
            elif t.startswith('>'):result.append('<p class="reading minor">'+rich(t.lstrip('> '))+'</p>')
            else:result.append('<p class="reading">'+rich(t)+'</p>')
        if steps:result.append('</ol>')
        if k=='1-2':result.insert(2,re.search('<div class="potviewer"[^\\n]+',v)[0])
        assert not tabs and not recipes,(k,len(tabs),len(recipes))
        if k.startswith('6-'):
            for group in bygroup(k):result.append('<div class="rg" data-g="'+esc(json.dumps(group,ensure_ascii=False))+'"></div>')
            if k=='6-11':result.append(re.sub('<code>.*?</code>','',v[v.index('<h2>'):]).replace('<h2>','<h2 class="section-title">'))
        if '<section class="toc">' in v:
            def toc(m):
                dest=m[2].replace(',','-');t=summary(copy[dest])
                return m[1]+esc(titles[dest])+'</b><small>'+esc(t)+'</small>'
            toc_html=v[v.index('<section class="toc">'):]
            if '<h1' in head:toc_html=toc_html.replace('<h3 class="toc-h">本章目录</h3>','<h2 class="toc-h">本章目录</h2>')
            result.append(re.sub(r'(<a class="toc-item" href="#" data-go="(\d+,\d+),">.*?<b>).*?</b><small>.*?</small>',toc,toc_html))
        body='\n'.join(result)
        if k=='0-4':
            for name,key in [('水桶','minecraft:water_bucket'),('生牛肉','minecraft:beef')]:
                body=re.sub('(<p class="reading">[^<]*?)'+name,lambda m:m[1]+pic(key,name),body,count=1)
        if k=='2-7':body+='<p class="reading minor">第一次用砧板？看看'+link('2-4','怎么切菜')+'。</p>'
        if k=='2-4':body+='<p class="reading minor">找不到刀？看'+link('2-3')+'。</p>'
        if k=='7-0':body+='<p class="reading">'+link('8-7')+'</p>'
        return re.sub(r' title="(?:minecraft|orients_hotpot_chronicles):[^"]+"','',body)

    def web_tables(body):
        # 网页长表每组重印列名，游戏窄栏另按行高续表。
        def split(m):
            rows=re.findall(r'<tr>.*?</tr>',m[2],re.S)
            if len(rows)<=10:return m[0]
            n=(len(rows)+1)//2
            return ''.join(m[1]+''.join(rows[i:i+n])+'</tbody></table>' for i in range(0,len(rows),n))
        return re.sub(r'(<table class="readtable [^"]*"><thead>.*?</thead><tbody>)(.*?)</tbody></table>',split,body,flags=re.S)


    for k, entry in entries.items():
        body = render(k, copy[k], copy)
        if len(groups(k)) != body.count('class="rg"') or body.count('class="recipes"') != old[k].count('class="recipes"'):
            raise ValueError(f'{k} 配方组数量不符')
        if any(dest.replace(',', '-') not in entries for dest in re.findall(r'data-go="(\d+,\d+),', body)):
            raise ValueError(f'{k} 目录跳转越界')
        entry['title'] = titles[k]
        entry['html'] = web_tables(body)
        entry['reading'] = copy[k]
        if k == '6-9':
            entry['boiling'] = [v for group in bygroup(k) for v in group['v']]
        entry['tables'] = re.findall(r'<table class="readtable [^"]*">.*?</table>', body, re.S)
    return entries
