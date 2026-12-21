"""前置类成员链接门禁的正、负对照。作者：mryt233。"""
import contextlib
import io
import os
from pathlib import Path
import shutil
import subprocess
import sys
import tempfile
import unittest
import zipfile

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import check_runtime_abi as abi

OWNER = abi.PREFIX + 'Child'
PARENT = abi.PREFIX + 'Parent'
IFACE = abi.PREFIX + 'Api'
OBJECT = 'java/lang/Object'
CALLER = 'consumer/Use'


def info(name, members=None, base=OBJECT, interfaces=(), flags=abi.PUBLIC):
    return abi.ClassInfo(name, base, interfaces, flags, members or {}, set())


class MemberResolutionTest(unittest.TestCase):
    def setUp(self):
        self.types = {OBJECT: info(OBJECT, base=None), CALLER: info(CALLER),
                      IFACE: info(IFACE, {('method', 'api', '()I'): abi.PUBLIC,
                                          ('method', 'factory', '()I'): abi.PUBLIC | abi.STATIC},
                                  flags=abi.PUBLIC | abi.INTERFACE),
                      PARENT: info(PARENT, {('method', 'work', '()I'): abi.PUBLIC,
                                            ('method', '<init>', '(I)V'): abi.PUBLIC}),
                      OWNER: info(OWNER, {('method', 'work', '()I'): abi.PUBLIC,
                                          ('field', 'count', 'I'): abi.PUBLIC | abi.STATIC},
                                  PARENT, (IFACE,))}
        self.old = dict(self.types)

    def status(self, kind='method', name='work', desc='()I', static=False, owner=OWNER):
        return abi.check(self.types, self.old, CALLER, abi.Ref(kind, owner, name, desc, static))[0]

    def test_deleted_method_is_missing_not_found_on_object(self):
        for name in (OWNER, PARENT):
            self.types[name] = self.types[name]._replace(members={})
        self.assertEqual(self.status(), abi.Status.MISSING)

    def test_unknown_external_parent_is_not_a_hit(self):
        self.types[OWNER] = info(OWNER, base='vendor/Unknown')
        self.assertEqual(self.status(), abi.Status.UNKNOWN)

    def test_access_reduction_and_static_mismatch_fail(self):
        for flags in (abi.PRIVATE, 0, abi.PROTECTED, abi.PUBLIC | abi.STATIC):
            with self.subTest(flags=flags):
                self.types[OWNER] = info(OWNER, {('method', 'work', '()I'): flags}, PARENT)
                self.assertEqual(self.status(), abi.Status.MISSING)

    def test_only_parent_constructor_is_not_inherited(self):
        self.assertEqual(self.status('constructor', '<init>', '(I)V'), abi.Status.MISSING)
        self.assertEqual(self.status('constructor', '<init>', '(I)V', owner=PARENT), abi.Status.HIT)

    def test_field_kind_static_and_descriptor(self):
        self.assertEqual(self.status('field', 'count', 'I', True), abi.Status.HIT)
        self.assertEqual(self.status('field', 'count', 'I'), abi.Status.MISSING)
        self.assertEqual(self.status('field', 'count', 'J', True), abi.Status.MISSING)
        self.assertEqual(self.status('method', 'count', 'I', True), abi.Status.MISSING)

    def test_nearest_declaration_wins_even_when_inaccessible(self):
        self.types[OWNER] = info(OWNER, {('method', 'work', '()I'): abi.PRIVATE}, PARENT)
        self.assertEqual(self.status(), abi.Status.MISSING)
        self.types[OWNER] = info(OWNER, base=PARENT)
        self.assertEqual(self.status(), abi.Status.HIT)

    def test_interface_default_is_inherited_but_static_is_not(self):
        self.assertEqual(self.status(name='api'), abi.Status.HIT)
        self.assertEqual(self.status(name='factory', static=True), abi.Status.MISSING)
        self.assertEqual(self.status('interface', 'factory', static=True, owner=IFACE), abi.Status.HIT)
        self.assertEqual(self.status('method', 'factory', static=True, owner=IFACE), abi.Status.MISSING)

    def test_missing_owner_and_nonpublic_owner_fail(self):
        self.assertEqual(self.status(owner='absent'), abi.Status.MISSING)
        self.types[OWNER] = self.types[OWNER]._replace(flags=0)
        self.assertEqual(self.status(kind='class'), abi.Status.MISSING)

    def test_unknown_invocation_kind_needs_old_declaration(self):
        self.assertEqual(self.status(static=None), abi.Status.HIT)
        self.old.clear()
        self.assertEqual(self.status(static=None), abi.Status.UNKNOWN)

    def test_protected_member_accepts_subclass_rejects_unrelated(self):
        self.types[PARENT] = info(PARENT, {('method', 'hook', '()I'): abi.PROTECTED})
        self.assertEqual(self.status(name='hook'), abi.Status.MISSING)
        self.types[CALLER] = info(CALLER, base=OWNER)
        self.assertEqual(self.status(name='hook'), abi.Status.HIT)


