"""框架分层与 Gradle 依赖方向检查（P1 第一批）。

规则（《框架API规格》§2）：
  pure   → 无
  loader → pure
  game   → pure, loader
  client → pure, loader, game
  content/* → pure, loader, game, client
  platform/* → loader, game, client
  modules/* → content, platform
另外：
  - framework 源码不得 import 内容包（cn.blockforge.generated）、不得 import 加载器。
  - 依赖图不得有环。

当前 migration 过渡：common 暂视为 content/hotpot，fabric/neoforge 暂视为平台入口。

用法：python tools/check_architecture.py [--strict]
作者：mryt233
"""
from __future__ import annotations

import re
import sys
from io import BytesIO
from zipfile import ZipFile, BadZipFile
from pathlib import Path

from pixkit.source_guards import check_public_credits, check_regressions
from project_env import framework_bundle

ROOT = Path(__file__).resolve().parent.parent

# mryt233 改（2026-11-11）：移除重复键，规则不变。
ALLOWED = {
    "common": set(),
    "fabric": {"common"},
    "neoforge": {"common"},
    # 实验空服只验证 run/mods 里的真实 jar 解析，不依赖工程内模块
    "experiments:server-fabric": set(),
    "experiments:server-neoforge": set(),
}
FORBIDDEN_IMPORTS = re.compile(r"\b(cn\.blockforge\.generated|net\.fabricmc\.|net\.neoforged\.|net\.minecraftforge\.)")


def includes() -> list[str]:
    text = (ROOT / "settings.gradle").read_text(encoding="utf-8")
    text = re.sub(r'/\*.*?\*/|//[^\n]*', '', text, flags=re.S)
    return re.findall(r"include\s+['\"]([^'\"]+)['\"]", text)


def project_dir(project_id: str) -> Path:
    return ROOT / project_id.replace(":", "/")


def deps_of(project_id: str) -> set[str]:
    build = project_dir(project_id) / "build.gradle"
    if not build.is_file():
        return set()
    text = build.read_text(encoding="utf-8")
    return set(re.findall(r"project\('\:?([^']+)'\)", text)) | set(
        re.findall(r'project\("\:?([^"]+)"\)', text))


def check_edges(projects: list[str]) -> list[str]:
    problems: list[str] = []
    graph = {p: deps_of(p) for p in projects}
    for project, deps in graph.items():
        if project not in ALLOWED:
            problems.append(f"{project}: 未登记在允许依赖表中")
            continue
        for dep in deps:
            if dep not in projects:
                problems.append(f"{project}: 依赖 {dep} 不在 settings.gradle 里")
            elif dep not in ALLOWED[project]:
                problems.append(f"{project} → {dep}：不允许的依赖方向")
    # 环检测
    state: dict[str, int] = {}

    def visit(node: str, stack: list[str]) -> None:
        if state.get(node) == 1:
            problems.append("依赖环：" + " → ".join(stack + [node]))
            return
        if state.get(node) == 2:
            return
        state[node] = 1
        for dep in graph.get(node, ()):
            if dep in graph:
                visit(dep, stack + [node])
        state[node] = 2

    for project in graph:
        visit(project, [])
    return problems


def check_framework_sources() -> list[str]:
    problems: list[str] = []
    root = ROOT / "framework"
    paths = list(root.rglob("*.java"))
    if not paths:
        return ["缺少应保留的停用框架回退源码"]
    for path in paths:
        for lineno, line in enumerate(path.read_text(encoding="utf-8", errors="replace").splitlines(), 1):
            code = line.split("//", 1)[0]
            if code.lstrip().startswith("*"):
                continue
            if FORBIDDEN_IMPORTS.search(code):
                problems.append(f"{path.relative_to(ROOT).as_posix()}:{lineno}: {line.strip()[:90]}")
    return problems


CLIENT_IMPORT = re.compile(r"import\s+(cn\.blockforge\.generated\.orientshotpotchronicles\.client\.|cn\.blockforge\.orient\.framework\.client\.|net\.minecraft\.client\.)")


