// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 架体和陈列净空的公共坐标；局部 x/z 以方块中心为原点，SOUTH 为基准朝向。mryt233 改。 */
public final class PrepRackGeometry {
    private static final Direction[] FACINGS = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};
    public static final double MULTI_PITCH = 5.5 / 16.0;
    public static final double MULTI_FIRST_EDGE = 6.0 / 16.0;
    public static final double DESK_REAR_EDGE = 5.2 / 16.0;
    private static final double HANG_TIP_Y = 9.0;
    private static final Cell[] MULTI = new Cell[6], DESK = new Cell[4], WALL = new Cell[2], CEILING = new Cell[2];

    public record Cell(double x, double y, double z, double halfWidth, double halfHeight, double halfDepth) {
        double distance(Vec3 p) { return p.distanceToSqr(x, y, z); }
        public double floor() { return y - halfHeight; }
        public double top() { return y + halfHeight; }
        AABB box() { return new AABB(x - halfWidth, floor(), z - halfDepth, x + halfWidth, top(), z + halfDepth); }
    }

    static {
        for (int i = 0; i < MULTI.length; i++) {
            double boardTop = 1.5 + 5.5 * (i / 2);
            MULTI[i] = pixels(column(i, 3.15), boardTop + 2.25, .2, 2.85, 2.25, 4.85);
        }
        for (int i = 0; i < DESK.length; i++) {
            boolean front = i < 2;
            DESK[i] = pixels(column(i, 3.15), (front ? 1.5 : 6.2) + 1.75, front ? 2.3 : -2.3,
                2.85, 1.75, 2.3);
        }
        for (int i = 0; i < WALL.length; i++) {
            // 槽顶就是钩尖，两种挂法伸出相同高度；贴墙深度留出墙面余量。
            WALL[i] = pixels(column(i, 3.5), HANG_TIP_Y - 4.0, -4.0, 3.5, 4.0, 3.8);
            CEILING[i] = pixels(column(i, 3.5), HANG_TIP_Y - 4.0, .8, 3.5, 4.0, 4.0);
        }
    }

    private PrepRackGeometry() { }
    private static double column(int slot, double x) { return slot % 2 == 0 ? -x : x; }
    private static Cell pixels(double x, double y, double z, double w, double h, double d) {
        return new Cell(x / 16, y / 16, z / 16, w / 16, h / 16, d / 16);
    }

    public static Cell cell(PrepRackBlock.Kind kind, PrepRackBlock.Mount mount, int index) {
        return switch (kind) {
            case MULTI_TIER -> MULTI[index];
            case DESKTOP -> DESK[index];
            case HANGING -> (mount == PrepRackBlock.Mount.CEILING ? CEILING : WALL)[index];
        };
    }

    static int slot(PrepRackBlock.Kind kind, Vec3 local) {
        int col = local.x < 0 ? 0 : 1;
        return switch (kind) {
            case MULTI_TIER -> 2 * (local.y < MULTI_FIRST_EDGE ? 0 : local.y < MULTI_FIRST_EDGE + MULTI_PITCH ? 1 : 2) + col;
            case DESKTOP -> (local.y >= DESK_REAR_EDGE || local.z < 0 ? 2 : 0) + col;
            case HANGING -> col;
        };
    }

    public static Vec3 local(Direction facing, BlockPos pos, double lift, Vec3 v) {
        double x = v.x - pos.getX() - .5, y = v.y - pos.getY() - lift, z = v.z - pos.getZ() - .5;
        return switch (facing) {
            case NORTH -> new Vec3(-x, y, -z);
            case EAST -> new Vec3(-z, y, x);
            case WEST -> new Vec3(z, y, -x);
            default -> new Vec3(x, y, z);
        };
    }

    private static Vec3 rotate(Direction facing, double x, double y, double z) {
        return switch (facing) {
            case NORTH -> new Vec3(-x, y, -z);
            case EAST -> new Vec3(z, y, -x);
            case WEST -> new Vec3(-z, y, x);
            default -> new Vec3(x, y, z);
        };
    }

    public static VoxelShape shape(Cell cell, Direction facing, double lift) {
        AABB box = cell.box();
        Vec3 lo = rotate(facing, box.minX, box.minY, box.minZ).add(.5, lift, .5);
        Vec3 hi = rotate(facing, box.maxX, box.maxY, box.maxZ).add(.5, lift, .5);
        return Shapes.create(new AABB(lo, hi));
    }

    /** 预拼好四向架体碰撞；输入为 SOUTH 模型各部件的像素坐标。 */
    static VoxelShape[] frames(double[][] elements) {
        VoxelShape[] frames = new VoxelShape[FACINGS.length];
        for (Direction facing : FACINGS) {
            VoxelShape joined = Shapes.empty();
            for (double[] e : elements) {
                Vec3 lo = rotate(facing, e[0] - 8, e[1], e[2] - 8).add(8, 0, 8);
                Vec3 hi = rotate(facing, e[3] - 8, e[4], e[5] - 8).add(8, 0, 8);
                joined = Shapes.or(joined, Block.box(Math.min(lo.x, hi.x), lo.y, Math.min(lo.z, hi.z),
                    Math.max(lo.x, hi.x), hi.y, Math.max(lo.z, hi.z)));
            }
            frames[facing.get2DDataValue()] = joined;
        }
        return frames;
    }
}
