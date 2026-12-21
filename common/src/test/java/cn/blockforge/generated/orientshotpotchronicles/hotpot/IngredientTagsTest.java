// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.List;
import java.util.Map;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class IngredientTagsTest {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }
    @AfterEach void resetTags() { BuiltInRegistries.ITEM.resetTags(); }

    @Test void spiceAndCuttingRejectMislabelledSweetAndBlackPepper() {
        var sweet = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:crops/bell_pepper"));
        var black = TagKey.create(Registries.ITEM, ResourceLocation.parse("c:spices/black_pepper"));
        BuiltInRegistries.ITEM.bindTags(Map.of(
            IngredientTags.CHILI_PEPPER, List.of(Items.SWEET_BERRIES.builtInRegistryHolder(),
                Items.GLOW_BERRIES.builtInRegistryHolder(), Items.DRIED_KELP.builtInRegistryHolder()),
            sweet, List.of(Items.GLOW_BERRIES.builtInRegistryHolder()),
            black, List.of(Items.DRIED_KELP.builtInRegistryHolder()),
            IngredientTags.KNIVES, List.of(Items.IRON_SWORD.builtInRegistryHolder(), Items.STICK.builtInRegistryHolder())
        ));
        var chili = new ItemStack(Items.SWEET_BERRIES);
        assertTrue(HotPotSpice.isSpicyModifier(chili));
        assertFalse(HotPotSpice.isSpicyModifier(new ItemStack(Items.GLOW_BERRIES)));
        assertFalse(HotPotSpice.isSpicyModifier(new ItemStack(Items.DRIED_KELP)));
        assertTrue(HotPotSpice.isSpicyModifier(new ItemStack(Items.ICE)));
        assertTrue(CuttingBoardBlock.isKnife(new ItemStack(Items.IRON_SWORD)));
        assertTrue(CuttingBoardBlock.isKnife(new ItemStack(Items.STICK)));
        assertFalse(CuttingBoardBlock.isKnife(new ItemStack(Items.IRON_PICKAXE)));
        var old = HotPotContent.MILLET_CHILI;
        try {
            HotPotContent.MILLET_CHILI = Items.GOLD_NUGGET;
            ItemStack cut = CuttingBoardBlock.taggedFallback(chili);
            assertTrue(cut.is(Items.GOLD_NUGGET));
            assertEquals(2, cut.getCount());
            assertTrue(CuttingBoardBlock.taggedFallback(new ItemStack(Items.GLOW_BERRIES)).isEmpty());
            assertTrue(CuttingBoardBlock.taggedFallback(new ItemStack(Items.DRIED_KELP)).isEmpty());
        } finally { HotPotContent.MILLET_CHILI = old; }
    }

    // mryt233 改：显示名和专属蔬菜标签不改用途，实际原料标签及精确登记才参与判定。
    @Test void commonIngredientMembershipWinsRegardlessOfName() {
        var food = new ItemStack(Items.CARROT);
        food.set(net.minecraft.core.component.DataComponents.CUSTOM_NAME,
            net.minecraft.network.chat.Component.literal("韭菜"));
        var chive = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", "crops/chive"));
        BuiltInRegistries.ITEM.bindTags(Map.of(chive, List.of(Items.CARROT.builtInRegistryHolder())));
        assertNull(Seasonings.ofRaw(food));
        BuiltInRegistries.ITEM.resetTags();
        BuiltInRegistries.ITEM.bindTags(Map.of(
            chive, List.of(Items.CARROT.builtInRegistryHolder()),
            IngredientTags.SCALLION, List.of(Items.CARROT.builtInRegistryHolder())));
        assertSame(Seasoning.CHOPPED_SCALLION.def(), Seasonings.ofRaw(food));
        assertTrue(HotPotCooking.acceptable(null, food));
    }

    @Test void explicitDatapackExclusionOnlyAffectsScallion() {
        var vegetable = new ItemStack(Items.CARROT);
        BuiltInRegistries.ITEM.bindTags(Map.of(
            IngredientTags.SCALLION, List.of(Items.CARROT.builtInRegistryHolder(), Items.ALLIUM.builtInRegistryHolder()),
            IngredientTags.NOT_SCALLION, List.of(Items.CARROT.builtInRegistryHolder())));
        assertTrue(vegetable.is(IngredientTags.SCALLION));
        assertNull(Seasonings.ofRaw(vegetable));
        assertTrue(HotPotCooking.acceptable(null, vegetable));
        assertSame(Seasoning.CHOPPED_SCALLION.def(), Seasonings.ofRaw(new ItemStack(Items.ALLIUM)));
        BuiltInRegistries.ITEM.resetTags();
        BuiltInRegistries.ITEM.bindTags(Map.of(IngredientTags.SCALLION, List.of(Items.CARROT.builtInRegistryHolder())));
        assertSame(Seasoning.CHOPPED_SCALLION.def(), Seasonings.ofRaw(vegetable));
    }

    @Test void seasoningExactRulesWinAndTagMatchesNeverGoStale() {
        BuiltInRegistries.ITEM.bindTags(Map.of(
            IngredientTags.SCALLION, List.of(Items.ALLIUM.builtInRegistryHolder(), Items.WHEAT.builtInRegistryHolder()),
            IngredientTags.CILANTRO, List.of(Items.FERN.builtInRegistryHolder())
        ));
        var original = new ItemStack(Items.ALLIUM);
        assertSame(Seasoning.CHOPPED_SCALLION.def(), Seasonings.ofRaw(original));
        assertSame(Seasoning.MINCED_CILANTRO.def(), Seasonings.ofRaw(new ItemStack(Items.FERN)));
        assertSame(Seasoning.MSG.def(), Seasonings.ofRaw(new ItemStack(Items.WHEAT)));
        BuiltInRegistries.ITEM.resetTags();
        BuiltInRegistries.ITEM.bindTags(Map.of(IngredientTags.CILANTRO, List.of(Items.ALLIUM.builtInRegistryHolder())));
        assertSame(Seasoning.MINCED_CILANTRO.def(), Seasonings.ofRaw(original));
        assertNull(Seasonings.ofRaw(new ItemStack(Items.FERN)));
    }

    @Test void coldTofuTagFallbackRetainsExpectedOutputCount() {
        BuiltInRegistries.ITEM.bindTags(Map.of(IngredientTags.TOFU, List.of(Items.SPONGE.builtInRegistryHolder())));
        var old = HotPotContent.COLD_TOFU_CUBE;
        try {
            HotPotContent.COLD_TOFU_CUBE = Items.QUARTZ;
            var result = CuttingBoardBlock.taggedFallback(new ItemStack(Items.SPONGE));
            assertTrue(result.is(Items.QUARTZ));
            assertEquals(3, result.getCount());
            assertTrue(CuttingBoardBlock.taggedFallback(new ItemStack(Items.WET_SPONGE)).isEmpty());
        } finally { HotPotContent.COLD_TOFU_CUBE = old; }
    }
}
