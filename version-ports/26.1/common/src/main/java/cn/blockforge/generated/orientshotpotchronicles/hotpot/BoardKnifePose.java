// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.EnumMap;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.joml.Matrix4f;

/** 右手刀位：朝向指使用者所站的一侧。只使用板内坐标，不查询世界。 */
public final class BoardKnifePose {
    private static final float PX = 1f / 16;
    private static final EnumMap<Direction, BoardKnifePose> POSES = new EnumMap<>(Direction.class);
    static {
        for (Direction side : Direction.Plane.HORIZONTAL) POSES.put(side, new BoardKnifePose(side));
    }
    private final Matrix4f transform;
    private final VoxelShape shape;
    private final AABB socket;

    private BoardKnifePose(Direction side) {
        float yaw = switch (side) {
            case WEST -> -90f;
            case NORTH -> 180f;
            case EAST -> 90f;
            default -> 0f;
        };
        // 输入为原版物品渲染器减去 (0.5,0.5,0.5) 之后的顶点。先转整块板，再绕刀的可见刃角变换。
        transform = new Matrix4f().translation(0.5f, 0f, 0.5f).rotateY(rad(yaw))
            .translate((12.90f - 8) * PX, 1.75f * PX, (5.70f - 8) * PX)
            .rotateY(rad(100)).rotateX(rad(4.5f)).rotateZ(rad(-111)).scale(0.56f)
            .translate(-8 * PX, -3 * PX, -0.5f * PX);
        // 三段取刃身、肩、柄的不透明轮廓在各高度的外接范围；不占用中央食材的 4..12 区域。
        shape = Shapes.or(
            Shapes.create(box(side, 12.03125, 3, 3.125, 13.625, 6, 7.875)),
            Shapes.create(box(side, 12.375, 6, 4.25, 13.6875, 8, 8.1875)),
            Shapes.create(box(side, 12.6875, 8, 4.9375, 13.96875, 11.4375, 7.75)));
        socket = box(side, 12, 3, 4, 14, 3, 7.75);
    }

    private static float rad(float deg) { return (float) Math.toRadians(deg); }

    private static AABB box(Direction side, double x, double y, double z, double X, double Y, double Z) {
        return switch (side) {
            case WEST -> new AABB((16-Z)*PX, y*PX, x*PX, (16-z)*PX, Y*PX, X*PX);
            case NORTH -> new AABB((16-X)*PX, y*PX, (16-Z)*PX, (16-x)*PX, Y*PX, (16-z)*PX);
            case EAST -> new AABB(z*PX, y*PX, (16-X)*PX, Z*PX, Y*PX, (16-x)*PX);
            default -> new AABB(x*PX, y*PX, z*PX, X*PX, Y*PX, Z*PX);
        };
    }

    /** 返回独立矩阵；渲染器可在初始化时缓存，不能从外部修改公共几何。 */
    public static Matrix4f itemTransform(Direction side) { return new Matrix4f(POSES.get(side).transform); }

    public static VoxelShape hitShape(Direction side) { return POSES.get(side).shape; }

    public static boolean atSocket(Direction side, Vec3 localHit) {
        AABB b = POSES.get(side).socket;
        return Math.abs(localHit.y - b.minY) < 1e-4 && localHit.x >= b.minX && localHit.x <= b.maxX
            && localHit.z >= b.minZ && localHit.z <= b.maxZ;
    }
}
