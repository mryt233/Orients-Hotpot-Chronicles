<!-- 作者：mryt233；英文翻译，原文：mryt233。 -->
<!-- mryt233 改（2026-11-29）：按 0.4.0-beta 正式版更新英文通用原料标签、野生植株开关与切配营养联动章节。 -->
# Ingredients & Cutting

Food is the heart of hotpot. This page explains **where ingredients come from**, **how to prepare them**, and **how much hunger they restore**.

{{icons:tripe,fatty_beef_roll,mutton_roll,beef_loin_slice,potato_slice,cold_tofu_cube,beef_meatball,fish_ball,chicken_feet,scallion,cilantro,soybean}}

:::tip
Raw ingredients cook via their matching recipes, and cooked foods usually cannot go back into the pot. Edible items from other mods follow dedicated pot recipes when available, or otherwise smoker, campfire, or applicable furnace recipes. If none match, the item keeps its original form and effects while gaining that compartment's broth flavor. Without a specific cook time, the default is 10 seconds, scaled by heat and broth.
:::

## Tripe {#tripe}

{{icons:tripe,cooked_tripe}}

- **Source**: dropped by cows and mooshrooms using vanilla beef rules (1–3 pieces, +0–1 per Looting level; killed by fire drops cooked tripe).
- **Raw tripe** restores 2 hunger; **cooked tripe** restores 5.
- Tripe is great for quick dipping: with coal and Clear Broth by default, it finishes in about 2.5 s — half the time of a fatty beef roll.

{{recipe:cooked_tripe}}

## Beef loin & loin slices {#loin}{{since:0.1.3-alpha-hotfix1}}

{{icons:beef_loin,cooked_beef_loin,beef_loin_slice,cooked_beef_loin_slice}}

