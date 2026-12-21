# 作者：mryt233。验证直接嵌入、拒绝覆盖、只读列表与开发版归档。
import contextlib
import io
import json
from pathlib import Path
import sys
import tempfile
import unittest
from unittest.mock import patch
import zipfile

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import build_candidates as packaging


def inputs(root, version):
    paths, frozen = {}, {}
    for side in packaging.SIDES:
        spec=packaging.LOCK['artifacts'][side]
        raw=root/f'raw-{side}.jar'
        if side=='fabric':
            files={'fabric.mod.json':json.dumps({'id':packaging.MODID,'version':version,
                'depends':{'orient_framework':spec['dependency_range']},'entrypoints':{'modmenu':['test.Menu']}}).encode(),
                'META-INF/MANIFEST.MF':b'Fabric-Mapping-Namespace: intermediary'}
        else:
            files={'META-INF/neoforge.mods.toml':f'[[mods]]\nmodId="{packaging.MODID}"\nversion="{version}"\n[[dependencies.{packaging.MODID}]]\nmodId="orient_framework"\nversionRange="{spec["dependency_range"]}"\n'.encode()}
        packaging.write_jar(raw,{**files,'content.txt':b'hotpot'})
        paths[side]=raw
        frozen[side]=(root/spec['filename'],b'framework '+side.encode())
    return paths,frozen


class PackagingTests(unittest.TestCase):
    def test_default_and_release_embed_once(self):
        for args in ([], ['--release'], ['--compile'], ['--compile','--release']):
            with self.subTest(args=args),patch.object(sys,'argv',['build_candidates.py',*args]),patch.object(packaging,'build_release') as build:
                self.assertEqual(packaging.main(),0)
                build.assert_called_once_with(out=None,compile='--compile' in args)

    def test_single_jars_metadata_and_archive_buckets(self):
        for version,bucket in (('1.0.0-r141','r100-r149'),('1.0.0-r149','r100-r149'),('1.0.0-r150-hotfix1','r150-r199'),('0.2.2-alpha',None)):
            with self.subTest(version=version),tempfile.TemporaryDirectory() as folder:
                root=Path(folder).resolve(); dev=root/'dev'; per=root/'per'
                raws,frozen=inputs(root,version)
                history=dev/'fabric/mod/r100-r149/old.jar';history.parent.mkdir(parents=True);history.write_bytes(b'keep history')
                with patch.multiple(packaging,ROOT=root,DEV_DIR=dev,PER_DIR=per),patch.object(packaging,'mod_version',return_value=version), \
                    patch.object(packaging,'production_jar',side_effect=lambda side,_:raws[side]),patch.object(packaging,'framework_bundle',return_value=frozen),contextlib.redirect_stdout(io.StringIO()):
                    result=packaging.build_release()
                    self.assertEqual(len(result),4 if bucket else 2)
                    self.assertEqual(history.read_bytes(),b'keep history')
                    for side in packaging.SIDES:
                        spec=packaging.LOCK['artifacts'][side]
                        expected=f'{packaging.MODID}-1.21.1-{side}-{version}.jar'
                        path=result[f'dev-{side}' if bucket else f'per-{side}']
                        self.assertEqual(path,(dev/side/'mod'/bucket if bucket else per/version)/expected)
                        nested='META-INF/jars/'+spec['filename']
                        with zipfile.ZipFile(path) as jar:
                            self.assertEqual({n for n in jar.namelist() if n.endswith('.jar')},{nested})
                            self.assertEqual(jar.read(nested),frozen[side][1]);self.assertEqual(jar.read('content.txt'),b'hotpot')
                            if side=='fabric':
                                meta=json.loads(jar.read('fabric.mod.json'))
                                self.assertEqual(meta['entrypoints']['modmenu'],['test.Menu'])
                                self.assertEqual(meta['jars'],[{'file':nested}])
                            else:self.assertEqual(json.loads(jar.read('META-INF/jarjar/metadata.json')),packaging.jarjar_metadata(packaging.LOCK))
                        if bucket:self.assertEqual((dev/side/'framework'/bucket/spec['filename']).read_bytes(),frozen[side][1])
                    with self.assertRaisesRegex(ValueError,'拒绝覆盖'):packaging.build_release()

    def test_missing_candidates_fail_before_single_jar(self):
        with tempfile.TemporaryDirectory() as folder:
            root=Path(folder).resolve();out=root/'build/m1'
            with patch.object(packaging,'ROOT',root),patch.object(packaging,'framework_bundle',side_effect=ValueError('缺少锁定输入')):
                with self.assertRaisesRegex(ValueError,'缺少锁定输入'):packaging.build_release(out=out)
            self.assertFalse(out.exists())

    def test_list_remains_read_only(self):
        with patch.object(sys,'argv',['build_candidates.py','list','--compile']),patch.object(packaging,'build_release') as build:
            self.assertEqual(packaging.main(),0);build.assert_not_called()

    def test_raw_double_embed_and_devtest_rejected(self):
        with tempfile.TemporaryDirectory() as folder:
            for bad in ('META-INF/jars/duplicate.jar','x/devtest/Opt4Probe.class','cn/blockforge/orient/framework/Pure.class','snownee/jade/Api.class'):
                raw=Path(folder)/f'{bad.rsplit("/",1)[-1]}.jar'
                packaging.write_jar(raw,{bad:b'not delivered'})
                with self.subTest(bad=bad),self.assertRaisesRegex(ValueError,'混入'):
                    packaging.embed('fabric','1.0.0-r158',raw,b'freeze')


if __name__=='__main__':unittest.main()
