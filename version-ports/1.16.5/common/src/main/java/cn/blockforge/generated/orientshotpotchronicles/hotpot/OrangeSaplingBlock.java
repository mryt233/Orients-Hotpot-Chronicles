// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import java.util.Random;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.AbstractTreeGrower;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

/** 橙子树苗：树形与结果叶比例由数据包 {@code worldgen/configured_feature/orange_tree.json} 驱动（1.20.1 适配）。作者：mryt233 */
public class OrangeSaplingBlock extends SaplingBlock {
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORANGE_TREE =
        ResourceKey.create(Registry.CONFIGURED_FEATURE_REGISTRY, HotPot.id("orange_tree"));
    private static final AbstractTreeGrower GROWER = new AbstractTreeGrower() {
        @Override
        protected ConfiguredFeature<net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration, ?> getConfiguredFeature(Random random, boolean hasFlowers) {
            return LegacyWorldgen.orangeTree();
        }
    };

    public OrangeSaplingBlock(BlockBehaviour.Properties properties) {
        super(GROWER, properties);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, Random random) {
        HotPotCropBlock.stepScaledGrowth(Config.cropsGrowthRate(), level, pos, this, random,
            (s, r) -> super.randomTick(s, level, pos, r));
    }

    @Override
    public boolean isValidBonemealTarget(net.minecraft.world.level.BlockGetter level, BlockPos pos, BlockState state, boolean isClient) {
        return Config.cropsBonemealEnabled() && super.isValidBonemealTarget(level, pos, state, isClient);
    }
}
