// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/** 合成真实状态定义，不注册假方块也不加载机械动力。 */
class CreateHeatStateTest {
    private static final ResourceLocation BURNER = ResourceLocation.parse("create:blaze_burner");

    private enum Heat implements StringRepresentable {
        NONE("none", false), BANKED("smouldering", false), LOW("fading", true), NORMAL("kindled", true),
        HIGH("seething", true), UNKNOWN("future_value", false);
        private final String name;
        private final boolean heated;
        Heat(String name, boolean heated) { this.name = name; this.heated = heated; }
        @Override public String getSerializedName() { return name; }
    }

    @BeforeAll
    static void bootstrap() {
        Opt3AttributesTest.bootstrapMinecraft();
    }

    @Test
    void usesOnlyTheVerifiedSerializedHeatValues() {
        var blaze = EnumProperty.create("blaze", Heat.class);
        var def = new StateDefinition.Builder<Block, BlockState>(Blocks.STONE).add(blaze)
            .create(Block::defaultBlockState, BlockState::new);
        for (Heat value : Heat.values()) {
            var state = def.any().setValue(blaze, value);
            assertEquals(Boolean.valueOf(value.heated), HotPotHeat.blazeBurnerHeat(BURNER, state), value.getSerializedName());
            assertNull(HotPotHeat.blazeBurnerHeat(ResourceLocation.parse("minecraft:stone"), state));
        }
    }

    @Test
    void missingPropertyDoesNotInheritAnUnrelatedLitState() {
        assertEquals(Boolean.FALSE, HotPotHeat.blazeBurnerHeat(BURNER, Blocks.CAMPFIRE.defaultBlockState()));
        assertNull(HotPotHeat.blazeBurnerHeat(ResourceLocation.parse("other:blaze_burner"), Blocks.CAMPFIRE.defaultBlockState()));
    }

    @Test
    void rejectsPluralAndProcessedNonChiliPaths() {
        for (String item : new String[]{"bellpepper", "bell_peppers", "red_bell_pepper_slice", "spices/blackpepper", "ground_black_pepper", "peppercorns"}) {
            assertTrue(IngredientTags.isExcludedChiliPath(item), item);
        }
        for (String item : new String[]{"chile_pepper", "green_chili", "hot_pepper", "peppers/ghost_pepper"}) {
            assertFalse(IngredientTags.isExcludedChiliPath(item), item);
        }
    }
}