def check_client_isolation() -> list[str]:
    """服务端内容与框架契约不得引用客户端类（第四批约束）。"""
    problems: list[str] = []
    roots = [ROOT / "common/src/main/java", ROOT / "framework/loader/src/main/java",
             ROOT / "framework/game/src/main/java"]
    for root in roots:
        if not root.is_dir():
            continue
        for path in root.rglob("*.java"):
            for lineno, line in enumerate(path.read_text(encoding="utf-8", errors="replace").splitlines(), 1):
                code = line.split("//", 1)[0]
                if CLIENT_IMPORT.search(code):
                    problems.append(f"{path.relative_to(ROOT).as_posix()}:{lineno}: 客户端类进了服务端代码")
    return problems


# mryt233 改：活跃工程与冻结制品独立验收，不能用停用源码代替类和映射。
BASE = 'cn/blockforge/orient/framework/'
LAYERS = ('pure','loader','game','client')


def check_locked_framework():
    problems = []
    try:
        bundle = framework_bundle(ROOT)
        for side, (path, raw) in bundle.items():
            with ZipFile(BytesIO(raw)) as z:
                counts = {layer:0 for layer in (*LAYERS,'platform')}
                for name in z.namelist():
                    if not name.endswith('.class'):
                        continue
                    if not name.startswith(BASE) or name[len(BASE):].split('/')[0] not in counts:
                        problems.append(f'{side} 冻版含非框架类：{name}')
                        continue
                    layer = name[len(BASE):].split('/')[0]
                    counts[layer] += 1
                    if layer == 'platform':
                        continue
                    content = z.read(name)
                    blocked = [b'cn/blockforge/generated/', b'net/fabricmc/', b'net/neoforged/', b'net/minecraftforge/']
                    blocked += [(BASE+target+'/').encode() for target in LAYERS[LAYERS.index(layer)+1:]]
                    if layer == 'pure':blocked.append(b'net/minecraft/')
                    if layer in ('loader','game'):blocked.append(b'net/minecraft/client/')
                    if any(token in content for token in blocked):problems.append(f'{side} 冻版分层引用越界：{name}')
                if not all(counts.values()):problems.append(f'{side} 冻版四层或平台缺失：{counts}')
                print(f'{side} 锁定制品：{path.name} {counts}')
    except (OSError, ValueError, KeyError, BadZipFile) as error:
        problems.append(f'无法核验锁定双端框架：{error}')
    return problems


def check_source_contract(projects):
    result=[]
    if not {'common','fabric','neoforge'} <= set(projects) or any(p.startswith('framework') for p in projects):
        result.append('活跃子工程不完整或包含停用框架')
    for side in ('fabric','neoforge'):
        text=(ROOT/side/'build.gradle').read_text('utf-8')
        if "java.exclude 'cn/blockforge/orient/framework/**'" not in text:
            result.append(f'{side} 未排除停用平台源码')
    common=(ROOT/'common/build.gradle').read_text('utf-8')
    fabric=(ROOT/'fabric/build.gradle').read_text('utf-8')
    neo=(ROOT/'neoforge/build.gradle').read_text('utf-8')
    if "compileOnly files(rootProject.frameworkJar('neoforge'))" not in common or "modImplementation files(rootProject.frameworkJar('fabric'))" not in fabric:
        result.append('公共层/ Fabric 消费的制品模式不符')
    if "sourceSet project(':common').sourceSets.main" not in neo or "compileOnly files(runtimeJar)" not in neo:
        result.append('NeoForge 未保留公共源集或独立前置编译关系')
    return result


def main() -> int:
    strict = "--strict" in sys.argv
    projects = includes()
    # mryt233 改：在依赖图之外，检查动态轮廓的光照边界、关键用例与公开文本。
    credits_scanned, credit_errors = check_public_credits(ROOT)
    problems = (check_edges(projects) + check_source_contract(projects) + check_framework_sources()
                + check_client_isolation() + check_locked_framework() + check_regressions(ROOT) + credit_errors)
    print(f"工程 {len(projects)} 个：{', '.join(projects)}")
    print(f"公开文本扫描 {credits_scanned} 份；署名问题 {len(credit_errors)} 项。")
    if problems:
        for line in problems[:20]:
            print("  ! " + line)
        print(f"架构检查失败：{len(problems)} 项")
        return 1 if strict else 0
    print("依赖方向、动态轮廓光照隔离、关键回归声明和公开署名检查均通过。")
    return 0


if __name__ == "__main__":
    sys.stdout.reconfigure(encoding="utf-8", errors="replace")
    raise SystemExit(main())