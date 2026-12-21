# 作者：mryt233
"""双端打包：将消费锁的独立前置原字节嵌入生产包，不拆包重编，不覆盖历史，不发布。"""
from __future__ import annotations

import argparse
import json
import os
import re
import shutil
import subprocess
from pathlib import Path
from tempfile import TemporaryDirectory
import tomllib
import zipfile

from compact_json import compact_json
from project_env import ROOT, framework_bundle, framework_lock, jarjar_metadata, jdk21, mod_version

LOCK = framework_lock()
RUNTIME_VERSION = LOCK['runtime_version']
RUNTIME_RANGE = LOCK['artifacts']['neoforge']['dependency_range']
FABRIC_RUNTIME_RANGE = LOCK['artifacts']['fabric']['dependency_range']
MC_VERSION = LOCK['mc_version']
DEV_DIR = ROOT/'build/libs/lastest/dev'/MC_VERSION
PER_DIR = ROOT/'build/libs/lastest/per'/MC_VERSION
COMPACT_JSON = True
MODID = 'orients_hotpot_chronicles'
SIDES = ('fabric', 'neoforge')
EXCLUDED = ('cn/blockforge/orient/framework/', 'assets/orient_framework/', 'mezz/jei/', 'me/shedaniel/',
            'com/terraformersmc/', 'snownee/jade/')


def display_path(path):
    return str(path.relative_to(ROOT)) if path.is_relative_to(ROOT) else str(path)


def write_jar(path, entries):
    # 先检查全部 JSON 再创建输出；即使输入没有错，也不覆盖已有输出。
    prepared = {}
    for name, data in entries.items():
        if COMPACT_JSON and name.endswith(('.json','.mcmeta')):
            try:
                data = compact_json(data)
            except (UnicodeError, ValueError) as error:
                raise ValueError(f'打包 JSON 解析失败：{name}：{error}') from error
        prepared[name] = data
    path.parent.mkdir(parents=True, exist_ok=True)
    with zipfile.ZipFile(path, 'x', zipfile.ZIP_DEFLATED) as jar:
        for name in sorted(prepared):
            jar.writestr(zipfile.ZipInfo(name,(1980,1,1,0,0,0)),prepared[name],compress_type=zipfile.ZIP_DEFLATED)


def read_jar(path):
    with zipfile.ZipFile(path) as jar:
        names = jar.namelist()
        if len(names)!=len(set(names)) or jar.testzip() is not None:
            raise ValueError(f'原始包重复条目或 CRC 异常：{path}')
        return {name:jar.read(name) for name in names if not name.endswith('/')}


def gradle_production_jars(*extra):
    wrapper=ROOT/('gradlew.bat' if os.name=='nt' else 'gradlew')
    argv=[str(wrapper)] if os.name=='nt' else ['sh',str(wrapper)]
    java=jdk21()
    subprocess.run([*argv,'--offline','--console=plain',*extra,':fabric:remapJar',':neoforge:jar'],
        cwd=ROOT,env={**os.environ,'JAVA_HOME':str(java),'PATH':str(java/'bin')+os.pathsep+os.environ.get('PATH','')},check=True)


def production_jar(side, version):
    direct=ROOT/side/'build/libs'/f'{MODID}-{version}.jar'
    inputs=[ROOT/'gradle/framework-lock.json',ROOT/'gradle/framework.gradle',ROOT/'gradle.properties',
            ROOT/'build.gradle',ROOT/'settings.gradle',ROOT/'common/build.gradle',ROOT/side/'build.gradle']
    for root in (ROOT/'common/src',ROOT/side/'src/main'):
        if not root.is_dir():raise ValueError(f'缺少源集：{root}')
        inputs.extend(p for p in root.rglob('*') if p.is_file() and 'cn/blockforge/orient/framework/' not in p.as_posix())
    if not direct.is_file() or direct.stat().st_mtime_ns < max(p.stat().st_mtime_ns for p in inputs):
        raise ValueError(f'缺少当前编译产物或产物早于源码/消费锁：{direct}；使用 --compile')
    return direct


def embed(side, version, raw, verified, *, output_version=None):
    entries=read_jar(raw)
    if any(n.endswith('.jar') or n.startswith(EXCLUDED) or '/devtest/' in n or
           re.search(r'/(?:Opt3c|Opt4)[^/]*\.class$',n) for n in entries):
        raise ValueError(f'{side} 半成品混入旧框架、嵌套包或开发签名桩')
    if 'orient_framework.fabric.mixins.json' in entries or 'META-INF/jarjar/metadata.json' in entries:
        raise ValueError(f'{side} 半成品携带停用框架加载元数据')
    spec=LOCK['artifacts'][side]
    nested='META-INF/jars/'+spec['filename']
    if side=='fabric':
        meta=json.loads(entries['fabric.mod.json'])
        if meta.get('id')!=MODID or meta.get('version')!=version or meta.get('jars') or meta.get('depends',{}).get('orient_framework')!=spec['dependency_range']:
            raise ValueError('Fabric 本体身份或原始前置声明不符')
        if b'Fabric-Mapping-Namespace: intermediary' not in entries.get('META-INF/MANIFEST.MF',b''):
            raise ValueError('Fabric 未使用生产映射')
        if output_version is not None:meta['version']=output_version
        meta['jars']=[{'file':nested}]
        entries['fabric.mod.json']=json.dumps(meta,ensure_ascii=False).encode()
    else:
        meta=tomllib.loads(entries['META-INF/neoforge.mods.toml'].decode())
        dependencies=[x for x in meta.get('dependencies',{}).get(MODID,[]) if x.get('modId')=='orient_framework']
        if not any(x.get('modId')==MODID and x.get('version')==version for x in meta.get('mods',[])) or len(dependencies)!=1 or dependencies[0].get('versionRange')!=spec['dependency_range']:
            raise ValueError('NeoForge 本体身份或原始前置声明不符')
        if output_version is not None:
            key='META-INF/neoforge.mods.toml'
            raw_text=entries[key].decode()
            line=re.compile(r'(?m)^version="'+re.escape(version)+r'"$')
            stamped,n=line.subn(f'version="{output_version}"',raw_text)
            if n!=1:raise ValueError('无法唯一定位 NeoForge 火锅联测版本字段')
            entries[key]=stamped.encode()
        entries['META-INF/jarjar/metadata.json']=json.dumps(jarjar_metadata(LOCK)).encode()
    entries[nested]=verified
    return entries


