"""锅放在篝火上（0.1.2-alpha 后用户报：锅浮在篝火上方）。

篝火顶比本格锅底低 9 像素；锅壳下沉 4 像素，四角细支架接到木头顶。
没写 UV 的面先按原位置补全，再移动元素，锅身与汤面都不重新拉伸。
默认从 `on_campfire=false` 或不带该值的条目重建方块状态；`--models-only` 只派生锅壳。

    python tools/gen_pot_on_campfire.py
作者：mryt233
"""
import copy
import json
import sys


# mryt233 改（2026-11-10）：共用路径、保留原资源格式。
from pixkit.paths import MODID, RES
from pixkit.io import write_legacy_json as write
from pixkit.model_faces import default_uv


ROOTS = [RES / "assets" / MODID]
POTS = ["copper_nine_grid_hotpot", "iron_nine_grid_hotpot"] + [   # 鸳鸯锅 / 田字锅（gen_yuanyang.py，新增）
    f"{m}_{k}" for m in ("copper", "iron")
    for k in ("taiji_yuanyang_hotpot", "round_yuanyang_hotpot", "square_yuanyang_hotpot", "split_yuanyang_hotpot", "four_grid_hotpot")]   # 方心锅 2026-10-26 补上
# 下沉 4 像素（2026-10-26 用户：篝火上的锅调矮）：火苗尖（篝火 17 像素高）落在锅里 y≈5，比汤面 5.6 低，有汤时看不到火；
# 以前下沉 9 火会穿出汤面（用户报过），后来改 0 又显得高。和 HotPotBlock.CAMPFIRE_DROP 一致
DROP = 4.0
LEG_TOP, LEG_BOTTOM = -DROP, -9.0   # 支架：从（下沉后的）锅底一直到篝火木头顶（篝火 7 像素高）
SUFFIX = "_on_campfire"


def lowered(model):
    m = copy.deepcopy(model)
    for e in m.get("elements", []):
        for face, fc in e["faces"].items():
            if "uv" not in fc:
                fc["uv"] = default_uv(face, e["from"], e["to"])
        e["from"][1] -= DROP
        e["to"][1] -= DROP
        if "rotation" in e:
            e["rotation"]["origin"][1] -= DROP
    return m


def legs():
    """锅底四角各一根 1×1 的细支架，往下到篝火木头上，用锅自己的侧面贴图（铜锅铜色、铁锅铁色）。"""
    els = []
    for x in (2, 13):
        for z in (2, 13):
            faces = {d: {"texture": "#pot_side", "uv": [7, 0, 8, 9]} for d in ("north", "south", "east", "west")}
            faces["down"] = {"texture": "#pot_side", "uv": [7, 0, 8, 1]}
            els.append({"from": [x, LEG_BOTTOM, z], "to": [x + 1, LEG_TOP, z + 1], "faces": faces})
    return els


def main(models_only=False):
    for root in ROOTS:
        for pot in POTS:
            path = root / f"blockstates/{pot}.json"
            parts = [p for p in json.loads(path.read_text(encoding="utf-8"))["multipart"]
                     if p.get("when", {}).get("on_campfire") != "true"]
            out = []
            for p in parts:
                when = {k: v for k, v in p.get("when", {}).items() if k != "on_campfire"}
                apply = p["apply"]
                name = apply["model"].split("/")[-1]
                if models_only and not name.endswith("_shell"):
                    continue
                src = root / f"models/block/{name}.json"
                low = lowered(json.loads(src.read_text(encoding="utf-8")))
                if name.endswith("_shell"):
                    low["elements"] = low["elements"] + legs()
                write(root / f"models/block/{name}{SUFFIX}.json", low, ensure_ascii=True)
                out.append({"when": {**when, "on_campfire": "false"}, "apply": apply})
                out.append({"when": {**when, "on_campfire": "true"},
                            "apply": {**apply, "model": apply["model"] + SUFFIX}})
            if not models_only:
                write(path, {"multipart": out}, ensure_ascii=True)
    print("ok")


if __name__ == "__main__":
    main(models_only="--models-only" in sys.argv[1:])
