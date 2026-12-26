// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.network;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.ConditionalCraftingRecipe;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import io.netty.handler.codec.DecoderException;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.*;

/** 仅用于 26.x 的 config 自定义包末尾。旧格式逐条紧邻，没有单条字节长度。 */
final class RecipeSnapshotReader {
    private static final String AIR = "Ingredient can't contain air";
    private static final String EMPTY = "Ingredients can't be empty";

    private RecipeSnapshotReader() {}

    private static boolean invalidIngredient(UnsupportedOperationException failure) {
        return AIR.equals(failure.getMessage()) || EMPTY.equals(failure.getMessage());
    }

    static List<RecipeHolder<?>> read(RegistryFriendlyByteBuf buf, int limit) {
        int count = ByteBufCodecs.readCount(buf, limit);
        if (count < 0) throw new DecoderException("Negative recipe count: " + count);
        var accepted = new ArrayList<RecipeHolder<?>>(count);
        int skipped = 0;
        for (int i = 0; i < count; i++) {
            int start = buf.readerIndex();
            try {
                accepted.add(RecipeHolder.STREAM_CODEC.decode(buf));
            } catch (UnsupportedOperationException failure) {
                if (!invalidIngredient(failure)) throw failure;
                int failedAt = buf.readerIndex();
                buf.readerIndex(start);
                Identifier id = buf.readIdentifier();
                if (!skipKnownBody(buf, failedAt, failure.getMessage())) {
                    // 当前帧的末尾就是快照末尾。不扫描字节猜下一个 ID，也不沿用旧世界的配方。
                    buf.skipBytes(buf.readableBytes());
                    HotPot.LOGGER.warn("[hotpot] {} at recipe {} ({}/{}). Unknown boundary, omitted this and "
                        + "the remaining {} recipes. Kept {}/{} and config.", failure.getMessage(), id, i + 1,
                        count, count - i - 1, accepted.size(), count);
                    return accepted;
                }
                if (++skipped <= 3) HotPot.LOGGER.warn("[hotpot] Skipped client recipe {}: {}", id, failure.getMessage());
            }
        }
        if (skipped > 0) HotPot.LOGGER.warn("[hotpot] Skipped {} of {} client recipes with invalid ingredients", skipped, count);
        return accepted;
    }

    // mryt233 改：仅在原版已拒绝原料后复核。使用当前连接的编解码器，逐字段走到该条末尾。
    private static boolean skipKnownBody(RegistryFriendlyByteBuf buf, int failedAt, String reason) {
        try {
            var serializers = ByteBufCodecs.registry(Registries.RECIPE_SERIALIZER);
            var type = serializers.decode(buf);
            boolean conditional = false;
            while (type == ConditionalCraftingRecipe.SERIALIZER) {
                conditional = true;
                ByteBufCodecs.STRING_UTF8.decode(buf);
                ByteBufCodecs.BOOL.decode(buf);
                type = serializers.decode(buf);
            }
            boolean shaped = type == ShapedRecipe.SERIALIZER;
            boolean shapeless = type == ShapelessRecipe.SERIALIZER;
            boolean cooking = type == SmeltingRecipe.SERIALIZER || type == BlastingRecipe.SERIALIZER
                || type == SmokingRecipe.SERIALIZER || type == CampfireCookingRecipe.SERIALIZER;
            if (!shaped && !shapeless && (conditional || (!cooking && type != StonecutterRecipe.SERIALIZER))) {
                return false;
            }
            Recipe.CommonInfo.STREAM_CODEC.decode(buf);
            if (cooking) AbstractCookingRecipe.CookingBookInfo.STREAM_CODEC.decode(buf);
            if (shaped || shapeless) CraftingRecipe.CraftingBookInfo.STREAM_CODEC.decode(buf);
            int slots = 1;
            if (shaped) {
                int width = buf.readVarInt();
                int height = buf.readVarInt();
                // 大工作台按实际列、行和列表长度交叉校验。每格至少一个字节，不按声明值分配数组。
                slots = ByteBufCodecs.readCount(buf, buf.readableBytes());
                if (width < 1 || height < 1 || slots != (long) width * height) return false;
            } else if (shapeless) {
                ItemStackTemplate.STREAM_CODEC.decode(buf);
                slots = ByteBufCodecs.readCount(buf, buf.readableBytes());
                if (slots < 1) return false;
            }
            if (slots > buf.readableBytes() || !verifySlots(buf, slots, shaped, failedAt, reason)) return false;
            if (!shapeless) ItemStackTemplate.STREAM_CODEC.decode(buf);
            if (cooking) {
                ByteBufCodecs.FLOAT.decode(buf);
                ByteBufCodecs.INT.decode(buf);
            }
            return true;
        } catch (RuntimeException unreadable) {
            // 仅限已拒绝条目的边界复核。正常读取中出现截断、超限或其他异常仍会抛出。
            return false;
        }
    }

    private static boolean verifySlots(RegistryFriendlyByteBuf buf, int slots, boolean optional, int failedAt, String reason) {
        boolean matched = false;
        for (int i = 0; i < slots; i++) {
            int start = buf.readerIndex();
            try {
                if (optional) Ingredient.OPTIONAL_CONTENTS_STREAM_CODEC.decode(buf);
                else Ingredient.CONTENTS_STREAM_CODEC.decode(buf);
            } catch (UnsupportedOperationException badSlot) {
                int end = buf.readerIndex();
                if (!invalidIngredient(badSlot)) return false;
                if (!matched && (end != failedAt || !reason.equals(badSlot.getMessage()))) return false;
                // 仅信任直接列出的物品。标签和平台自定义原料标记都不能用原版集合长度推断。
                buf.readerIndex(start);
                if (buf.readVarInt() <= 0) return false;
                buf.readerIndex(start);
                var items = ByteBufCodecs.holderSet(Registries.ITEM).decode(buf).unwrap().right();
                if (buf.readerIndex() != end || items.isEmpty()) return false;
                if (EMPTY.equals(badSlot.getMessage())) {
                    if (optional || !items.get().isEmpty()) return false;
                } else if (!items.get().contains(Items.AIR.builtInRegistryHolder())) {
                    return false;
                }
                matched = true;
            }
        }
        return matched;
    }
}
