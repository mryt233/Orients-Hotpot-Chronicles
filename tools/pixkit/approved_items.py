"""旧批量绘图入口不可替代的物品定稿。作者：mryt233"""
import hashlib

# mryt233 改：旧入口不得改写已定稿 PNG，新增定稿由独立的像素源导出。
# r141 重绘、其后选定的卷和豆干，以及旧画法已不再匹配交付像素的同批物品。
APPROVED = {
    "raw_crispy_pork": "60966d78b1f0e4ec71e363f2d67676a6f65b5b304c0a1886500617872ec39ed1",
    "crispy_pork": "a506658bd4619625e8fcedec828a48eb1448329dee479ab3764fccad94b1da43",
    "boiled_crispy_pork": "fdabf20a79fd78bc6e65e65f6395844b749d2a71dd8b6f449c29088c00fbdc16",
    "wide_noodles": "aabc6801ca5550a86576e1a681802bbecfe2a0c423f98083c4750b20473ee1ff",
    "cooked_wide_noodles": "32dae5e7f2cf143a3a42bd5f68b1065deb00aa8fcc8fd223c2081f1c0d1bc11b",
    "sesame_paste": "12e7cc61308e8617d516d645ed8e9038d7215e535c5e67ca3772eb1ad3cfc1d6",
    "sweet_potato_skin": "9da8f26de281b93f3ed9fb4efca9d7f2c472259545cdae2115b71b7fea6f8290",
    "cooked_sweet_potato_skin": "afea0a67338f1362ba1f259834b57eb301173953f5a32208c79db2db6b168265",
    "peanut": "aa8e5ccb9ff7cdf776c56c595447f0ca1e3c47ea563bde4e54adbf6225c7ee3e",
    "enoki_mushroom": "81f86154d231fe8c99934d179a5e8cfc63c296898c25b88077bd2045d65681f7",
    "cooked_enoki_mushroom": "ebc30141dbded6e65e4ae48d86a4bb17b8b4d508fe81d15feb1584d8e1f9212e",
    "lotus_root": "14be10ecacd105250054db27934a8c3a013bbf730036ae91c231c87e2744c1c3",
    "raw_squid": "63dfec9773ddee23e80897d968d3b50b2cf95ad02d4a303c0dfda9ed199d9ae3",
    "squid_roll": "660648e03aba00a17075b78dfa4a4371b46213fcc0740d30587ac721a26dca2f",
    "cooked_squid_roll": "0efd135062a141d704907ae8a538870c84597ec6c02471fe15447b3021dea4b8",
    "egg_fried_rice": "d1707cfbcae9257155b61a4b1eaf6b1c1e78134aa5d6b94c4ae4260b2fc55f06",
    "dried_tofu": "d0bd90d696ecc546038389e5f13fcca8b549e1c5285d44aeb1c49ca38d8e677e",
    "cooked_dried_tofu": "e55c2766937096d644e93a65c5031f25ebeeb6f2a89f37c0953e51214b872ef5",
    "tofu_skin": "9422b32a13bb3b0d5a48a76036a170feccb475c17d93f6b208637247a2a066ab",
    "cooked_tofu_skin": "73b771991fa268d0d5781a7ec0e343acfc1671c0f136ba1c77259e0da2cac612",
    "chili_pepper": "dde6d3ce82778ee046caea2fa11c5238f96dccef071559274ff09b689779249f",
    "orange": "7cfead4492324d92e2bdb51cdadbbe769328aab08eaa4a8964181a72dd156fda",
    "soybean": "ddb984ca1bc9fc669e7f00e206c6289a75c764993ca282c64259708ed35dcc53",
    "lotus_root_slice": "fde4e667039d294e2a9f2ffe053e0af0c3e9170c4694334e339acde2031bd1de",
    "cooked_lotus_root_slice": "cd1e7d1fff144499d1ebe5d14c49217f05d431b9f8944bda51fab044dd0e549c",
}


def verify_approved(directory, names):
    """在写任何资源之前核对目标，缺失或变动不允许用旧像素补写。"""
    for name in sorted(APPROVED.keys() & set(names)):
        path = directory / f"{name}.png"
        if not path.is_file() or hashlib.sha256(path.read_bytes()).hexdigest() != APPROVED[name]:
            raise ValueError(f"{name} 定稿缺失或指纹不符，已中止，未安装旧图。")
