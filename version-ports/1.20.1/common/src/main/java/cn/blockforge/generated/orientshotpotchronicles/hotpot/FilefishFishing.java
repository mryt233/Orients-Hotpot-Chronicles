// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.google.gson.*;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.Item;

import java.util.List;
import java.util.function.Consumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntry;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryContainer;
import net.minecraft.world.level.storage.loot.entries.LootPoolEntryType;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

/** mryt233 改：沿用旧条目 ID 和无参数格式；每个候选在本次抽取开始时固定权重。 */
public final class FilefishFishing extends LootPoolEntryContainer {
    public static final ResourceLocation ID = HotPot.id("filefish_fishing");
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
    // mryt233 改：旧无 catch 的鱼池条目保持原义。
    static final Serializer<FilefishFishing> SERIALIZER = new Serializer<FilefishFishing>() {
        @Override public void serializeCustom(JsonObject json, FilefishFishing entry, JsonSerializationContext context) {
            if (entry.kind != Catch.FILEFISH) json.addProperty("catch", entry.kind.id);
        }
        @Override public FilefishFishing deserializeCustom(JsonObject json, JsonDeserializationContext context,
                                                            LootItemCondition[] conditions) {
            String id = net.minecraft.util.GsonHelper.getAsString(json, "catch", "filefish");
            for (Catch kind : Catch.values()) if (kind.id.equals(id)) return new FilefishFishing(conditions, kind);
            throw new JsonSyntaxException("未知鱼池条目：" + id);
        }
    };
    public static final LootPoolEntryType TYPE = new LootPoolEntryType(SERIALIZER);
    private FilefishFishing(LootItemCondition[] conditions, Catch kind) {
        super(conditions);
        this.kind = kind;
    }
    @Override public LootPoolEntryType getType() { return TYPE; }

    @Override public boolean expand(LootContext context, Consumer<LootPoolEntry> accept) {
        if (!canRun(context)) return false;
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
        @Override public FilefishFishing build() { return new FilefishFishing(getConditions(), kind); }
    }
}
