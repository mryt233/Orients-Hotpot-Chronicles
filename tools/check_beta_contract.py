"""只读核对 1.21.1 发布包与工作树的 Beta 契约，不生成分发包。作者：mryt233"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import zipfile

from functools import lru_cache

from pixkit.paths import MOD, MODID, SOURCE_RES
from project_env import jdk21, framework_lock

ARCHIVE = MOD / "build/libs/lastest/per/1.21.1"
# 终包散列而非文件名证明身份；源码登记与该版本发布提交配对。
RELEASES = {
    ("0.3.2-alpha", "neoforge"): ("73635a687d88ddee060cc027a2698501ab00ff9e5c66f0eb5b0c2e756e950d51", 253),
    ("0.4.0-beta", "fabric"): ("b41ce6d9c3065b7260c5346b81401ec05fc5d13def1ee12ae46fa24134a608a9", 273),
    ("0.4.0-beta", "neoforge"): ("204f38ca96079695b1cc61ad020f1e00e7c2f288714e0046cbcd90eab362b5dd", 273),
}
COMMITS = {"0.3.2-alpha": "b768e48078f97807b5ca3f371d54a6120be801bb",
           "0.4.0-beta": "f8e03ea21c236aa5260c7ecb4d9921b10e0997f0"}
PACKAGE = "cn.blockforge.generated.orientshotpotchronicles.hotpot"
JAVA = "common/src/main/java/" + PACKAGE.replace(".", "/")
# 检查对外公开的扩展接口及其签名会直接涉及的类型，不把内部所有 public 方法当成 API 承诺。
API = (
    "api.HotpotScreens", "HotPotHooks", "HotPotHooks$BlockUse", "HotPotHooks$ChopsticksUse",
    "HotPotHooks$OffhandFood", "HotPotHooks$EatListener", "HotPotHeat", "HotPotHeat$HeatSource",
    "HotPotFuel", "SoupBase", "SoupDef", "SoupDef$Builder", "Soups", "SeasoningDef", "SeasoningDef$Builder", "Seasonings",
    "HeldFood", "SauceContents", "TableMaterials", "TableMaterialData", "TableMaterials$Preset", "TableMaterials$Slot",
    "RackRules", "RackRuleDef", "PotBoilingRecipe", "StoneMillRecipe", "PoundingRecipe", "WoodenVatRecipe",
)
STABLE_REGISTRATION = ("HotPotContent", "HotPotMaterial", "DrinkKind", "ApronRecolorRecipe", "SoupBucketRecipe",
                       "HotPotRecipes", "ConditionalCraftingRecipe", "SoupBase", "PlateSize")
CODECS = ("HeldFood", "SauceContents", "TableMaterialData")
# 直接登记的 id；按源码归属检查，无需实例化方块或读取游戏存档。
REGISTRATION = re.compile(r'\.(blocks|items|blockEntities|components|entityTypes|menus|recipeTypes|recipeSerializers)\(\)\s*\.register\(\s*HotPot\.id\("([^"\n]+)"\)')


def git_show(ref, path) -> str:
    return subprocess.check_output(["git", "show", f"{ref}:{path}"], cwd=MOD).decode("utf-8").replace("\r\n", "\n")


def api_signatures(classpath: str, candidates: list[str]) -> dict[str, set[str]]:
    javap = jdk21() / "bin" / ("javap.exe" if os.name == "nt" else "javap")
    output = subprocess.check_output([str(javap), "-J-Dfile.encoding=UTF-8", "-public", "-s", "-classpath", classpath, *candidates],
                                     text=True, encoding="utf-8", errors="strict")
    parsed = {}
    signatures = declaration = None
    for line in output.splitlines():
        if not line.startswith(" ") and line.endswith(" {"):
            name = re.search(r"\b(?:class|interface) ([\w.$]+)", line)
            if name:
                signatures = parsed.setdefault(name.group(1), {line[:-2]})
            declaration = None
        elif line == "}":
            signatures = declaration = None
        elif signatures is not None and line.startswith("  public "):
            declaration = line.strip()
        elif signatures is not None and declaration is not None and line.strip().startswith("descriptor:"):
            # 声明和描述符配对，避免用其他方法的同型描述符掩盖丢失。
            signatures.add(declaration + " " + line.strip())
            declaration = None
    return parsed


def resource_kind(path):
    if path.endswith(".json"):
        for name, prefix in (("data", "data/"), ("blockstates", f"assets/{MODID}/blockstates/"),
                             ("item_models", f"assets/{MODID}/models/item/")):
            if path.startswith(prefix):
                return name
    return None


def resource_check(jar, current):
    frozen = {p for p in jar.namelist() if resource_kind(p)}
    recipes = sorted(p for p in frozen if p.startswith(f"data/{MODID}/recipe/"))
    types, conditions = [], []
    for p in recipes:
        if p not in current:
            continue
        old, new = json.loads(jar.read(p)), json.loads(current[p].read_bytes())
        if old["type"] != new.get("type"):
            types.append(p)
        for key in ("fabric:load_conditions", "neoforge:conditions"):
            if key in old and old[key] != new.get(key):
                conditions.append(p + ":" + key)
    missing = sorted(frozen - current.keys())
    return {"baseline_paths": {k: sum(resource_kind(p) == k for p in frozen) for k in ("data", "blockstates", "item_models")},
            "baseline_recipes": len(recipes), "missing_paths": missing, "changed_recipe_types": types,
            "changed_load_conditions": conditions, "pass": not (missing or types or conditions)}


def registration_inputs(cls, text):
    text = re.sub(r'/\*.*?\*/|//[^\n]*', '', text, flags=re.S)
    regs = set(REGISTRATION.findall(text))
    if cls == "HotPotContent":
        for helper, first, second in re.findall(r'(foodItem|registerBlockItem|registerCropBlock|registerWildCrop)\(\s*registration\s*,\s*"(\w+)"(?:\s*,\s*"(\w+)")?', text):
            regs.add((helper, first))
            if second:
                regs.add((helper + ":block", second))
        for name, pattern in (("POT_ORDER", r'HotPotMaterial\.(\w+)'), ("TABLE_WOODS", r'"(\w+)"'),
                              ("STONE_TABLES", r'\{\s*"(\w+)"'), ("PLATE_MATERIALS", r'PlateMaterial\(\s*"(\w+)"')):
            expr = re.search(r'\b' + name + r'\s*=\s*([^;]+);', text)
            if expr:
                regs.update((name, item) for item in re.findall(pattern, expr[1]))
    if cls in ("HotPotMaterial", "DrinkKind", "PlateSize", "SoupBase"):
        regs.update((cls + ":" + name, item) for name, args in re.findall(r'^\s*([A-Z_]+)\s*\((.*?)(?:\),|\);)', text, re.M | re.S)
                    for item in re.findall(r'"([\w.]+)"', args))
    return regs


def codec_inputs(cls, text):
    text = re.sub(r'/\*.*?\*/|//[^\n]*', '', text, flags=re.S)
    if cls == "HotPotContent":
        declarations = re.findall(r'components\(\)\.register\(\s*HotPot\.id\("(\w+)"\),([^;]+);', text)
    else:
        declarations = re.findall(r'\b(?:StreamCodec|Codec)\s*<[^;]+?>\s+(\w+)\s*=\s*([^;]+);', text)
    return {(cls + "." + name, re.sub(r'\s+', '', expr)) for name, expr in declarations}


@lru_cache
def source_contracts(ref=None):
    def read(path):
        return git_show(ref, path) if ref else (MOD / path).read_text(encoding="utf-8")
    regs, codecs = set(), set()
    for cls in dict.fromkeys((*STABLE_REGISTRATION, *CODECS)):
        text = read(JAVA + "/" + cls + ".java")
        regs.update(registration_inputs(cls, text))
        if cls == "HotPotContent" or cls in CODECS:
            codecs.update(codec_inputs(cls, text))
    for kind, rows in json.loads(read("content/materials.json")).items():
        if isinstance(rows, list):
            regs.update((kind, row["id"]) for row in rows)
    return regs, codecs


@lru_cache
def fabric_names():
    data = json.loads(Path(__file__).with_name("contract_names_1_21_1.json").read_text(encoding="utf-8"))["names"]
    return {**data, **{k.replace("/", "."): v.replace("/", ".") for k, v in data.items()}}


# mryt233 改：本批精确对照同映射的 0.4.2-beta 双端历史包；旧三组门禁独立保留。
MIGRATION_COMMIT = '5e29602b962072028caa08a5eac39a35b52551de'
MIGRATION_SHA = {
    'fabric': '9a07bdc47eeea85f93d2882e2fbbf3d433b72e69180d3db677a7d5796df7abe4',
    'neoforge': '61b296bcb72700db6a7cfc583dbd84cab23962bd6435d8a8041a012f623cc7f7',
}
FABRIC_SYMBOL = re.compile(r'net(?:[./])minecraft[./]class_\d+(?:\$class_\d+)*|\b(?:method|field)_\d+\b')


def check(jar_path, ref=None):
    digest = hashlib.sha256(jar_path.read_bytes()).hexdigest()
    release = next((key for key, (sha, _) in RELEASES.items() if sha == digest), None)
    if release is None:
        raise ValueError(f"未登记的基线 SHA-256：{jar_path.name} {digest}")
    version, side = release
    commit = COMMITS[version]
    revision = subprocess.check_output(["git", "rev-parse", f"{ref or 'refs/tags/v' + version}^{{commit}}"], cwd=MOD, text=True).strip()
    if commit != revision:
        raise ValueError(f"{version} 基线源码与精确终包不匹配")
    roots = (SOURCE_RES, MOD / f"{side}/src/main/resources")
    current = {p.relative_to(root).as_posix(): p for root in roots for p in root.rglob("*.json")}
    candidates = [PACKAGE + "." + name for name in API] + [PACKAGE.rsplit(".", 1)[0] + ".compat.HotPotCompat"]
    with zipfile.ZipFile(jar_path) as jar:
        result = resource_check(jar, current)
        paths = set(jar.namelist())
        supported = [name for name in candidates if name.replace(".", "/") + ".class" in paths]
    if result["baseline_recipes"] != RELEASES[release][1] or not supported:
        raise ValueError(f"{version}/{side} 未读齐冻结契约")
    old_api = api_signatures(str(jar_path), supported)
    if set(old_api) != set(supported):
        raise ValueError("没有读齐正式版的公开类声明")
    if side == "fabric":
        names = fabric_names()
        old_api = {cls: {FABRIC_SYMBOL.sub(lambda m: names[m[0]], s) for s in values} for cls, values in old_api.items()}
    classes = [MOD / f"{module}/build/classes/java/main" for module in (side, "common")]
    if not all(folder.is_dir() for folder in classes):
        raise ValueError("缺少当前编译类；先离线编译。")
    new_api = api_signatures(os.pathsep.join(map(str, classes)), supported)
    missing_api = {k: sorted(v - new_api.get(k, set())) for k, v in old_api.items() if v - new_api.get(k, set())}
    old_regs, old_codecs = source_contracts(commit)
    regs, codecs = source_contracts()
    missing_registry = sorted(old_regs - regs)
    changed_codecs = sorted(k for k, _ in old_codecs - codecs)
    return {**result, "version": version, "loader": side, "baseline_commit": commit, "baseline_sha256": digest,
            "public_api_classes": len(old_api), "public_api_declarations": sum(len(v)-1 for v in old_api.values()),
            "missing_registry_ids": missing_registry, "changed_codec_inputs": changed_codecs, "missing_api": missing_api,
            "pass": result["pass"] and not any((missing_api, missing_registry, changed_codecs))}


def migration(candidate):
    with zipfile.ZipFile(candidate) as z:
        names = set(z.namelist())
        fabric = 'fabric.mod.json' in names
        if fabric == ('META-INF/neoforge.mods.toml' in names):raise ValueError('M1 候选加载器不明确')
        side = 'fabric' if fabric else 'neoforge'
        fresh = {p:z.read(p) for p in names if not p.endswith('/') and p.startswith(('assets/','data/','resourcepacks/'))}
    old = ARCHIVE/'0.4.2-beta'/f'{MODID}-1.21.1-{side}-0.4.2-beta.jar'
    digest=hashlib.sha256(old.read_bytes()).hexdigest()
    revision=subprocess.check_output(['git','--no-optional-locks','rev-parse','refs/tags/v0.4.2-beta^{commit}'],cwd=MOD,text=True).strip()
    if digest!=MIGRATION_SHA[side] or revision!=MIGRATION_COMMIT:raise ValueError('M1 Beta 原件与源码提交不匹配')
    scoped = [PACKAGE+'.'+name for name in API]+[PACKAGE.rsplit('.',1)[0]+'.compat.HotPotCompat']
    with zipfile.ZipFile(old) as z:
        names = set(z.namelist())
        original = {p:z.read(p) for p in names if not p.endswith('/') and p.startswith(('assets/','data/','resourcepacks/'))}
        wanted=[c for c in scoped if c.replace('.','/')+'.class' in names]
    if len(wanted)<len(scoped)-1:raise ValueError('M1 基准公开签名样本缺失')
    exact_diff = sorted(p for p in original.keys()|fresh.keys() if original.get(p)!=fresh.get(p))
    declarations=api_signatures(str(old),wanted)
    migrated=api_signatures(str(candidate),wanted)
    if declarations.keys()!=set(wanted):raise ValueError('M1 未读齐 Beta API 签名')
    changed={c:sorted(declarations[c]^migrated.get(c,set())) for c in declarations if declarations[c]!=migrated.get(c,set())}
    old_regs,old_codecs=source_contracts(MIGRATION_COMMIT)
    regs,codecs=source_contracts()
    types=['WildCropConfigFilter','FilefishFishing']
    type_drift=[name for name in types if git_show(MIGRATION_COMMIT,JAVA+'/'+name+'.java')!=(MOD/JAVA/(name+'.java')).read_text('utf-8')]
    differences={'resource_paths':exact_diff,'public_api':changed,'registries':sorted(regs^old_regs),
                 'component_codecs':sorted(codecs^old_codecs),'native_id_codec_sources':type_drift}
    return {'version':'0.4.2-beta','loader':side,'baseline_commit':revision,'baseline_sha256':digest,
            'locked_runtime':framework_lock()['runtime_version'],'public_api_classes':len(declarations),
            'public_api_declarations':sum(len(v)-1 for v in declarations.values()),'resource_count':len(original),
            'differences':differences,'pass':not any(differences.values())}


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("baseline", type=Path, nargs="?", help="仅核对指定的已登记发行包，默认检查全部三份")
    cli.add_argument("--ref", help="与指定包配对的发布提交或标签")
    cli.add_argument('--candidate',action='append',type=Path,default=[],help='附加 M1 候选，精确对照同映射的 0.4.2-beta')
    cli.add_argument('--migration-only',action='store_true',help='只验本次双端 0.4.2-beta 精确契约；旧版默认门禁不变')
    args = cli.parse_args()
    if args.ref and not args.baseline:
        cli.error("--ref 只用于显式指定的一份发行包")
    if args.migration_only and (args.baseline or args.ref or len(args.candidate)!=2):
        cli.error('--migration-only 明确要求双端 M1 候选，不能与旧版基线参数混用')
    targets = [] if args.migration_only else ([args.baseline] if args.baseline else [ARCHIVE / v / f"{MODID}-1.21.1-{s}-{v}.jar" for v, s in RELEASES])
    reports = [check(p, args.ref) for p in targets]
    candidates = [migration(path) for path in args.candidate]
    if candidates and {row['loader'] for row in candidates}!={'fabric','neoforge'} or len(candidates)>2:
        cli.error('--candidate 必须恰好指定双端各一份')
    ok = all(r["pass"] for r in reports+candidates)
    print(json.dumps({"baselines": reports, "migration":candidates,"pass": ok}, ensure_ascii=False, indent=2))
    sys.exit(0 if ok else 1)
