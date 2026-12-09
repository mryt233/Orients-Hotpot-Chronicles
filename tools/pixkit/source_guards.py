"""主线的光照、关键测试声明和公开署名契约。作者：mryt233"""
import ast
import os
from pathlib import Path
import re
import subprocess

PKG = "cn/blockforge/generated/orientshotpotchronicles"
MAIN = f"common/src/main/java/{PKG}/hotpot"
COMMON_TEST = f"common/src/test/java/{PKG}/hotpot"
FABRIC_TEST = f"fabric/src/test/java/{PKG}/client"
LIGHTING = {
    "getLightBlock": ("int", "return 0;"),
    "propagatesSkylightDown": ("boolean", "return true;"),
    "getOcclusionShape": ("VoxelShape", "return Shapes.empty();"),
}
JAVA_TESTS = {
    f"{FABRIC_TEST}/Stage2BWindingTest.java": (
        "sixBenchAndBambooFacesPointAlongTheirOutwardNormals", "bambooHandleAndTipSampleNonzeroRectanglesWithinTheirColourBands"),
    f"{COMMON_TEST}/OptimizationBatch1BShapeTest.java": (
        "allRackOccupanciesMatchThePreviousPerSlotUnionInAllDirections",
        "desktopRackOutlineIsUnshiftedAndCollisionOnlyUsesFrameAtEverySupport",
        "plateHolderUpdatesOutlineAndCollisionAfterWarmCacheSupportSwaps",
        "lightingAndFaceOcclusionDoNotConsultBlockEntityOrWorld",
        "unreadablePlateEntriesSurviveSaveInPlaceWithoutHidingValidNeighbors"),
    f"{COMMON_TEST}/WildCropEcologyTest.java": (
        "everyVanillaOverworldBiomeHasTheExactCropSetAndEightIntervalsStayInRange",
        "floatClosedIntervalsAndOptionalTagsStillRespectBiomeExclusions"),
    f"{COMMON_TEST}/WildCropConfigTest.java": (
        "optionalChanceHasOneDrawAtStrictBoundaryAndClampsToOne",
        "legacyFormatsRoundTripAndInvalidAgricultureIsRejected",
        "generationWorkerNeverCombinesDisagreeingSnapshots"),
    f"{COMMON_TEST}/OptimizationBatch32Test.java": (
        "visibleCountsAndComponentsChangeEvenWhenInventoryStackMutatesInPlace",
        "backRowsPromoteUnderHolesAndEditsOutsideProjectionDoNotBroadcast"),
}
PYTHON_TEST = "tools/tests/test_stone_mill_visual_contract.py"
PYTHON_METHOD = "test_renderer_boxes_ccw_winding_and_solid_pass_and_15_block_height"
JAVA_CONTENT = re.compile(r'//[^\n]*|/\*[\s\S]*?\*/|"""[\s\S]*?"""|"(?:\\.|[^"\\])*"|\'(?:\\.|[^\'\\])*\'')
ANNOTATIONS = r"(?P<annotations>(?:@\s*[\w.]+(?:\s*\([^;{}]*?\))?\s*)*)"
CONDITIONAL = re.compile(r"@\s*(?:\w+\.)*(?:Disabled\w*|Enabled\w*|Ignore|Tag)\b")


def java_code(text):
    return JAVA_CONTENT.sub(lambda m: re.sub(r"[^\n]", " ", m[0]), text)


def tokens(text):
    return re.findall(r"\w+|[^\s\w]", text)


def braces(text, start):
    depth = 1
    for m in re.finditer(r"[{}]", text[start:]):
        depth += 1 if m[0] == "{" else -1
        if depth == 0:
            return text[start:start + m.start()]
    return None


def light_contract(text):
    code = java_code(text)
    problems = []
    for name, (typ, expected) in LIGHTING.items():
        params = r"\s*" + r"\s*,\s*".join(r"(?:final\s+)?" + t + r"\s+\w+" for t in ("BlockState", "BlockGetter", "BlockPos")) + r"\s*"
        match = list(re.finditer(r"\b(?:public|protected)\s+" + typ + r"\s+" + name + r"\s*\(" + params + r"\)\s*\{", code))
        body = braces(code, match[0].end()) if len(match) == 1 else None
        if body is None or tokens(body) != tokens(expected):
            problems.append(f"{name} 必须直接执行 `{expected}`，不能经过世界、方块实体或动态形状")
    return problems


