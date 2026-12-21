// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.EnumMap;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 右手刀位：朝向指使用者所站的一侧。只使用板内坐标，不查询世界。 */
public final class BoardKnifePose {
    private static final float PX = 1f / 16;
    private static final EnumMap<Direction, BoardKnifePose> POSES = new EnumMap<>(Direction.class);
    static {
        for (Direction side : Direction.Plane.HORIZONTAL) POSES.put(side, new BoardKnifePose(side));
    }
    private final VoxelShape shape;
    private final AABB socket;

    private BoardKnifePose(Direction side) {
        // 三段取刃身、肩、柄的不透明轮廓在各高度的外接范围；不占用中央食材的 4..12 区域。
        shape = Shapes.or(
            Shapes.create(box(side, 12.03125, 3, 3.125, 13.625, 6, 7.875)),
            Shapes.create(box(side, 12.375, 6, 4.25, 13.6875, 8, 8.1875)),
            Shapes.create(box(side, 12.6875, 8, 4.9375, 13.96875, 11.4375, 7.75)));
        socket = box(side, 12, 3, 4, 14, 3, 7.75);
    }


    private static AABB box(Direction side, double x, double y, double z, double X, double Y, double Z) {
        switch (side) {
            case WEST : return  new AABB((16-Z)*PX, y*PX, x*PX, (16-z)*PX, Y*PX, X*PX);
            case NORTH : return  new AABB((16-X)*PX, y*PX, (16-Z)*PX, (16-x)*PX, Y*PX, (16-z)*PX);
            case EAST : return  new AABB(z*PX, y*PX, (16-X)*PX, Z*PX, Y*PX, (16-x)*PX);
            default : return  new AABB(x*PX, y*PX, z*PX, X*PX, Y*PX, Z*PX);
        }
    }

    public static VoxelShape hitShape(Direction side) { return POSES.get(side).shape; }

    public static boolean atSocket(Direction side, Vec3 localHit) {
        AABB b = POSES.get(side).socket;
        return Math.abs(localHit.y - b.minY) < 1e-4 && localHit.x >= b.minX && localHit.x <= b.maxX
            && localHit.z >= b.minZ && localHit.z <= b.maxZ;
    }
}
