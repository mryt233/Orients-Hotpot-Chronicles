"""涮煮与普通热源的指南回归。作者：mryt233"""
import html
import json
from pathlib import Path
import re
import sys
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import build_tutorial_book as book
import gen_guide_book as guide


class PotGuideTest(unittest.TestCase):
    def setUp(self):
        book.set_lang('zh_cn')
        self.addCleanup(book.set_lang, 'zh_cn')
        self.recipes = book.load_recipes_all()

    def test_default_tiers_and_overcook(self):
        rows = {raw: (ticks, over) for raw, _, _, ticks, over in book.pot_rows(self.recipes)}
        for raw, expected in [('beef_loin_slice', 50), ('fatty_beef_roll', 100), ('crab', 100),
                              ('crab_meat', 100), ('crispy_pork', 150), ('beef_loin', 200),
                              ('zhe_er_gen_slice', 200)]:
            self.assertEqual(rows[guide.full(raw)][0], expected)
        self.assertEqual(rows[guide.full('cold_tofu')], (200, 600))
        balls = [v for k, v in rows.items() if k.endswith('ball')]
        self.assertEqual([v[0] for v in balls], [200] * 8)

    def test_config_beats_recipe_and_unknown_is_not_ten_seconds(self):
        for key, recipe, _ in self.recipes:
            if key == 'pot_boiling/crab':
                recipe['cook_ticks'] = 400
        other = {'type': guide.full('pot_boiling'), 'ingredient': {'item': 'other:crab'},
                 'result': {'id': 'other:cooked_crab'}}
        self.recipes.append(('other', other, False))
        def times():
            return {raw: ticks for raw, _, _, ticks, _ in book.pot_rows(self.recipes)}
        self.assertEqual(times()[guide.full('crab')], 100)
        self.assertIsNone(times()['other:crab'])
        other['cook_ticks'] = 75
        self.assertEqual(times()['other:crab'], 75)

    def test_three_languages_match_both_books(self):
        defaults, _ = book.default_pot_ticks()
        for lang in ('zh_cn', 'zh_tw', 'en'):
            with self.subTest(lang=lang):
                book.set_lang(lang)
                title = book.L('锅内涮煮')
                sections = {name: rows for name, _, rows in guide.recipe_sections(lang)}
                rows = {b['icon']: b['t'] for b in sections[title] if b['k'] == 'tr'}
                page = next(body for name, _, body in book.recipe_book_entries() if name == title)
                cards = json.loads(html.unescape(re.search('data-g="([^"]+)"', page)[1]))['v']
                notes = {c['mat'][0].removeprefix('icon:'): c['note'] for c in cards}
                for raw, ticks in defaults.items():
                    self.assertIn('%g' % (ticks / 20), notes[raw])
                    self.assertIn('%g' % (ticks / 20), rows[raw])
                    if raw != guide.full('cold_tofu'):
                        self.assertIn(notes[raw], rows[raw])
                self.assertNotRegex(page + str(rows), r'仅锅中|僅鍋中|(?i:hotpot only|pot-only)')
                stove = {b['icon']: b['t'] for b in sections[book.L('烹饪')] if b['k'] == 'tr'}
                for item in ('crab', 'crab_meat', 'zhe_er_gen_slice'):
                    self.assertEqual(re.findall(r'\d+', stove[guide.full(item)]), ['10', '5', '30'])
                self.assertEqual(len(rows), len(defaults) + 1)  # 另列无固定锅内时间的原版海带
