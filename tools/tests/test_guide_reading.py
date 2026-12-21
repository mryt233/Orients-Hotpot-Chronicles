"""作者：mryt233。直接检验生成的游戏书，不依赖历史页面或验收文件。"""
import json
from pathlib import Path
import unittest


class GuideReadingTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        root = Path(__file__).resolve().parents[2]
        path = root / 'common/src/main/resources/assets/orients_hotpot_chronicles/guide/zh_cn.json'
        cls.book = json.loads(path.read_text('utf8'))['categories']

    def blocks(self, cat, entry):
        return self.book[cat]['entries'][entry]['blocks']

    def test_cut_and_capacity(self):
        cut = [b for b in self.blocks(2, 4) if b['k'] == 'cells']
        self.assertEqual(len(cut), 17)
        self.assertTrue(all(b['widths'] == [36, 28, 48] for b in cut))
        self.assertIn('火腿肠\t1 刀\t3 片火腿肠片', [b['t'] for b in cut])
        rows = [b['t'] for b in self.blocks(1, 7) if b['k'] == 'cells']
        for pot, count in [('方心', 56), ('圆心', 44)]:
            self.assertIn(f'{pot}鸳鸯锅\t2\t圈外 {count}\n圈里 9', rows)

    def test_marks_and_navigation(self):
        self.assertEqual(sum(len(c['entries']) for c in self.book), 71)
        for ci, cat in enumerate(self.book):
            targets = [b['go'] for b in self.blocks(ci, 0) if 'go' in b]
            self.assertEqual(targets, [[ci, ei] for ei in range(1, len(cat['entries']))])
            for entry in cat['entries']:
                for b in entry['blocks']:
                    self.assertNotRegex(b.get('t', ''), r'\*\*|/give|/orientshotpot|\.json|@配方|@图')
                    for start, end in b.get('marks', []):
                        self.assertTrue(0 <= start < end <= len(b['t']))
        crab = self.blocks(2, 7)
        self.assertTrue(crab[-1]['minor'])
        self.assertEqual(len(crab[-1]['t'].splitlines()), 3)
        self.assertEqual(sum(b['k'] == 'tr' for b in self.blocks(6, 11)), 243)
        recipes = [b['recipe_id'] for b in self.blocks(4, 4) if 'recipe_id' in b]
        self.assertEqual(len(set(recipes)), 2)

    def test_times_and_starter(self):
        rows = self.blocks(6, 9)
        times = [float(b['time'].split()[0]) for b in rows if 'time' in b]
        self.assertTrue(times and times == sorted(times))
        self.assertTrue(any(b.get('result') == '熟螃蟹' and b['time'] == '5 秒' for b in rows))
        self.assertTrue(any('再煮 20 秒' in b['t'] for b in rows))
        self.assertEqual(sum(b.get('compact', False) for b in self.blocks(0, 4)), 3)

    def test_simple_mode_keeps_bean_source(self):
        beans = self.blocks(2, 10)
        self.assertTrue(any('野外能采到黄豆' in b.get('t', '') and 'requires_flag' not in b for b in beans))
        self.assertTrue(any(b.get('requires_flag') and '先磨豆浆' in b.get('t', '') for b in beans))
        for blocks in (beans, self.blocks(6, 8)):
            self.assertTrue(any(b.get('recipe_id', '').endswith(':cold_tofu_simple') for b in blocks))

    def test_marks_follow_second_occurrence(self):
        for entry, phrase in [(6, '3 点'), (9, '火腿肠'), (17, '5 秒')]:
            hits = [(b['t'], a) for b in self.blocks(2, entry) for a, z in b.get('marks', [])
                    if b['t'][a:z] == phrase and b['t'].count(phrase) > 1]
            self.assertTrue(any(t.rindex(phrase) == a for t, a in hits), phrase)
