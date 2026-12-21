<!-- 作者：mryt233；英文翻译，原文：mryt233。 -->
<!-- mryt233 改：2026-12-20，0.4.3-beta。 -->
# Frequently Asked Questions

## Pots and stoves

**Q: There is broth in the pot. Why won't the stove light?**
Check three things: ① fuel in the firebox (right-click brick body to inspect); ② pot placed on the stove; ③ broth actually poured inside (pots without broth will not ignite). Lit pots give off steam and boil.

**Q: The stove is lit, but fuel isn't draining?**
That's intended. Fuel is only spent while **raw ingredients are cooking** — heating broth alone is "idle simmer" with zero fuel drain (see [Stoves & Hotpots](hotpot.html#fuel)).

**Q: I can't put an item into the pot.**
First check whether your targeted large cell already holds 9 portions. Chili peppers, millet chili, and items on the blocked pot-ingredient list cannot be added. In 0.4.3-beta, edible items from other mods can be re-simmered; dedicated recipes, broth ingredients, and certain cooked foods follow separate rules.

**Q: How do I switch broths?**
**Right-click the pot with an empty bucket** to clear that side's broth: bucketable broths return in the bucket, while Mushroom Broth pours out and keeps the empty bucket; any ingredients on that side drop out automatically before clearing the broth and resetting heat to Mild. To ladle food or drink soup, **right-click with an empty bowl**: it collects cooked food first (up to 3 portions), or serves a soup bowl if none is cooked, **without clearing the pot or dropping ingredients** (Spicy Red Broth bowls keep their heat level).

**Q: Why is food cooking slowly or not at all?**
- Confirm the pot isn't a "cold pot" sitting off a lit stove or campfire.
- Check heat (wood ×0.65, coal ×1.0, lava bucket ×1.6) and broth (Rich Stock is slowest; Spicy Red Broth is fastest). Wood + Rich Stock cooks noticeably slowly.
- Even in the same pot, thin slices and meatballs don't finish together. With coal and Clear Broth by default, beef loin slices take 2.5 s, fatty beef rolls take 5 s, and whole beef loin and meatballs take 10 s. Check "Pot Simmering" in [Recipe Collection](recipes.html) — don't mix up smoker times with simmering times.

**Q: Why did eating give me Nausea?**
With penalties active (Full Mode default), eating from an unheated **cold pot** has a 30% chance of 15 s Nausea. Clear it with **Plant Protein Drink**, a bowl of **Clear Broth**, or **vinegar** dip — or switch to **Simple Mode** / toggle off "Cold-Pot Nausea & Spice Penalties" under `Custom Toggles`.

**Q: Tall stove says blocked / clicking with a pot mounted misses the firebox?**
Clear the block directly above the tall stove when placing it. With a pot on top, right-click the **lower brick body** of the tall stove to reliably open the firebox screen.

**Q: How do I pick up the whole pot?**
On a stove: **empty-hand Shift + right-click** packs the whole pot with broth and ingredients intact; mining also drops it from the pot's height with matching particles.

## Tables, prep racks & seating

