// mryt233 改：0.4.2-beta 适配 26.3。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.mojang.serialization.MapCodec;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Optional;
import java.util.function.Consumer;
import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.functions.LootItemFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** mryt233 改：沿用旧条目 ID 和无参数格式；每个候选在本次抽取开始时固定权重。 */
public final class FilefishFishing extends LootPoolEntryContainer {
    public static final Identifier ID = HotPot.id("filefish_fishing");
    public enum Catch implements StringRepresentable {
        FILEFISH("filefish", Config::lootFilefishFishingWeight, () -> HotPotContent.FILEFISH),
        SHRIMP("shrimp", Config::lootShrimpFishingWeight, () -> HotPotContent.SHRIMP),
        CRAB("crab", Config::lootCrabFishingWeight, () -> HotPotContent.CRAB);

        final String id;
        final IntSupplier weight;
        final Supplier<Item> item;

        Catch(String id, IntSupplier weight, Supplier<Item> item) {
            this.id = id;
            this.weight = weight;
            this.item = item;
        }

        @Override public String getSerializedName() { return id; }
    }

    final Catch kind;
    public Catch kind() { return kind; }
    public static final MapCodec<FilefishFishing> CODEC = RecordCodecBuilder.mapCodec(instance ->
        commonFields(instance).and(StringRepresentable.fromEnum(Catch::values)
            .optionalFieldOf("catch", Catch.FILEFISH).forGetter(entry -> entry.kind))
            .apply(instance, FilefishFishing::new));

    // mryt233 改：26.3 外层统一应用原版条件与修饰器，只由本条目决定一次鱼池权重。
    private FilefishFishing(Optional<Holder<LootItemCondition>> condition, Optional<Holder<LootItemFunction>> modifier, Catch kind) {
        super(condition, modifier);
        this.kind = kind;
    }

    @Override public MapCodec<FilefishFishing> codec() { return CODEC; }

    @Override protected boolean expandRaw(LootContext context, Consumer<LootPoolEntry> accept) {
        int weight = kind.weight.getAsInt();
        if (weight <= 0) return false;
        accept.accept(new LootPoolEntry() {
            // 与正常鱼条目的 quality=0 相同：鱼池种类的基础抽签不受幸运放大。
            @Override public int getWeight(float luck) { return weight; }

            @Override public void createItemStack(Consumer<ItemStack> drop, LootContext ctx) {
                drop.accept(new ItemStack(kind.item.get()));
            }
        });
        return true;
    }

    public static final class Builder extends LootPoolEntryContainer.Builder<Builder> {
        private final Catch kind;
        public Builder() { this(Catch.FILEFISH); }
        public Builder(Catch kind) { this.kind = java.util.Objects.requireNonNull(kind); }
        @Override protected Builder getThis() { return this; }
        @Override public FilefishFishing build() { return new FilefishFishing(getCondition(), getModifier(), kind); }
    }
}
