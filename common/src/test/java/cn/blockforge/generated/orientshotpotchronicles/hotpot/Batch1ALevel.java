// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.CollisionContext;

/** 记录真实物品放置、炉火和木桶同步的最小世界。 */
final class Batch1ALevel extends Opt4gTableObjectsTest.RecordingLevel {
    final Map<BlockPos, BlockState> states = new HashMap<>();
    final Map<BlockPos, BlockEntity> entities = new HashMap<>();
    private final RecipeManager recipes = new RecipeManager(registryAccess());
    boolean acceptPlacement = true;
    BlockPos denied;
    int updates;
    Runnable onPlayerQuery; // mryt233 改：模拟久煮进度查询期间同步修改锅槽。
    int dirtyMarks; // mryt233 改：分开记录存盘和视觉回执。

    Batch1ALevel(boolean client) { super(client); }

    @Override public BlockState getBlockState(BlockPos pos) { return states.getOrDefault(pos, Blocks.AIR.defaultBlockState()); }
    @Override public BlockEntity getBlockEntity(BlockPos pos) { return entities.get(pos); }
    @Override public boolean hasChunk(int x, int z) { return true; }
    @Override public boolean setBlock(BlockPos pos, BlockState state, int flags, int depth) {
        if (!acceptPlacement) return false;
        states.put(pos.immutable(), state);
        return true;
    }
    @Override public void sendBlockUpdated(BlockPos pos, BlockState oldState, BlockState newState, int flags) { updates++; }
    @Override public void blockEntityChanged(BlockPos pos) { dirtyMarks++; }
    @Override public void updateNeighbourForOutputSignal(BlockPos pos, net.minecraft.world.level.block.Block block) { }
    @Override public boolean mayInteract(Player player, BlockPos pos) { return !pos.equals(denied); }
    @Override public boolean isUnobstructed(BlockState state, BlockPos pos, CollisionContext context) { return true; }
    @Override public <T extends Entity> List<T> getEntitiesOfClass(Class<T> type, AABB area, Predicate<? super T> test) {
        if (type == Player.class && onPlayerQuery != null) onPlayerQuery.run();
        return List.of();
    }
    @Override public RecipeManager getRecipeManager() { return recipes; }
    @Override public long getGameTime() { return 1; }
}