def java_test_contract(text, clazz, methods):
    code = java_code(text)
    cls = re.search(ANNOTATIONS + r"(?:(?:public|final)\s+)*class\s+" + clazz + r"\b", code)
    if not cls or CONDITIONAL.search(cls["annotations"]):
        return list(methods)
    imported = re.search(r"\bimport\s+org\.junit\.jupiter\.api\.(?:Test|\*)\s*;", code)
    missing = []
    for name in methods:
        matches = list(re.finditer(ANNOTATIONS + r"(?:(?:public|final)\s+)*void\s+" + name
                                   + r"\s*\(\s*\)\s*(?:throws\s+[\w.,\s]+)?\s*\{", code))
        m = matches[0] if len(matches) == 1 else None
        if m:
            test = re.search(r"@\s*(org\.junit\.jupiter\.api\.)?Test\b", m["annotations"])
            if test and (imported or test[1]) and not CONDITIONAL.search(m["annotations"]) and (braces(code, m.end()) or "").strip():
                continue
        missing.append(name)
    return missing


def python_test_contract(text, method):
    def skipped(node):
        for expr in node.decorator_list:
            if isinstance(expr, ast.Call):
                expr = expr.func
            name = expr.id if isinstance(expr, ast.Name) else getattr(expr, "attr", "")
            if name in ("skip", "skipIf", "skipUnless", "expectedFailure"):
                return True
        return False

    for node in ast.parse(text).body:
        if not isinstance(node, ast.ClassDef) or skipped(node) or not any(
            getattr(base, "id", getattr(base, "attr", "")) == "TestCase" for base in node.bases
        ):
            continue
        for fn in node.body:
            if (isinstance(fn, ast.FunctionDef) and fn.name == method and not skipped(fn)
                    and any(isinstance(sub, ast.Call) or isinstance(sub, ast.Assert) for sub in ast.walk(fn))):
                return True
    return False


def check_regressions(root):
    problems = []
    for name in ("PlateHolderBlock", "PrepRackBlock"):
        rel = f"{MAIN}/{name}.java"
        try:
            problems.extend(f"{rel}：{error}" for error in light_contract((root / rel).read_text(encoding="utf-8")))
        except (OSError, UnicodeError) as exc:
            problems.append(f"{rel}：{exc}")
    for rel, methods in JAVA_TESTS.items():
        try:
            missing = java_test_contract((root / rel).read_text(encoding="utf-8"), Path(rel).stem, methods)
            problems.extend(f"{rel}：缺启用的真实 @Test 声明 {name}" for name in missing)
        except (OSError, UnicodeError) as exc:
            problems.append(f"{rel}：{exc}")
    try:
        if not python_test_contract((root / PYTHON_TEST).read_text(encoding="utf-8"), PYTHON_METHOD):
            problems.append(f"{PYTHON_TEST}：缺可运行的绕序检查")
    except (OSError, SyntaxError, UnicodeError) as exc:
        problems.append(f"{PYTHON_TEST}：{exc}")
    return problems


# 工具词只在功能配置/接口条目或确证仅本地的专用对接脚本中允许。
TOOL_WORD = (r"(?<![A-Za-z0-9])(?:claud[e](?: code)?|anthropi[c]|code[x]|chatgp[t]|open[a]i|"
             r"gemin[i]|deepsee[k]|antigravit[y]|gpt-(?:imag[e]|[345][\w.-]*)|github copilo[t])(?=$|[^A-Za-z0-9])|反[重]力")
TOOL_NAME = re.compile(TOOL_WORD, re.I)
ATTRIBUTION = re.compile(r"(?:作者|署名|author(?:s)?|signed-off-by|co-authored-by)\s*[：:=]\s*[\[\"' ]*(?:" + TOOL_WORD + r")|"
                         r"\b(?:generated|written|created|made|authored)\s+(?:by|with)\s*(?:" + TOOL_WORD + r")|"
                         r"由\s*(?:" + TOOL_WORD + r")[^。；]{0,16}(?:生成|编写|制作|撰写)", re.I)
