"""作者：mryt233。火锅本体对同映射的锁定前置的静态 ABI 门禁。

缺框架、零调用、未知继承链均不算通过。--classes 只补外部父类，不代替冻结制品。
"""
from __future__ import annotations

import argparse
import io
import os
import struct
import sys
import zipfile
from enum import Enum
from pathlib import Path
from typing import NamedTuple
from project_env import framework_bundle, jdk21

ROOT = Path(__file__).resolve().parent.parent
PREFIX = 'cn/blockforge/orient/framework/'
DEFAULT_JARS = [ROOT / f'build/libs/lastest/per/1.21.1/{v}/orients_hotpot_chronicles-1.21.1-neoforge-{v}.jar'
                for v in ('0.3.2-alpha', '0.4.0-beta')]
PUBLIC, PRIVATE, PROTECTED, STATIC, INTERFACE, ABSTRACT = 1, 2, 4, 8, 0x200, 0x400


class Status(Enum):
    HIT = '命中'
    UNKNOWN = '未验证'
    MISSING = '缺失'


class Ref(NamedTuple):
    kind: str
    owner: str
    name: str = ''
    desc: str = ''
    static: bool | None = None


class ClassInfo(NamedTuple):
    name: str
    base: str | None
    interfaces: tuple
    flags: int
    members: dict
    refs: set


def u2(data, pos):
    return struct.unpack_from('>H', data, pos)[0]


def u4(data, pos):
    return struct.unpack_from('>I', data, pos)[0]


# 操作数长度不含操作码；switch 按 Code 数组起点对齐而非按 class 文件对齐。
OPERANDS = {op: 1 for op in (0x10, 0x12, *range(0x15, 0x1a), *range(0x36, 0x3b), 0xa9, 0xbc)}
OPERANDS.update(dict.fromkeys((0x11, 0x13, 0x14, 0x84, *range(0x99, 0xa9), *range(0xb2, 0xb9),
                               0xbb, 0xbd, 0xc0, 0xc1, 0xc6, 0xc7), 2))
OPERANDS.update(dict.fromkeys((0xb9, 0xba, 0xc8, 0xc9), 4))
OPERANDS[0xc5] = 3


def instructions(code):
    pos = 0
    while pos < len(code):
        op = code[pos]
        if 0xb2 <= op <= 0xb9:
            yield u2(code, pos + 1), op in (0xb2, 0xb3, 0xb8)
        if op in (0xaa, 0xab):
            start = (pos + 4) & ~3
            if op == 0xaa:
                low, high = struct.unpack_from('>ii', code, start + 4)
                if low > high:
                    raise ValueError('tableswitch 范围无效')
                pos = start + 12 + 4 * (high - low + 1)
            else:
                pos = start + 8 + 8 * u4(code, start + 4)
        elif op == 0xc4:
            pos += 6 if code[pos + 1] == 0x84 else 4
        else:
            if op > 0xc9:
                raise ValueError(f'无效操作码 {op}')
            pos += 1 + OPERANDS.get(op, 0)
        if pos > len(code):
            raise ValueError('字节码指令截断')


def parse_class(data):
    if data[:4] != b'\xca\xfe\xba\xbe':
        raise ValueError('class 文件头无效')
    count = u2(data, 8)
    pool = [None] * count
    i, pos = 1, 10
    usage = {}
    while i < count:
        tag = data[pos]
        pos += 1
        if tag == 1:
            length = u2(data, pos)
            raw = data[pos + 2:pos + 2 + length].replace(b'\xc0\x80', b'\0')
            pool[i] = (tag, raw.decode('utf-8', 'surrogatepass'))
            pos += 2 + length
        elif tag in (3, 4):
            pos += 4
        elif tag in (5, 6):
            pos += 8
            i += 1
        elif tag in (7, 8, 16, 19, 20):
            pool[i] = (tag, u2(data, pos))
            pos += 2
        elif tag in (9, 10, 11, 12, 17, 18):
            pool[i] = (tag, u2(data, pos), u2(data, pos + 2))
            pos += 4
        elif tag == 15:
            usage.setdefault(u2(data, pos + 1), set()).add(data[pos] in (2, 4, 6))
            pos += 3
        else:
            raise ValueError(f'未知常量池标签 {tag}')
        i += 1

    def cls(index):
        return pool[pool[index][1]][1]

    access, this, super_, n = struct.unpack_from('>HHHH', data, pos)
    pos += 8
    interfaces = tuple(cls(u2(data, pos + 2 * k)) for k in range(n))
    pos += 2 * n
    members = {}
    for kind in ('field', 'method'):
        n = u2(data, pos)
        pos += 2
        for _ in range(n):
            flags, name, desc, attrs = struct.unpack_from('>HHHH', data, pos)
            pos += 8
            members[kind, pool[name][1], pool[desc][1]] = flags
            for _ in range(attrs):
                attr, length = struct.unpack_from('>HI', data, pos)
                pos += 6
                if pool[attr][1] == 'Code':
                    code = data[pos + 8:pos + 8 + u4(data, pos + 4)]
                    for index, static in instructions(code):
                        usage.setdefault(index, set()).add(static)
                pos += length

    refs = set()
    for index, entry in enumerate(pool):
        if not entry:
            continue
        if entry[0] == 7:
            name = cls(index)
            if name.startswith(PREFIX):
                refs.add(Ref('class', name))
        elif entry[0] in (9, 10, 11):
            owner = cls(entry[1])
            if owner.startswith(PREFIX):
                _, name, desc = pool[entry[2]]
                kind = {9: 'field', 10: 'method', 11: 'interface'}[entry[0]]
                if pool[name][1] == '<init>':
                    kind = 'constructor'
                for static in usage.get(index, (None,)):
                    refs.add(Ref(kind, owner, pool[name][1], pool[desc][1], static))
    return ClassInfo(cls(this), cls(super_) if super_ else None, interfaces, access, members, refs)


