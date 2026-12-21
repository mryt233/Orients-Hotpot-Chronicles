// mryt233 改：0.4.3-beta 适配 1.16.5。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
// mryt233 改（2026-11-11）：仅将槽位字段访问转给 HotPotSlots，职责与执行顺序不变。
import cn.blockforge.orient.framework.compat.ItemData;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ExperienceOrb;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

/**
 * 服务端烹饪推进与出锅结算（从 {@link HotPotBlockEntity} 抽出）。
 * 只负责「熟度怎么涨、熟了怎么换、经验怎么给」，不碰渲染、不碰存档格式。
 * 状态由 {@link HotPotSlots} 持有，通过部件访问。
 * 作者：mryt233 */
final class HotPotCookingRun {
    private HotPotCookingRun() {
    }

    /** 每服务端 tick 调用：修状态、跟槽位变化、按热源和汤底推进熟度。 */
    static void tick(HotPotBlockEntity be, Level world) {
        if (be.cookingTick || be.isRemoved()) return;
        be.cookingTick = true;
        try {
            advance(be, world);
        } finally {
            be.cookingTick = false;
        }
    }

    private static void advance(HotPotBlockEntity be, Level world) {
        if (be.needsVisualRepair) {
            be.needsVisualRepair = false;
            be.repairVisualState();
            be.recomputeCookTimes();   // 读档时查不到配方，这里补算（代码检查 B3）
        }
        // mryt233 改（2026-11-10）：只补旧档缺失的时间，既有任务保留自己的快照。
        if (be.slots.cookRevision() != HotPotCooking.cookRevision()) {
            be.recomputeCookTimes();
            be.syncPending = true;
        }
        be.trackSlotChanges();
        cook(be, world);
        if (be.syncPending && !be.isRemoved()) {
            be.markDirtyAndSync();     // 这一刻的改动只同步一次（代码检查 W3）
        }
    }

    // mryt233 改：灶火需求和推进共用已知湿区掩码；未知汤底保留，但不视作可烹。
    static boolean hasCookableRaw(HotPotBlockEntity be) {
        PotLayout layout = be.layout();
        int wetSides = 0;
        for (int side = 0; side < layout.sides(); side++) {
            if (Soups.byIndex(be.baseOfSide(side)) != null) wetSides |= 1 << side;
        }
        return be.slots.hasRawIn(layout, wetSides);
    }

    private static SoupDef[] soupsFor(HotPotBlockEntity be, PotLayout layout) {
        SoupDef[] soups = new SoupDef[PotLayout.MAX_SIDES];
        for (int side = 0; side < layout.sides(); side++) soups[side] = Soups.byIndex(be.baseOfSide(side));
        return soups;
    }

