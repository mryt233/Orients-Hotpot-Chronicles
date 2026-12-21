// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import cn.blockforge.generated.orientshotpotchronicles.hotpot.*;
import cn.blockforge.generated.orientshotpotchronicles.network.PotBreakEffectPayload;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/** 自家复合方块的粒子位置/材质；只在客户端读世界，不参与光照形状计算。 */
public final class BlockPartParticles {
    private static final class Part {
        private final net.minecraft.core.BlockPos origin;
        private final net.minecraft.world.phys.shapes.VoxelShape shape;
        private final net.minecraft.world.level.block.state.BlockState material;
        private Part(net.minecraft.core.BlockPos origin, net.minecraft.world.phys.shapes.VoxelShape shape, net.minecraft.world.level.block.state.BlockState material) {
            this.origin = origin;
            this.shape = shape;
            this.material = material;
        }
        public net.minecraft.core.BlockPos origin() { return origin; }
        public net.minecraft.world.phys.shapes.VoxelShape shape() { return shape; }
        public net.minecraft.world.level.block.state.BlockState material() { return material; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Part value = (Part) other;
            return true && java.util.Objects.equals(origin, value.origin) && java.util.Objects.equals(shape, value.shape) && java.util.Objects.equals(material, value.material);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(origin);
            hash = 31 * hash + java.util.Objects.hashCode(shape);
            hash = 31 * hash + java.util.Objects.hashCode(material);
            return hash;
        }
        @Override public String toString() { return "Part[" + "origin=" + origin + ", shape=" + shape + ", material=" + material + "]"; }
 }

    private BlockPartParticles() { }

    public static void potBroken(PotBreakEffectPayload payload) {
        Minecraft client = Minecraft.getInstance();
        ClientLevel level = client.level;
        BlockState stove = Block.stateById(payload.stoveStateId());
        if (level == null || !StoveBlock.isStove(stove) || !stove.getValue(StoveBlock.POT).hasPot()
            || !level.hasChunkAt(payload.pos())) return;
        HotPotMaterial material = stove.getValue(StoveBlock.POT).material();
        BlockState pot = HotPotContent.blockFor(material).defaultBlockState()
            .setValue(HotPotBlock.AXIS, stove.getValue(StoveBlock.POT_AXIS));
        Vec3 origin = Vec3.atLowerCornerOf(payload.pos());
        for (BlockBreakSamples.Sample sample : BlockBreakSamples.destroy(StoveBlock.potShape(stove))) {
            Vec3 p = sample.position().add(origin);
            Vec3 velocity = sample.velocity();
            client.particleEngine.add(new TerrainParticle(level, p.x, p.y, p.z,
                velocity.x, velocity.y, velocity.z, pot).init(payload.pos()));
        }
        Vec3 sound = StoveBlock.potDropPoint(payload.pos(), stove);
        net.minecraft.world.level.block.SoundType type = pot.getSoundType();
        level.playLocalSound(sound.x, sound.y, sound.z, type.getBreakSound(), SoundSource.BLOCKS,
            (type.getVolume() + 1) / 2, type.getPitch() * .8F, false);
    }

    /** 返回 true 才取消原版；不匹配、目标失效或其他模组方块一律放行。 */
    public static boolean hit(ParticleEngine engine, BlockPos pos, net.minecraft.core.Direction face) {
        Minecraft client = Minecraft.getInstance();
        final Object[] orient$subject1 = new Object[1];
if (client.level == null || client.player == null
            || !((orient$subject1[0] = client.hitResult) instanceof BlockHitResult) || !((BlockHitResult) orient$subject1[0]).getBlockPos().equals(pos)) return false;
        Part part = partAt(client.level, pos, ((BlockHitResult) orient$subject1[0]));
        if (part == null || part.shape().isEmpty()) return false;
        Vec3 point = BlockBreakSamples.hit(part.shape().bounds(), face, client.level.random)
            .add(Vec3.atLowerCornerOf(part.origin()));
        engine.add(new TerrainParticle(client.level, point.x, point.y, point.z, 0, 0, 0,
            part.material()).init(part.origin()).setPower(.2F).scale(.6F));
        return true;
    }

    private static @Nullable Part partAt(ClientLevel level, BlockPos pos, BlockHitResult hit) {
        BlockState state = level.getBlockState(pos);
        boolean top = state.is(HotPotContent.STOVE_TOP);
        BlockPos origin = top ? pos.below() : pos;
        BlockState stove = top ? level.getBlockState(origin) : state;
        if (StoveBlock.isStove(stove)) {
            boolean potHit = StoveBlock.isPotHit(stove, origin, hit);
            VoxelShape shape = potHit ? StoveBlock.potShape(stove) : StoveBlock.baseShape(stove);
            if (top) shape = Shapes.join(shape, Block.box(0, 16, 0, 16, 32, 16), BooleanOp.AND);
            BlockState material = potHit
                ? HotPotContent.blockFor(stove.getValue(StoveBlock.POT).material()).defaultBlockState()
                : Blocks.BRICKS.defaultBlockState();
            return new Part(origin, shape, material);
        }
        final Object[] orient$subject2 = new Object[1];
final Object[] orient$subject3 = new Object[1];
if ((orient$subject2[0] = state.getBlock()) instanceof HotPotTableBlock
            && (orient$subject3[0] = level.getBlockEntity(pos)) instanceof HotPotTableBlockEntity) {
            TableMaterials.Slot slot = ((HotPotTableBlock) orient$subject2[0]).slotAt(pos, hit.getLocation());
            return new Part(pos, ((HotPotTableBlock) orient$subject2[0]).particlePartShape(state, slot),
                slot == TableMaterials.Slot.TOP ? ((HotPotTableBlockEntity) orient$subject3[0]).topBlockState() : ((HotPotTableBlockEntity) orient$subject3[0]).baseBlockState());
        }
        final Object[] orient$subject4 = new Object[1];
if (state.getBlock() instanceof PrepRackBlock && (orient$subject4[0] = level.getBlockEntity(pos)) instanceof PrepRackBlockEntity) {
            return new Part(pos, state.getShape(level, pos), ((PrepRackBlockEntity) orient$subject4[0]).frameBlockState());
        }
        return null;
    }

    /** Fabric 的奔跑/落地地形粒子没有 ModelData 入口，按源位置补上真实桌面或架体材质。 */
    public static @Nullable TextureAtlasSprite materialSprite(ClientLevel level, BlockPos pos, BlockState source) {
        BlockState material = null;
        if (source.getBlock() instanceof TallHotPotTableBlock
            && !(level.getBlockEntity(pos) instanceof HotPotTableBlockEntity)
            && level.getBlockState(pos.below()).is(source.getBlock())) {
            pos = pos.below();
        }
        final Object[] orient$subject5 = new Object[1];
final Object[] orient$subject6 = new Object[1];
if (source.getBlock() instanceof HotPotTableBlock
            && (orient$subject5[0] = level.getBlockEntity(pos)) instanceof HotPotTableBlockEntity) {
            material = ((HotPotTableBlockEntity) orient$subject5[0]).topBlockState();
        } else if (source.getBlock() instanceof PrepRackBlock
            && (orient$subject6[0] = level.getBlockEntity(pos)) instanceof PrepRackBlockEntity) {
            material = ((PrepRackBlockEntity) orient$subject6[0]).frameBlockState();
        }
        return material == null ? null
            : Minecraft.getInstance().getBlockRenderer().getBlockModel(material).getParticleIcon();
    }
}
