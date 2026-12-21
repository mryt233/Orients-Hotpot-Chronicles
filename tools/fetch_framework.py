# 作者：mryt233
"""单仓冷克隆的显式取件工具；Gradle 不调用本脚本。"""
from __future__ import annotations

import hashlib
import json
import os
from pathlib import Path
import re
import stat
import sys
from tempfile import TemporaryDirectory
import time
from urllib.parse import urlsplit
from urllib.request import HTTPRedirectHandler, Request, build_opener

# mryt233 改：只规范化字面路径，保留入口祖先中的联接供 plain_directory_chain 检查。
ROOT = Path(os.path.abspath(__file__)).parents[1]
SIDES = {'fabric': 'intermediary', 'neoforge': 'official'}
RELEASE = 'https://github.com/mryt233/Orients-framework/releases/download'
IDENTITY = ('mc_version', 'runtime_version', 'api_version', 'protocol_version')
FIELDS = ('filename', 'mapping', 'size_bytes', 'sha256')
MANIFEST_LIMIT = 65536
JAR_LIMIT = 16 * 1024 * 1024
HOSTS = {'github.com', 'release-assets.githubusercontent.com', 'objects.githubusercontent.com',
         'github-releases.githubusercontent.com'}


def require(ok, reason):
    if not ok:
        raise ValueError(reason)


def unique_object(pairs):
    obj = dict(pairs)
    require(len(obj) == len(pairs), '清单含重名键')
    return obj


def read_json(path):
    with path.open('rb') as f:
        data = f.read(MANIFEST_LIMIT + 1)
    require(len(data) <= MANIFEST_LIMIT, f'清单字节超限：{path.name}')
    obj = json.loads(data.decode('utf-8'), object_pairs_hook=unique_object)
    require(isinstance(obj, dict), f'清单不是 JSON 对象：{path.name}')
    return obj


def load_lock(root=ROOT):
    path = root / 'gradle/framework-lock.json'
    plain_directory_chain(path.parent)
    require(stat.S_ISREG(plain(path).st_mode), '消费锁不是普通文件')
    lock = read_json(path)
    runtime = lock.get('runtime_version')
    require(isinstance(runtime, str) and re.fullmatch(r'\d+\.\d+\.\d+', runtime)
            and lock.get('mc_version') == '1.21.1' and lock.get('api_version') == '0.1.0-pre'
            and type(lock.get('protocol_version')) is int and lock['protocol_version'] == 1, '消费锁版本无效')
    base = f'{RELEASE}/v{runtime}/'
    require(lock.get('manifest_url') == base + 'manifest.json', '消费锁没有固定的发布清单 URL')
    artifacts = lock.get('artifacts')
    require(isinstance(artifacts, dict) and artifacts.keys() == SIDES.keys(), '消费锁平台集合不符')
    for side, mapping in SIDES.items():
        name = f'orient_framework-{side}-{runtime}.jar'
        row = artifacts[side]
        want_range = f'>={runtime} <0.3.0' if side == 'fabric' else f'[{runtime},0.3.0)'
        require(isinstance(row, dict) and row.get('filename') == name and row.get('mapping') == mapping
                and row.get('dependency_range') == want_range and row.get('url') == base + name
                and type(row.get('size_bytes')) is int and 0 < row['size_bytes'] <= JAR_LIMIT
                and isinstance(row.get('sha256'), str) and re.fullmatch(r'[0-9a-f]{64}', row['sha256']),
                f'消费锁制品信息无效：{side}')
    return lock


def cache_dir(root, lock):
    # 依固定加载器顺序用完整哈希派生；禁止使用远端清单的路径或文件名。
    data = ''.join(lock['artifacts'][side]['sha256'] + '\n' for side in SIDES).encode('ascii')
    return root / '.gradle/orient-framework/sha256' / hashlib.sha256(data).hexdigest()


def validate_manifest(path, lock):
    doc = read_json(path)
    require(doc.get('immutable') is True and type(doc.get('protocol_version')) is int
            and all(doc.get(k) == lock[k] for k in IDENTITY), '发布清单的版本或不可变标记不符')
    artifacts = doc.get('artifacts')
    require(isinstance(artifacts, dict) and artifacts.keys() == SIDES.keys(), '发布清单平台集合不符')
    for side, row in lock['artifacts'].items():
        other = artifacts[side]
        require(isinstance(other, dict) and type(other.get('size_bytes')) is int
                and all(other.get(k) == row[k] for k in FIELDS), f'发布清单与消费锁不符：{side}')


def plain(path):
    st = path.lstat()
    require(not stat.S_ISLNK(st.st_mode) and not (getattr(st, 'st_file_attributes', 0) & 0x400), f'拒绝重解析路径：{path}')
    return st


def plain_directory_chain(directory, *, optional=False):
    # mryt233 改：与 Gradle 逐级核对，只有确实缺少同级路径才可降至缓存。
    for path in (*reversed(directory.parents), directory):
        try:
            st = plain(path)
        except FileNotFoundError:
            if optional:
                return False
            raise
        require(stat.S_ISDIR(st.st_mode), f'制品路径祖先不是普通目录：{path}')
    return True