def outputs(version, out=None):
    result={}
    match=re.fullmatch(r'\d+\.\d+\.\d+-r(\d+)(?:-[A-Za-z0-9.-]+)?',version)
    if not re.fullmatch(r'[0-9]+\.[0-9]+\.[0-9]+(?:[-.A-Za-z0-9]+)?',version):raise ValueError('不支持的本体版本号')
    if out is not None:
        out=Path(os.path.abspath(out))
        build=ROOT/'build'
        if not out.is_relative_to(build) or out==build or out.is_relative_to(build/'libs'):
            raise ValueError('--out 必须指向本工程 build 内、不在标准归档的新目录')
        if out.resolve()!=out or out.exists() and (not out.is_dir() or any(out.iterdir())):
            raise ValueError('--out 必须是无重定向且尚未写入的隔离目录')
    for side in SIDES:
        name=f'{MODID}-{MC_VERSION}-{side}-{version}.jar'
        if out is not None:result[f'trial-{side}']=out/name
        elif match:
            start=int(match[1])//50*50; bucket=f'r{start}-r{start+49}'
            result[f'dev-{side}']=DEV_DIR/side/'mod'/bucket/name
            result[f'framework-{side}']=DEV_DIR/side/'framework'/bucket/LOCK['artifacts'][side]['filename']
        else:result[f'per-{side}']=PER_DIR/version/name
    for path in result.values():
        if path.resolve()!=path or os.path.lexists(path):raise ValueError(f'拒绝覆盖或写入重定向路径：{path}')
    return result


def build_release(*,out=None,compile=False,lab_version=None):
    version=mod_version()
    if lab_version is not None and (out is None or lab_version!='0.4.2-beta' or not Path(out).name.startswith('m1-')):
        raise ValueError('联测标签只允许在 M1 新隔离目录使用 0.4.2-beta；不改开发号或写标准归档')
    target_version=lab_version or version
    dest=outputs(target_version,out)
    bundle=framework_bundle() # 双端同时通过后才编译、生成输出。
    if compile:gradle_production_jars(':common:test',':fabric:test',':neoforge:test')
    workspace=ROOT/'build'
    if workspace.resolve()!=workspace:raise ValueError('拒绝重定向构建目录')
    workspace.mkdir(exist_ok=True)
    with TemporaryDirectory(prefix='m1-package-',dir=workspace) as work:
        staged={}
        for side in SIDES:
            name=next(k for k in (f'trial-{side}',f'dev-{side}',f'per-{side}') if k in dest)
            stage=Path(work)/dest[name].name
            write_jar(stage,embed(side,version,production_jar(side,version),bundle[side][1],output_version=lab_version))
            staged[name]=stage
        if dest!=outputs(target_version,out):raise ValueError('打包目标在构建期间变化')
        for key,path in dest.items():
            path.parent.mkdir(parents=True,exist_ok=True)
            with path.open('xb') as target:
                if key.startswith('framework-'):
                    target.write(bundle[key.split('-',1)[1]][1])
                else:
                    with staged[key].open('rb') as source:shutil.copyfileobj(source,target)
    print(f'本地单 JAR：前置 {RUNTIME_VERSION} / 内容 {target_version}；未发布。')
    for path in dest.values():print(display_path(path),path.stat().st_size)
    return dest


def main():
    global COMPACT_JSON
    p=argparse.ArgumentParser(description=__doc__)
    p.add_argument('action',nargs='?',choices=('list',))
    p.add_argument('--compile',action='store_true')
    p.add_argument('--release',action='store_true',help='保留旧参数，不改变归档规则，不发布')
    p.add_argument('--out',type=Path)
    p.add_argument('--lab-version',choices=('0.4.2-beta',),help='仅 M1 隔离联测：覆盖输出元数据，不改构建版本或旧包')
    p.add_argument('--no-json-compact',action='store_true')
    a=p.parse_args()
    if a.action=='list':
        for side in SIDES:
            for jar in sorted((ROOT/side/'build/libs').glob('*.jar')):print(display_path(jar))
        return 0
    if a.no_json_compact and a.out is None:p.error('--no-json-compact 仅供隔离试件')
    COMPACT_JSON=not a.no_json_compact
    try:
        if a.lab_version:build_release(out=a.out,compile=a.compile,lab_version=a.lab_version)
        else:build_release(out=a.out,compile=a.compile)
    except (OSError,ValueError,KeyError,zipfile.BadZipFile,subprocess.CalledProcessError) as error:p.exit(1,f'打包失败：{error}\n')
    return 0


if __name__=='__main__':raise SystemExit(main())
