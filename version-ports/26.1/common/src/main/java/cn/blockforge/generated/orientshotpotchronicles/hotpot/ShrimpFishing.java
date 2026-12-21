// 作者：mryt233
// mryt233 改：26.1 原版标识符类型。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.resources.Identifier;
import java.util.EnumSet;
import java.util.function.Consumer;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

/** 原鱼池中追加虾条目，不能另建额外掉落池。 */
public final class ShrimpFishing {
    public static final int WEIGHT = 20;
    public static final Identifier FISHING_FISH = Identifier.withDefaultNamespace("gameplay/fishing/fish");
    private ShrimpFishing() { }
    /** mryt233 改：先查全表，优先含原版鱼的池；其它非空池只作后备。 */
    public static final class Plan {
        private final EnumSet<FilefishFishing.Catch> present = EnumSet.noneOf(FilefishFishing.Catch.class);
        private int fallback = -1, fish = -1;

        public void nonEmpty(int index) { if (fallback < 0) fallback = index; }
        public void found(FilefishFishing.Catch kind) { present.add(kind); }
        public void found(int index, Item item) {
            if (fish < 0 && (item == Items.COD || item == Items.SALMON || item == Items.TROPICAL_FISH || item == Items.PUFFERFISH)) fish = index;
            for (var kind : FilefishFishing.Catch.values()) if (item == kind.item.get()) present.add(kind);
        }
        public int target() { return fish >= 0 ? fish : fallback; }
        public void append(Consumer<FilefishFishing.Builder> add) {
            if (target() < 0) return;
            for (var kind : new FilefishFishing.Catch[]{FilefishFishing.Catch.SHRIMP, FilefishFishing.Catch.FILEFISH, FilefishFishing.Catch.CRAB}) {
                if (present.add(kind)) add.accept(new FilefishFishing.Builder(kind));
            }
        }
    }

    /** 保留旧扩展的静态构造接口；本模组注入使用 Plan。 */
    @Deprecated
    public static java.util.Optional<LootItem.Builder<?>> crabEntry() {
        int weight = Config.lootCrabFishingWeight();
        return weight <= 0 ? java.util.Optional.empty()
            : java.util.Optional.of(LootItem.lootTableItem(HotPotContent.CRAB).setWeight(weight));
    }
    // mryt233 改（2026-11-13，4K）：改读配置中的钓鱼出虾权重；权重为 0 时仍保留条目，仅权重为 0 不会被抽中。
    @Deprecated
    public static LootItem.Builder<?> entry() {
        return LootItem.lootTableItem(HotPotContent.SHRIMP)
            .setWeight(Math.max(0, Config.lootShrimpFishingWeight()));
    }
}