**Q: Where did the 40 preset wood/stone tables go, and how do I customize looks now?**
Starting in `0.3.1-alpha`, all 40 preset tables consolidated into unified **Hotpot Table** ({{i:hotpot_table}}) and **Tall Hotpot Table** ({{i:tall_hotpot_table}}). Legacy placed and inventory tables upgrade seamlessly keeping their appearances. Hold **any solid opaque block and right-click the upper top or lower base** for 1-in-1-out swapping (sneak + empty hand ejects it back) — see [Tables, Prep Racks & Seating](tables.html#swap_materials).

**Q: I can't sit on a stool or bench.**
Right-click empty-handed (or holding a non-block item, including mod crops). Leave at least one full block between seated players.

**Q: I can't place another plate on this block.**
Plates cannot overlap: one block fits up to 5 small dishes, 2 long plates, or 1 square plate depending on space used.

**Q: Items on a tall table are hard to target.**
The tall table explicitly routes aim to tableware resting on top — aim slightly sideways or sneak if an edge angle misses.

**Q: How do I pick up a whole plate with food?**
Empty-hand right-click lifts the whole plate and contents; mining breaks only that plate.

## Ingredients, fruit trees & processing

**Q: How do I obtain tripe, beef loin, and raw chicken feet?**
Cows and mooshrooms drop **tripe** (+25% **beef loin**); adult chickens have a 50% chance to drop 1–2 **raw chicken feet** (fire kills drop cooked chicken feet).

**Q: Why did vanilla oak leaves stop dropping oranges, and how do I get soybeans/scallions/cilantro?**
`0.3.1-alpha` introduced **Standalone Orange Trees** and **9 farmable crops**:
- **Oranges**: find dwarf orange trees in Forests, Flower Forests, Plains, Meadows, and Jungles (or plant an Orange Sapling) and right-click ripe fruiting leaves directly.
- **9 Crops** (scallion, cilantro, soybean, garlic, tomato, chili pepper, peanut, greens, houttuynia): harvest **wild plants** in matching biomes or right-click **farmland directly with the crop** (bonemeal works); the default grass drop rate is **2%**. To restore the legacy rates, disable "Crops Replace Grass Drops" or switch to **Simple Mode**, save, and run `/reload`. Garnishes set to noticeably different drop rates still use their custom values.

**Q: How do I use the Stone Mill and auto-pour soymilk into the Open Wooden Vat?**
1. Insert 2 soybeans into the Stone Mill hopper, pour in water (3 wet grinds per bucket by default), and push 4 empty-hand turns to mill soymilk (dry-grinding peanuts, chilies, or garlic takes no water).
2. Place an **empty {{i:wooden_vat}} directly in front of the Stone Mill spout** to auto-pour finished soymilk cleanly across the rim into the vat without buckets; otherwise scoop {{i:soymilk_bucket}} out with an empty bucket and pour manually. Add {{i:brine_bottle}} and cap with {{i:wooden_press_lid}} for 4 s to press 2 Cold Tofu (or craft directly from soybeans + water in Simple Mode / with "Detailed Tofu Processing" off).

**Q: Nothing will go onto the cutting board.**
Only sliceable or poundable raw ingredients go on the board: slicing handles beef, mutton, porkchop, beef loin, potato, cold/hot tofu, shrimp, ham sausage, chili pepper, lotus root, raw squid, houttuynia, and chicken feet; pounding handles meats/fish, garlic, peeled shrimp, peanuts, and houttuynia. Other cooked/finished foods are blocked.

## Shaders, graphics & mod compatibility

**Q: Any special handling for shader packs and performance mods?**
- Hard surfaces, stoves (including firebox ember emission), tableware, and broth surfaces bundle `LabPBR 1.3` normal/specular (`_n` / `_s`) maps tuned for vanilla, Sodium, and Iris / BSL;
- Orange leaves follow vanilla **Fast / Fancy** graphics between solid foliage and transparent cutouts, and automatically inject Iris foliage-waving properties for orange leaves, saplings, all 9 crops, and wild plants.

**Q: Are JEI, REI 16, Jade, and Axiom supported?**
JEI and **REI 16** (Fabric & NeoForge) show all 5 categories (hotpot simmering, board cutting, rolling-pin pounding, stone mill, wooden vat) plus Sauce Station exclusion zones. **Jade** (including the 1.20.1 Jade 11.x fix) inspects pot broth/progress/spice, per-part table/rack materials, prep rack slot item counts and capacities, and vat liquid levels. Creative filter subtabs dodge Axiom and external mod buttons cleanly.

**Older JEI on 1.20.1**: With JEI 15.8.0.11, opening fish ball pounding recipes may crash. Please check for the matching 1.20.1 fix release instead of installing a 1.21.1 package.

## Saves & versions

**What should I watch out for before upgrading an old save?**
Back up your world and config before upgrading. Any partially cut ingredient on a legacy cutting board drops once as a whole item when its chunk loads, so remember to pick it up promptly. In multiplayer, both the client and server must run the same mod version.


**Q: What integration & datapack hooks exist?**
- Blocks in `orients_hotpot_chronicles:heat_sources` heat pots; `#external_cookware` triggers on-demand ignition when an empty stove has fuel; `#not_pot_ingredient` blocks pot insertion;
- Built-in zero-hard-dependency compatibility covers Farmer's Delight, Kaleidoscope Cookery / Tavern, common ingredient tags (`#c:*` / `#forge:*` on 1.20.1 & 1.16.5), Create Blaze Burners, Diet's five nutrition tags, and Tough As Nails hydration tags;
- Server config adds a `worldgen` group (`wild_crops_enabled` master switch + 9 per-crop wild plant switches; `/orientshotpot reload` affects newly generated chunks only);
- Datapacks can add or override **broths** (`recipe/soup/`), **seasonings** (`recipe/seasoning/`), **pot boiling** (`pot_boiling`), **pounding** (`pounding`), **Stone Mill / Wooden Vat** (`stone_mill` / `wooden_vat`), **rhythm tracks** (`hotpot_tracks/*.json`), and **prep rack stacking & display rules** (`prep_rack_rules/*.json`; add-on mods can also call `HotPotHooks.registerRackRule` during startup).

**Q: How do 1.16.5, 1.20.1, 26.1.x, 26.2, and 26.3 compare with 1.21.1?**
**0.4.3-beta** supports **Minecraft 1.21.1 (Fabric / NeoForge)**. For other Minecraft versions, pick the matching package for each mod version — see [Downloads, Installation & Feedback](install.html).

`0.4.2-beta` ships across **6 Minecraft version lines (12 packages)**: **1.21.1 (Fabric / NeoForge), 1.20.1 (Fabric / Forge), 1.16.5 (Fabric / Forge, Java 8+), 26.1.x (Fabric / NeoForge, NeoForge 26.1.2 only), 26.2 (Fabric / NeoForge), and 26.3 (Fabric / NeoForge)**. Core gameplay stays synchronized, with `1.16.5` omitting copper hotpots and the 40 legacy preset tables because vanilla `1.16.5` has no copper (retaining iron hotpots, the 2 universal swappable tables, and the tailored guide). See [Downloads, Installation & Feedback](install.html#ports) for version-line details and playtest scope.

**Q: Where do I report bugs?**
Open an Issue on GitHub <https://github.com/mryt233/Orients-Hotpot-Chronicles> (or join **QQ group 248314791**; see [install details](install.html#feedback)). Include Minecraft version, loader, mod version, reproduction steps, screenshots, and `latest.log`.

<!-- mryt233 改，2026-11-02：0.2.0-alpha 发布，数值配置转正式。 -->
## Full / Simple modes & configurable values {#config}{{since:0.2.0-alpha}}

**Q: Can I simplify steps or customize numbers?**
Yes — select the mod in **Mods** (needs Mod Menu on Fabric; built-in on NeoForge / Forge) and click **Config**:
- **Mode Switching (`0.3.1-alpha`)**{{since:0.3.1-alpha}}: use the top **Full Mode / Simple Mode** preset toggle or expand **▸ Custom Toggles** for 6 granular switches (`Detailed Tofu Processing`, `Cold-Pot & Spice Penalties`, `Crops Replace Grass Drops`, `Real-Time Minigames`, `Table & Rack Swapping`, `Collapse Secondary Guide Notes`); switching modes **never deletes items or corrupts saves** and live-updates the guidebook's bottom badge and foldable content. Admins can also run `/orientshotpot mode [full|simple]`.
- **Three reload commands**:
  - **`/orientshotpot reload config`**: Re-reads only `config/orients_hotpot_chronicles.json` (syncing only when changed), without reloading rhythm tracks or rebuilding datapacks. This is the fastest command for live settings like fishing weights and cooking multipliers.
  - **Full `/orientshotpot reload`**: re-reads config and reloads server datapacks, recipes, tags, prep rack rules, and rhythm tracks.
  - **`/reload`** (vanilla): rebuilds datapacks, loot tables, recipes, rhythm tracks, and prep rack rules; run `/reload` after saving grass drop rates in Config so loot tables update. Removed legacy keys clean up automatically on load.
- **Wild Crop Density**: adjust under "**Advanced → Crops & Orange Tree**". Default is `1×` (lower makes patches sparser, `0` disables natural spawning, up to `4×`). On multiplayer servers, admins can edit `worldgen.wild_crop_density_multiplier` in the config file and run `/orientshotpot reload config`; multiplayer config screens display the host's multiplier. Existing chunks, orange trees, farmland crops, and grass drops are unchanged.
- **Crop Growth Rate**: adjustable under "**Advanced → Crops & Orange Tree**" (default `1`, range `0–10`). When set to `10`, each random tick runs 10 growth attempts (no longer 1 short), still judged by the original probability without guaranteeing a growth stage or instant maturity every time.
- **Singleplayer, multiplayer & corrupted config recovery**: singleplayer and the title screen read and write the current game instance's config file directly (`config/orients_hotpot_chronicles.json`). When connected to a remote multiplayer server, gameplay rules follow the host's server config — gameplay values on the settings screen are read-only and mode preset buttons are disabled, while your client only saves local graphics and display preferences (such as particle intensity and prep rack display counts) separately. To change gameplay on a multiplayer server, the admin should edit and reload the server file. An invalid entry falls back individually with a warning; if the whole file is corrupted, startup uses defaults while an in-game reload keeps the last valid settings, and the original file is preserved. In 0.4.3-beta, you can continue saving on the same screen after an automatic backup of a corrupted config.
- Base simmer time changes apply starting with the next serving; food already in the pot continues using its original base time, while heat and broth multipliers always affect progress. Ongoing Stone Mill, Wooden Vat, and minigame sessions will not end abruptly from duration edits either.

### Using the settings screen {#screen}

{{since:0.2.2-alpha}}Below the top **Mode Presets & Custom Toggles drawer**, settings split into **Common** (opens first) and **Advanced**:

- **Common**: **Smoke Particle Intensity** slider (with 0% / 50% / 100% shortcuts), **Coal Stove Power**, **Fallback Cook Time**, and **Spicy / Clear / Rich Stock Speed Multipliers**.
- **Advanced**: organizes remaining entries into **19 collapsible groups** (Modes & Mechanics, Crops & Orange Tree, Ingredient Processing, Prep Racks, Table & Rack Materials, Real-Time Minigames, Cooking Times, Item Cooking Times, Broth Speed Multipliers, Fuel Grades, Soup Bowls, Seasonings, Drinks, Food Nutrition, Pot Warmth, Cold-Pot Nausea, Cheers, Spicy Broth, Loot Drop Chances), collapsed by default — click a group header to expand.
- **Controls**: `- value unit +` steps by 1 (**Shift-click** steps by 10), or click boxes directly to type numbers (invalid values highlight red and block saving). In **0.4.3-beta**, red-highlighted number fields can be clicked directly on the red text to keep editing without reopening the screen or losing other changes on the page; when clicking Save with errors, the bottom of the screen names the first setting that cannot be saved, moves on to the next one once fixed, and clears the notice when all are valid.
- **Keeping Input in Multiplayer Settings**: When the host updates settings, the value you are typing for items shown per slot on prep racks is preserved. You can still edit incorrect input, and out-of-range values cannot be saved; confirming after clearing keeps the original value.
- **Units**: time in ticks (20 ticks = 1 s, plus seconds where space fits), multipliers as `×`, hunger/XP in points, effect levels, and radii in blocks.
- **Reset**: modified rows show per-row **↺** reset; bottom Reset requires you to click Reset again within 4 seconds to reset everything cleanly.
- **Save failure notices**: when writing to the config file fails, the screen stays open to explain why without overwriting the valid config. **0.4.3-beta** distinguishes three cases: if the file is in use or cannot be written, it tells you to close any program using it and check that it is writable before trying again (without exposing raw exceptions or full local paths); if the file was modified externally while the screen was open, a separate conflict notice is shown; and if the original file is corrupted, it backs up as `orients_hotpot_chronicles.json.broken-<timestamp>` before saving and displays only the backup filename.

<!-- mryt233 改（2026-11-13，r148 第四批 4F-1～4F-3） -->
## Adding broths and seasonings via data packs / add-on mods {{since:0.3.0-alpha}} {#custom_soup_sauce}<!--清单#154-->

Starting in **0.3.0-alpha**, broths and seasonings can also be added or overridden via datapacks or Java add-ons:

- **Datapack paths & reload**: place `data/<ns>/recipe/soup/<name>.json` (`orients_hotpot_chronicles:soup_base`) or `data/<ns>/recipe/seasoning/<name>.json` (`orients_hotpot_chronicles:seasoning`) and run `/reload` (auto-syncs to multiplayer clients; hidden from vanilla recipe book).
- **Override priority**: explicit config overrides beat datapacks (`config > datapack > defaults`), while third-party namespaces never pollute built-in config.
- **Generic soup bowl & tinting**: custom broths without a dedicated bowl item use {{i:soup_bowl}}`orients_hotpot_chronicles:soup_bowl` storing `orients_hotpot_chronicles:soup`; pure JSON datapacks automatically tint the clear-broth surface and bubbles, and removing packs later safely shows unknown placeholders without losing data.
- **Java add-on registration**: call `Soups.register(...)` / `Seasonings.register(...)` prior to registry freeze; see `mod/docs/开放登记说明.md` (`mod/content/materials.json` remains solely for built-in static generators).

## Useful commands

```
/orientshotpot reload
/orientshotpot reload config
/reload
/orientshotpot mode full
/orientshotpot mode simple
/orientshotpot minigame solo rush real
/orientshotpot minigame invite rhythm real midnight_boil
/orientshotpot minigame tracks
/give @s orients_hotpot_chronicles:brick_stove
/give @s orients_hotpot_chronicles:iron_nine_grid_hotpot
/give @s orients_hotpot_chronicles:stone_mill
/give @s orients_hotpot_chronicles:wooden_vat
```

Full item IDs are listed in the [Item Catalog](items.html) formatted as `orients_hotpot_chronicles:<ID>`.


**0.4.1-beta**

- After leaving a singleplayer world, adjusting particles from the title screen no longer resets broth speeds or worldgen settings to defaults.
- Minigames only allow actions from online players who are still in the same dimension, within reach of the pot, and permitted to interact with it.
- Each invitation can be answered only once, and stale invites or leaving an old room will not affect a new game.
- When an admin disables minigames, active games end without consuming food or scoring/paying out, and each player receives the end notice only once.
- Rack and Tavern tap interactions respect NeoForge block and item use denials.
- When the host saves balance settings, LAN guests receive the update; particles and display limits stay local.
- Plant protein drink removes nausea and grants no timed buff; it no longer shows settings for invalid duration or level controls.