def resolve_local(root, lock):
    override = os.environ.get('ORIENT_FRAMEWORK_DIR')
    if override is not None:
        require(bool(override.strip()), 'ORIENT_FRAMEWORK_DIR 已显式设置但为空')
        return Path(os.path.abspath(root / override.strip()))
    sibling = root.parent / 'framework' / 'dist' / lock['mc_version'] / lock['runtime_version']
    return sibling if plain_directory_chain(sibling, optional=True) else cache_dir(root, lock)


def bundle_bytes(directory, lock):
    """读取且校验双端，返回同一批通过校验的字节，避免调用者再开文件。"""
    plain_directory_chain(directory)
    manifest = directory / 'manifest.json'
    require(stat.S_ISREG(plain(manifest).st_mode), '发布清单不是普通文件')
    validate_manifest(manifest, lock)
    result = {}
    for side, row in lock['artifacts'].items():
        path = directory / row['filename']
        st = plain(path)
        require(stat.S_ISREG(st.st_mode) and st.st_size == row['size_bytes'], f'冻结制品字节数不符：{path.name}')
        with path.open('rb') as f:
            data = f.read(row['size_bytes'] + 1)
        require(len(data) == row['size_bytes'] and hashlib.sha256(data).hexdigest() == row['sha256'],
                f'冻结制品 SHA-256 不符：{path.name}')
        result[side] = (path, data)
    return result


def verify_bundle(directory, lock):
    bundle_bytes(directory, lock)


def https_only(url):
    parts = urlsplit(url)
    require(parts.scheme == 'https' and parts.hostname in HOSTS and parts.port in (None, 443)
            and parts.username is None and parts.password is None, '拒绝非预期的制品下载地址')


class ReleaseRedirect(HTTPRedirectHandler):
    def redirect_request(self, req, fp, code, msg, headers, newurl):
        https_only(newurl)
        return super().redirect_request(req, fp, code, msg, headers, newurl)


def open_release(url):
    https_only(url)
    return build_opener(ReleaseRedirect()).open(Request(url, headers={'User-Agent': 'orient-artifact-fetch'}), timeout=15)


def receive(opener, source, path, max_bytes, artifact=None):
    deadline = time.monotonic() + 90
    size = 0
    sha = hashlib.sha256()
    part = path.with_name(path.name + '.part')
    with opener(source) as response, part.open('xb') as out:
        while True:
            require(time.monotonic() < deadline, f'制品下载总时限到达：{path.name}')
            chunk = response.read(min(65536, max_bytes - size + 1))
            if not chunk:
                break
            size += len(chunk)
            require(size <= max_bytes, f'制品下载超过字节上限：{path.name}')
            sha.update(chunk)
            out.write(chunk)
        if artifact is not None:
            require(size == artifact['size_bytes'] and sha.hexdigest() == artifact['sha256'],
                    f'下载文件大小或 SHA-256 不符：{path.name}')
        out.flush()
        os.fsync(out.fileno())
    part.rename(path)


def fetch(root=ROOT, *, opener=open_release):
    require(not os.path.lexists(root.parent / 'framework'), '存在同级 framework；请用其本地冻版，不执行在线引导')
    lock = load_lock(root)
    target = cache_dir(root, lock)
    for d in reversed(target.parent.relative_to(root).parents):
        path = root / d
        path.mkdir(exist_ok=True)
        require(stat.S_ISDIR(plain(path).st_mode), f'缓存祖先不是普通目录：{path}')
    target.parent.mkdir(exist_ok=True)
    require(stat.S_ISDIR(plain(target.parent).st_mode), '缓存父目录不是普通目录')
    if os.path.lexists(target):
        verify_bundle(target, lock)
        return target
    # 临时夹具与最终缓存同卷。三个文件全部验过才发布完整目录；失败不留下半套缓存。
    with TemporaryDirectory(prefix='.incoming-', dir=target.parent) as stage:
        bundle = Path(stage) / 'bundle'
        bundle.mkdir()
        receive(opener, lock['manifest_url'], bundle / 'manifest.json', MANIFEST_LIMIT)
        validate_manifest(bundle / 'manifest.json', lock)
        for side in SIDES:
            row = lock['artifacts'][side]
            receive(opener, row['url'], bundle / row['filename'], row['size_bytes'], row)
        verify_bundle(bundle, lock)
        try:
            bundle.rename(target)
        except OSError:
            # 并发成功者可能先提交了非空目录；只接受可重验的完整缓存。
            if not os.path.lexists(target):
                raise
            verify_bundle(target, lock)
    return target


def main():
    if len(sys.argv) != 1:
        raise SystemExit('用法：python tools/fetch_framework.py')
    if 'ORIENT_FRAMEWORK_DIR' in os.environ:
        raise SystemExit('显式指定了 ORIENT_FRAMEWORK_DIR；请用 Gradle 校验本地制品')
    try:
        result = fetch()
    except (OSError, ValueError, TypeError) as e:
        # 网络异常的重定向 URL 可能含临时凭据，不原样打印。
        message = str(e) if isinstance(e, ValueError) else type(e).__name__
        raise SystemExit(f'未提交前置缓存：{message}') from None
    print(f'锁定双端前置已验收：{result.relative_to(ROOT)}')


if __name__ == '__main__':
    main()
