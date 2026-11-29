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

from check_final_jar import registered_ids
from pixkit.paths import MOD, MODID, SOURCE_RES
from project_env import jdk21

BASELINE_REF = "refs/tags/v0.3.2-alpha"
BASELINE_JAR = MOD / f"build/libs/lastest/per/1.21.1/0.3.2-alpha/{MODID}-1.21.1-neoforge-0.3.2-alpha.jar"
PACKAGE = "cn.blockforge.generated.orientshotpotchronicles.hotpot"
JAVA = "common/src/main/java/" + PACKAGE.replace(".", "/")
# 检查对外公开的扩展接口及其签名会直接涉及的类型，不把内部所有 public 方法当成 API 承诺。
API = (
    "api.HotpotScreens", "HotPotHooks", "HotPotHooks$BlockUse", "HotPotHooks$ChopsticksUse",
    "HotPotHooks$OffhandFood", "HotPotHooks$EatListener", "HotPotHeat", "HotPotHeat$HeatSource",
    "HotPotFuel", "SoupBase", "SoupDef", "SoupDef$Builder", "Soups", "SeasoningDef", "SeasoningDef$Builder", "Seasonings",
    "HeldFood", "SauceContents", "TableMaterials", "PotBoilingRecipe", "StoneMillRecipe", "PoundingRecipe", "WoodenVatRecipe",
)
STABLE_REGISTRATION = ("HotPotContent", "HotPotMaterial", "DrinkKind", "ApronRecolorRecipe", "SoupBucketRecipe")
CODECS = ("HeldFood", "SauceContents", "TableMaterials")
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


def check(jar_path: Path, ref=BASELINE_REF) -> dict:
    with zipfile.ZipFile(jar_path) as jar:
        paths = {p for p in jar.namelist() if not p.endswith("/")}
        old_recipes = {p: json.loads(jar.read(p)).get("type") for p in paths
                       if p.startswith(f"data/{MODID}/recipe/") and p.endswith(".json")}
    roots = (SOURCE_RES, MOD / "neoforge/src/main/resources")
    current = {p.relative_to(root).as_posix(): p for root in roots for p in root.rglob("*") if p.is_file()}
    frozen_paths = {
        "data": {p for p in paths if p.startswith("data/") and p.endswith(".json")},
        "blockstates": {p for p in paths if p.startswith(f"assets/{MODID}/blockstates/") and p.endswith(".json")},
        "item_models": {p for p in paths if p.startswith(f"assets/{MODID}/models/item/") and p.endswith(".json")},
    }
    missing_paths = sorted(set().union(*frozen_paths.values()) - current.keys())
    changed_recipe_types = sorted(p for p, kind in old_recipes.items() if p in current
                                  and json.loads(current[p].read_text(encoding="utf-8")).get("type") != kind)
    source_immutable = [JAVA + "/" + n + ".java" for n in (*STABLE_REGISTRATION, *CODECS)] + ["content/materials.json"]
    changed_registration_inputs = [p for p in source_immutable
                                   if git_show(ref, p) != (MOD/p).read_text(encoding="utf-8")]
    classes = [MOD / f"{module}/build/classes/java/main" for module in ("common", "neoforge")]
    candidates = [PACKAGE + "." + name for name in API] + [PACKAGE.rsplit(".", 1)[0] + ".compat.HotPotCompat"]
    supported = [name for name in candidates if name.replace(".", "/") + ".class" in paths]
    if not supported or not all(folder.is_dir() for folder in classes):
        raise ValueError("找不到正式版公开类或当前模块编译结果；先离线编译。")
    old_api = api_signatures(str(jar_path), supported)
    new_api = api_signatures(os.pathsep.join(map(str, classes)), supported)
    missing_api = {name: sorted(old_api[name] - new_api.get(name,set())) for name in old_api
                   if old_api[name] - new_api.get(name,set())}
    if set(old_api) != set(supported):
        raise ValueError("没有读齐正式版的公开类声明")
    old_regs, new_regs = set(), set()
    for cls in (*STABLE_REGISTRATION, "HotPotRecipes"):
        path = JAVA + "/" + cls + ".java"
        old_regs.update(REGISTRATION.findall(git_show(ref,path)))
        new_regs.update(REGISTRATION.findall((MOD/path).read_text(encoding="utf-8")))
    missing_registry = sorted(old_regs-new_regs)
    registry = registered_ids()
    counts = {kind: sorted(name for group,name in old_regs if kind==group)
              for kind in ("blockEntities", "components", "menus", "entityTypes", "recipeTypes", "recipeSerializers")}
    return {
        "baseline_commit": subprocess.check_output(["git","rev-parse",f"{ref}^{{commit}}"],cwd=MOD,text=True).strip(),
        "baseline_sha256": hashlib.sha256(jar_path.read_bytes()).hexdigest(),
        "baseline_paths": {k:len(v) for k,v in frozen_paths.items()}, "baseline_recipes": len(old_recipes),
        "source_item_block_candidates": {k:len(v) for k,v in registry.items()}, "baseline_registry_ids": counts,
        "public_api_classes": len(old_api), "public_api_declarations": sum(len(v)-1 for v in old_api.values()),
        "missing_paths": missing_paths, "changed_recipe_types": changed_recipe_types, "missing_registry_ids": missing_registry,
        "changed_registration_or_codec_sources": changed_registration_inputs, "missing_api": missing_api,
        "pass": not any((missing_paths, changed_recipe_types, missing_registry, changed_registration_inputs, missing_api)),
    }


if __name__ == "__main__":
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("baseline", type=Path, nargs="?", default=BASELINE_JAR)
    cli.add_argument("--ref", default=BASELINE_REF)
    args = cli.parse_args()
    result = check(args.baseline, args.ref)
    print(json.dumps(result, ensure_ascii=False, indent=2))
    sys.exit(0 if result["pass"] else 1)
