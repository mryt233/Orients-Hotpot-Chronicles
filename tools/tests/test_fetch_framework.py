# 作者：mryt233。取件只使用本地内存夹具，不联网。
from __future__ import annotations

import copy
import hashlib
import io
import json
from pathlib import Path
import os
import runpy
import shutil
import subprocess
from unittest.mock import patch
import sys
from tempfile import TemporaryDirectory
import unittest

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import fetch_framework as fetch


class FetchFrameworkTest(unittest.TestCase):
    def setUp(self):
        self.tmp = TemporaryDirectory()
        self.addCleanup(self.tmp.cleanup)
        self.root = Path(self.tmp.name).resolve() / 'mod'
        (self.root / 'gradle').mkdir(parents=True)
        self.lock = copy.deepcopy(fetch.load_lock())
        self.data = {}
        for side, row in self.lock['artifacts'].items():
            b = ('夹具 ' + side).encode()
            row['size_bytes'] = len(b)
            row['sha256'] = hashlib.sha256(b).hexdigest()
            self.data[row['url']] = b
        self.manifest = {k: self.lock[k] for k in fetch.IDENTITY}
        self.manifest['immutable'] = True
        self.manifest['artifacts'] = {side: {k: row[k] for k in fetch.FIELDS} for side, row in self.lock['artifacts'].items()}
        self.set_manifest(self.manifest)
        self.lock_file = self.root / 'gradle/framework-lock.json'
        self.lock_file.write_text(json.dumps(self.lock), encoding='utf-8')
        self.target = fetch.cache_dir(self.root, self.lock)
        self.calls = []

    def set_manifest(self, value):
        self.data[self.lock['manifest_url']] = json.dumps(value).encode()

    def opener(self, url):
        self.calls.append(url)
        return io.BytesIO(self.data[url])

    def download(self):
        return fetch.fetch(self.root, opener=self.opener)

    def assert_unpublished(self):
        self.assertFalse(self.target.exists())
        self.assertEqual([], list(self.target.parent.glob('.incoming-*')))
        self.assertFalse((self.root / '.gradle/frozen-runtime').exists())

    def test_verifies_and_publishes_both_then_uses_existing_bundle_offline(self):
        self.manifest['artifacts']['fabric']['source'] = '../../ignored/remote-name.jar'
        self.set_manifest(self.manifest)
        self.assertEqual(self.target, self.download())
        fetch.verify_bundle(self.target, self.lock)
        self.assertEqual([self.lock['manifest_url'], *(r['url'] for r in self.lock['artifacts'].values())], self.calls)
        self.assertEqual({'manifest.json', *(r['filename'] for r in self.lock['artifacts'].values())}, {p.name for p in self.target.iterdir()})
        self.calls.clear()
        self.assertEqual(self.target, self.download())
        self.assertEqual([], self.calls)

    def test_manifest_cannot_choose_path_or_request_unlocked_artifact(self):
        self.manifest['artifacts']['fabric']['filename'] = '../escape.jar'
        self.set_manifest(self.manifest)
        with self.assertRaisesRegex(ValueError, '发布清单与消费锁不符'):
            self.download()
        self.assertEqual([self.lock['manifest_url']], self.calls)
        self.assert_unpublished()

    def test_wrong_version_and_malformed_manifest_rejected_before_jars(self):
        self.manifest['protocol_version'] = True
        self.set_manifest(self.manifest)
        with self.assertRaisesRegex(ValueError, '发布清单的版本'):
            self.download()
        self.data[self.lock['manifest_url']] = b'{"a":1,"a":2}'
        with self.assertRaisesRegex(ValueError, '重名键'):
            self.download()
        self.assertEqual([self.lock['manifest_url']] * 2, self.calls)
        self.assert_unpublished()

    def test_size_mismatch_or_same_size_wrong_hash_never_publishes_partial_bundle(self):
        row = self.lock['artifacts']['neoforge']
        for body in (b'x' * row['size_bytes'], b'x' * (row['size_bytes'] - 1), b'x' * (row['size_bytes'] + 1)):
            with self.subTest(size=len(body)):
                self.data[row['url']] = body
                with self.assertRaisesRegex(ValueError, '字节上限|大小或 SHA-256'):
                    self.download()
                self.assert_unpublished()

    def test_manifest_response_has_a_hard_limit(self):
        self.data[self.lock['manifest_url']] = b'x' * (fetch.MANIFEST_LIMIT + 16)
        with self.assertRaisesRegex(ValueError, '超过字节上限'):
            self.download()
        self.assert_unpublished()

    def test_corrupt_preexisting_cache_is_not_replaced(self):
        self.download()
        row = self.lock['artifacts']['fabric']
        jar = self.target / row['filename']
        altered = b'x' * row['size_bytes']
        jar.write_bytes(altered)
        self.calls.clear()
        with self.assertRaisesRegex(ValueError, 'SHA-256 不符'):
            self.download()
        self.assertEqual(altered, jar.read_bytes())
        self.assertEqual([], self.calls)

    def test_workspace_and_unlocked_url_do_not_start_download(self):
        sibling = self.root.parent / 'framework'
        sibling.mkdir()
        with self.assertRaisesRegex(ValueError, '同级 framework'):
            self.download()
        sibling.rmdir()
        self.lock['artifacts']['fabric']['url'] = 'https://example.invalid/unlocked'
        self.lock_file.write_text(json.dumps(self.lock), encoding='utf-8')
        with self.assertRaisesRegex(ValueError, '消费锁制品信息无效'):
            self.download()
        self.assertEqual([], self.calls)
        self.assert_unpublished()

    def test_local_reader_never_fills_from_lower_priority(self):
        cache = self.download()
        sibling = self.root.parent / 'framework' / 'dist' / '1.21.1' / self.lock['runtime_version']
        sibling.parent.mkdir(parents=True)
        shutil.copytree(cache, sibling)
        (sibling / self.lock['artifacts']['neoforge']['filename']).unlink()
        with patch.dict(os.environ, {}, clear=True):
            self.assertEqual(sibling, fetch.resolve_local(self.root, self.lock))
            with self.assertRaises(FileNotFoundError):
                fetch.bundle_bytes(fetch.resolve_local(self.root, self.lock), self.lock)
            os.environ['ORIENT_FRAMEWORK_DIR'] = str(cache)
            self.assertEqual(set(fetch.SIDES), set(fetch.bundle_bytes(fetch.resolve_local(self.root, self.lock), self.lock)))
            os.environ['ORIENT_FRAMEWORK_DIR'] = '  '
            with self.assertRaisesRegex(ValueError, '显式设置但为空'):
                fetch.resolve_local(self.root, self.lock)

    @staticmethod
    def link_dir(link, target):
        if os.name == 'nt':
            subprocess.run(['cmd.exe', '/d', '/c', 'mklink', '/J', str(link), str(target)],
                           check=True, capture_output=True)
        else:
            link.symlink_to(target, target_is_directory=True)

    def test_default_script_root_keeps_ancestor_link_for_validation(self):
        # mryt233 改：从联接进入工程时，不得用已解析的真实路径跳过祖先校验。
        tools = self.root / 'tools'
        tools.mkdir()
        shutil.copy2(fetch.__file__, tools / 'fetch_framework.py')
        entry = self.root.parent / 'linked-project'
        self.link_dir(entry, self.root)
        script = runpy.run_path(str(entry / 'tools/fetch_framework.py'))
        self.assertEqual(entry, script['ROOT'])
        with self.assertRaisesRegex(ValueError, '重解析路径'):
            script['load_lock']()

    # mryt233 改：两端共用同一组本地路径夹具；每个错误来源下都有可用的低优先级缓存。
    def local_cases(self):
        bundle = self.download()
        sibling = Path('framework/dist') / self.lock['mc_version'] / self.lock['runtime_version']

        def project(name):
            root = self.root.parent / name / 'mod'
            shutil.copytree(self.root, root)
            return root

        link_dir = self.link_dir
        # 非关键说明字段中的非法字节也应被拒绝；不能仅靠 SHA-256 等关键字段碰巧不匹配。
        for name in ('锁', '清单'):
            root = project('非法编码-' + name)
            path = root / 'gradle/framework-lock.json' if name == '锁' else fetch.cache_dir(root, self.lock) / 'manifest.json'
            path.write_bytes(path.read_bytes().replace(b'{', b'{"note":"\xff",', 1))
            yield root, None, None
        yield self.root, None, bundle
        root = project('同级 前置')
        dist = shutil.copytree(bundle, root.parent / sibling)
        yield root, None, dist
        explicit = shutil.copytree(bundle, root / '指定 冻结件')
        yield root, str(explicit), explicit
        yield root, ' ./指定 冻结件 ', explicit
        yield root, ' ', None
        yield root, 'missing', None
        link_dir(root / 'linked', explicit)
        yield root, 'linked', None
        link_dir(root / 'ancestor', root.parent / 'framework')
        yield root, str(Path('ancestor') / sibling.relative_to('framework')), None
        root = project('缺件')
        dist = shutil.copytree(bundle, root.parent / sibling)
        (dist / self.lock['artifacts']['neoforge']['filename']).unlink()
        yield root, None, None
        root = project('缺版本的联接')
        empty = root / 'empty'
        empty.mkdir()
        link_dir(root.parent / 'framework', empty)
        yield root, None, None
        root = project('缓存联接')
        actual = (root / '.gradle').rename(root / 'actual')
        link_dir(root / '.gradle', actual)
        yield root, None, None
        root = project('锁目录联接')
        actual = (root / 'gradle').rename(root / 'actual')
        link_dir(root / 'gradle', actual)
        yield root, None, None
        # 支持文件符号链接的系统用真链接指向字节正确的文件；Windows 缺权限时验证非普通叶节点。
        for leaf in ('manifest.json', *(row['filename'] for row in self.lock['artifacts'].values()),
                     'gradle/framework-lock.json'):
            root = project('叶节点-' + Path(leaf).name)
            path = root / leaf if leaf.startswith('gradle/') else fetch.cache_dir(root, self.lock) / leaf
            actual = path.rename(root / 'original')
            try:
                path.symlink_to(actual)
            except OSError as error:
                if getattr(error, 'winerror', None) != 1314:
                    raise
                path.mkdir()
            yield root, None, None

    def test_python_local_path_policy(self):
        for root, override, expected in self.local_cases():
            with self.subTest(root=root, override=override), patch.dict(os.environ, {}, clear=True):
                if override is not None:
                    os.environ['ORIENT_FRAMEWORK_DIR'] = override

                def read():
                    lock = fetch.load_lock(root)
                    return fetch.bundle_bytes(fetch.resolve_local(root, lock), lock)

                if expected is None:
                    with self.assertRaises((OSError, ValueError)):
                        read()
                else:
                    self.assertEqual({expected}, {p.parent for p, _ in read().values()})

    def test_gradle_local_path_policy_offline(self):
        # 仅运行取件脚本，不执行 Gradle、不加载工程或插件、无下载。复用 Wrapper 本地的 Groovy。
        from project_env import jdk21
        java = jdk21() / 'bin' / ('java.exe' if os.name == 'nt' else 'java')
        home = Path(os.environ.get('GRADLE_USER_HOME', Path.home() / '.gradle'))
        lib = next((home / 'wrapper/dists').glob('gradle-8.12.1-*/**/gradle-8.12.1/lib'), None)
        if not java.is_file() or lib is None:
            self.skipTest('本机缺少 JDK 21 或离线 Wrapper 库')
        cases = list(self.local_cases())
        fixtures = self.root.parent / 'paths.json'
        fixtures.write_text(json.dumps(cases, default=str), encoding='utf-8')
        harness = self.root.parent / 'verify.groovy'
        harness.write_text('''// 作者：mryt233
import groovy.json.JsonSlurper
import org.gradle.api.GradleException

def script = new GroovyShell().parse('import org.gradle.api.GradleException;' + new File(args[0]).getText('UTF-8'))
new JsonSlurper().parse(new File(args[1])).each { root, override, expected ->
    def extra = [:]
    script.binding = new Binding([
        rootProject: [projectDir: new File(root), minecraft_version: '1.21.1'],
        providers: [environmentVariable: { key -> [getOrNull: { override }] }],
        logger: [lifecycle: { message -> }], ext: extra])
    try {
        script.run()
        def jar = extra.frameworkJar('fabric')
        assert expected != null && jar.parentFile == new File(expected) : "${root} ${override} ${jar}"
    } catch (GradleException | IOException failure) {
        if (expected != null) throw failure
    }
}
''', encoding='utf-8')
        result = subprocess.run([str(java), '-Dfile.encoding=UTF-8', '-cp', str(lib / '*'), 'groovy.ui.GroovyMain',
                                 str(harness), str(fetch.ROOT / 'gradle/framework.gradle'), str(fixtures)],
                                cwd=self.root.parent, capture_output=True, timeout=60)
        self.assertEqual(0, result.returncode, result.stderr.decode('utf-8', errors='replace'))

    def test_redirect_policy_accepts_release_assets_not_downgrade_or_other_origin(self):
        fetch.https_only('https://release-assets.githubusercontent.com/asset')
        for url in ('http://github.com/asset', 'https://example.invalid/asset', 'https://user@github.com/asset', 'https://github.com:80/asset'):
            with self.subTest(url=url), self.assertRaises(ValueError):
                fetch.https_only(url)


if __name__ == '__main__':
    unittest.main()