def parse(data):
    """保留历史只读清册使用的五项返回格式；门禁本身使用含访问标志与指令类型的 parse_class。"""
    c = parse_class(data)
    refs = {('method' if r.kind in ('constructor', 'interface') else r.kind, r.owner, r.name, r.desc) for r in c.refs}
    return c.name, c.base, list(c.interfaces), {(n, d) for _, n, d in c.members}, sorted(refs)


def read_classes(source):
    if source.is_dir():
        return {f.relative_to(source).as_posix(): f.read_bytes() for f in source.rglob('*.class')}
    with zipfile.ZipFile(source) as jar:
        return {name: jar.read(name) for name in jar.namelist() if name.endswith('.class')}


def class_map(raw):
    return {c.name: c for c in (parse_class(data) for name, data in raw.items() if not name.startswith('META-INF/'))}


def resolve(types, owner, ref):
    """返回状态及实际声明类和访问标志。未知父类可能遮住后继候选，不能跳过。"""
    key = ('field' if ref.kind == 'field' else 'method', ref.name, ref.desc)
    unknown, missing = (Status.UNKNOWN, None, None), (Status.MISSING, None, None)

    def direct(name):
        if name not in types:
            return unknown
        if key in types[name].members:
            return Status.HIT, name, types[name].members[key]
        return missing

    def field(name, seen):
        hit = direct(name)
        if hit != missing or name in seen:
            return hit
        c = types[name]
        for parent in (*c.interfaces, None if c.flags & INTERFACE else c.base):
            if parent:
                hit = field(parent, seen | {name})
                if hit != missing:
                    return hit
        return missing

    if ref.kind == 'field':
        return field(owner, set())
    if ref.kind == 'constructor':
        return direct(owner)
    parents, seen = [], set()
    while owner and owner not in seen:
        seen.add(owner)
        hit = direct(owner)
        if hit != missing:
            return hit
        c = types[owner]
        parents.extend(c.interfaces)
        if c.flags & INTERFACE:
            obj = direct('java/lang/Object')
            if obj == unknown or (obj[0] == Status.HIT and obj[2] & PUBLIC and not obj[2] & STATIC):
                return obj
            break
        owner = c.base

    candidates = {}
    for name in parents:
        if name in seen:
            continue
        seen.add(name)
        hit = direct(name)
        if hit == unknown:
            return unknown
        if hit[0] == Status.HIT and not hit[2] & (PRIVATE | STATIC):
            candidates[name] = hit
        parents.extend(types[name].interfaces)
    # 只留下最特定的超接口声明；冲突的默认实现不能证明兼容。
    supers = {base for name in candidates for base in ancestors(types, name)}
    maxima = [hit for name, hit in candidates.items() if name not in supers]
    concrete = [hit for hit in maxima if not hit[2] & ABSTRACT]
    return unknown if len(concrete) > 1 else next(iter(concrete or maxima), missing)


def ancestors(types, name):
    seen, todo = set(), [name]
    while todo:
        c = types.get(todo.pop())
        if c:
            for parent in (c.base, *c.interfaces):
                if parent and parent not in seen:
                    seen.add(parent)
                    todo.append(parent)
    return seen


def visibility(flags):
    return 3 if flags & PUBLIC else 2 if flags & PROTECTED else 0 if flags & PRIVATE else 1