    private static void cook(HotPotBlockEntity be, Level world) {
        StoveBlockEntity stove = be.stoveBelow();
        boolean stoveHeat = stove != null && stove.burning();
        // r102：独立锅摆在点着的篝火（热源标签）上也能煮，速度同灶台烧煤，不耗燃料
        boolean openFire = stove == null && be.heatSourceBelow();
        be.updateStandaloneBoilingVisual((stoveHeat || openFire) && be.hasSoup());
        if (!be.hasPot() || !(stoveHeat || openFire) || !be.hasSoup()) {
            return;
        }
        int warmthDuration = Config.warmthDuration();
        if (openFire && warmthDuration > 0 && world.getGameTime() % Math.max(1, Config.warmthIntervalTicks()) == 0L) {
            StoveBlockEntity.giveWarmth(world, be.getBlockPos(), warmthDuration);   // 围锅回血，同灶台（用户要）
        }
        // mryt233 改：沸腾与围锅回血照常；没有待处理槽时不再构造汤底和速度数组。
        boolean canCookRaw = openFire || stoveHeat && stove.burnTicks() > 0;
        if (!be.slots.hasCandidates(canCookRaw)) return;
        float power = stoveHeat ? stove.power() : HotPotBlockEntity.OPEN_FIRE_POWER;
        PotLayout layout = be.layout();   // 这一刻的格局只取一次（代码检查 W2）
        // mryt233 改（2026-11-07）：每边的汤底与速度只取一次。
        // 以前在 81 格循环里逐格 soup.speedMul()，等于每刻做 81 次配置树遍历。
        SoupDef[] soups = soupsFor(be, layout);
        float[] speedMul = new float[PotLayout.MAX_SIDES];
        int wetSides = 0;
        for (int side = 0; side < layout.sides(); side++) {
            if (soups[side] != null) {
                wetSides |= 1 << side;
                speedMul[side] = soups[side].speedMul();
            }
        }
        int generation = be instanceof StoveBlockEntity ? ((StoveBlockEntity) be).potGeneration() : 0;
        boolean dirty = false;
        // mryt233 改：只复用本刻连续同种熟食的否定结果，不跨其他处理或回调，换代下刻即查。
        Item inert = null;
        // mryt233 改：仍按原槽号顺序推进，同刻熟成的槽不会再被久煮一次。
        for (int word = 0; word < 2; word++) {
            long bits = be.slots.cookCandidates(layout, wetSides, word, canCookRaw);
            while (bits != 0) {
                int bit = Long.numberOfTrailingZeros(bits);
                int slot = (word << 6) + bit;
                bits &= bits - 1;
                ItemStack stack = be.slots.ingredients().getItem(slot);
                if (be.slots.cooked()[slot]) {
                    if (stack.isEmpty()) {
                        be.slots.overcook()[slot] = 0;
                        inert = null;
                    } else if (stack.getItem() != inert) {
                        if (HotPotCooking.canOvercook(world, stack.getItem())) {
                            inert = null;
                            int sideIndex = layout.sideOfSlot(slot);
                            if (sideIndex == PotLayout.NONE || soups[sideIndex] == null) continue;
                            dirty = true;
                            if (overcook(be, world, slot, stack)) {
                                // mryt233 改：奖励函数可能拆锅、清汤或关火。环境改变时不可沿用旧快照推进后槽。
                                if (be.isRemoved() || !be.hasPot() || be.layout() != layout || be.stoveBelow() != stove
                                        || (be instanceof StoveBlockEntity && ((StoveBlockEntity) be).potGeneration() != generation)
                                        || (openFire ? !be.heatSourceBelow() : !stove.burning()
                                            || (stove.burnTicks() > 0) != canCookRaw || stove.power() != power)) return;
                                for (int side = 0; side < layout.sides(); side++) {
                                    if (Soups.byIndex(be.baseOfSide(side)) != soups[side]) return;
                                }
                            }
                        } else {
                            inert = stack.getItem();
                        }
                    }
                } else if (canCookRaw) {
                    inert = null;
                    int side = layout.sideOfSlot(slot);
                    if (stack.isEmpty() || side == PotLayout.NONE || soups[side] == null) continue;
                    be.slots.advanceCook(slot, power, speedMul[side]);
                    dirty = true;
                    if (be.slots.doneness()[slot] >= HotPotCooking.FULL_DONE) {
                        complete(be, world, slot, soups[side], stack);
                    }
                }
                // 完成事件可触发同步的成就奖励函数；重读尚未走过的候选，不能重复处理当前槽。
                if (be.slots.candidatesDirty()) {
                    long later = bit == 63 ? 0L : -1L << (bit + 1);
                    bits = be.slots.cookCandidates(layout, wetSides, word, canCookRaw) & later;
                }
            }
        }
        if (dirty && world.getGameTime() % 10L == 0L) {
            be.markCookingProgress();
        }
    }

    // mryt233 改：仅覆盖自己的风味组件，清汤和零辣度都清掉旧辣度。
    static void applyBroth(ItemStack result, SoupDef soup, int spicy) {
        ItemData.set(result, HotPotContent.COOKED_IN_SOUP, SoupIds.cookedKey(soup.id()));
        if (soup.spicy() && spicy > 0) ItemData.set(result, HotPotContent.SPICY_LEVEL, spicy);
        else ItemData.remove(result, HotPotContent.SPICY_LEVEL);
    }

