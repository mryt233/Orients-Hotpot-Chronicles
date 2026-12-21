"""项目版本与 JDK 21 路径。作者：mryt233"""
from __future__ import annotations

import os
import re
from pathlib import Path
from fetch_framework import bundle_bytes, load_lock, resolve_local

ROOT = Path(__file__).resolve().parent.parent
# mryt233 改：保留便携 JDK 的默认相对位置，不绑定任何账号或盘符。
DEFAULT_JDK21 = str(Path.home() / ".jdks" / "jdk-21.0.12.1+1")


def jdk21() -> Path:
    """只用显式 JDK，不回退到系统 PATH。"""
    return Path(os.environ.get("HOTPOT_JDK21") or os.environ.get("JAVA_HOME") or DEFAULT_JDK21)


def property_version(name: str, root: Path = ROOT) -> str:
    text = (root / "gradle.properties").read_text(encoding="utf-8")
    match = re.search(rf"^{re.escape(name)}\s*=\s*(\S+)", text, re.MULTILINE)
    if not match:
        raise ValueError(f"gradle.properties 里找不到 {name}")
    return match.group(1)


def mod_version(root: Path = ROOT) -> str:
    return property_version("mod_version", root)


# mryt233 改：不再从停用回退源码读版本；统一从双端消费锁取得。
def framework_lock(root: Path = ROOT):
    lock = load_lock(Path(root))
    if property_version('minecraft_version',root) != lock['mc_version']:
        raise ValueError('当前 MC 与冻结前置消费锁不同')
    return lock


def runtime_version(root: Path = ROOT) -> str:
    return framework_lock(root)['runtime_version']


def framework_bundle(root: Path = ROOT):
    lock = framework_lock(root)
    return bundle_bytes(resolve_local(root, lock), lock)


def jarjar_metadata(lock):
    row = lock['artifacts']['neoforge']
    return {'jars':[{'identifier':{'group':'cn.blockforge.orient','artifact':'orient_framework'},
                     'version':{'range':row['dependency_range'],'artifactVersion':lock['runtime_version']},
                     'path':'META-INF/jars/'+row['filename']}]}