def check(types, old, caller, ref):
    c = types.get(ref.owner)
    if not c:
        return Status.MISSING, '引用类不存在'
    package = caller.rpartition('/')[0]
    if not c.flags & PUBLIC and c.name.rpartition('/')[0] != package:
        return Status.MISSING, '引用类不可访问'
    if ref.kind == 'class':
        return Status.HIT, ''
    if ref.kind != 'field' and bool(c.flags & INTERFACE) != (ref.kind == 'interface'):
        return Status.MISSING, '类与接口调用种类不同'
    status, decl, flags = resolve(types, ref.owner, ref)
    if status != Status.HIT:
        return status, '无法确定继承声明' if status == Status.UNKNOWN else '没有对应声明'
    expected = ref.static
    if ref.owner in old:
        previous, _, old_flags = resolve(old, ref.owner, ref)
        if previous == Status.HIT:
            if visibility(flags) < visibility(old_flags):
                return Status.MISSING, '声明可见性降低'
            if expected is None:
                expected = bool(old_flags & STATIC)
    if expected is None:
        return Status.UNKNOWN, '没有可确认静态性的指令或旧声明'
    if expected != bool(flags & STATIC):
        return Status.MISSING, '静态与实例不符'
    if flags & PUBLIC or caller == decl:
        return Status.HIT, ''
    if not flags & PRIVATE:
        if decl.rpartition('/')[0] == package:
            return Status.HIT, ''
        if flags & PROTECTED:
            parents = ancestors(types, caller)
            if decl in parents:
                return Status.HIT, ''
            if any(name not in types for name in parents):
                return Status.UNKNOWN, '调用者的继承链不完整'
    return Status.MISSING, '成员对调用者不可访问'


def inspect_jar(jar, runtime):
    content = class_map(read_classes(jar))
    old = {k: v for k, v in content.items() if k.startswith(PREFIX)}
    with zipfile.ZipFile(jar) as z:
        for path in z.namelist():
            if path.startswith(('META-INF/jarjar/', 'META-INF/jars/')) and path.rsplit('/', 1)[-1].startswith('orient_framework') and path.endswith('.jar'):
                old.update(class_map(read_classes_bytes(z.read(path))))
    consumers = {k: v for k, v in content.items() if not k.startswith(PREFIX)}
    types = {**runtime, **consumers}
    if 'java/lang/Object' in runtime:
        old['java/lang/Object'] = runtime['java/lang/Object']
    results, used = set(), set()
    for caller, c in consumers.items():
        for ref in c.refs:
            used.add((ref.kind, ref.owner, ref.name, ref.desc))
            status, why = check(types, old, caller, ref)
            if status != Status.HIT:
                results.add(f'{status.value}：{ref.kind} {ref.owner}.{ref.name}{ref.desc}（{why}；引用自 {caller}）')
    classes = {r[1] for r in used}
    print(f'{jar.name}：引用前置 {len(classes)} 个类、{sum(r[0] != "class" for r in used)} 个成员。')
    if not used:
        print('未验证：没有前置引用，请核对内容包。')
        return False
    for line in sorted(results):
        print(line)
    if not results:
        print('全部命中。')
    return not results


def read_classes_bytes(data):
    with zipfile.ZipFile(io.BytesIO(data)) as z:
        return {n: z.read(n) for n in z.namelist() if n.startswith(PREFIX) and n.endswith('.class')}


def main(argv):
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument('jars', nargs='*', type=Path)
    parser.add_argument('--classes', nargs='+', type=Path, default=[])
    parser.add_argument('--require-locked-inner', action='store_true')
    args = parser.parse_args(argv)
    try:
        # mryt233 改：锁定双端制品是唯一框架 ABI 输入，验证旧包也不读编译缓存。
        bundles = framework_bundle(ROOT)
        extra = {}
        for source in args.classes:
            for name, c in class_map(read_classes(source)).items():
                if not name.startswith(PREFIX):extra.setdefault(name,c)
        with zipfile.ZipFile(jdk21()/'jmods/java.base.jmod') as z:
            extra['java/lang/Object'] = parse_class(z.read('classes/java/lang/Object.class'))
        results = []
        types_by_side = {}
        for path in args.jars or DEFAULT_JARS:
            with zipfile.ZipFile(path) as z:
                paths = set(z.namelist())
                fabric = 'fabric.mod.json' in paths
                if fabric == ('META-INF/neoforge.mods.toml' in paths):raise ValueError(f'不能确定内容包加载器：{path}')
                side = 'fabric' if fabric else 'neoforge'
                source, data = bundles[side]
                if args.require_locked_inner:
                    key = 'META-INF/jars/'+source.name
                    if {n for n in paths if n.endswith('.jar')}!={key} or z.read(key)!=data:
                        raise ValueError(f'{path.name} 未精确内嵌锁定的前置')
            if side not in types_by_side:
                framework = class_map(read_classes_bytes(data))
                if not framework:raise ValueError('锁定包没有框架类')
                types_by_side[side] = {**extra, **framework}
            print(f'{side} ABI 目标：{source.name}')
            results.append(inspect_jar(path,types_by_side[side]))
        return 0 if all(results) else 1
    except (OSError, ValueError, IndexError, KeyError, struct.error, zipfile.BadZipFile) as e:
        print(f'未验证：无法读取二进制输入（{e}）')
        return 2


if __name__ == '__main__':
    sys.exit(main(sys.argv[1:]))