AI_CREDIT = re.compile(r"(?:作者|署名|author(?:s)?|co-authored-by)\s*[：:=]\s*[\[\"' ]*\bAI\b|"
                       r"\b(?:generated|written|created|made)\s+(?:by|with)\s+AI\b|[（(]AI[）)]|由\s*AI\s*(?:生成|编写|制作|撰写)", re.I)
IMAGE_FILES = {"tools/gen_image.py", "tools/TEXTURE_PROMPTS.md"}
API_TERM = re.compile(r"(?i)^(?:gpt-imag[e]|open[a]i)$")
API_CONTEXT = re.compile(r"(?i)\b(?:api|endpoint|model|IMAGE_MODEL)\b|模型|兼容|接口|/v1/")
# 文件名分开写，避免规则和测试数据自己变成文本命中。
LOCAL_ADAPTERS = {"tools/anti" + "gravity.py", "tools/watch_co" + "dex.py", "tools/gen_dev_plan_dashboard.py", "tools/gen_texture_gallery.py"}
PRIVATE_DOCS = {"tutorial/交接_书本样式教程.md", "tutorial/dev_plan_dashboard.html", "tutorial/texture_gallery.html"}
PRUNE = {"build", "run", "run-server", "run-client", "__pycache__", "node_modules", ".git", ".gradle", ".idea"}
TEXT = {".java", ".kt", ".groovy", ".py", ".js", ".mjs", ".cjs", ".ts", ".tsx", ".md", ".rst", ".html",
        ".txt", ".json", ".json5", ".toml", ".gradle", ".properties", ".mcmeta", ".ps1", ".yml", ".yaml",
        ".css", ".bat", ".cmd", ".sh", ".xml", ".svg", ".lang", ".cfg", ".ini", ".csv"}


def credit_violations(text, rel, local_adapter=False):
    for i, line in enumerate(text.splitlines(), 1):
        matches = list(TOOL_NAME.finditer(line))
        if AI_CREDIT.search(line):
            yield i
        elif not matches:
            continue
        elif ATTRIBUTION.search(line):
            yield i  # 功能例外绝不允许把工具写成作者。
        elif local_adapter or (rel in IMAGE_FILES and API_CONTEXT.search(line)
                               and all(API_TERM.fullmatch(m[0]) for m in matches)):
            continue
        else:
            yield i


def local_exceptions(root):
    """只有未跟踪且明确忽略的内部文件才走例外；没有仓库元数据时不默许。"""
    candidates = sorted(LOCAL_ADAPTERS | PRIVATE_DOCS)
    if not (root / ".git").exists():
        return set()
    proc = subprocess.run(["git", "check-ignore", "-z", "--stdin"], cwd=root,
                          input="\0".join(candidates).encode("utf-8") + b"\0", capture_output=True)
    if proc.returncode not in (0, 1):
        raise OSError("无法核对仅本地文件的忽略范围")
    return set(proc.stdout.decode("utf-8").strip("\0").split("\0")) & set(candidates)


def public_paths(root, internal):
    for name in ("common", "fabric", "neoforge", "framework", "tools", "tutorial", "viewer"):
        for directory, folders, files in os.walk(root / name):
            path = Path(directory)
            rel_dir = path.relative_to(root).as_posix()
            folders[:] = sorted(d for d in folders if d not in PRUNE and not (path / d).is_symlink()
                                and (rel_dir + "/" + d) not in {"tools/translate_baseline", "tutorial/versions"}
                                and not (rel_dir == "tools/out" and d != "sfx_reserve"))
            if rel_dir == "tools/out":
                continue
            for f in sorted(files):
                p = path / f
                if p.suffix.lower() in TEXT and p.relative_to(root).as_posix() not in internal:
                    yield p
    for rel in ("DEV_LOG.md", "docs/移植同步清单.md"):
        if (root / rel).is_file():
            yield root / rel


def check_public_credits(root):
    internal = local_exceptions(root)
    paths = list(public_paths(root, internal & PRIVATE_DOCS))
    problems = []
    for path in paths:
        rel = path.relative_to(root).as_posix()
        try:
            text = path.read_text(encoding="utf-8-sig")
            problems.extend(f"{rel}:{line}：公开文本含不允许的工具名或署名"
                            for line in credit_violations(text, rel, rel in internal & LOCAL_ADAPTERS))
        except (OSError, UnicodeError) as exc:
            problems.append(f"{rel}：无法核对公开文本编码：{exc}")
    return len(paths), problems