class BinaryGateTest(unittest.TestCase):
    @classmethod
    def setUpClass(cls):
        output = abi.ROOT / 'build'
        cls.tmp = tempfile.TemporaryDirectory(dir=output if output.is_dir() else abi.ROOT)
        cls.addClassCleanup(cls.tmp.cleanup)
        folder = Path(cls.tmp.name)
        javac = Path(os.environ.get('JAVA_HOME', '')) / 'bin' / ('javac.exe' if os.name == 'nt' else 'javac')
        javac = str(javac) if javac.is_file() else shutil.which('javac')
        if not javac:
            raise RuntimeError('二进制负对照需要本地 JDK')
        api = 'package cn.blockforge.orient.framework;\n'
        (folder / 'Parent.java').write_text(api + 'public class Parent { public Parent(int n) {} }')
        prefix = api + 'public class Child extends Parent {'
        good = (' public Child(int n) { super(n); } public int gone() { return 3; }'
                ' public static int count; public static int visible() { return 7; }'
                ' public static int viaHandle() { return 1; } }')
        bad = (' public Child() { super(0); } public int count; private static int visible() { return 7; }'
               ' public int viaHandle() { return 1; } }')
        use = ('package consumer; import cn.blockforge.orient.framework.Child;'
               'public class Use { public static int run(int n) {'
               'java.util.function.IntSupplier ref = Child::viaHandle;'
               'switch(n) { case -100: return Child.visible(); case 200: return Child.count;'
               ' default: return new Child(n).gone() + ref.getAsInt(); } } }')
        (folder / 'Use.java').write_text(use)
        cls.good, cls.bad = folder / 'good', folder / 'bad'
        for out, src in ((cls.good, good), (cls.bad, bad)):
            (folder / 'Child.java').write_text(prefix + src)
            sources = ['Parent.java', 'Child.java'] + (['Use.java'] if out == cls.good else [])
            subprocess.run([javac, '-proc:none', '-g:none', '-d', str(out), *sources], cwd=folder,
                           check=True, capture_output=True)
        cls.jar = folder / 'consumer.jar'
        with zipfile.ZipFile(cls.jar, 'w') as z:
            z.write(cls.good / 'consumer/Use.class', 'consumer/Use.class')

    def gate(self, classes):
        buf = io.StringIO()
        types = abi.class_map(abi.read_classes(classes))
        with zipfile.ZipFile(abi.jdk21()/'jmods/java.base.jmod') as base:
            types['java/lang/Object'] = abi.parse_class(base.read('classes/java/lang/Object.class'))
        with contextlib.redirect_stdout(buf):
            code = 0 if abi.inspect_jar(self.jar, types) else 1
        return code, buf.getvalue()

    def test_unidentified_fixture_cannot_replace_the_locked_runtime_in_cli(self):
        with contextlib.redirect_stdout(io.StringIO()) as buf:
            self.assertEqual(abi.main([str(self.jar),'--classes',str(self.good)]),2)
        self.assertIn('不能确定内容包加载器',buf.getvalue())

    def test_real_consumer_links_to_original_runtime(self):
        code, output = self.gate(self.good)
        self.assertEqual(code, 0, output)
        self.assertIn('全部命中', output)

    def test_real_consumer_rejects_five_changes_without_old_runtime(self):
        code, output = self.gate(self.bad)
        self.assertEqual(code, 1, output)
        for member in ('<init>', 'gone', 'visible', 'count', 'viaHandle'):
            self.assertIn('Child.' + member, output, output)
        self.assertNotIn('全部命中', output)


if __name__ == '__main__':
    unittest.main()
