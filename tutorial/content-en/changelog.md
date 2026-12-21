<!-- 作者：mryt233；英文翻译，原文：mryt233。发布前由 mryt233 同步并审核。 -->
<!-- mryt233 改，2026-10-30：补齐 #30–#71 正式版记录；r130 单列开发版。 -->
# Changelog

This page is updated with each release, **newest first**. The Development Preview describes completed work that is not yet released. **Gameplay in this guide covers 0.4.3-beta.**

:::tip
**Maintenance note (players can skip this):** every game change gets a numbered entry in the unreleased section of `docs/移植同步清单.md`. The `<!--清单#N-->` markers in `preview.md` link to those entries. `python tools/build_tutorial.py` checks for omissions. At release time, move the preview into the release history and start a new preview.
:::

<!-- mryt233 改：0.4.3-beta，清单 #256～292。 -->
## Development Preview {{dev}} {#unreleased}

There is no new preview content yet. See the [Changelog · 0.4.3-beta](changelog.html#v043).

## 0.4.3-beta{{since:0.4.3-beta}} {#v043}

2026-12-20 · Minecraft 1.21.1 (Fabric / NeoForge) · Release Notes

{{icons:crab,crab_meat,cooked_crab,cooked_crab_meat,lotus_root_slice,tomato}}

- Added a reminder to the cutting page that half-cut ingredients from legacy saves drop once when the chunk first loads. <!--清单#296-->
- When taking food from the pot screen, advancements check only the food you just took and do not count new ingredients added by the reward. <!--清单#295-->
- When serving food with a bowl, the food is placed in your hand or inventory before triggering the serving and shrimp-cooking advancements. <!--清单#294-->
- If a hopper cannot fit it, cooked food stays in the pot and keeps its cooking progress, overcooking progress, and XP. <!--清单#293-->
- The guide uses the game's font. At GUI scale 3, Chinese characters have more even stroke weight; other screens are unchanged. <!--清单#292-->
- Long Hotpot Guide titles wrap at phrase breaks so question marks don't sit alone on a line. <!--清单#291-->
- Only the Simplified Chinese Hot Pot Guide has been updated so steps and amounts appear together, the chopping table header stays visible after turning a page, and the arrows at both ends of the bookmark bar are clearer. <!--清单#290-->

{{icons:iron_kitchen_knife}}

- Fixed the Iron Kitchen Knife blade facing the wrong way in first- and third-person views. The inventory icon and its planted position on the cutting board are unchanged. <!--清单#289-->

{{icons:orange,soybean,peeled_filefish,cooked_peeled_filefish,raw_crispy_pork,crispy_pork,boiled_crispy_pork}}

- Gave the Orange a single angled leaf and adjusted the inventory positions of Orange, Soybean, raw and cooked Peeled Filefish, and all three Crispy Pork items. <!--清单#288-->

- Using chopsticks to pick food up from a plate, put it back on the plate, or dip it in sauce on the table—or using a bowl to scoop sauce from the sauce station—plays a sound whenever it succeeds.<!--清单#287-->
- **Keeping Input in Multiplayer Settings**: When the host updates settings, the value you are typing for items shown per slot on prep racks is preserved. You can still edit incorrect input, and out-of-range values cannot be saved; confirming after clearing keeps the original value.<!--清单#286-->
- **Cutting Board Output Redelivery**: After cutting an ingredient, if the output fails to spawn on the ground, the game records the undelivered output and retries when this area loads again. Outputs that have already dropped on the ground or been picked up will not be redelivered, and the ingredient will not be refunded at the same time.<!--清单#285-->
- **Picking Food & Challenge Eating**: When picking food with chopsticks or eating cooked food in a minigame, that portion is removed from the pot before triggering advancement rewards. Even if the reward changes the ingredients in the pot at the same time, the same portion will not be taken twice, and newly added ingredients will not be overwritten.<!--清单#284-->
- **No local paths in write-failure notices**: When saving from the settings screen or a mode command fails, a concise message asks you to close any program using the config file and check that it is writable instead of exposing raw exceptions or full local paths; corrupted-file backups still show only the backup filename, and failed writes never overwrite a valid config.<!--清单#283-->
- **Highlight the first invalid setting on save**: When saving with invalid inputs, the bottom of the settings screen names the first setting that cannot be saved; fixing it moves on to the next one until all are valid and the notice disappears.<!--清单#282-->
- **Red-highlighted number fields stay editable**: After entering an invalid value, click directly on the red text to keep editing your input without reopening the screen or losing other unsaved changes.<!--清单#281-->
- **Full 10x crop growth checks**: Setting the crop growth multiplier to 10 now runs 10 growth attempts per random tick instead of 9, though a growth stage is still not guaranteed every attempt.<!--清单#280-->
- **Legacy half-cut boards return whole ingredients**: After upgrading, when a chunk containing a legacy cutting board loads, any partially cut ingredient drops once as a whole item above the board without adding leftover slices or reclaiming previously taken ones; the board and planted knife remain, standard item despawn rules apply, and new half-cut progress can be resumed normally.<!--清单#279-->
- **Knife slot moved right on JEI cutting pages**: Cutting pages now arrange left-to-right as "Input → Output → Knife", so knife tooltips no longer cover the output or count; on narrow screens with multiple candidate knives, the three slots pull closer together and cutting notes wrap across lines.<!--清单#278-->
- **No duplicate XP for re-simmering unchanged food**: Reheating an already-simmered item in its original form (including moving it to another pot or broth) no longer grants cooking XP again; first-time cooking and recipes that convert into a different item still award XP as before.<!--清单#277-->
- **Multi-cut recipes drop all slices on the final cut**: Ingredients requiring 3 cuts, such as potatoes and lotus root, now drop all slices at once on the final cut; you can retrieve the whole ingredient mid-way and restart from scratch when placed back; durability is still consumed per cut, while 1-cut recipes and rolling-pin pounding are unchanged.<!--清单#276-->
- **Pot menu last-serving XP**: Taking the last cooked serving from the pot screen via normal click or hotbar number key now accumulates pot XP and serving progress properly; re-simmering still grants no duplicate XP.<!--清单#275-->
- **Pot changes during overcook rewards**: If a reward callback removes the pot, clears broth, or puts out the fire, later slots stop advancing under the old heat, and synchronous recursion on the same pot is prevented.<!--清单#274-->
- **Reload & session isolation**: Reloading loot tables reads server-side drop settings; after backing up a corrupted config file you can keep saving on the same screen; seated players locate nearby pots from their actual seat position; leaving a challenge, dying, or disconnecting no longer snaps you back to stale session state.<!--清单#273-->
- **Kitchen container & stale-menu guards**: Bowls holding food are no longer treated as empty bowls; read-only output slots reject direct drink pouring; stoves no longer accept non-fuel via quick-merge; removing or replacing a pot invalidates open menus; challenge food that is actually eaten returns containers per its food component.<!--清单#272-->
- **Overcook ordering & cooked lookup**: Overcooking now writes the result slot and updates timers before firing advancement callbacks so reward edits are not overwritten; regular recipes, counts, and timings are unchanged.<!--清单#271-->
- **Broth rendering & overcook performance**: Multi-broth surfaces, idle simmer visuals, and overcook results stay unchanged while reducing temporary object allocations during rendering and server-side cooking.<!--清单#270-->
- Kitchen sound effects continue to use the pot sounds from 0.4.2, while keeping the dedicated sounds for pounding with a rolling pin and clinking glasses.<!--清单#269-->
- **Prep rack rules**: If a corrupted rule file is encountered during reload, the last valid placement rules remain active.<!--清单#268-->
- **Sauce station ingredients**: Ingredients from other mods registered under matching common tags such as onions can also restock chopped scallion, judged by tag rather than item name.<!--清单#267-->
- **Grass drop & XP config notes**: Run a loot-table reload after changing grass drops. Cooking XP is recorded when food finishes cooking and awarded when served. Only descriptions were updated; values remain unchanged.<!--清单#266-->
- **Per-pot cooking XP tracking**: Serving with an empty bowl no longer guarantees 1 XP per bowl. Whether you use a bowl, chopsticks, or your bare hands, the pot keeps fractional XP until it can drop a whole point.<!--清单#265-->

- **Cutting & chopstick targeting**: Cutting re-evaluates ingredients carrying special data, and old chopstick pickup positions are no longer reused after leaving the world.<!--清单#264-->
- **Settings & in-progress work**: Base cook time changes apply starting with the next serving, while Stone Mills, Wooden Vats, and active challenges keep their progress. Remote gameplay settings are read-only, and failed config reloads keep the previous valid values.<!--清单#263-->
- **Shrimp/crab fishing pool & simmering compatibility**: Fishing weights for shrimp, crab, and greenfin filefish apply on the next roll. Edible foods from other mods can simmer via matching recipes and be re-simmered to swap broths without granting extra XP.<!--清单#262-->
- All nine crops have refreshed visuals for seedlings, sprouting leaves, late growth stages, and wild plants. Tomatoes with yellow blossoms are not ripe yet—wait until the fruit turns red.<!--清单#261-->
- {{i:cooked_crab_meat}} has a brighter orange-red rim so it stands out clearly from raw crab meat.<!--清单#260-->
- Updated the mature appearance of all nine farmland crops; planting rules, yields, and inventory ingredient icons remain unchanged.<!--清单#259-->
- Added raw and cooked crab and crab meat, fishing, meat extraction, roasting, and hotpot simmering, plus compatibility with third-party raw whole crab and raw crab meat tags.<!--清单#258-->

- Single-slot soup bowls and plated dishes from Kaleidoscope Cookery sit flush on both tall and low hotpot tables with unchanged eating controls. Fixed cakes and other small decorations floating under certain renderers.<!--清单#256-->
- The main line synced the JEI compatibility fix for fish ball pounding recipe pages. Players on 1.20.1 should use the matching fix package instead of installing the 1.21.1 package.<!--清单#257-->

## 0.4.2-beta{{since:0.4.2-beta}} {#v042}

{{icons:chili_pepper,orange,soybean,lotus_root_slice,cooked_lotus_root_slice,tomato,crushed_peanuts,minced_zhe_er_gen,filefish,cooked_filefish,peeled_filefish,cooked_peeled_filefish}}

- Chili Pepper, Orange, Soybean, Lotus Root Slice, and Cooked Lotus Root Slice have been redrawn as three-dimensional pixel-art icons that better match vanilla Minecraft (item IDs, recipes, stats, and interactions are unchanged). <!--清单#228-->
- Meatballs (plain and cilantro) and raw/cooked shrimp paste now unify around 2D inventory icons and 3D in-world balls: matching items in pots, plates/bowls, chopsticks, prep racks, cutting boards, and Stone Mills display as small spheres. Recipes and controls are unchanged. <!--清单#229-->
- Both reload commands refresh prep rack rules; switching shelf capacity policy in Config grays out whichever numeric setting is currently inactive. <!--清单#230-->
- Butcher's Delight Reborn cleavers can slice on the hotpot cutting board or hang on the two-hook rack; raw meats from its standalone food add-on can simmer or be sliced on the board without requiring any companion mod. <!--清单#231-->
- TofuCraftReload's Tofu Rice and Apple Soymilk gain alternative recipes using this mod's ingredients, and crafting Apple Soymilk returns the empty bucket. <!--清单#232-->
- Common beef, pork, and mutton cuts from Butchery can be sliced into minced meat on the hotpot cutting board; its cleavers and skinning knives can slice and hang on racks (not planted in the board knife slot). <!--清单#233-->
- Nutritious bottled/cupped drinks and Soymilk Buckets resolve nutrition using vanilla eating mechanics; sipping bottled drinks also triggers matching advancements without changing sip counts or container returns. <!--清单#234-->
- Admins can run `/orientshotpot reload config` to refresh and sync only this mod's config and loaded rhythm tracks; full `/orientshotpot reload` behavior is unchanged. <!--清单#235-->
- Tidied optional compatibility tags for Butcher's Delight and Butchery so regenerating data never misses existing ingredients or knives. Gameplay is unchanged. <!--清单#236-->
- Dedicated sound effects are kept only for rolling pin pounding and glass cup toasting; picking/placing food with chopsticks and ladling/dipping sauces are silent, other actions use vanilla sounds, and simmering and Stone Mill pushing stay unchanged. <!--清单#237-->
- Existing sauce stations upgrade into double-door porcelain stepped cabinets, joined by a newly craftable Open Sauce Station. Both styles come in 12 materials without needing to recraft old stations; open stations align three slate tiers flush with the outer legs, both styles preserve vanilla vertical plank/bar grain, and mining either block half emits one burst of regular particles. <!--清单#238-->
- Both sauce station styles include 18 storage slots, and Open Sauce Stations display the first four non-empty slots on their shelves: large 3D blocks/items appear singly, meatballs and shrimp paste sit side-by-side, and thin items lie flat in staggered stacks. <!--清单#239-->
- Both short and tall stoves can now be manually put out or relit in the firebox screen: lit, dim, and slashed flame icons indicate active burning, automatic standby, and manual extinguishment. Unused fuel stays in the slot and relighting no longer plays a loud ignition boom. <!--清单#240-->
- Two players clicking the stove flame toggle at the same time will not accidentally flip the fire back on. Placing raw food in a dry compartment while another has broth drains no fuel; when the whole pot has no broth, remaining embers burn out naturally without drawing more fuel. Long-burning flames and ember bars update properly in multiplayer. <!--清单#241-->
- If a datapack reload changes a wooden vat recipe so loaded ingredients no longer match, processing pauses and keeps both ingredients and liquid until you adjust them or restore a matching recipe. <!--清单#242-->
- Stacking benches follows vanilla top-slot placement permissions without consuming a bench when denied; fixed soup-serving counts for abnormal cooked food stacks. <!--清单#243-->
- Plate selection outlines and hitboxes update immediately when the supporting table height changes; prep rack placement/retrieval works as before without displayed items expanding entity collision. Unrecognized tableware in legacy saves stays preserved separately without affecting other items in the same block. <!--清单#244-->
- Cleaned up duplicate rendering on hanging rack hardware seams, glass cup bottoms, and pot dividers, and adjusted rim texture proportions along the sides of copper and iron pots. Both sauce station styles cull hidden inner faces while keeping bowl positions, hitboxes, and interactions unchanged. <!--清单#245-->
- Open Sauce Stations refresh their shelf display models after a resource reload; fixed shading on benches and tabletop chopsticks, and lit upper tall stoves, mill pouring streams, and top sauce station bowls from their actual world positions. Fixed vertical mill pouring stream noise and switched ordinary 2D items to matte specular maps. Textures and gameplay are unchanged. <!--清单#246-->
- Reduced redundant network syncing for wooden vats and Open Sauce Stations, and cut temporary per-frame rendering allocations for hotpots, spice surfaces, and cutting boards. Recipes, stats, looks, and controls are unchanged. <!--清单#247-->
- Nine wild crops spawn sparsely by biome with a new `0–4` Wild Crop Density setting (`1` by default; `0` disables natural spawning), leaving orange trees and the default 2% grass-drop fallback in Full Mode unchanged. <!--清单#248-->
- Long labels on the restock and lower storage buttons in the Sauce Station overview now fit without scrolling. Button positions and controls are unchanged. <!--清单#249-->
- Faster JEI and REI hotpot recipe registration without changing the entries or their order. <!--清单#250-->
- Shared tags let you cut raw shrimp and pound peeled shrimp. Eligible raw fish from other mods can be pounded into fish balls; cooked fish, pufferfish, and tropical fish are excluded. <!--清单#251-->
- Long titles and subtitles in the Sauce Station overview scale to fit; short text keeps its size and position. <!--清单#252-->
- When a modpack adds custom furnace recipes, recipe viewers no longer run furnace matching on non-food items, and cooking recipes with empty ingredients no longer break index building. <!--清单#253-->
- Greenfin Filefish can be caught by fishing or bought from Expert/Master fishermen; whole fish can be roasted, simmered, or sliced once to head and peel them. Only Peeled Filefish simmered in Spicy Red Broth trigger Red Broth Pairing, and both raw fish can be pounded into fish balls. <!--清单#254-->
- Tomato, Crushed Peanuts, and Minced Houttuynia use refreshed finalized pixel-art icons with updated matte LabPBR shader maps (recipes and gameplay are unchanged). <!--清单#255-->

## 0.4.1-beta{{since:0.4.1-beta}} {#v041}

{{icons:raw_crispy_pork,crispy_pork,boiled_crispy_pork,wide_noodles,cooked_wide_noodles,sesame_paste,sweet_potato_skin,cooked_sweet_potato_skin}} <!--清单#227-->

- All six soup bowl icons (Clear, Rich Stock, Mushroom, Spicy Red, Tomato, and Three Delicacies) are shifted up 3 px inside their guide icon frames; in-hand and placed positions in-game are unchanged. <!--清单#226-->
- Tomato and Three Delicacies Hotpot Bases keep their silhouette, three-sided volume, and garnish flecks with clearer icon shading; pot broth surfaces are unchanged. <!--清单#225-->
- Unripe fruiting orange leaves brighten only the fruit's transition tones and slightly darken adjacent leaf pixels without altering leaf gaps or canopy shape. <!--清单#224-->
- Sneak and right-click the cutting board's upper-right wooden edge (your right-hand rear side) holding this mod's Iron Kitchen Knife to plant one knife beside ingredients. With both hands empty, sneak and right-click the handle (or anywhere on the board when empty of food) to retrieve the exact knife. Plain knife slicing and empty-hand food pickup stay unchanged, and storing or taking the knife preserves cutting and pounding progress. <!--清单#223-->

- Soybean and garlic paste icons are shifted up 1 px (centered); the guide shows actual model renders for low/tall tables and the empty vat. <!--清单#222-->
- Scalding happens only when actually taking cooked food bare-handed from a heated broth compartment (1 damage and a shared 20-tick cooldown by default). Simple Mode and disabling penalties prevent scalds; wearing a cloth apron or using chopsticks avoids them too. Only actually losing health unlocks Too Hot to Handle. <!--清单#221-->
- Ordinary cubes display side-by-side in pairs or up to 2×2; setting the local display budget to 1 still shows only one. Hooks, unknown models, and explicit single-item rules stay single. <!--清单#220-->
- Auto-overflow on full slots is enabled by default; turning it off places strictly into the targeted slot and keeps the item in hand if it cannot fit. <!--清单#219-->
- Shelves follow Data Pack Rules by default, or a Server Override target of 1–64 per slot (default 12), never exceeding the item's stack limit. Hooks keep their hanging rules; lowering capacity never deletes existing items. <!--清单#218-->
- Plant protein drink removes nausea and grants no timed buff; it no longer shows settings for invalid duration or level controls. <!--清单#217-->
- Long cook times are no longer capped at 1,000 ticks, and accumulated cooking progress is preserved when heat changes. <!--清单#216-->
- Custom fuels burn for their configured duration; shortening burn time no longer downgrades coal-tier heat to wood-tier. <!--清单#215-->
- Disabling table and rack material swaps prevents installing new materials while preserving existing ones, and removable materials can still be taken back by sneaking empty-handed. <!--清单#214-->
- When the host saves balance settings, LAN guests receive the update; particles and display limits stay local. <!--清单#213-->
- Desktop prep rack lighting no longer reads the table beneath it; selection outline and collision still hug the tabletop height. <!--清单#212-->
- Rack and Tavern tap interactions respect NeoForge block and item use denials. <!--清单#211-->
- Packing a standalone pot delivers the packed pot item and triggers the Pot to Go advancement only after the block is successfully removed from the world. <!--清单#210-->
- When an admin disables minigames, active games end without consuming food or scoring/paying out, and each player receives the end notice only once. <!--清单#209-->
- Each invitation can be answered only once, and stale invites or leaving an old room will not affect a new game. <!--清单#208-->
- Minigames only allow actions from online players who are still in the same dimension, within reach of the pot, and permitted to interact with it. <!--清单#207-->
- Retired plain water in old wooden vats no longer blocks soymilk buckets or the Stone Mill; existing soymilk, press lids, finished tofu, and unknown extra data are preserved. <!--清单#206-->
- Upgrading legacy preset tables preserves stack counts, custom names, and other components before writing the non-removable legacy material. <!--清单#205-->
- After leaving a singleplayer world, adjusting particles from the title screen no longer resets broth speeds or worldgen settings to defaults. <!--清单#204-->
- An invalid dipping sauce turns into an empty bowl only in its actual inventory slot, without overwriting a hotbar slot when held in the offhand. <!--清单#203-->

## 0.4.0-beta{{since:0.4.0-beta}} {#v040}

Packaged on 2026-11-29 (checklist `#186–#202`). **Simultaneous 10-JAR support across 5 Minecraft version lines: 1.21.1 (Fabric, NeoForge), 1.20.1 (Fabric, Forge), 26.1.x (Fabric 26.1–26.1.2 / NeoForge 26.1.2), 26.2 (Fabric, NeoForge), and 26.3 (Fabric, NeoForge)** — every JAR bundles `orient_framework 0.2.2`. This release officially enters **beta**, freezing existing registry IDs, data components, and datapack path contracts; selected versions of Farmer's Delight and Kaleidoscope Cookery / Tavern have passed real three-mod playtests on both sides on 1.21.1 and 1.20.1, 26.x passed base-mod and vanilla stand-in checks, and common tags plus Create / Diet / Tough As Nails are zero-hard-dependency optional integrations.

### Prep rack alignment, even shelves, and two-hook rework

- **Desktop prep rack flush tabletop alignment & collision fix**: {{i:desktop_prep_rack}} frame, displayed items, selection outline, and entity collision now sink or rise together with low and tall hotpot tables, fixing floating/sinking offsets under Sodium 0.8.13 and 26.x Fabric chunk rendering (see [Tables, Prep Racks & Seating](tables.html#prep_racks)).<!--清单#186-->
- **Hanging prep rack reworked to two hooks & lossless save migration**: {{i:hanging_prep_rack}} now uses **2 left/right iron hooks** in both wall and ceiling mounts, hanging items naturally flush along opaque texture edges (aprons facing forward; knives and rolling pins hanging by their handles); loading older worlds fills empty hooks first as full stacks and drops overflow safely below the rack, preserving names, durability, enchantments, and custom components without duplicate drops.<!--清单#187-->
- **Floor rack even shelf spacing & consistent cross-shelf item scale**: {{i:multi_tier_prep_rack}} three shelves are now evenly spaced (`5.5 px` gap) and desktop rack front/back rows have equal clearance; identical items at the same count keep the same visual scale across every shelf, reducing rendered copies when needed to preserve scale without altering actual storage.<!--清单#188-->

### Common ingredient tags, mislabeling guard, and wild plant toggles

- **Two-way common item tags & modpack aliases**: native ingredients and the Iron Kitchen Knife expose standard common tags (`#c:*` / parallel `#forge:*` on 1.20.1) while aggregate tags recognize equivalent tomatoes, true chilies, scallions/onions, cilantro, garlic, soybeans, peanuts, leafy greens, oranges, cold tofu, lotus root, raw shrimp, and knives from other mods; cold vs hot tofu and soymilk vs milk stay strictly separated without blindly matching generic seed tags (see [Ingredients & Cutting](ingredients.html#l1-ingredients), [Dipping Sauces](sauce.html#l1-refill)).<!--清单#189--><!--清单#190--><!--清单#198-->
- **Bell pepper & black pepper mislabeling guard**: red broth spice adjustment, cutting board slicing, and stone mill grinding share strict chili validation to reject mislabeled bell peppers and black pepper; the vanilla stonecutter recipe for chopped millet chili still accepts only this mod's chili pepper.<!--清单#199-->
- **Wild plant natural generation toggles**: added the `worldgen` server config group (master switch plus 9 per-crop wild plant toggles, all enabled by default); running `/orientshotpot reload` applies immediately to newly generated chunks without affecting existing chunks, farmland crops, orange trees, or grass drops (see [Frequently Asked Questions](faq.html#config)).<!--清单#191-->

### Farmer's Delight, Kaleidoscope, and optional ecosystem integrations (zero hard dependencies)

- **Two-way heat sources, on-demand empty stove ignition & cooking pot tray**: lit Farmer's Delight and Kaleidoscope Cookery stoves heat standalone hotpots; empty short/tall hotpot stoves fueled with coal or wood ignite on demand when compatible external cookware sits on top (idle simmering drains no pre-consumed fuel, and removing fuel or cookware extinguishes the flame), while Farmer's Delight Cooking Pots automatically render their original support tray on both stoves without shifting when unlit (see [Stoves & Hotpots](hotpot.html#compat-heat)).<!--清单#192--><!--清单#197-->
- **Four-way knife cutting, Kaleidoscope cutting-board stages & tomato sauce / bone broth direct pour**: Farmer's Delight and Kaleidoscope Cookery knives cut on this mod's board and hang on the two-hook rack, while the Iron Kitchen Knife slices 10 signature hotpot ingredients on their boards alongside 22 staged Kaleidoscope board models from raw ingredient to result; right-clicking an empty hotpot with Farmer's Delight tomato sauce or bone broth pours Tomato Broth / Rich Stock directly and returns the empty bowl, while raw tomatoes still craft hotpot base and simmer (see [Ingredients & Cutting](ingredients.html#compat-cut)).<!--清单#193--><!--清单#195--><!--清单#196-->
- **Kaleidoscope Tavern tap drawing from drink cauldrons**: with a tap's back attached to a drink-filled cauldron, right-clicking the tap with an empty glass cup, vanilla glass bottle, or matching empty bottle draws a drink 1-for-1 without reducing remaining sips; scooping directly from the cauldron still consumes servings, and breaking it drops an empty cauldron (see [Tableware & Drinks](tableware.html#compat-tap)).<!--清单#194-->
- **Optional Create, Diet & Tough As Nails compatibility**: standalone hotpots can be heated by burning Create Blaze Burners (`fading / kindled / seething`); edible items populate Diet's five nutrition tags; drinks populate Tough As Nails' three-tier optional hydration tags (zero impact when absent).<!--清单#200--><!--清单#201--><!--清单#202-->

## 0.3.2-alpha{{since:0.3.2-alpha}} {#v032}

Packaged on 2026-11-26 (checklist `#184–#185`). **Simultaneous 10-JAR release across 5 Minecraft version lines: 1.21.1 (Fabric, NeoForge), 1.20.1 (Fabric, Forge), 26.1.x (Fabric 26.1–26.1.2 / NeoForge 26.1.2), 26.2 (Fabric, NeoForge), and 26.3 (Fabric, NeoForge)** — every JAR bundles `orient_framework 0.2.2`. Seamlessly compatible with `0.3.1-alpha` and earlier saves, keeping existing prep rack slot keys (`Slot0..Slot5`) intact; because this update adds an S2C sync channel for prep rack rules, clients and servers must both run `0.3.2-alpha`.

- **Universal prep rack placement, per-item shelf stacking & 3-layer data separation**: floor racks (6 slots), desktop racks (4 slots), and wall/ceiling hanging racks (4 slots) now accept **any non-empty item**; normal right-click places 1 item and empty-hand right-click takes 1 item, automatically stacking when the item and data match. Ingredients pack tightly front-to-back (default 16 on floor, 12 on desktop), plates/bowls pile upward, bottles stand upright side-by-side, hanging kitchenware and cloth aprons dangle from hooks, and other items scale down to display upright as single items. Rules are controlled across three layers: `data/<namespace>/prep_rack_rules/*.json` datapacks (supporting `/reload` hot-reload and S2C sync, preserving existing items when limits decrease), `rack.rack_default_max_stack` / `rack.rack_max_visual_items` config options (defaults 12 / 8, max 64 / 16), and `HotPotHooks.registerRackRule` (see [Tables, Prep Racks & Seating](tables.html#prep_racks)).<!--清单#184-->
- **Prep rack main/off-hand & sneak interaction routing, flush ceiling hooks & compatibility hardening**: empty main-hand right-click takes an item without interference from an off-hand shield or torch, passing off-hand actions through when the rack is empty; sneaking swaps material only with an eligible solid block, places torches, lanterns, or another prep rack normally against the rack when held, and removes custom material only when both hands are empty; ceiling-hung items align by their visible silhouette to the bottom of the hook. Also fixed the **1.20.1 Jade 11.x plugin registration linkage error** and added Jade slot item-count and capacity tooltips across all five version lines, hardened rack breaking to clear slots before dropping items against re-entrancy, made the sprite bounds LRU cache re-entrancy-safe, and guarded Forge/NeoForge `ModelData` against nulls.<!--清单#185-->

## 0.3.1-alpha{{since:0.3.1-alpha}} {#v031}

Packaged on 2026-11-22 (checklist `#160–#183`). **Simultaneous 10-JAR release across 5 Minecraft version lines: 1.21.1 (Fabric, NeoForge), 1.20.1 (Fabric, Forge), 26.1.x (Fabric 26.1–26.1.2 / NeoForge 26.1.2), 26.2 (Fabric, NeoForge), and 26.3 (Fabric, NeoForge)** — every JAR bundles `orient_framework 0.2.2`. World chunks and player inventories seamlessly migrate the 40 legacy preset tables into universal hotpot tables, and deprecated dry-goods config keys clean up silently with zero warnings; because this update adds mode sync, datapack track sync, and full string IDs, clients and servers must both run `0.3.1-alpha`.

### Gameplay modes, new ingredients & orchard crops

- **One-click Simple / Full Mode preset & Custom Toggles**: added a top-level "Full Mode / Simple Mode" bar and collapsible "▸/▾ Custom Toggles" with 6 independent switches (Detailed Tofu Processing, Cold-Pot & Spice Penalties, Crops Replace Grass Drops, Real-Time Minigames, Prep Rack Material Swap, Collapse Secondary Guide Notes), `/orientshotpot mode [full|simple]`, and real-time S2C sync; recipes branch conditionally while all items remain registered without world corruption, and the in-game guidebook displays the current mode badge and folds blocks dynamically (see [FAQ](faq.html#config)).<!--清单#161-->
- **Chicken feet & boneless chicken feet**: adult chickens can drop {{i:chicken_feet}}Raw Chicken Feet (cooked when killed by fire), sliceable on a cutting board or stonecutter into {{i:boneless_chicken_feet}}Raw Boneless Chicken Feet, featuring reworked golden-yellow 4-toed visuals, pot/furnace cooking, and configurable drop rates (see [Ingredients & Cutting](ingredients.html#chicken_feet)).<!--清单#162-->
- **Standalone Orange Trees & pure vanilla Oak restoration**: added {{i:orange_log}}Orange Log, Stripped Log, Wood, 4-stage {{i:orange_leaves}}, and {{i:orange_sapling}} naturally generating in Forests/Orchards while vanilla Oak and Dark Oak leaves completely stop dropping oranges; trees adopt a compact `1` exposed trunk + `3×3×2` main crown (`+1` optional top leaf) reachable from the ground, azalea-style high-transparency {{i:orange_leaves}}orange leaves switching cleanly with Fast / Fancy graphics, gentle pass-through slowdown reduced to **1/5** of cobweb drag, and shader {{i:orange_sapling}}sapling & leaf wind waving (see [Ingredients & Cutting](ingredients.html#crops_trees)).<!--清单#163--><!--清单#180--><!--清单#181-->
- **All 9 farmland crops & wild clusters implemented and harmonized to vanilla moss/olive palettes**: {{i:scallion}}, {{i:cilantro}}, {{i:soybean}}, {{i:garlic}}, {{i:tomato}}, {{i:chili_pepper}}, {{i:peanut}}, {{i:greens}}, and {{i:zhe_er_gen}} plant directly on farmland (8 stages dropping `2–4`, bonemeal supported) and spawn wild {{i:wild_scallion}} etc. in matching biomes with vanilla small-flower tags; all crops, wild plants, and {{i:orange_sapling}} were recolored for vanilla cohesion with clearer `stage 2 → stage 3` silhouettes, `loot.garnish.*` defaults down to 2% fallback (restored in Simple Mode), and Config gains a "Crops & Fruit Trees" group (see [Ingredients & Cutting](ingredients.html#crops_trees)).<!--清单#164--><!--清单#182-->

### Traditional tofu processing (Stone Mill & Open Wooden Vat)

- **Stone Mill ({{i:stone_mill}}) cobblestone rework, 1.5-block stand & auto-pour**: rebuilt using vanilla cobblestone, chamfered pixel-aligned upper stone, fixed shader top/side brightness parity, and a ~`1.5`-block wooden stand placing the spout flush with {{i:wooden_vat}}'s rim; loading `2×`{{i:soybean}} + water and turning 4 times yields {{i:soymilk_bucket}} (restyled vanilla iron bucket), automatically pouring directly over the rim into an adjacent empty wooden vat (standalone mills retain broth in the trough for bucket pickup, and emptying an adjacent vat triggers auto-pour); also dry-grinds crushed peanuts, chopped millet chili, and garlic paste, fixing final-turn disconnect packet errors (see [Ingredients & Cutting](ingredients.html#tofu)).<!--清单#165--><!--清单#176--><!--清单#177--><!--清单#179-->
- **Open Wooden Vat ({{i:wooden_vat}}) & 3D Wooden Press Lid tofu pressing**: focuses solely on coagulating {{i:soymilk_bucket}} + {{i:brine_bottle}} under a chamfered 3D {{i:wooden_press_lid}} whose handle and liquid surface descend smoothly together without clipping into `2×`{{i:cold_tofu}}; removed dry-goods soaking (dried kelp, tofu skin, wide noodles, and sweet potato skin enter the hotpot directly), Simple Mode restores crafting-grid tofu, and legacy `soaked_*` / `dry_goods_soaking` config keys prune silently on load (see [Ingredients & Cutting](ingredients.html#tofu)).<!--清单#166--><!--清单#178--><!--清单#183-->

### Universal swappable tables, three prep racks & minigames

- **Hotpot Tables 40→2 consolidation, per-part swapping & lossless migration**: consolidated 40 legacy tables into {{i:hotpot_table}} and {{i:tall_hotpot_table}} (uniformly non-flammable) supporting lossless 1-in-1-out per-part swapping with any solid block (sneak + empty hand ejects), sealed 3×3/corner masonry, material-matched breaking particles and Sodium/Iris compatibility, plus automatic world/inventory migration (see [Tables, Prep Racks & Seating](tables.html)).<!--清单#167--><!--清单#171--><!--清单#176-->
- **3 GUI-less material-swappable prep racks ({{i:multi_tier_prep_rack}} / {{i:desktop_prep_rack}} / {{i:hanging_prep_rack}})**: floor rack (6 slots), desktop rack (4 slots matching low/tall tabletop heights), and auto wall/ceiling hanging rack (4 hooks for kitchenware and all 3 cloth aprons), with slot-targeted click placement/pickup, material swapping, and Jade support (see [Tables, Prep Racks & Seating](tables.html#prep_racks)).<!--清单#168-->
- **Real-time minigames: Speed Eating & 4-Track Rhythm Battle**: launch from the hotpot screen "Eat Challenge" button or `[G]` key for solo runs or `15s` tablemate duels (devouring cooked pot food or switching to Virtual Practice Platter), featuring server-side `max_cps` anti-macro limits, `D/F/J/K` 4-track falling notes with datapack `hotpot_tracks/*.json` hot-reloading (3 built-in tracks), advancements ("Hotpot Speed Eater", "Rhythm of the Broth", "Grand Table Feast"), and 10 `minigame` settings (see [Stoves & Hotpots](hotpot.html#minigames)).<!--清单#169-->

### LabPBR shader maps, recipe viewer & visual polish fixes

- **`LabPBR 1.3` shader maps for hard surfaces & tableware (`74` base texture sets)**: added `_n` normal and `_s` specular/metallic/SSS/emission maps for copper/iron pots, stoves, stone mill, wooden vat, table/rack materials, broths, drinks, porcelain/glass vessels, cleavers, and sauces while omitting flat food items for compact VRAM/size (see [FAQ](faq.html)).<!--清单#170-->
- **REI 16, Sodium/Iris & stove/plate polish fixes**: aligned Fabric & NeoForge **REI 16** `compatApi` signatures for all 5 recipe categories and Sauce Station exclusion zones; improved tall-stove brick fallback targeting, sauce station batched rendering, Creative subtab dodging (incl. Axiom), stove uniform outer brick shading matching vanilla bricks, pot-height break particles & dropped items, tall-stove upper hitbox sync, steady non-drifting pot/broth boiling phase, and z-fighting-free plate/bowl food layering (see [Stoves & Hotpots](hotpot.html), [Tableware & Drinks](tableware.html#plate)).<!--清单#160--><!--清单#172--><!--清单#173--><!--清单#174--><!--清单#175--><!--清单#183-->

## 0.3.0-alpha{{since:0.3.0-alpha}} {#v030}

Packaged on 2026-11-13 (`r146–r148`, checklist #133–#159). **Simultaneous 8-JAR release for Minecraft 1.21.1 (Fabric, NeoForge), 1.20.1 (Fabric, Forge), 26.1.x (Fabric 26.1–26.1.2, NeoForge 26.1.2), and 26.2 (Fabric, NeoForge)**—every jar bundles `orient_framework 0.2.0`. Automatically upgrades `0.2.2-alpha` saves and configs; because multiplayer sync packets now carry full ID lists, both client and server must run `0.3.0-alpha`.

<!-- mryt233 改（2026-11-13，r148 第四批 4I～4K-2） -->
- **Pot warmth, cold-pot nausea, and cheers values in config**: Added 3 groups (13 keys, including the "blocks" distance unit) in the **Advanced** settings tab; setting `warmth.duration` or `cheers.*_duration` to `0` skips that effect, and `/orientshotpot reload` applies immediately (see [Configurable values](faq.html#config)).<!--清单#156-->
- **Spicy broth level mechanics in config**: Added the "Spicy Broth" group (10 keys) in the **Advanced** settings tab covering duration steps, upgrade threshold, Fire Resistance start level/multiplier, Hunger bonus, and mouth-flame duration/level; defaults keep original behavior unchanged.<!--清单#157-->
- **Loot drop chances and fishing weight in config (separate `tomato` key)**: Added the "Loot Drop Chances" group (14 keys: 9 grass-drop garnishes with an independent `tomato` key, lily-pad lotus root, mushroom enoki, cow beef loin + looting bonus, and shrimp fishing weight); run `/reload` (or restart) after changes to rebuild loot pools.<!--清单#158-->
<!-- mryt233 改（2026-11-13，r148 第四批 4D～4H） -->
- **0.3.0 open registration (custom broths and seasonings via data packs / add-ons)**: Supports adding or overriding broths and seasonings via data packs (`recipe/soup/` and `recipe/seasoning/`, hot-reloaded with `/reload` and synced to multiplayer clients, with explicit config values taking priority) and Java add-on mods; broths without a dedicated bowl fill the generic {{i:soup_bowl}}`soup_bowl`, pure JSON packs tint the clear-broth base, and removing packs later preserves saved IDs as unknown placeholders (see [Adding broths and seasonings via data packs / add-on mods](faq.html#custom_soup_sauce)).<!--清单#154-->
- **Sample add-on, docs & viewer wrap-up (no in-game changes)**: Added the runnable multi-loader sample add-on project and dependency/renderer documentation, plus the {{i:soup_bowl}} guide icon and all 15 built-in sauces in the 3D viewer.<!--清单#159-->
- **Internal cleanup (no visible change)**: Broth and seasoning saves now store full IDs, migrating legacy saves seamlessly and keeping unknown extension IDs intact (client and server versions must match).<!--清单#153-->
- **Internal cleanup (no visible change)**: Tabletop objects were refactored onto unified open interfaces (`TableItem` / `TableBlock`) and renderer callbacks (`TableBlockRenderers`), keeping gameplay, visuals, and save formats unchanged.<!--清单#155-->

<!-- mryt233 改（2026-11-10，r146 优化第一批）。 -->
- **Food already in the pot follows new cooking times after a reload**: After changing a cooking time and running `/orientshotpot reload` (or changing a cooking recipe in a data pack and running `/reload`), ingredients already in the pot **keep their cooking progress** and the remaining time is recalculated from the new value.<!--清单#142-->
- **Settings save failures are reported honestly**: If the config file cannot be written, the screen **stays open** and says why (the changes only apply to this session, or were not applied). If the original config file is broken, it is first backed up as `orients_hotpot_chronicles.json.broken-<time>` and the backup name is shown.<!--清单#143-->
- **Same-named ingredients from other mods no longer use this mod's cooking times**: `cooking.items.<item>` in the config only applies to this mod's own ingredients; vanilla and other mods' ingredients cook by their own recipes. The config format is unchanged.<!--清单#144-->
- **Add-on eating hooks also fire in the pot screen**: Eating cooked food with chopsticks inside the pot screen now notifies add-on mods just like eating with held chopsticks; if an add-on cancels the bite, the food stays in the pot.<!--清单#145-->
- **NeoForge mod description corrected**: The mod list no longer says the client is still being ported, and the issue link now points to the project's Issues page.<!--清单#146-->
- **The old hotpot table ID is no longer converted (very early Fabric worlds only)**: The Fabric build no longer converts the earliest `hotpot_table` into the oak hotpot table, matching NeoForge; current hotpot tables are unaffected.<!--清单#147-->
<!-- mryt233 改（2026-11-11，r147 第三批 3E）。 -->
- **Modpacks can change pot cooking and rolling-pin pounding with data packs**: Pot-only cooking (kelp, whole tofu, crispy pork, houttuynia root slices) and rolling-pin pounding (meatballs, fish balls, minced garlic, shrimp paste, crushed peanuts, minced houttuynia) are now data-pack recipes of type `orients_hotpot_chronicles:pot_boiling` and `orients_hotpot_chronicles:pounding`; they can be added, changed or removed and take effect after `/reload`. Items added to the item tag `orients_hotpot_chronicles:not_pot_ingredient` can no longer go into the pot. Default gameplay is unchanged, and cooking times for this mod's own ingredients still follow the config.<!--清单#148-->
- **Recipe viewer cooking list completed and corrected**: The JEI / REI cooking list now includes the previously missing kelp, raw ham sausage, ham sausage slices, and vanilla raw meat, raw fish, potatoes and chorus fruit that can go straight into the pot; whole tofu now shows the actual 1 piece when overcooked, and re-boiling crispy pork shows the actual 0.15 XP. Only the display was corrected; actual cooking is unchanged.<!--清单#149-->
<!-- mryt233 改（2026-11-11，r147 第三批 3G）。 -->
- **Internal cleanup (no visible change)**: Right-click results and block save/load code now go through a small version-adapter module, making future ports to other Minecraft versions easier; gameplay and the save format are unchanged.<!--清单#150-->
<!-- mryt233 改（2026-11-11，r147 第三批 3H 前半）。 -->
- **Internal cleanup (no visible change)**: The guide book and settings screens were split into smaller parts by responsibility, and shared UI widgets plus one rendering lookup were merged into common helpers. Visuals, gameplay, config files and saves are unchanged.<!--清单#152-->
- **Internal cleanup (no visible change)**: The hot pot block entity was split into smaller parts by responsibility, and the embedded framework was bumped to 0.2.0 with unused legacy interfaces removed. Gameplay and the save format are unchanged.<!--清单#151-->
<!-- mryt233 改：r146d。 -->
- **Bottle placement sounds**: full and partly drunk bottles play a bottle placement sound together with a gentle liquid sound. Orient Cola uses a clearer glass sound; empty bottles only play the bottle sound. This applies to both empty and occupied table surfaces.<!--清单#137-->
- **Author's Pick fixed**: only plant protein drink unlocks this advancement, whether you take a sip from a bottle or drink a cup. Orange drink, Orient Cola, water and milk do not count.<!--清单#138-->
<!-- mryt233 改：r146e。 -->
- **Chopsticks tabletop placement and bowl-resting polish**: straight, parallel two-tone bamboo sticks with tips resting across a white porcelain saddle rest and ends resting on the table; four directions on the tabletop follow the player, clicking nearby finds an empty spot. Click any rim of a bowl or plate to rest them aligned to 22.5°; chopsticks holding food rest with the food when clicked on the rim, while clicking the center still places the food or dips into sauce.<!--清单#139-->
<!-- mryt233 改（r146f） -->
- **Single-column paginated sauce station list**: the panel is narrowed and names and effects wrap across lines; turn pages with bottom arrows or the scroll wheel, page numbers are remembered during the current session, and JEI / REI avoid this area automatically.<!--清单#140-->

<!-- mryt233 改，2026-11-13：0.3.0-alpha 已收口，保留分段提示。 -->
<!-- mryt233 改，2026-11-09：r146b/r146g 布围裙三款与垂至膝上穿戴模型。 -->
- **Three cloth apron styles & redesigned worn model**: linen / blue print / brown trim, all with the same effect; recolor any style with a dye in a crafting grid while keeping durability, enchantments and custom names; the redesigned apron fits close to the chest and hangs to just above the knees, swinging smoothly with the stepping leg and resting flat when seated. ([Tableware & Drinks](tableware.html#apron_styles))<!--清单#136--><!--清单#141-->
<!-- mryt233 改，2026-11-09：r146a 三项（菜刀朝向、设置界面、芝麻酱蚝油上桌）。 -->
- **Fixed the iron kitchen knife orientation**: handle at lower left, tip at upper right and edge facing lower right are now painted into the texture, so inventory / held / guide / web / viewer all match and the model no longer flips; regenerating the texture cannot flip it back. ([Ingredients & Food Preparation](ingredients.html#board))<!--清单#133-->
- **Settings screen split into Common / Advanced**: Common holds the particle slider and the few values players change most; everything else is grouped into collapsible sections. Each row has [- value unit +], Shift steps by 10, clicking the value lets you type (invalid input turns red), a per-row reset appears only when changed, Reset All asks for confirmation, and hovering shows a plain-language hint. ([Frequently Asked Questions](faq.html#config))<!--清单#134-->
- **Sesame paste and oyster sauce can be placed on the table (decoration only)**: Shift + right-click a table top to place it, right-click empty-handed to take it back, and mining takes only that bottle; a bottle on the table cannot be dipped into or season food — to add this seasoning, use the sauce station as before. ([Dipping Sauces](sauce.html#bottle))<!--清单#135-->

<!-- mryt233 改，2026-11-08：0.2.2-alpha 正式版发布记录（r134～r145，清单 #103～#131）。 -->
## 0.2.2-alpha{{since:0.2.2-alpha}} {#v022}

Released on 2026-11-08. **Simultaneous multi-version release for Minecraft 1.21.1 (Fabric, NeoForge), 1.20.1 (Fabric, Forge), 26.1.x (Fabric, NeoForge), and 26.2 (Fabric, NeoForge).** Every jar bundles the required `orient_framework` library—just drop the jar into `mods`. Legacy `tofu` config keys migrate automatically to `cold_tofu` and `hot_tofu`.

### New ingredients, seasonings, and cloth apron

{{icons:raw_crispy_pork,crispy_pork,boiled_crispy_pork,dried_tofu,tofu_skin,wide_noodles,sweet_potato_skin,enoki_mushroom,greens,lotus_root_slice,squid_roll,egg_fried_rice,chili_pepper,zhe_er_gen,cloth_apron}}

- **Crispy Pork** (Minced Pork + wheat + egg → {{i:raw_crispy_pork}} → {{i:crispy_pork}} → simmer again for {{i:boiled_crispy_pork}}), **Dried Tofu / Tofu Skin / Wide Potato Noodles / Sweet Potato Skin** (crafted from cold tofu or potato slices in a row or column), **Enoki Mushrooms / Bok Choy / Lotus Root & Slices / Raw Squid & Squid Rolls**, **Egg Fried Rice**, **Chili Peppers & Houttuynia Root** (dropped from grass, with redrawn Houttuynia Root and Squid Roll textures; slice Houttuynia Root for the pot or pound into mince), plus their cooked forms. ([Ingredients & Food Preparation](ingredients.html#crispy_pork))<!--清单#116--><!--清单#123--><!--清单#127-->
- **Hot and cold tofu & overcooking into cubes:** crafting soybeans makes {{i:cold_tofu}}, simmering 10 s makes {{i:hot_tofu}}, and leaving it in the pot for 30 s breaks it into {{i:hot_tofu_cube}}; legacy `tofu` config keys migrate automatically. ([Ingredients & Food Preparation](ingredients.html#tofu))<!--清单#108--><!--清单#109-->
- **5 new seasonings (15 total) & two-column help panel:** {{i:oyster_sauce}}, {{i:sesame_paste}}, {{i:crushed_peanuts}} (pound {{i:peanut}} dropped from grass), {{i:millet_chili}}, and {{i:minced_zhe_er_gen}}; the Sauce Station `?` reference splits into two columns when over 10 seasonings; chopsticks and plates also list dipped seasonings and effects in tooltips, and 0-sip sauce bowls no longer appear. ([Dipping Sauces](sauce.html#seasoning))<!--清单#105--><!--清单#106--><!--清单#123--><!--清单#127-->
- **Cloth Apron** ({{i:cloth_apron}}): chestplate-slot apron (1 string + 6 white wool) that suppresses Level 3 Extreme Spicy mouth flames, blocks fire / campfire / lava / hot-floor splash burns within 4 blocks of a heat source, and unlocks the "Aproned Up" advancement. ([Tableware & Drinks](tableware.html#apron))<!--清单#127-->

### 4-level spicy broth, six broth flavors, and table interactions

{{icons:bamboo_chopsticks,chopstick_rest,oak_bench,orient_cola_cup,dipping_sauce}}

- **Chili peppers & 4-level Spicy Red Broth:** right-click a Spicy Red Broth section with {{i:chili_pepper}} to raise the heat level (Mild / Medium / Extra / Level 3 Extreme Spicy) or with ice / packed ice / blue ice to cool it down; scooped soup bowls and cooked dishes carry that heat level. ([Stoves & Hotpots](hotpot.html#spicy_level))<!--清单#116-->
- **Six broth flavor bonuses & effect tooltips:** cooked dishes and soup bowls grant distinct broth effects (Spicy Red: Strength + Speed + Fire Resistance at high heat; Clear: Speed + clears Nausea; Rich Stock: Resistance + Absorption with Slowness removed; Mushroom: Regeneration; Tomato: Haste + clears Nausea; Three Delicacies: Water Breathing + Luck), with exact effects and `m:ss` durations listed in tooltips. ([Stoves & Hotpots](hotpot.html#dish_flavor))<!--清单#117--><!--清单#124--><!--清单#125-->
- **Chopsticks on the tabletop (with mini porcelain rest):** hold Shift + right-click an empty spot on a low or tall hotpot table to lay chopsticks and their held food on a white porcelain mini chopstick rest. ([Tableware & Drinks](tableware.html#chopsticks))<!--清单#119-->
- **Stackable bench ladders & smoother collision:** right-click a placed bench while holding a bench to stack up to 16 high; stacks of 2 or more work as ladders on any side while the top bench can still be sat on. Full-height bench legs now match the seat width for collision and selection so walking alongside benches stays smooth. ([Tables & Seating](tables.html#climb))<!--清单#120--><!--清单#130-->
- **Toasting (Cheers!) & octagonal beveled glass cups:** hold a filled glass cup and right-click a cup-holding player, Shift + right-click the air, or right-click a filled cup on a table to clink glasses for 30 s Luck I + 5 s Regeneration I and +1 bonus hunger on the next sip; all 6 glass cup models and textures are redesigned. ([Tableware & Drinks](tableware.html#cheers))<!--清单#118--><!--清单#122-->

### Guide search, mod menu settings, JEI / REI, and Jade overlay integration

- **Full Hotpot Guide parity & in-book search:** the in-game guide now matches all 9 chapters and 56 entries of the web book tutorial (including tables) in 3 languages, with horizontally scrolling top bookmarks and a top-right compass (`Ctrl + F` / `/`) for full-text search. ([What's in the mod?](index.html#guide))<!--清单#113--><!--清单#128-->
- **Mod menu visual settings screen & expanded config:** open "Config" from the mod list to adjust 4 tabs of sliders (including 0%–100% steam/smoke particle intensity, broth speeds, 19 ingredient cook times, and soup/seasoning/drink/food values; requires Mod Menu on Fabric, built-in on NeoForge / Forge). ([Frequently Asked Questions](faq.html#config))<!--清单#110--><!--清单#114--><!--清单#128-->
- **JEI & REI recipe viewer integration:** browse Hotpot Simmering, Cutting Board Slicing, and Rolling Pin Pounding recipe categories and workstation catalysts directly in JEI or REI.<!--清单#115-->
- **Jade & block info overlay integration:** tabletop tableware, drink bottles and cups, stove-mounted pots, cutting-board ingredients, sauce stations, and drink cauldrons show per-part names, clean item icons, and detailed contents (seasoning icons/effects/bites, plate/bowl food counts and dipped sauces/broths, chopstick food, and cooked/raw pot ingredients), updating frame-by-frame across items in single-player and multiplayer. ([Tableware & Drinks](tableware.html#plate))<!--清单#129--><!--清单#130--><!--清单#131-->
- **24 advancements & quality-of-life improvements:** dedicated "Orient's Hotpot Chronicles" advancement tab with 24 advancements (and fixed "Author's Pick" trigger); ray-plane intersection for accurate low-angle pot cell targeting; tighter food placement on 1×1 small dishes; block-atlas stove firebox rendering for HD/animated resource packs; main-menu splash text; pickaxe/axe mining tags; and Traditional Chinese terminology refinements.<!--清单#103--><!--清单#104--><!--清单#107--><!--清单#109--><!--清单#111--><!--清单#112--><!--清单#121--><!--清单#124--><!--清单#126-->
- **Fixed ladders / vines not climbable and axes mining wood slower**: removed leftover data from an unused experiment, so vanilla climbing (ladders, vines, scaffolding) and axe mining speed work normally again, and no recipe errors appear when entering a world.<!--清单#132-->
<!-- mryt233 改，2026-11-02：0.2.1-alpha 只放宽 NeoForge 最低版本。 -->
## 0.2.1-alpha{{since:0.2.1-alpha}} {#v021}

Released on 2026-11-02. **Gameplay and content are exactly the same as 0.2.0-alpha.** The only change is that the 1.21.1 NeoForge build now needs NeoForge **21.1.186** or later instead of 21.1.265, so older NeoForge versions work too. Fabric requirements are unchanged (Fabric Loader 0.15.11+ and Fabric API). The files are `orients_hotpot_chronicles-1.21.1-fabric-0.2.1-alpha.jar` and `orients_hotpot_chronicles-1.21.1-neoforge-0.2.1-alpha.jar`. See [Downloads, Installation & Feedback](install.html#versions).<!--清单#102-->

## 0.2.0-alpha{{since:0.2.0-alpha}} {#v020}

Released on 2026-11-02. **Available only for Minecraft 1.21.1 Fabric and NeoForge.** Both jars bundle the required framework; just put one in your mods folder. 1.20.1 Fabric / Forge stays on 0.1.4-alpha and 1.20.4 Fabric on 0.1.1-alpha; these older ports are no longer maintained. No item or block IDs were removed or renamed compared with 0.1.4-alpha, but backing up your world before upgrading is still recommended.

### New content

{{icons:minced_pork,raw_ham_sausage,ham_sausage,ham_sausage_slice,cooked_ham_sausage_slice}}

- **Minced Pork and ham sausages:** cut a raw porkchop into Minced Pork; craft Minced Pork + wheat into 3 Raw Ham Sausages; cook them into Ham Sausages; cut those into 3 Ham Sausage Slices; heat the slices again for Cooked Ham Sausage Slices. ([Ingredients & Food Preparation](ingredients.html#sausage))<!--清单#72--><!--清单#75--><!--清单#76--><!--清单#77-->
- **Eat even when full:** every food in this mod can be eaten with a full hunger bar; the hunger bar does not rise, while saturation is still added up to 20. Compatible with Always Eat. ([Tableware & Drinks](tableware.html#chopsticks))<!--清单#74--><!--清单#99-->
- **Hoppers and pots:** a hopper above the pot only inserts cookable raw ingredients; a hopper below only pulls out cooked food. ([Stoves & Hotpots](hotpot.html#hopper))<!--清单#95-->
- **Numeric configuration:** `config/orients_hotpot_chronicles.json` adjusts food and drink nutrition, broth speed, fuel, dipping sauces, and more. An administrator running `/orientshotpot reload` applies it immediately, and multiplayer servers sync it automatically. ([Frequently Asked Questions](faq.html#config))<!--清单#78--><!--清单#81--><!--清单#96-->
- **NeoForge matches Fabric:** both 1.21.1 loaders now share one codebase and the same content.<!--清单#83-->

{{recipe:raw_ham_sausage}}

### Changes

- **Putting food back:** **sneak + right-click** a bowl or plate while holding food to put it back (the chopsticks stay in hand); only empty chopsticks rest on the rim, so the two no longer conflict.<!--清单#84-->
- **Food in the pot:** when several portions take turns at the surface, they keep the same size; the current one sinks and the next floats up, with no sudden swap when lighting or putting out the fire.<!--清单#92--><!--清单#98-->
- **Campfire pots:** the screen shows the pot heating instead of “no fire”.<!--清单#93-->
- **Tall stove pots:** mining the pot from above a tall stove removes only the pot.<!--清单#94-->
- **Cutting board:** still works with built-in recipes if a modpack removes the stonecutter recipes.<!--清单#73-->
- **Recipe viewers:** tags such as “cuttable ingredients” and “heat sources” show readable names.<!--清单#82-->
- **Config warnings** follow each player’s language; on Fabric servers, a client/server version mismatch is reported when joining.<!--清单#100-->
- **Translation review:** sausage names in several languages are more accurate, and Traditional Chinese wording now matches official terms.<!--清单#101-->

### Fixes

- **Server freezes:** servers with tall stoves or sauce stations no longer freeze when players join or teleport.<!--清单#89-->
- **Long-distance teleport crash:** after respawning or teleporting far away, the client no longer crashes on stoves left in old chunks.<!--清单#88-->
- **Stove fuel:** fuel added while no pot is on the stove survives restarts; stove and sauce station screens close when you walk away or the block is broken.<!--清单#90-->
- **Cooking time after restart:** uncooked food in the pot continues with the correct remaining time.<!--清单#91-->
- **Pot bubbles:** no more fast-then-slow jump while heating up, and smooth at high frame rates.<!--清单#87-->
- **Compatibility:** broths and fuels from other mods are recognized by cooking; a failing compatibility module only skips itself.<!--清单#80--><!--清单#85-->
- **NeoForge chopsticks** no longer error when picking up food; chopsticks holding food in old worlds still load.<!--清单#86-->
- Internal cleanup: add-on extension points and lighter pot calculation and syncing; gameplay unchanged.<!--清单#79--><!--清单#97-->

## 0.1.4-alpha{{since:0.1.4-alpha}} {#v014}

Released on 2026-10-29. **0.1.4-alpha currently covers 1.21.1 Fabric only**; 1.21.1 NeoForge and 1.20.1 Fabric / Forge remain on 0.1.3-alpha-hotfix1.

:::warn
**Renamed Yuanyang pots:** S-shaped is now **Taiji Yuanyang**, and O-shaped is now **Round-Center Yuanyang**, including their item IDs. **The four renamed pots already placed in old worlds will disappear** (two each in copper and iron). Back up your world before upgrading.
:::

## Shrimp, peeled shrimp, and shrimp paste {#shrimp}

{{icons:shrimp,peeled_shrimp,shrimp_paste}}

- **Fishing** can yield shrimp.
- Use a knife on the cutting board, or a stonecutter, to peel shrimp.
- Pound peeled shrimp 3 times with a rolling pin to make shrimp paste.
- All three cook in a hotpot or by roasting. Cooked portions restore **3 / 3 / 4** hunger points respectively.<!--清单#56-->

{{recipe:peeled_shrimp,cooked_shrimp_paste}}

## Orient Cola and cups {#cola}

{{icons:orient_cola,empty_orient_cola_bottle,glass_cup,orient_cola_cup}}

- **Orient Cola:** 4 sips per bottle, with Speed and Haste for 15 seconds per sip. The square bottle bubbles.<!--清单#35--><!--清单#59--><!--清单#62-->
- **Glass cups:** right-click an empty cup with a drink to pour one sip. Drinking leaves an empty cup; cups can sit on tables.<!--清单#37-->

{{recipe:orient_cola,glass_cup}}

### Water and milk cups

{{icons:water_cup,milk_cup}}

- Fill an empty cup from a water / milk bucket; **the bucket remains full**. An empty cup can also scoop water from a source.
- Water has no effect; milk clears all effects. Neither restores hunger.<!--清单#68-->

### Drinks in cauldrons

{{icons:minecraft:cauldron,orange_drink,orient_cola,plant_protein_drink}}

- Pour bottles or filled cups into a vanilla **cauldron**, holding one drink type and up to 12 sips.
- An empty cup scoops one sip; a glass bottle or that drink's empty bottle scoops a bottle.<!--清单#67-->

## Drinks and fruit {#drinks}

{{icons:orange,orange_drink,plant_protein_drink}}

- **Oranges** drop from oak and dark oak leaves.
- Both older drinks have recipes: 3 oranges (or 3 soybeans) + sugar + glass bottle.<!--清单#34-->

{{recipe:orange_drink,plant_protein_drink}}

## New seasonings and broths {#base}

{{icons:garlic,garlic_paste,cooked_kelp,tomato,tomato_hotpot_base,three_fresh_hotpot_base}}

- **Garlic** drops from grass. Pound it 3 times on a board to make 2 **Garlic Paste**, the tenth seasoning (Resistance for 8 seconds).<!--清单#33-->
- **Cooked Kelp:** cook vanilla kelp in the hotpot; restores 2 hunger points.<!--清单#36-->
- **Tomatoes** drop from grass. Add hotpot base to Clear Broth for Tomato / Three Delicacies Broth. Scoop it into an empty bucket, then pour it back to restore that broth.<!--清单#38-->

{{recipe:tomato_hotpot_base,three_fresh_hotpot_base,tomato_soup_bucket}}

## New Yuanyang pots {#yuanyang}

{{icons:copper_taiji_yuanyang_hotpot,copper_round_yuanyang_hotpot,copper_square_yuanyang_hotpot}}

- Added **Square-Center Yuanyang pots**.<!--清单#39-->
- Renamed S-shaped and O-shaped pots to **Taiji Yuanyang** and **Round-Center Yuanyang**, including item IDs; these pots will disappear from old worlds.<!--清单#66-->

{{recipe:copper_square_yuanyang_hotpot}}

## Stone and metal tables {#stone}

{{icons:smooth_stone_hotpot_table,polished_granite_hotpot_table,polished_deepslate_hotpot_table,quartz_hotpot_table,cut_copper_hotpot_table,iron_hotpot_table}}

9 tabletop materials: smooth stone, four polished stone types, polished blackstone, quartz, cut copper, and iron. Low and tall variants make 18 tables. (As of 0.3.1-alpha, all 40 legacy preset tables have been smoothly migrated and consolidated into the unified hotpot table and free material-swapping architecture.)<!--清单#51-->

## The in-game Hotpot Guide {#guide}

{{icons:hotpot_guide}}

- Right-click to open a red book with category bookmarks on the left and entry bookmarks above. Opening and closing play book sounds. This website's book style is based on it.<!--清单#41--><!--清单#52--><!--清单#60-->
- An advancement framework is ready, but there are no advancements yet.<!--清单#40-->

{{recipe:hotpot_guide}}

## Gameplay changes {#changes}

- **Pots can float:** standalone pots stay in place with air underneath.<!--清单#65-->
- **Take what you see:** chopsticks, empty hands, and bowls select the food currently visible at the surface; raw food triggers a message.<!--清单#30--><!--清单#43-->
- **Rest chopsticks on bowls and plates:** Shift + right-click to rest them; right-click with an empty hand to retrieve.<!--清单#69-->
- **Seating connects up to 3 blocks**, with continuous wood grain even when placed from opposite sides.<!--清单#49--><!--清单#50-->
- **Campfire pots sit 4 pixels lower**, and square-center pots now have supports too.<!--清单#48-->
- **Copper nine-grid pots** now use the same arrangement as iron: copper ingot, cauldron, copper ingot in a row.<!--清单#57-->
- Creative **middle-click copies the whole pot**, including broth and food.<!--清单#44-->
- Tooltips list sauce effects and add small flavor lines to some food items.<!--清单#32-->
- Creative subcategories are All / Kitchenware / Tableware / Furniture / Food. Kitchenware uses a knife icon, and new items are categorized.<!--清单#31--><!--清单#45--><!--清单#46-->

## Appearance and fixes {#looks}

- Sauce station screens now use wooden frames and light text, matching the stove.<!--清单#53-->
- The firebox screen shows the stove's actual block appearance.<!--清单#64-->
- A thicker knife handle; refreshed garlic, garlic paste, shrimp paste, cups, cooked kelp, hotpot base, and tofu.<!--清单#54--><!--清单#55--><!--清单#58-->
- An angled cutting-board icon and better-centered inventory icons.<!--清单#42--><!--清单#63-->
- Removed an extra bowl floating beside sauce stations.<!--清单#47-->
- Removed a duplicate built-in resource pack, almost halving jar size without changing gameplay.<!--清单#61-->

{{icons:iron_kitchen_knife,garlic_paste,shrimp_paste,cooked_kelp,tofu}}

### Other changes

- **Tall stove recipe:** place a brick block directly above a stove, rather than in any arrangement.<!--清单#70-->
- **Translations in 9 languages** were proofread; gameplay and values are unchanged.<!--清单#71-->

## 0.1.3-alpha-hotfix1{{since:0.1.3-alpha-hotfix1}} {#v013}

Released on 2026-10-25. **0.1.3-alpha was not released separately; its contents have all been merged into this build**, so below is the full list of changes from 0.1.2-alpha to this version.

**Compatibility with older world saves has been removed. Renamed items in worlds from 0.1.2-alpha or earlier (such as placed drinks and Rich Stock pots) may disappear. Please play in a new world.**

### New content

- **Beef Loin and Beef Loin Slices:** cows and mooshrooms have a 25% chance to drop loin. Cooked loin restores 8 hunger points. Slice it into 3 slices on a cutting board or in a stonecutter; these are the fastest-cooking hotpot slices. ([Ingredients & Food Preparation](ingredients.html#loin))<!--清单#13-->
- **Yuanyang and four-grid pots:** S-shaped, O-shaped, and straight-divider Yuanyang pots, plus a four-grid pot, each with one broth per compartment, in copper and iron. Crafted with one ingot + a nine-grid pot. Each compartment has its own broth; aim at a compartment to add or scoop broth, and each slot cooks in its own broth. ([Stoves & Hotpots](hotpot.html#yuanyang))<!--清单#20--><!--清单#21-->

### Changes

- **New chopsticks gameplay:** hold bamboo chopsticks and **Shift + right-click the pot** to open the hotpot screen; **right-clicking the pot directly** picks up a cooked portion from the targeted cell, which can then be eaten by holding right-click. Right-clicking a pot, bowl, or plate while holding cooked food eats it, returning it only if too full to eat; right-clicking a pot while holding raw food adds it to the pot as before.<!--清单#29-->
- **Dipping sauces are easier to use:** holding dipping sauce in your **main hand or off hand** automatically dips each bite when eating (previously only the off hand was checked); bamboo chopsticks holding food can also **right-click a sauce bowl placed on a table** to take a dip, turning the sauce bowl back into an empty bowl after the last dip.<!--清单#29-->
- **New crafting recipes for cutting boards and small dishes**, no longer conflicting with vanilla recipes: cutting boards are now crafted from **two logs of any type placed side by side horizontally**, producing 2 boards; all 5 small dish types (bamboo, copper, iron, quartz, terracotta) are now crafted from **“material bowl material” placed horizontally**, still producing 2 dishes.<!--清单#28-->
- **Proofread names and tooltips in 9 languages** (English, Traditional Chinese, Japanese, Korean, Russian, German, French, Spanish, Portuguese): several names are more accurate, and Traditional Chinese wood names now use official Taiwan translations; gameplay and stats remain unchanged.<!--清单#27-->
- **Creamy Broth renamed to Rich Stock** (the broth made with a milk bucket), with translated names updated accordingly.<!--清单#23-->
- **Packed Yuanyang / four-grid pots:** item icons show each compartment's broth, and tooltips list broths by compartment.<!--清单#22-->
- **Pots accept only food:** wood and iron items previously cooked into charcoal and iron nuggets; now only food can be added.<!--清单#7-->
- **Sauce stations lowered by one trapdoor's height**, making all three tiers easier to reach.<!--清单#1-->
- **Cutting boards have a facing direction**, with food facing the player placing it.<!--清单#5-->
- **Mining food on a board removes only the food:** the board remains; food and board directions are stored separately.<!--清单#11-->
- **Cutting boards are visible in hand**, and inventory icons are no longer dark.<!--清单#9--><!--清单#19-->
- **Rolling Pins** have a new design with handles.<!--清单#10-->
- **Campfire pots:** iron supports at the four bottom corners rest on the campfire logs, so the pot no longer appears to float and flames no longer pass through it.<!--清单#2-->
- **Food in cold pots** no longer flickers; it slowly bobs up and down on a roughly 6-second cycle.<!--清单#16-->
- **Benches connect even when placed from the opposite side:** benches along the same line connect regardless of which side you stand on when placing them.<!--清单#17-->
- **Sauce station selection outlines** surround only the bowl under the crosshair.<!--清单#8-->
- **Standalone / campfire pots:** can be packed into your inventory whole with an empty hand and Shift + right-click.<!--清单#15-->

### Fixes

- **Food no longer jitters back and forth when eaten by holding right-click with chopsticks from bowls or plates**, eliminating the issue where food seemed unable to be picked up.<!--清单#29-->
- Organized recipe-book groups for stools, benches, and plates to match current item names; removed unused old files.<!--清单#24-->
- Aligned internal drink names with item names (no visible change, but **drinks placed in old test worlds may disappear**).<!--清单#25-->
- Aligned internal names for Rich Stock, seating, plate models, and other assets; removed compatibility for old world saves (**renamed items in old test worlds may disappear**).<!--清单#26-->
- The cutting board can process **potatoes and tofu** again (they could not be placed on the cutting board in 0.1.2-alpha).<!--清单#18-->
- Food no longer leaves a ghost image after a cutting board is emptied.<!--清单#6-->
- Eating with chopsticks creates food-colored crumbs instead of purple-and-black missing-texture particles.<!--清单#4-->
- Breaking a Plant Protein Drink creates particles in its own colors rather than those of Orange Drink.<!--清单#14-->
- Added the square “回”-shaped fret motif to the upper half of the Orange Drink bottle.<!--清单#3-->
- The top of the Plant Protein Drink bottle cap no longer flickers.<!--清单#12-->

## 0.1.2-alpha{{since:0.1.2-alpha}} {#v012}

Released on 2026-10-23. GitHub release pages group Fabric and Forge / NeoForge builds together.

### New content

- **Sauce stations** in 11 woods and iron: three tiers with nine bowls, 1.5 blocks tall. Right-click to restock; each bowl's seasoning depends on its ingredient.
- **Nine seasonings:** MSG, chili oil, sweet-and-sour sauce, honey, sesame oil, vinegar, sugar, chopped scallions, and chopped cilantro. Their effects stack. Use a bowl on the station to mix sauce; one bowl lasts nine dips.
- **Automatic dipping:** hold sauce in the off hand when eating in the hotpot screen or with chopsticks to dip automatically.
- **Scallions, cilantro, and soybeans** drop from grass.
- **Cutting Board, Iron Kitchen Knife, and Rolling Pin.**
- **Cutting:** raw beef / mutton become fatty beef / mutton rolls; potatoes become slices; tofu becomes cubes. A stonecutter works too.
- **Pounding meatballs:** use a rolling pin three times on a cutting board to make beef, pork, mutton, or fish balls, with cilantro variants too. Meatballs are small 3D spheres.
- **Craft tofu with soybeans and a water bucket.**

### Changes

- Smaller stove openings, short-stove brick textures aligned with vanilla bricks, and front-facing stove inventory icons.
- Clear Broth now has a clear, light color.
- Tall hotpot tables, wooden sauce stations, and cutting boards are now flammable.

### Fixes

- Stoves, plates, and seats missing from 0.1.0-alpha.1 worlds can now be recognized again; old stools become benches.
- Fixed middle-click copying of drinks and food on hotpot tables, and pots on stoves.
- Selection outlines now surround only the targeted object when several share a block.
- Item names and properties now appear when hovering in the hotpot and firebox screens.

## 0.1.1-alpha{{since:0.1.1-alpha}} {#v011}

Released on 2026-10-23.

### New content

- **New bowl uses:** vanilla bowls can hold food on tables, collect cooked food from pots, or serve soup. Clear Broth, Rich Stock, Mushroom Broth, and Spicy Red Broth have different effects.
- **Drinks:** Orange Drink and Plant Protein Drink. Each bottle has four sips and can be placed on tables.
- **Campfire hotpot:** pots cook on lit campfires and soul campfires at the same speed as stoves, without consuming fuel, and heal nearby players.
- **Small decorations** such as lanterns, flower pots, candles, and cakes sit flush with hotpot tabletops.

### Fixes

- Fixed jittering when standing on plates on low tables, and stuttering ingredient bobbing in old worlds.

### Notes

- Several item / block IDs were aligned with English names, including `brick_stove`, `oak_stool`, and `oak_bench`. **Items from this mod may disappear or change in worlds from 0.1.0-alpha.1. Back up first; a new world is recommended.**

## 0.1.0-alpha.1{{since:0.1.0-alpha.1}} {#v010}

Released on 2026-10-22. First public version, including:

- **Short and tall stoves, copper and iron pots**, four broths, fuel and heat rules, hotpot and firebox screens, and eating cooked food with chopsticks.
- **Healing around the pot:** heated pots refresh Regeneration I within six blocks; eating from cold pots may cause Nausea.
- **Pack the whole pot:** broth and food stay inside the pot item when picked up.
- **Low and tall hotpot tables, stools, and benches in 11 woods**, with automatic connections and seating.
- **Plates:** five materials × six sizes; multiple plates can share one block on a table.
- **Tripe:** drops from cows and mooshrooms and cooks faster than beef.
- Creative inventory categories and smaller category tabs on the left.
- Ten languages.
