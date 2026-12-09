// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** 同一鱼池只抽一次；开始抽取时固定新鱼的当次权重，不改其它鱼和虾的权重。 */
public final class FilefishFishing extends LootPoolEntryContainer {
    public static final ResourceLocation ID = HotPot.id("filefish_fishing");
    private static final MapCodec<FilefishFishing> CODEC = RecordCodecBuilder.mapCodec(instance ->
        commonFields(instance).apply(instance, FilefishFishing::new));
    public static final LootPoolEntryType TYPE = new LootPoolEntryType(CODEC);

    private FilefishFishing(List<LootItemCondition> conditions) { super(conditions); }

    @Override public LootPoolEntryType getType() { return TYPE; }

    @Override public boolean expand(LootContext context, Consumer<LootPoolEntry> accept) {
        if (!canRun(context)) return false;
        int weight = Config.lootFilefishFishingWeight();
        if (weight <= 0) return false;
        accept.accept(new LootPoolEntry() {
            // 与正常鱼条目的 quality=0 相同：鱼池种类的基础抽签不受幸运放大。
            @Override public int getWeight(float luck) { return weight; }

            @Override public void createItemStack(Consumer<ItemStack> drop, LootContext ctx) {
                drop.accept(new ItemStack(HotPotContent.FILEFISH));
            }
        });
        return true;
    }

    public static final class Builder extends LootPoolEntryContainer.Builder<Builder> {
        @Override protected Builder getThis() { return this; }
        @Override public FilefishFishing build() { return new FilefishFishing(getConditions()); }
    }
}