    /** 煮熟瞬间原地换成熟食，成品等待玩家从同一槽位取走。 */
    private static void complete(HotPotBlockEntity be, Level world, int slot, SoupDef soup, ItemStack raw) {
        ItemStack result = HotPotCooking.finishWithSoup(world, raw, soup);
        be.slots.xpValue()[slot] = HotPotCooking.xpFor(world, raw, result);
        // mryt233 改（2026-11-05，r136a）：熟了的菜记下自己是在哪种汤底里煮出来的，
        // 红汤煮的还记下那一格所在那一边的辣度档位；吃的时候按这两样给风味加成（LivingEntityEatMixin）。
        applyBroth(result, soup, soup.spicy() ? be.spicyOfSlot(slot) : 0);
        FilefishPairing.mark(raw, result, soup);
        // 库存与变化快照各持一份独立拷贝，任何一方被清空都不会连带抹掉另一方。
        if (be.slots.overcookTotal()[slot] == 0 && HotPotCooking.canOvercook(world, result.getItem())) {
            be.slots.overcookTotal()[slot] = HotPotCooking.overcookTicks(world, result.getItem());
        }
        // finishWithSoup 各分支均返回独立栈，replaceCooked 另存快照。
        be.slots.replaceCooked(slot, result);
        be.slots.doneness()[slot] = HotPotCooking.FULL_DONE;
        be.slots.overcook()[slot] = 0;   // mryt233 改（2026-11-04）：煮熟那一刻重新开始算「煮过头」
        be.syncPending = true;   // 一刻结束统一同步（代码检查 W3）
    }

    /**
     * mryt233 改（2026-11-04）：熟食在锅里继续煮过头就换掉（豆腐 → 豆腐块）。
     * 只有登记过 {@link HotPotCooking#overcook} 的熟食会累加；到配置的总刻数就原地换成过头产物，份数不变。
     * 计时存在 {@code be.slots.overcook()[]}，会进存档，重启不丢。返回 true 表示已进入附近玩家通知路径，需要核对锅体状态。
     */
    private static boolean overcook(HotPotBlockEntity be, Level world, int slot, ItemStack current) {
        // mryt233 改：调用前已跳过无汤侧，不为未推进的格子标脏。
        be.slots.overcook()[slot]++;
        // 「overcook_ticks」是从下锅算起的总刻数，减去煮熟本身用的那段才是煮熟后还要煮多久
        int total = be.slots.overcookTotal()[slot];
        if (total <= 0) {
            total = HotPotCooking.overcookTicks(world, current.getItem());
            be.slots.overcookTotal()[slot] = total;
        }
        int afterCook = Math.max(1, total - Math.max(1, be.slots.cookDur()[slot]));
        if (be.slots.overcook()[slot] < afterCook) return false;
        ItemStack result = HotPotCooking.overcookResult(world, current.getItem());
        if (result.isEmpty()) return false;
        result.setCount(Math.max(1, current.getCount()));
        // mryt233 改（2026-11-05，r136a）：碎掉的豆腐块也是在原来那锅汤里煮出来的，汤底 / 辣度组件跟着带过去
        String cookedIn = ItemData.get(current, HotPotContent.COOKED_IN_SOUP);
        if (cookedIn != null) {
            ItemData.set(result, HotPotContent.COOKED_IN_SOUP, cookedIn);
            int spicy = ItemData.getOrDefault(current, HotPotContent.SPICY_LEVEL, 0);
            if (spicy > 0) {
                ItemData.set(result, HotPotContent.SPICY_LEVEL, spicy);
            }
        }
        // mryt233 改（2026-11-05，r136a）：热豆腐在锅里煮过头碎成豆腐块，给锅边 8 格内的玩家记一条「豆腐久煮」成就
        be.slots.replaceCooked(slot, result);
        be.slots.overcook()[slot] = 0;
        be.slots.doneness()[slot] = HotPotCooking.FULL_DONE;
        be.syncPending = true;
        // mryt233 改：进度奖励可同步改槽。先提交完整成品状态，回调返回后不再覆写该槽。
        if (!cn.blockforge.orient.framework.compat.LegacyGame.is(result, HotPotContent.HOT_TOFU_CUBE)) return false;
        fireNearbyCriterion(world, be);
        return true;
    }

