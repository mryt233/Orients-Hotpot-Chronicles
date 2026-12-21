// 作者：mryt233；mryt233 改（2026-11-10）
package cn.blockforge.generated.orientshotpotchronicles.platform;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPot;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotRecipes;
import net.fabricmc.fabric.api.recipe.v1.ingredient.FabricIngredient;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.WildCropEcology;
import cn.blockforge.orient.framework.platform.fabric.FabricFrameworkPlatform;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.fabric.api.biome.v1.BiomeSelectors;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.levelgen.GenerationStep;

/** 火锅业务接线；两种运行模式共用独立前置的幂等安装入口。 */
public final class FabricPlatform {
    private static final TagKey<Biome> HAS_ORANGE_TREE = biomeTag("has_orange_tree");

    private FabricPlatform() { }

    public static void install() {
        FabricFrameworkPlatform.install();
    }

    /** Fabric 的原生 modifyPools 与 BiomeModifications 与 NeoForge 不同，专属适配保留。 */
    public static void afterContentRegistration() {
        // mryt233 改：自定义原料的展示样例不一定穷尽实际匹配范围。
        HotPotRecipes.installNativeIngredientCheck(ingredient -> ((FabricIngredient) ingredient).getCustomIngredient() == null);
        // mryt233 改（2026-11-19）：Mixin 仅在加载器源码集接线，正式包与开发环境均安装。
        cn.blockforge.generated.orientshotpotchronicles.hotpot.StoveBlockEntity.installDropSpawner(
            cn.blockforge.generated.orientshotpotchronicles.mixin.BlockDropInvoker::hotpot$popResource);
        // mryt233 改：叠凳可能越过原来点中的凳子，重定向的顶面也要经过交互许可。
        cn.blockforge.generated.orientshotpotchronicles.hotpot.BenchBlock.installStackUseGate((context, original) ->
            original.getBlockPos().equals(context.getClickedPos()) && original.getDirection() == context.getClickedFace()
                || net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.invoker().interact(context.getPlayer(),
                    context.getLevel(), context.getHand(), new net.minecraft.world.phys.BlockHitResult(
                        context.getClickLocation(), context.getClickedFace(), context.getClickedPos(), context.isInside()))
                    == net.minecraft.world.InteractionResult.PASS);
        ShrimpLoot.register();
        addVegetalFeature(HAS_ORANGE_TREE, "orange_tree_checked");
        // mryt233 改：安放概率不参与挂载；两端用相同的群系交集。
        for (var crop : WildCropEcology.values()) {
            BiomeModifications.addFeature(
                context -> crop.matches(context.getBiomeKey(), context.getBiome().getBaseTemperature(), context::hasTag),
                GenerationStep.Decoration.VEGETAL_DECORATION, crop.feature());
        }
    }

    private static TagKey<Biome> biomeTag(String path) {
        return TagKey.create(Registries.BIOME, HotPot.id(path));
    }

    private static void addVegetalFeature(TagKey<Biome> biomeTag, String featurePath) {
        BiomeModifications.addFeature(
            BiomeSelectors.tag(biomeTag),
            GenerationStep.Decoration.VEGETAL_DECORATION,
            ResourceKey.create(Registries.PLACED_FEATURE, HotPot.id(featurePath)));
    }
}
