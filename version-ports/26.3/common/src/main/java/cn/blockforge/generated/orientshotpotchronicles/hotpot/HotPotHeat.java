// mryt233 改（2026-11-11）：热源登记改用框架 Hooks，保留现有热源判断。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

// mryt233 改（2026-11-11）：限定类名改用 import，逻辑不变。
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.Block;

import cn.blockforge.orient.framework.game.Hooks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

/**
 * 「能给锅加热的方块」——联动接口。
 * 作者：mryt233
 */
public final class HotPotHeat {
    public static final TagKey<Block> HEAT_SOURCES =
        TagKey.create(Registries.BLOCK, HotPot.id("heat_sources"));

    /** 判断某个位置的方块此刻能不能给上面的锅加热。 */
    @FunctionalInterface
    public interface HeatSource {
        boolean heats(Level world, BlockPos pos, BlockState state);
    }

    /** 第三方登记的热源（按优先级、可注销、异常隔离）。 */
    private static final Hooks<HeatSource> SOURCES = new Hooks<>();

    private HotPotHeat() {
    }

    /** 登记一个热源（默认优先级 0）。返回可以注销的句柄。 */
    public static Hooks.Registration register(HeatSource source) {
        return SOURCES.add(source);
    }

    /** 带优先级的热源登记（数字越大越先问），返回可注销的句柄。 */
    public static Hooks.Registration register(int priority, HeatSource source) {
        return SOURCES.add(priority, source);
    }

    private static final Identifier BLAZE_BURNER = Identifier.fromNamespaceAndPath("create", "blaze_burner");
    private static final Set<String> BURNING_BLAZE = Set.of("fading", "kindled", "seething");

    public static boolean isHeatSource(Level world, BlockPos pos) {
        BlockState state = world.getBlockState(pos);
        // mryt233 改：不能让整合包热源标签把未点燃的烈焰人燃烧室当作常热方块。
        Boolean burnerHeat = blazeBurnerHeat(BuiltInRegistries.BLOCK.getKey(state.getBlock()), state);
        if (burnerHeat != null) return burnerHeat;
        if (state.is(HEAT_SOURCES)
            && (!state.hasProperty(BlockStateProperties.LIT) || state.getValue(BlockStateProperties.LIT))) {
            return true;
        }
        for (HeatSource source : SOURCES.all()) {
            try {
                if (source.heats(world, pos, state)) {
                    return true;
                }
            } catch (Throwable error) {
                HotPot.LOGGER.warn("[hotpot] 热源判断回调执行失败，已跳过", error);
            }
        }
        return false;
    }

    /** 非目标方块返回 null，继续走原有标签与热源回调。 */
    static Boolean blazeBurnerHeat(Identifier id, BlockState state) {
        if (!BLAZE_BURNER.equals(id)) return null;
        for (Property<?> property : state.getProperties()) {
            if (property.getName().equals("blaze")) {
                return BURNING_BLAZE.contains(serializedValue(state, property));
            }
        }
        return false;
    }

    private static <T extends Comparable<T>> String serializedValue(BlockState state, Property<T> property) {
        return property.getName(state.getValue(property));
    }

    /** 诊断：当前代码登记的热源数量（标签里的不算）。 */
    public static int hookCount() {
        return SOURCES.size();
    }
}
