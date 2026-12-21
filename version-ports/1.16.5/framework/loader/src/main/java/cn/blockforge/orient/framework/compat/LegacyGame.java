// 作者：mryt233
package cn.blockforge.orient.framework.compat;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.Tag;
import net.minecraft.tags.TagCollection;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/** 1.16.5 的动态标签视图：不把不存在的外部标签登记成必需标签。 */
public final class LegacyGame {
    public static final int NOTIFY_CLIENTS = 2;
    public static final int UPDATE_ALL = 3;
    public static final int BREAK_PARTICLES = 2001;

    private LegacyGame() {}

    public static void spawnBlockDrop(net.minecraft.world.level.Level level,
                                      Supplier<net.minecraft.world.entity.item.ItemEntity> factory, ItemStack stack) {
        if (level.isClientSide || stack.isEmpty() || !level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOBLOCKDROPS)) return;
        net.minecraft.world.entity.item.ItemEntity entity = factory.get();
        entity.setDefaultPickUpDelay();
        level.addFreshEntity(entity);
    }

    public static Tag.Named<Item> itemTag(ResourceLocation id) { return tag(id, ItemTags::getAllTags); }
    public static Tag.Named<Block> blockTag(ResourceLocation id) { return tag(id, BlockTags::getAllTags); }
    private static <T> Tag.Named<T> tag(ResourceLocation id, Supplier<TagCollection<T>> tags) {
        return new Tag.Named<T>() {
            @Override public ResourceLocation getName() { return id; }
            @Override public boolean contains(T test) {
                Tag<T> tag = tags.get().getTag(id);
                return tag != null && tag.contains(test);
            }
            @Override public List<T> getValues() {
                Tag<T> tag = tags.get().getTag(id);
                return tag == null ? Collections.emptyList() : tag.getValues();
            }
        };
    }

    public static boolean is(ItemStack stack, ItemLike item) { return !stack.isEmpty() && item != null && stack.getItem() == item.asItem(); }
    public static boolean is(ItemStack stack, Tag<Item> tag) {
        if (stack.isEmpty() || tag == null) return false;
        // mryt233 改：未绑定的命名标签视为空，以当前标签集合为准。
        if (tag instanceof Tag.Named) tag = ItemTags.getAllTags().getTag(((Tag.Named<Item>) tag).getName());
        return tag != null && tag.contains(stack.getItem());
    }
    public static final int TAG_BYTE_ARRAY = 7, TAG_STRING = 8, TAG_LIST = 9, TAG_COMPOUND = 10, TAG_INT_ARRAY = 11;
    public static final int TAG_INT = 3, TAG_ANY_NUMERIC = 99;

    public static ItemStack copyCount(ItemStack stack, int count) {
        if (stack.isEmpty() || count <= 0) return ItemStack.EMPTY;
        ItemStack copy = stack.copy();
        copy.setCount(count);
        return copy;
    }
    public static net.minecraft.network.chat.MutableComponent translatableWithFallback(String key, String fallback, Object... args) {
        // 1.16.5 的网络文本没有 fallback 字段；保留翻译键供接收端按其语言解析。
        return key.isEmpty() ? new net.minecraft.network.chat.TextComponent(fallback)
            : new net.minecraft.network.chat.TranslatableComponent(key,args);
    }
    /** 低版本原版的经验球按同样面值拆分。 */
    public static void awardExperience(net.minecraft.server.level.ServerLevel level, Vec3 pos, int points) {
        while (points > 0) {
            int amount = net.minecraft.world.entity.ExperienceOrb.getExperienceValue(points);
            level.addFreshEntity(new net.minecraft.world.entity.ExperienceOrb(level, pos.x, pos.y, pos.z, amount));
            points -= amount;
        }
    }
    public static boolean sameItemAndTag(ItemStack a, ItemStack b) {
        return ItemStack.isSame(a, b) && ItemStack.tagMatches(a, b);
    }
    public static double distanceToSqr(BlockPos pos, Vec3 eye) {
        AABB unit = new AABB(pos);
        double x = Math.max(unit.minX-eye.x, Math.max(0, eye.x-unit.maxX));
        double y = Math.max(unit.minY-eye.y, Math.max(0, eye.y-unit.maxY));
        double z = Math.max(unit.minZ-eye.z, Math.max(0, eye.z-unit.maxZ));
        return x*x+y*y+z*z;
    }
}
