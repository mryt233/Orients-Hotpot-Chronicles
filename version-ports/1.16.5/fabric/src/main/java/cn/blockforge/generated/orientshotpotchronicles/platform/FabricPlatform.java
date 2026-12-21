// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.platform;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.LegacyWorldgen;
import cn.blockforge.generated.orientshotpotchronicles.hotpot.StoveBlockEntity;
import cn.blockforge.orient.framework.loader.Framework;
import cn.blockforge.orient.framework.platform.fabric.FabricFrameworkPlatform;
import net.fabricmc.fabric.api.biome.v1.BiomeModifications;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.levelgen.GenerationStep;

/** 1.16.5 的 Fabric 群系接口直接接收配置特性的键。 */
public final class FabricPlatform {
    private FabricPlatform() {}

    public static void install() {
        if (Framework.isInstalled()) return;
        if (!FabricLoader.getInstance().isDevelopmentEnvironment()) {
            throw new IllegalStateException("orient_framework runtime is required in production");
        }
        FabricFrameworkPlatform.install();
    }

    public static void afterContentRegistration() {
        StoveBlockEntity.installDropSpawner(cn.blockforge.orient.framework.compat.LegacyGame::spawnBlockDrop);
        // mryt233 改：旧 Fabric 原生登记窗口只安装一次，原鱼池与村民已有交易项不替换。
        cn.blockforge.generated.orientshotpotchronicles.hotpot.HotPotSounds.register(Framework.platform().registration());
        cn.blockforge.generated.orientshotpotchronicles.hotpot.FilefishFishing.register();
        FilefishTradeHooks.install();
        ShrimpLoot.register();
        LegacyWorldgen.register();
        for (ResourceLocation feature : LegacyWorldgen.features()) {
            BiomeModifications.addFeature(context -> LegacyWorldgen.matches(feature, context.getBiomeKey().location(),
                context.getBiome().getBaseTemperature(), context.getBiome().getPrecipitation() == net.minecraft.world.level.biome.Biome.Precipitation.SNOW),
                GenerationStep.Decoration.VEGETAL_DECORATION,
                ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, feature));
        }
    }
}
