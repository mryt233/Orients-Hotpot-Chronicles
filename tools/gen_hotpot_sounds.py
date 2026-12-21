"""生成游戏音效索引；可从定稿目录导入 OGG 原件。作者：mryt233"""
import argparse
import json
from pathlib import Path

from pixkit.paths import ASSETS, OUT, RES, SOURCE_RES, MODID
from pixkit.io import write_json

# mryt233 改：试听后只保留最终通过的两组操作音。
EVENT_TRACKS = {
    "board_pound": ("board_pound_1",),
    "cup_cheers": ("cup_cheers_1", "cup_cheers_2"),
}
RESERVE_TRACKS = ("teppanyaki_sizzle_10s.ogg", "hotpot_boil_clean_a_10s.ogg")
PROVENANCE_FILE = "CC0_AUDIO_PROVENANCE.json"
PUBLIC_PROVENANCE = Path(__file__).with_name(PROVENANCE_FILE)


def import_recordings(delivery: Path):
    trace = (delivery / PROVENANCE_FILE).read_bytes()
    metadata = json.loads(trace)
    listed = {entry["event_suggested"]: entry for entry in metadata["ingame_sfx"]}
    if set(listed) != set(EVENT_TRACKS):
        raise ValueError("来源清单的正式事件与游戏音效索引不符")
    if {entry["file"] for entry in metadata["reserve_sfx_not_wired_in_042"]} != {
            "sfx_reserve/" + name for name in RESERVE_TRACKS}:
        raise ValueError("来源清单的储备录音与定稿范围不符")
    copies = {}
    for event, tracks in EVENT_TRACKS.items():
        expected = [f"sfx_ingame/{name}.ogg" for name in tracks]
        if sorted(listed[event]["files"]) != sorted(expected):
            raise ValueError(f"来源清单的音轨不符：{event}")
        for track, source in zip(tracks, expected):
            copies[ASSETS / "sounds" / f"{track}.ogg"] = (delivery / source).read_bytes()
    reserve = OUT / "sfx_reserve" if RES == SOURCE_RES else RES.parent / (RES.name + "-sfx-reserve")
    for name in RESERVE_TRACKS:
        copies[reserve / name] = (delivery / "sfx_reserve" / name).read_bytes()
    copies[reserve / PROVENANCE_FILE] = trace
    if RES == SOURCE_RES:
        # mryt233 改：公开清单只记录已随游戏发布的音轨。
        public_metadata = {key: metadata[key] for key in ("license_policy", "audio_format", "ingame_sfx")}
        copies[PUBLIC_PROVENANCE] = (json.dumps(public_metadata, indent=2, ensure_ascii=False) + "\n").encode("utf-8")
    for path, data in copies.items():
        if path.suffix == ".ogg" and not data.startswith(b"OggS"):
            raise ValueError(f"不是 OGG：{path.name}")
        if path.exists() and path.read_bytes() != data:
            raise FileExistsError(f"保留已存在的不同文件：{path}")
    for path, data in copies.items():
        path.parent.mkdir(parents=True, exist_ok=True)
        path.write_bytes(data)


def sound_index():
    result = {
        event: {"subtitle": f"subtitles.{MODID}.{event}",
                "sounds": [f"{MODID}:{track}" for track in tracks]}
        for event, tracks in EVENT_TRACKS.items()
    }
    return result


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--delivery", type=Path, help="只读定稿目录；省略时仅重生成索引")
    parser.add_argument("--out", type=Path, help="隔离资源目录")
    args = parser.parse_args()
    if args.delivery is not None:
        import_recordings(args.delivery)
    write_json(ASSETS / "sounds.json", sound_index())


if __name__ == "__main__":
    main()