- **Beef loin**: cows and mooshrooms have a **25%** chance to drop 1 bonus loin (+10% per Looting level; fire kills drop cooked beef loin). Restores 3 raw or 8 cooked (matching vanilla steak).
- **Beef loin slices**: slice beef loin on a [cutting board](#board) or stonecutter for **3 slices**. Restores 1 raw or 3 cooked.
- Beef loin slices cook **fastest of all meats** (half the time of fatty beef rolls).
- Cooked beef loin cannot be sliced.

{{recipe:beef_loin_slice,cooked_beef_loin}}

## Cutting board, knife & rolling pin {#board}{{since:0.1.2-alpha}}

**0.4.1-beta · Storing a knife on the board**: Facing the cutting board, sneak and right-click the upper-right wooden edge (your right-hand rear side) with this mod's Iron Kitchen Knife to plant it beside ingredients such as beef loin. To take it back, have both hands empty and sneak + right-click the handle (when no ingredient is on the board, sneaking with both hands empty anywhere on the board also works). Custom knife names, durability, and enchantments are preserved without resetting slicing or pounding progress. Plain knife right-clicks still slice, and plain empty-hand right-clicks still pick up ingredients. Other mods' knives that can slice on the board cannot necessarily be planted in this slot.

**0.4.1-beta · Ingredient icons**: Unripe fruiting orange leaves keep their existing leaf gaps while sharpening fruit edges; Tomato and Three Delicacies Hotpot Bases tighten similar shading colors while keeping their recipes and pot broth surfaces unchanged.

Prepare these three tools before prepping ingredients:

### Cutting board

<!--guide-collapse-->
:::tip
Clean **placement facing**, **hand rendering**, **mining only the board's placed food**, and **bright inventory icons** were refined starting in 0.1.3-alpha-hotfix1.
:::
<!--/guide-collapse-->

{{recipe:cutting_board}}

- **Any 2 logs horizontally** craft **2 cutting boards**.
- Placed items rotate toward your facing direction.
- **Right-click with sliceable or poundable food** to place; **empty-hand right-click** picks back up (in 0.4.3-beta, multi-cut ingredients can be retrieved whole mid-way and restart from scratch when placed back; see [Cutting](#cut) for legacy half-cut upgrade rules).
- Mining the food drops only the food while leaving the board intact.

### Iron kitchen knife

{{recipe:iron_kitchen_knife}}

Square-tipped Chinese cleaver (250 durability, **also deals 4 attack damage**).

:::tip
In the inventory, the handle sits bottom-left with the bright edge facing bottom-right. In first- and third-person views, the blade faces toward the cutting side.{{since:0.4.3-beta}}
:::

### Rolling pin

{{recipe:rolling_pin}}

120 durability; used on the cutting board to **pound meatballs, shrimp paste**, garlic paste, crushed peanuts, and minced houttuynia.

## Cutting {#cut}{{since:0.1.2-alpha}}

Place food on a cutting board and **right-click with an iron kitchen knife** (or use a **stonecutter** in one step):

| On the board | Cuts | Output | Cooked / output hunger |
| --- | --- | --- | --- |
| {{i:minecraft:beef}} | 1 cut | 3 × {{i:fatty_beef_roll}} | Cooked 3 |
| {{i:minecraft:mutton}} | 1 cut | 3 × {{i:mutton_roll}} | Cooked 3 |
| {{i:beef_loin}} | 1 cut | 3 slices {{i:beef_loin_slice}} | Cooked 3 |
| {{i:minecraft:potato}} | 3 cuts (all at once on the 3rd cut) | 3 portions {{i:potato_slice}} (3 slices each) | Cooked 2 |
| {{i:minecraft:porkchop}} | 1 cut | 1 × {{i:minced_pork}} | Intermediate ingredient |
| {{i:cold_tofu}} | 1 cut | 3 cubes {{i:cold_tofu_cube}} | Cooked 2 |
| {{i:hot_tofu}} | 1 cut | 3 cubes {{i:hot_tofu_cube}} (already cooked) | 2 |
| {{i:shrimp}} | 1 cut | 1 × {{i:peeled_shrimp}} | Cooked 3 |
| {{i:ham_sausage}} | 1 cut | 3 slices {{i:ham_sausage_slice}} | Reheated 2 |
| {{i:chili_pepper}} | 1 cut | 2 × {{i:millet_chili}} | Raw 1 (seasoning) |
| {{i:lotus_root}} | 3 cuts (all at once on the 3rd cut) | 3 slices {{i:lotus_root_slice}} | Cooked 3 |
| {{i:raw_squid}} | 1 cut | 3 portions {{i:squid_roll}} | Cooked 4 |
| {{i:zhe_er_gen}} | 1 cut | 3 pieces {{i:zhe_er_gen_slice}} | Cooked 3 |
| {{i:chicken_feet}} | 1 cut | 1 × {{i:boneless_chicken_feet}} | Cooked 4 |

{{recipe:fatty_beef_roll,mutton_roll,potato_slice,cold_tofu_cube}}

:::tip
**Multi-cut prep**: For ingredients requiring 3 cuts (such as potatoes and lotus root), the first two cuts only record progress, and the 3rd cut drops all slices at once. Each cut still consumes durability; right-clicking empty-handed mid-way retrieves the whole ingredient, and placing it back restarts from scratch. 1-cut recipes and rolling-pin pounding are unchanged.

**Cutting Board Output Redelivery**: After cutting an ingredient, if the output fails to spawn on the ground, the game records the undelivered output and retries when this area loads again. Outputs that have already dropped on the ground or been picked up will not be redelivered, and the ingredient will not be refunded at the same time.

**JEI cutting pages**: Layout changed left-to-right to "Input → Output → Knife", so hovering over a knife no longer obscures the output or count; on narrow screens with multiple candidate knives, the three slots pull closer together and cutting notes wrap across lines.

**Legacy half-cut upgrade notice**: After upgrading to 0.4.3-beta, if a cutting board in an old save holds a partially cut ingredient, it drops once as a whole item above the board as soon as that chunk loads (not waiting for a player to get close—chunk-loaded areas may trigger before you arrive). No remaining slices are granted and previously taken slices are not reclaimed; the board and any planted knife remain. The dropped whole ingredient can be picked up and despawns under normal item rules. New half-cut progress started in 0.4.3-beta stays resumable across reloads without dropping.
:::

## Pounding meatballs {#meatball}{{since:0.1.2-alpha}}

**Poundable items**: raw beef, porkchop, mutton, cod, salmon, greenfin filefish, peeled filefish, eligible external raw fish matching `pounding_raw_fish` (`#minecraft:fishes`, `#c:foods/raw_fish`) and not excluded by `not_pounding_raw_fish` (cooked fish, pufferfish, tropical fish, poisonous fish `#c:foods/poisonous_fish`, venomous fish `#c:foods/venomous_fish`, etc.), garlic, peeled shrimp, peanuts, and houttuynia root.

1. Place the raw ingredient on the cutting board.
2. **Right-click three times with a rolling pin**: 1st hit tenderizes, 2nd turns into paste, 3rd pops out the result.
3. 3D spherical meatballs and fish balls each restore **3** hunger cooked; garlic → **2 garlic paste**, peeled shrimp → **1 shrimp paste**, peanut → **2 crushed peanuts**, houttuynia → **2 minced houttuynia**.

| Ingredient | Raw balls / pounded output |
| --- | --- |
| Raw beef | {{i:beef_meatball}} ×3 |
| Raw porkchop | {{i:pork_meatball}} ×3 |
| Raw mutton | {{i:mutton_meatball}} ×3 |
| Raw cod / salmon | {{i:fish_ball}} ×3 |
| {{i:garlic}} / {{i:peeled_shrimp}} | {{i:garlic_paste}} ×2 / {{i:shrimp_paste}} ×1 |
| {{i:peanut}} / {{i:zhe_er_gen}} | {{i:crushed_peanuts}} ×2 / {{i:minced_zhe_er_gen}} ×2 |

### Cilantro meatballs

Combine 2 raw meatballs + 1 {{i:cilantro}} shapelessly for **2** cilantro meatballs (available for all four meat/fish balls). Cooked ones restore **4** hunger each.

{{recipe:cilantro_beef_meatball}}

## Shrimp, peeled shrimp & shrimp paste {#shrimp}{{since:0.1.4-alpha}}

**Since 0.4.2-beta**: raw shrimp with a shared tag can be peeled on a Farmer’s Delight or Kaleidoscope Cookery cutting board. Tagged raw peeled shrimp can be pounded with a Rolling Pin. Eligible raw fish from other mods make fish balls; cooked fish, pufferfish, tropical fish, poisonous fish, and venomous fish do not.

{{icons:shrimp,peeled_shrimp,shrimp_paste}}

- **Shrimp**: caught by fishing. In 0.4.3-beta, shell-on shrimp, crab, and greenfin filefish share one fish-pool draw with default weights of 20, 8, and 8 rather than percentages.
- **Peeled shrimp**: slice shrimp on a cutting board or stonecutter.
- **Shrimp paste**: pound peeled shrimp 3 times with a rolling pin.
- All three restore **1** raw, or **3 / 3 / 4** cooked (cooked shrimp & peeled shrimp carry fun tooltip lines).

{{recipe:peeled_shrimp,cooked_shrimp_paste}}

## Crabs & crab meat {#crab}

:::tip
{{icons:crab,crab_meat,cooked_crab,cooked_crab_meat}}

You have a chance to catch **Crabs** while fishing. Simmer one whole for convenience—Cooked Crab restores 5 hunger. For 1 extra hunger point, place a raw whole crab on a cutting board and slice once with a kitchen knife to extract Raw Crab Meat, then simmer it into Cooked Crab Meat. Both raw items can also be cooked in a furnace, smoker, or campfire.

You can also use a stonecutter or a cutting board from Farmer's Delight or Kaleidoscope Cookery. For crabs from other mods, the tags in your modpack determine what you can do: cut a raw whole crab for meat, or simmer raw crab meat directly.

**Want to adjust crab fishing chances?** Edit `loot.crab_fishing.weight` in singleplayer Config and save, or ask a server admin to edit the file and run `/orientshotpot reload config`. The new weight applies on the next draw. Set it to 0 to disable, and raising it later does not require re-entering the world. Some loot-inspection mods may not list these dynamic fishing entries.
:::

## Greenfin filefish & peeled filefish {#filefish}

:::tip
Any water where fishing works normally gives you a chance to catch **Greenfin Filefish**; Expert fishermen may sell 1 for 3 emeralds, and Master fishermen may sell 2 for 5 emeralds. These are candidate vanilla trades and are not guaranteed on every fisherman.

- Whole fish can be roasted or simmered in the hotpot. Slice once on a cutting board with a kitchen knife to head and peel it into **Peeled Filefish**; stonecutters and Farmer's Delight / Kaleidoscope Cookery cutting boards work too.
- Either raw fish can be pounded 3 times with a rolling pin to yield 3 fish balls; neither cooked fish can be pounded. Both raw fish restore 2 hunger each, cooked whole filefish restores 5, and cooked peeled filefish restores 6.
- **Red Broth Pairing**: only Peeled Filefish simmered to doneness in Spicy Red Broth gains an extra tooltip line and grants 5 seconds of Regeneration I by default when eaten. Whole fish, other broths, and roasting do not trigger this bonus. Fishing weight and the pairing bonus can be adjusted or disabled by server admins in Config.
:::

{{icons:filefish,cooked_filefish,peeled_filefish,cooked_peeled_filefish}}

{{recipe:peeled_filefish,cooked_filefish,cooked_peeled_filefish}}

<!-- mryt233 改，2026-11-02：0.2.0-alpha 发布，火腿肠链并入正文。 -->
## Minced pork & ham sausage {#sausage}{{since:0.2.0-alpha}}

{{icons:minced_pork,raw_ham_sausage,ham_sausage,ham_sausage_slice,cooked_ham_sausage_slice}}

1. Cut **raw porkchop** once on a cutting board or stonecutter for **1 minced pork** (pounding porkchop still makes pork meatballs).
2. Shapelessly craft **minced pork + 1 wheat** for **3 raw ham sausages**.
3. Cook in a pot, furnace, smoker, or campfire to obtain **ham sausage**.
4. Slice **ham sausage** once on a cutting board or stonecutter for **3 ham sausage slices** (raw sausages cannot be sliced).
5. Cook **ham sausage slices** once more into **cooked ham sausage slices** (cannot go back into the pot afterwards).

{{recipe:minced_pork,raw_ham_sausage,ham_sausage,ham_sausage_slice,cooked_ham_sausage_slice}}

:::tip
Chain order: **Raw Porkchop → Minced Pork → Raw Ham Sausage → Ham Sausage → Ham Sausage Slice → Cooked Ham Sausage Slice**. Minced pork is an intermediate ingredient and cannot be eaten directly.
:::

## Soybeans & tofu {#tofu}{{since:0.1.2-alpha}}

If a datapack reload changes a wooden vat recipe so loaded ingredients no longer match, processing pauses. Right-click with an empty hand to see why and handle the contents using normal container rules; processing can resume once a matching recipe is restored.

- **Soybeans**: [grow directly on farmland or harvest wild soybean clusters](#crops_trees), with a fallback grass drop (2% default; restores 15% in Simple Mode).
<!--guide-flag:mode.detailed_tofu_processing-->
- **Full Mode (default) 3-step traditional tofu workflow**{{since:0.3.1-alpha}}:
  1. **Wet-grind soymilk on a {{i:stone_mill}}**: crafted with vanilla cobblestone and uniform upper/lower shading under shaders, standing ~**1.5 blocks tall** so its front spout aligns with the rim of an adjacent open vat. Load `2` soybeans and pour a water bucket (1 bucket yields `3` wet grinds by default), then empty-hand right-click `4` full turns to grind soymilk — if the spout faces an **empty {{i:wooden_vat}}**, finished soymilk **automatically pours over the rim into the vat** (standalone mills collect soymilk into the annular trough for scooping into {{i:soymilk_bucket}}, which can also be drunk for 2 hunger); you can also **dry-grind** crushed peanuts (3 turns → 2), garlic paste (3 turns → 2), and chopped millet chili (2 turns → 2).
  2. **Coagulate & press in an {{i:wooden_vat}}**: once the vat holds soymilk, add {{i:brine_bottle}} (kelp or dried kelp + water bucket + glass bottle) and cover with a 3D {{i:wooden_press_lid}}; lid and liquid surface smoothly lower together over **4 seconds** to press **2 cold tofu** (empty hand retrieves lid and tofu; emptying the vat immediately triggers waiting soymilk from an adjacent mill to pour across).
  3. **Mode compatibility**: switching to **Simple Mode** or turning off "Detailed Tofu Processing" (`mode.detailed_tofu_processing`) re-enables direct crafting-grid cold tofu from `2–3` soybeans + water bucket while keeping the mill and vat usable.
<!--/guide-flag-->
<!--guide-fallback:tofu_simple-->
- Slice cold tofu once on a cutting board for 3 **cold tofu cubes** (cook for 2 hunger each), or cut cold tofu in a stonecutter into **2 dried tofu**.

{{recipe:cold_tofu,soymilk_bucket,stone_mill,wooden_vat,wooden_press_lid,brine_bottle}}

:::tip
**Cold tofu vs hot tofu**{{since:0.2.2-alpha}}:

{{icons:cold_tofu,hot_tofu,hot_tofu_cube}}

- Simmering whole **cold tofu** for **10 seconds** cooks it into **hot tofu** (already cooked — scoop with hand/chopsticks; cannot go back in).
- Leaving hot tofu simmering for **30 seconds** total **breaks it into hot tofu cubes** with equal count — fish out whole tofu early if you want whole blocks!
- Hot tofu also cuts into 3 **hot tofu cubes**; cold tofu cubes cook into hot cubes too.
- Server admins can adjust `cooking.tofu_cook_ticks` (default 200 ticks = 10 s) and `cooking.tofu_overcook_ticks` (default 600 ticks = 30 s) followed by `/orientshotpot reload`.
:::

## Crispy pork {#crispy_pork}{{since:0.2.2-alpha}}

{{icons:raw_crispy_pork,crispy_pork,boiled_crispy_pork}}

Crisp golden bites that always disappear off the table first:

1. Combine **minced pork + wheat + 1 egg** shapelessly for **3 raw crispy pork** (1 hunger; seasoned raw batter — best cooked first).
2. Cook in a **furnace (10 s) / smoker (5 s) / campfire (30 s)** or **hotpot** for **crispy pork** (**4 hunger** — crunchy straight off the tray).
3. Simmer crispy pork **one more time** in the pot (~**7.5 seconds** on Coal + Clear Broth) for **boiled crispy pork** (**6 hunger** — juicy inside, tender outside).
4. Boiled crispy pork is the final stage and cannot be simmered again.

{{recipe:raw_crispy_pork,crispy_pork}}

:::tip
Order: **Raw Porkchop → Minced Pork → Raw Crispy Pork → Crispy Pork → Boiled Crispy Pork**. Fry half to snack crisp and simmer the rest in broth!
:::

## Tofu products & noodles {#tofu_products_noodles}{{since:0.2.2-alpha}}

{{icons:dried_tofu,cooked_dried_tofu,tofu_skin,cooked_tofu_skin,wide_noodles,cooked_wide_noodles,sweet_potato_skin,cooked_sweet_potato_skin}}

Arrange cold tofu or potato slices horizontally or vertically to craft four broth-soaking favorites:

| Make | Pattern | Output | Raw hunger | Cooked hunger |
| --- | --- | --- | --- | --- |
| {{i:dried_tofu}} | 2 × **Cold Tofu side-by-side** (horizontal) | 3 | 2 | 4 |
| {{i:tofu_skin}} | 2 × **Cold Tofu stacked** (vertical) | 3 | 2 | 4 |
| {{i:wide_noodles}} | 2 × **Potato Slices side-by-side** (horizontal) | 3 | 1 | 4 |
| {{i:sweet_potato_skin}} | 2 × **Potato Slices stacked** (vertical) | 3 | 1 | 4 |

- **Dried tofu** stays chewy and nutty; **tofu skin** softens in seconds and traps broth inside its folds.
- **Wide noodles** are famously slippery with chopsticks; **sweet potato skin** brings gentle starch sweetness.
- All four cook in ~**5–7.5 seconds** (tofu skin & sweet potato skin 5 s; dried tofu & wide noodles 7.5 s), or via furnace / smoker / campfire.

{{recipe:dried_tofu,tofu_skin,wide_noodles,sweet_potato_skin,cooked_dried_tofu,cooked_tofu_skin,cooked_wide_noodles,cooked_sweet_potato_skin}}

:::tip
Orientation decides the product: horizontal cold tofu = **dried tofu**, vertical = **tofu skin**; horizontal potato slices = **wide noodles**, vertical = **sweet potato skin**.
:::

## Mushrooms, greens & seafood {#veggies_seafood}{{since:0.2.2-alpha}}

{{icons:enoki_mushroom,cooked_enoki_mushroom,greens,cooked_greens,lotus_root,lotus_root_slice,cooked_lotus_root_slice,raw_squid,squid_roll,cooked_squid_roll}}

- **Enoki mushroom**: craft from 2 brown mushrooms, or get 50% drops from breaking small **brown/red mushrooms**. Cooks in **2.5 seconds** (**3 hunger** cooked) — long bundles built to soak up broth.
- **Bok Choy (greens)**: [farm on farmland or gather wild greens](#crops_trees) (default grass drop rate 2%; 15% default in Simple Mode). Cooks whole in **2.5 seconds** (**3 hunger**) for the freshest bite at a spicy table.
- **Lotus root**: **50%** drop from breaking **lily pads** (shears drop lily pads instead). Whole roots cannot go into the pot — slice on a [cutting board](#board) with a kitchen knife in 3 cuts (all slices drop at once on the final cut), or use a stonecutter to get **3 lotus root slices** at once. Slices simmer for **5 seconds**, and cooked lotus root slices restore 3 hunger.
- **Raw squid**: dropped by squids and glow squids (1–2, +0–1 per Looting). Whole squid must be scored once into **3 squid rolls** before cooking (**5 seconds**, **4 hunger** cooked), curling up neatly in hot broth.
- All cook identically in furnaces (10 s), smokers (5 s), and campfires (30 s).

{{recipe:enoki_mushroom,lotus_root_slice,squid_roll,cooked_enoki_mushroom,cooked_greens,cooked_lotus_root_slice,cooked_squid_roll}}

:::tip
With coal and Clear Broth by default, enoki mushrooms and bok choy finish in **2.5 s**, just like beef loin slices and tripe. Lotus root slices and squid rolls take 5 s, while dried tofu and wide potato noodles take 7.5 s. Slice whole lotus root and whole raw squid before putting them in the pot.
:::

## Egg fried rice {#egg_fried_rice}{{since:0.2.2-alpha}}

{{icons:egg_fried_rice}}

1. Shapelessly craft **1 wheat + 1 egg + 1 scallion + 1 bowl** for **1 Egg Fried Rice**.
2. Restores **7 hunger** — fluffy gold-and-white grains flecked with fresh green scallion, ideal for soothing spice.
3. Egg fried rice is **ready to eat** and does not go in the pot; the bowl is part of the meal.

{{recipe:egg_fried_rice}}

## Chili pepper {#chili_pepper}{{since:0.2.2-alpha}}

{{icons:chili_pepper,millet_chili}}

1. **Source**: [grow on farmland or harvest wild chili peppers in plains/jungles](#crops_trees), or break **grass** (2% sparse fallback; 15% in Simple Mode).
2. Eat raw for 1 hunger, or cut once on a [cutting board](#board) / stonecutter / dry-grind **2 turns on the Stone Mill** to get **2 Chopped Millet Chili**.
3. **Chopped Millet Chili** is the 14th seasoning at the [Sauce Station](sauce.html#seasoning), granting **Strength I for 8 s**.
4. Most importantly, **turn up Spicy Red Broth heat**: hold a chili pepper and **right-click the red broth area** up to Level 3 Extreme Spicy; cool down with ice (see [Stoves & Hotpots](hotpot.html#soup)).

{{recipe:millet_chili}}

:::warn
**Chili peppers and millet chili never go into the pot**: right-clicking a pot with them only adjusts red broth heat or prompts you.
:::

## Houttuynia root {#zhe_er_gen}{{since:0.2.2-alpha}}

{{icons:zhe_er_gen,zhe_er_gen_slice,cooked_zhe_er_gen_slice,minced_zhe_er_gen}}

1. **Source**: [grow on farmland or gather wild houttuynia in lush forests / riverbanks](#crops_trees), or break **grass** (2% sparse fallback; 15% in Simple Mode).
2. Crunchy white **Houttuynia Root (fish mint)** edible raw (1 hunger) with an unmistakable botanical punch.
3. Slice once on a [cutting board](#board) or stonecutter into **3 houttuynia slices** (whole roots must be sliced before entering the pot).
4. **Houttuynia slices** simmer **10 seconds (200 ticks)** into **cooked houttuynia slices** (3 hunger), or roast normally.
5. Pound a whole root **3 times with a rolling pin** on the cutting board for **2 minced houttuynia**.
6. **Minced Houttuynia** is the 15th seasoning at the [Sauce Station](sauce.html#seasoning): grants **Resistance I for 10 s** and **cures Poison**.

{{recipe:zhe_er_gen_slice,cooked_zhe_er_gen_slice}}

:::tip
**Mellowed by simmering**: raw houttuynia is bold, whereas cooking for 10 seconds leaves a mild sweet finish.
:::

## Chicken feet & boneless chicken feet {#chicken_feet}{{since:0.3.1-alpha}}

{{icons:chicken_feet,cooked_chicken_feet,boneless_chicken_feet,cooked_boneless_chicken_feet}}

- **Source**: killing **adult chickens** has a **50%** base chance to drop 1–2 **Raw Chicken Feet** (+10% per Looting level; fire kills drop cooked chicken feet; configurable).
- **Deboning**: slice raw chicken feet once on a [cutting board](#board) or **stonecutter** to yield 1 **Boneless Chicken Feet**.
- **Cooked chicken feet** (7.5 s pot / furnace) restore **3** hunger; **cooked boneless chicken feet** (faster 5 s cook) restore **4** hunger — tender collagen made for dry dipping spices.

{{recipe:boneless_chicken_feet,cooked_chicken_feet,cooked_boneless_chicken_feet}}

## Standalone orange trees & 9 crops {#crops_trees}{{since:0.3.1-alpha}}

{{icons:orange_log,orange_wood,stripped_orange_log,stripped_orange_wood,orange_leaves,orange_sapling}}

- **Standalone orange trees**: naturally spawn in Forests, Flower Forests, Plains, Meadows, and Jungles — vanilla oak and dark oak leaves no longer drop oranges. Right-click **Orange Logs / Wood** with an axe to strip them (burn into charcoal or craft 4 oak planks). Trees grow into compact orchard canopies with **1 exposed trunk block** beneath a **`3×3×2` main crown** (optional **1 top leaf block**) reachable from the ground; **Orange Leaves** mature through green → flowering → unripe citrus → ripe fruit (bonemeal works), yielding **1–2 {{i:orange}}** on right-click. Azalea-style transparent leaf textures obey vanilla Fast / Fancy graphics, allow players and mobs to pass gently through leaves (~**1/5** cobweb drag), drop **Orange Saplings** when broken (recoverable intact via shears / Silk Touch), and wave gently under shaders alongside saplings.
- **9 plantable farmland crops**: {{i:scallion}}, {{i:cilantro}}, {{i:soybean}}, {{i:garlic}}, {{i:tomato}}, {{i:chili_pepper}}, {{i:peanut}}, {{i:greens}}, and {{i:zhe_er_gen}} **require no separate seeds** — simply right-click farmland with the crop itself (bonemeal supported; drops 2–4 upon maturity; growth rate & bonemeal toggled in Config under "Crops & Orange Tree").
- **Crop Growth Rate**: adjustable under "**Advanced → Crops & Orange Tree**" (default `1`, range `0–10`). When set to `10`, each random tick runs 10 growth attempts (no longer 1 short), still judged by the original probability without guaranteeing a growth stage or instant maturity every time.

**Growth stages**: all nine crops have refreshed looks for seedlings, sprouting leaves, late growth stages, and wild plants. Tomatoes with yellow blossoms on farmland are not ripe yet—wait until the fruit turns red. Wild plants have their own distinct appearance rather than being the next growth stage of farmland crops.

**Recognizing ripe crops**: look for white stalks on scallions, branched leaf clusters on cilantro, and golden-brown pods on soybeans. Garlic tips curve outward as outer leaves begin to yellow; tomatoes grow round red fruit and chili peppers hang slender red pods. Peanuts show low compound leaves and yellow flowers without pods poking above ground. Greens form a pale-stemmed rosette, and houttuynia blooms with small white flowers among heart-shaped leaves.

{{img:crops_ripe.png|Left to right: top row Scallion, Cilantro, Soybean; middle row Garlic, Tomato, Chili Pepper; bottom row Peanut, Greens, Houttuynia.}}

- **Wild plants & grass fallback**: **wild** clusters spawn naturally across plains/forest/savanna/jungle/riverbank biomes with vanilla small-flower tags for grass blending and shader waving, dropping 1–2 starter crops (shears / Silk Touch collect the decorative bush). With "Crops Replace Grass Drops" active (default on), breaking grass acts only as a sparse fallback (**2%** each); disabling it or switching to Simple Mode restores the old rates (15%–25%) for ingredients still using the default rate. After saving in Config, run `/reload` to rebuild loot tables. Enoki (mushrooms) and lotus root (lily pads) keep their original gathering methods.

:::tip
**Where to find wild crops**: look for Scallions in Plains and Meadows, and Bok Choy in Plains or Flower Forests; Soybeans in regular Forests and both Birch Forests, with Cilantro also in Flower Forests and regular Rivers. Garlic favors non-snowy Taigas, Meadows, and Cherry Groves; Tomatoes grow in Savannas and Peanuts also appear in Sparse Jungles; Chili Peppers grow in regular Jungles, Bamboo Jungles, and Wooded Badlands (no need to search bare Red Sand). Houttuynia grows in Swamps, Mangrove Swamps, lush forests, and regular Rivers. Newly generated wild crops are sparser; if you cannot find them right away, breaking grass still offers a fallback. Already-explored chunks are unaffected. <!--清单#248-->
:::

<!--guide-fallback:crops_grass_fallback-->

## Scallions & cilantro {#garnish}{{since:0.1.2-alpha}}

- **Source**: scallions, cilantro, garlic, tomatoes, and soybeans now grow via [farmland farming & wild clusters](#crops_trees), with a default 2% grass drop rate (in Simple Mode, 25% default for scallions and cilantro, 15% for the rest).
- Both are edible raw (1 hunger), used as [Sauce Station](sauce.html) seasonings, and cilantro crafts cilantro meatballs.
- Grass, lily pad, mushroom, cow, and chicken drop chances can all be configured in [Configurable values](faq.html#config) under "Loot Drop Chances" (tomatoes can be configured separately; run `/reload` after saving in Config or `/orientshotpot reload` after editing the file manually).
- **Cooked kelp**: boil vanilla kelp in the hotpot for **cooked kelp** (furnaces/smokers/campfires still make dried kelp), restoring 2 hunger.

## Hunger restoration reference

| Food | Raw | Cooked |
| --- | --- | --- |
| Tripe | 2 | 5 |
| Beef loin | 3 | 8 |
| Beef loin slice | 1 | 3 |
| Fatty beef roll / Mutton roll | 1 | 3 |
| Potato slice | 1 | 2 |
| Tofu (Cold / Hot) | 2 (Cold) | 2 (Hot) |
| Tofu Cube (Cold / Hot) | 1 (Cold) | 2 (Hot) |
| Soymilk bucket | 2 (returns empty bucket) | — |
| Beef / Pork / Mutton / Fish meatball | 1 | 3 |
| Cilantro meatballs (4 variants) | 1 | 4 |
| Soybean / Garlic / Garlic paste | 1 / 1 / 1 | — |
| Scallion / Cilantro / Tomato / Orange | 1 / 1 / 2 / 4 | — |
| Shrimp / Peeled shrimp / Shrimp paste | 1 / 1 / 1 | 3 / 3 / 4 |
| Cooked kelp | — | 2 |
| Raw ham sausage / Ham sausage | 1 | 3 |
| Ham sausage slice / Cooked slice | 1 | 2 |
| Raw / Crispy / Boiled crispy pork | 1 | 4 / 6 |
| Dried tofu / Cooked dried tofu | 2 | 4 |
| Tofu skin / Cooked tofu skin | 2 | 4 |
| Wide noodles / Cooked wide noodles | 1 | 4 |
| Sweet potato skin / Cooked skin | 1 | 4 |
| Enoki mushroom / Cooked enoki | 1 | 3 |
| Greens / Cooked greens | 1 | 3 |
| Lotus root / Slice / Cooked slice | 2 / 1 | 3 |
| Raw squid / Squid roll / Cooked roll | 2 / 1 | 4 |
| Egg fried rice | — | 7 |
| Chili pepper / Millet chili | 1 | — |
| Peanut / Crushed peanuts | 1 | — |
| Oyster sauce / Sesame paste | 1 / 2 | — |
| Houttuynia / Slice / Cooked slice | 1 / 1 | 3 |
| Minced houttuynia | 1 | — |
| Chicken feet / Cooked chicken feet | 1 | 3 |
| Boneless / Cooked boneless chicken feet | 1 | 4 |
| Greenfin Filefish (Whole) | 2 | 5 |
| Peeled Filefish | 2 | 6 |
| Crab (Whole) | 2 | 5 |
| Crab Meat | 2 | 6 |

:::tip
With coal and Clear Broth at default settings, remember four tiers: **2.5 s** for beef loin slices and tripe; **5 s** for fatty beef rolls, crab, and crab meat; **7.5 s** for crispy pork and chicken feet; **10 s** for whole beef loin, all eight meatballs, and houttuynia root slices. See "Pot Simmering" in [Recipe Collection](recipes.html) for other ingredients.
:::

## Common ingredient tags & wild plant toggles {#l1-ingredients}{{since:0.4.0-beta}}

This mod's ingredients and Iron Kitchen Knife expose common tags and automatically recognize equivalent items from other mods (such as {{i:tomato}}, {{i:soybean}}, scallions/onions, cilantro, garlic, peanuts, oranges, leafy greens, plain cold tofu, lotus root, raw shrimp, and kitchen knives). Hot tofu still slices only into hot tofu cubes and is never treated as cold tofu, and soymilk is never treated as milk. Server admins can use the `worldgen` server config group (master switch plus 9 individual wild plant switches, all enabled by default) to control whether specific wild plants generate naturally in new chunks; changes take effect immediately for newly generated chunks after `/orientshotpot reload` (without affecting existing chunks, farmland crops, orange trees, or grass drops).

## Optional cutting, broth & nutrition compatibility {#compat-cut}{{since:0.4.0-beta}}

With Farmer's Delight or Kaleidoscope Cookery installed, external knives work on this mod's cutting board and hang on the two-hook rack, while the Iron Kitchen Knife can also slice 10 signature hotpot ingredients on their cutting boards; raw tomatoes can still craft hotpot base or simmer in the pot. On the Kaleidoscope Cookery board, ingredients show staged cutting models step by step — after completing the required cuts, right-click once more to take out the finished result.

{{i:tomato_soup_bowl}} With Farmer's Delight installed, tomato sauce pours directly into an empty hotpot to yield Tomato Broth and return the empty bowl (likewise, bone broth pours Rich Stock and returns the empty bowl) without needing Clear Broth first. Regular Tomato Hotpot Base still requires Clear Broth.

{{i:tomato}} **Modpack ingredients & chili filtering**: tomatoes, scallions/onions, soybeans, peanuts, oranges, leafy greens, plain tofu, and raw shrimp carrying matching common tags work in their corresponding hotpot recipes (without blindly matching generic tags mixed with seeds). True hot chilies from other mods work on the cutting board or Stone Mill; the vanilla stonecutter recipe for Chopped Millet Chili still accepts only this mod's Chili Pepper, while mislabeled bell peppers and black pepper neither adjust red broth spice nor cut/mill into millet chili.

{{i:egg_fried_rice}} **Diet nutrition groups**: edible items provide optional tags across five nutrition groups — proteins, grains, vegetables, fruits, and sugars (for example, Egg Fried Rice counts toward both grains and proteins); eating works identically when no nutrition mod is installed.

:::tip
All integrations above are optional with zero hard dependencies. Selected versions of Farmer's Delight and Kaleidoscope Cookery / Tavern have been playtested on both sides on 1.21.1 and 1.20.1; modpack tags and Diet are verified against optional tag contracts.
:::

:::tip
**Butcher's Delight integration**: cleavers from Butcher's Delight Reborn can slice ingredients on the hotpot cutting board and hang on the two-hook rack, though they cannot be planted in the board's knife slot. Raw meat cuts come from the standalone food add-on rather than Reborn itself. With that food add-on installed, raw meat cuts can simmer in the pot into the add-on's original cooked meats, or be sliced on the cutting board into raw beef, porkchop, or mutton to use however you like. Neither mod is a required dependency.

**Butchery integration**: this is a separate mod. Five beef cuts, five pork cuts, and five mutton cuts can be sliced on the hotpot cutting board into minced beef, {{i:minced_pork}}, and minced mutton. Its cleavers and skinning knives can slice ingredients and hang on the two-hook rack, though not in the cutting board's knife slot. Its meat cuts simmer in the pot using their existing cooked recipes, and edible cuts can also be displayed on prep racks like other ingredients.

{{icons:cold_tofu,hot_tofu,soymilk_bucket}}

**TofuCraftReload integration**: Onigiri and Ceramic Bowls combined with Cold Tofu or Hot Tofu craft Tofu Rice, while Soymilk Buckets, glass bottles, and apples craft Apple Soymilk and return the empty bucket. Both recipes craft in a crafting table using TofuCraftReload's own methods and do not appear when that mod is absent.
:::


**0.4.1-beta**

- Retired plain water in old wooden vats no longer blocks soymilk buckets or the Stone Mill; existing soymilk, press lids, finished tofu, and unknown extra data are preserved.
- Soybean and garlic paste icons are shifted up 1 px (centered); the guide shows actual model renders for low/tall tables and the empty vat.