    /**
     * mryt233 改（2026-11-05，清单 #121/#126）：玩家从锅里把这件熟食拿走 / 夹走 / 盛进碗时补的成就——
     * 三样熟虾算「偏爱（煮虾）」，热豆腐块算「豆腐久煮（煮过头）」。
     */
    static void fireTakeCriteria(Player player, ItemStack stack) {
        if (player == null || stack.isEmpty()) {
            return;
        }
        if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.COOKED_SHRIMP) || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.COOKED_PEELED_SHRIMP)
            || cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.COOKED_SHRIMP_PASTE)) {
            HotPotCriterion.fire(player, "cook_shrimp");
        } else if (cn.blockforge.orient.framework.compat.LegacyGame.is(stack, HotPotContent.HOT_TOFU_CUBE)) {
            HotPotCriterion.fire(player, "tofu_overcook");
        }
    }

    /** 锅边 8 格内的玩家都记一次「这样东西是从锅里煮出来的」类成就（r136a，豆腐煮过头用）。 */
    private static void fireNearbyCriterion(Level world, HotPotBlockEntity be) {
        if (world.isClientSide) {
            return;
        }
        // mryt233 改（1.20.1 适配）：1.20.1 没有 AABB.encapsulatingFullBlocks，用两个角点构造同一个包围盒
        BlockPos min = be.getBlockPos().offset(-8, -8, -8);
        BlockPos max = be.getBlockPos().offset(8, 8, 8);
        AABB box = new AABB(
            min.getX(), min.getY(), min.getZ(), max.getX() + 1, max.getY() + 1, max.getZ() + 1);
        for (Player nearby : world.getEntitiesOfClass(Player.class, box)) {
            HotPotCriterion.fire(nearby, "tofu_overcook");
        }
    }

    /** 取出成品时结算经验，经验球在锅的位置生成。 */
    static void grantTakeXp(HotPotBlockEntity be, Player player, int slot, int count) {
        ItemStack taken = settleTake(be, slot, count);
        if (!taken.isEmpty()) be.notifyTaken(player, taken);
    }

    // mryt233 改：筷子直接进食时先结算，再在吃完、判定冷热和返还容器后通知。
    static ItemStack settleTake(HotPotBlockEntity be, int slot, int count) {
        Level world = be.getLevel();
        if (world == null || world.isClientSide || count <= 0
            || slot < 0 || slot >= HotPotBlockEntity.SLOTS || !be.slots.cooked()[slot]) {
            return ItemStack.EMPTY;
        }
        // mryt233 改：奖励可能立即换料，专用进度只看本次取出的那份。
        ItemStack taken = be.slots.tracked()[slot].copy();
        float xp = be.slots.xpValue()[slot];
        ItemStack remaining = be.slots.ingredients().getItem(slot);
        if (remaining.isEmpty()) be.resetSlot(slot, ItemStack.EMPTY);
        else be.slots.tracked()[slot] = remaining.copy();
        grant(be, xp, count);
        be.setChanged();
        return taken;
    }

    /** 直接按份给经验（已经知道自己取走了几份时用）。 */
    static void grantExperience(HotPotBlockEntity be, float perItem, int count) {
        grant(be, perItem, count);
    }

    private static void grant(HotPotBlockEntity be, float perItem, int count) {
        be.slots.pendingXp(be.slots.pendingXp() + perItem * count);
        int whole = (int) be.slots.pendingXp();
        if (whole > 0) {
            be.slots.pendingXp(be.slots.pendingXp() - whole);
            Level world = be.getLevel();
            if (world instanceof ServerLevel) {
                cn.blockforge.orient.framework.compat.LegacyGame.awardExperience((ServerLevel) world, Vec3.atCenterOf(be.getBlockPos()).add(0.0, 0.7, 0.0), whole);
            }
        }
    }
}
