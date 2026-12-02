"""主工程翻译快照边界与数值语言键识别。作者：mryt233"""
import json
import os
import sys
import tempfile
import unittest
from pathlib import Path
from unittest.mock import patch

TOOLS = Path(__file__).resolve().parents[1]
sys.path.insert(0, str(TOOLS))
from check_unused import MODID, bounded_text_keys

if (TOOLS / 'translate_sync.py').is_file():
    import translate_sync as sync
else:
    sync = None


class TranslationHandoffTests(unittest.TestCase):
    @unittest.skipIf(sync is None, "翻译交接入口只在本地工作区提供")
    def test_protected_snapshot_never_descends_into_excluded_directories(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp)
            forbidden = [root / n for n in ('version-ports', 'mod2', '163Bedrock dev')]
            forbidden.append(root / 'mod' / 'version-ports')
            for p in forbidden:
                p.mkdir(parents=True); (p / 'unrelated').touch()
            (root / 'mod' / 'keep').touch()
            original = os.scandir
            def scandir(p):
                self.assertNotIn(Path(p), forbidden)
                return original(p)
            with patch.object(sync, 'ROOT', root), patch('os.scandir', scandir):
                self.assertEqual({str(Path('mod/keep'))}, set(sync.snapshot(sync.PROTECTED_SCOPE)))

    @unittest.skipIf(sync is None, "翻译交接入口只在本地工作区提供")
    def test_check_reuses_the_export_policy_and_ignores_only_its_own_snapshot(self):
        with tempfile.TemporaryDirectory() as tmp:
            root = Path(tmp); baseline = root / 'mod' / 'baseline'; version = 'test'
            where = baseline / version; where.mkdir(parents=True)
            (where / 'scope.json').write_text(json.dumps(sync.PROTECTED_SCOPE))
            file = where / 'snapshot.json'
            (root / 'mod2').mkdir(); (root / 'mod2' / 'ignore').touch()
            with patch.object(sync, 'ROOT', root), patch.object(sync, 'BASELINE', baseline):
                sync.dump(file, sync.snapshot(sync.PROTECTED_SCOPE, file))
                self.assertTrue(sync.check(version))
                (root / 'mod' / 'new-source').touch()
                self.assertFalse(sync.check(version))

    def test_clamped_keys_do_not_exempt_other_levels_or_prefixes(self):
        sample = 'static final int LEVEL_MAX = 3; key("spicy." + Math.max(0, Math.min(LEVEL_MAX, level)))'
        self.assertEqual(bounded_text_keys(sample), {f'text.{MODID}.spicy.{n}' for n in range(4)})
        self.assertFalse(bounded_text_keys(sample.replace('LEVEL_MAX, level', 'UNKNOWN, level')))
