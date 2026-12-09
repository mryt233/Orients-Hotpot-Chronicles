"""按真实物品模型刷新蘸料台图标。作者：mryt233"""
import argparse
from gen_sauce_station import BODIES, LAYOUTS, station_id
from pixkit.paths import MOD, MODID, VANILLA
from shutil import copyfile
from tutorial_model_icon import render_icon


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--open-only", action="store_true", help="只重渲染开放式的 12 张图标")
    open_only = parser.parse_args().open_only
    output = MOD / "tutorial/img/icons"
    for style in ("open",) if open_only else LAYOUTS:
        for body in BODIES:
            id_ = station_id(body, style)
            render_icon(f"{MODID}:item/{id_}").save(output / f"{MODID}__{id_}.png")
    if open_only:
        print("开放式蘸料台：12 张教程图标")
        return
    # 新配方图鉴需要原版材料；只从本机原版查看器缓存取像。
    for wood in BODIES[:-1]:
        render_icon(f"minecraft:item/{wood}_fence").save(output / f"minecraft__{wood}_fence.png")
    copyfile(VANILLA / "textures/block/iron_bars.png", output / "minecraft__iron_bars.png")
    print("sauce station: 24 tutorial icons and 12 vanilla materials")


if __name__ == "__main__":
    main()
