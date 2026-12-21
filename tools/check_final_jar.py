"""验收显式指定的最终单 JAR、内嵌前置和资源引用链。作者：mryt233"""
from __future__ import annotations
import io
import json
import re
import tomllib
import zipfile
from pathlib import Path
from model_bake import ModelResolver, qualify
from pixkit.materials import ids
from pixkit.paths import MOD, MODID, RES
from project_env import framework_bundle, framework_lock, jarjar_metadata, mod_version


def read_jar(value):
    with zipfile.ZipFile(value) as jar:
        if len(jar.namelist()) != len(set(jar.namelist())):
            raise ValueError("ZIP 含重复路径")
        return {name: jar.read(name) for name in jar.namelist() if not name.endswith("/")}


def registered_ids():
    import gen_content_manifest as content
    source = content.CONTENT_JAVA.read_text(encoding="utf-8")
    items = set(content.registered_items(source))
    blocks = set(re.findall(r'\.blocks\(\)\.register\(\s*HotPot\.id\("([a-z0-9_]+)"\)', source))
    blocks |= set(re.findall(r'registerCropBlock\(\s*registration\s*,\s*"[a-z0-9_]+"\s*,\s*"([a-z0-9_]+)"', source))
    blocks |= set(re.findall(r'registerWildCrop\(\s*registration\s*,\s*"([a-z0-9_]+)"', source))
    materials = ids("woods") + ids("stone_tables")
    tables = {m + "_" + kind for m in materials for kind in ("hotpot_table", "tall_hotpot_table")}
    benches = {m + "_" + kind for m in ids("woods") for kind in ("stool", "bench")}
    # mryt233 改：柜式与开放式均有独立块、物品和资源；也检查后续成品是否漏入开放式模型。
    stations = {m + suffix for m in ids("woods") + ["iron"] for suffix in ("_sauce_station", "_open_sauce_station")}
    plates = {m + "_" + kind for m in ids("plates") for kind in (
        "small_dish", "two_slot_plate", "three_slot_long_plate", "four_slot_square_plate", "five_slot_long_plate", "eight_slot_platter")}
    # 枚举的锅 ID 与各直接注册 ID，名单来源均为源码，不以模型文件反推注册表。
    for name in ("HotPotMaterial", "DrinkKind"):
        code = (content.CONTENT_JAVA.parent / (name + ".java")).read_text(encoding="utf-8")
        blocks.update(re.findall(r'^\s*[A-Z_]+\(\s*"([a-z0-9_]+)"', code, re.M))
    blocks |= tables | benches | stations | plates
    items |= tables | benches | stations | plates | {
        x for x in blocks
        if x not in ("plates", "bowl", "drink", "cup", "drink_cauldron", "tall_brick_stove_top", "sauce_station_top", "chopstick_rest", "sauce_bottle")
        and not x.endswith("_crop")
    }
    return {"item": items, "block": blocks}


def refs_in(value):
    if isinstance(value, dict):
        for key, child in value.items():
            if key in ("model", "parent") and isinstance(child, str):
                yield qualify(child)
            else:
                yield from refs_in(child)
    elif isinstance(value, list):
        for child in value:
            yield from refs_in(child)


def resource_problems(entries, registry=None):
    problems = []
    decoded = {name: json.loads(data) for name, data in entries.items() if name.endswith((".json", ".mcmeta"))}
    resolver = ModelResolver(RES)
    def load(ref):
        ns, name = qualify(ref).split(":", 1)
        if name.startswith("builtin/"):
            return {}
        if ns == "minecraft":
            return ModelResolver.load(resolver, ref)
        key = f"assets/{ns}/models/{name}.json"
        if key not in decoded:
            raise ValueError("缺模型：" + ref)
        return decoded[key]
    resolver.load = load
    root_models = set()
    for name, obj in decoded.items():
        if name.startswith(f"assets/{MODID}/") and ("/models/" in name or "/blockstates/" in name):
            for ref in refs_in(obj):
                try:
                    load(ref)
                except (OSError, ValueError) as exc:
                    problems.append(f"{name}：{exc}")
                if "/blockstates/" in name:
                    root_models.add(ref)
            if "/models/" in name and "/template/" not in name:
                root_models.add(MODID + ":" + name.split("/models/", 1)[1][:-5])
    for ref in sorted(root_models):
        try:
            model = resolver.bake(ref)
            textures = {f["texture"] for e in model["elements"] for f in e.get("faces", {}).values()}
            textures.update(model.get("layers", {}).values())
            if model["particle"]:
                textures.add(model["particle"])
            for tex in textures:
                ns, name = tex.split(":", 1)
                if ns == MODID and f"assets/{ns}/textures/{name}.png" not in entries:
                    problems.append(f"{ref}：缺贴图 {tex}")
                elif ns == "minecraft" and not (resolver.vanilla / "textures" / (name + ".png")).is_file():
                    problems.append(f"{ref}：原版缓存中缺贴图 {tex}")
        except (OSError, ValueError) as exc:
            problems.append(f"{ref}：{exc}")
    registry = registry if registry is not None else registered_ids()
    for name, obj in decoded.items():
        match = re.match(r"data/[^/]+/tags/(item|block)/(.+)\.json$", name)
        if match:
            for value in obj.get("values", []):
                if isinstance(value, dict) and not value.get("required", True):
                    continue
                ref = value["id"] if isinstance(value, dict) else value
                if ref.startswith("#" + MODID + ":"):
                    target = f"data/{MODID}/tags/{match[1]}/{ref.split(':', 1)[1]}.json"
                    if target not in entries:
                        problems.append(f"{name}：缺必选标签 {ref}")
                elif ref.startswith(MODID + ":") and ref.split(":", 1)[1] not in registry[match[1]]:
                    problems.append(f"{name}：必选 {match[1]} 未注册 {ref}")
        if name.startswith(f"data/{MODID}/recipe/"):
            result = obj.get("result")
            rid = result.get("id") if isinstance(result, dict) else result
            if isinstance(rid, str) and rid.startswith(MODID + ":") and rid.split(":", 1)[1] not in registry["item"]:
                problems.append(f"{name}：配方产物未注册 {rid}")
    return problems


def check_final_jar(path: Path, expected_version: str | None = None):
    problems, notes = [], []
    # mryt233 改：归档包独立于当前开发号，预期值必须来自验收方而非包内元数据。
    content_version = mod_version() if expected_version is None else expected_version
    try:
        lock = framework_lock()
        expected = lock['runtime_version']
        bundle = framework_bundle()
        entries = read_jar(path)
        fabric = "fabric.mod.json" in entries
        if fabric == ("META-INF/neoforge.mods.toml" in entries):
            raise ValueError("必须且只能含一个加载器元数据")
        side = 'fabric' if fabric else 'neoforge'
        spec = lock['artifacts'][side]
        if fabric:
            meta = json.loads(entries["fabric.mod.json"])
            nested = [m["file"] for m in meta.get("jars", [])]
            if meta.get("id") != MODID or meta.get("version") != content_version:
                problems.append(f"本体 ID / 版本与预期不一致（预期 {MODID} {content_version}）")
            if meta.get("depends", {}).get("orient_framework") != spec['dependency_range']:
                problems.append("本体前置范围与消费锁不一致")
            if b'Fabric-Mapping-Namespace: intermediary' not in entries.get('META-INF/MANIFEST.MF',b''):
                problems.append('Fabric 不是生产映射')
            if 'orient_framework.fabric.mixins.json' in meta.get('mixins',[]):
                problems.append('外包尝试激活停用的前置渲染混入')
            listed = json.loads(entries.get('orients_hotpot_chronicles.fabric.mixins.json',b'{}'))
            if 'SyncedBlockEntityRenderDataMixin' not in listed.get('mixins',[]):
                problems.append('火锅外包材质渲染混入遗失')
        else:
            meta = tomllib.loads(entries["META-INF/neoforge.mods.toml"].decode())
            if not any(m.get("modId") == MODID and m.get("version") == content_version for m in meta.get("mods", [])):
                problems.append(f"本体 ID / 版本与预期不一致（预期 {MODID} {content_version}）")
            jarjar = json.loads(entries["META-INF/jarjar/metadata.json"])["jars"]
            nested = [m["path"] for m in jarjar]
            if {'jars': jarjar} != jarjar_metadata(lock):
                problems.append("JarJar 前置坐标、路径、范围或版本不符")
            deps = [d for d in meta.get('dependencies',{}).get(MODID,[]) if d.get('modId')=='orient_framework']
            if len(deps)!=1 or any(deps[0].get(k)!=v for k,v in {'versionRange':spec['dependency_range'],'ordering':'AFTER','type':'required','side':'BOTH'}.items()):
                problems.append("本体前置声明与消费锁不符")
        actual_nested = [name for name in entries if name.endswith(".jar")]
        if len(nested) != 1 or set(nested) != set(actual_nested):
            raise ValueError("必须只内嵌一份前置，且元数据与实际嵌套路径一致")
        if nested != ['META-INF/jars/'+spec['filename']] or entries[nested[0]] != bundle[side][1]:
            raise ValueError('内嵌前置路径或原字节与本地冻版不一致')
        if any(n.startswith(('cn/blockforge/orient/framework/','assets/orient_framework/')) or n=='orient_framework.fabric.mixins.json' for n in entries):
            problems.append('外包平铺了停用框架的类、资源或配置')
        runtime = read_jar(io.BytesIO(entries[nested[0]]))
        if fabric:
            runtime_meta = json.loads(runtime["fabric.mod.json"])
            good = runtime_meta.get("id") == "orient_framework" and runtime_meta.get("version") == expected
        else:
            runtime_meta = tomllib.loads(runtime["META-INF/neoforge.mods.toml"].decode())
            good = any(m.get("modId") == "orient_framework" and m.get("version") == expected for m in runtime_meta.get("mods", []))
        if not good:
            problems.append("内嵌前置 ID / 版本与消费锁不一致")
        for label, files in (("本体", entries), ("前置", runtime)):
            for name in files:
                if "/devtest/" in name or re.search(r'/(?:Opt3c|Opt4)[^/]*\.class$',name) or name.startswith(("mezz/jei/", "me/shedaniel/", "snownee/jade/", "com/terraformersmc/")):
                    problems.append(label + "混入开发测试或签名桩：" + name)
                # mryt233 改（2026-11-10）：独立预览 JSON 也属于禁止入包的预览素材。
                if "preview_models/" in name.lower() or name.lower().endswith((".java", ".md", ".psd", ".bbmodel")) or name.lower().endswith(".png") and ("preview" in name.lower() or "/textures/" not in name and not name.endswith("/icon.png")):
                    problems.append(label + "混入源码、文档或预览素材：" + name)
        problems.extend(resource_problems(entries))
        notes.append(f"{path.name}：{len(entries)} 个外包条目，{len(runtime)} 个前置条目，Runtime {expected}")
    except (OSError, ValueError, KeyError, TypeError, zipfile.BadZipFile) as exc:
        problems.append(str(exc))
    return not problems, notes + problems
