// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.mojang.blaze3d.vertex.PoseStack;
import java.io.InputStream;
import java.util.List;
import javax.imageio.ImageIO;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BoardKnifePoseTest {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    private static PoseStack pose(Direction side) {
        PoseStack matrices = new PoseStack();
        matrices.mulPose(BoardKnifePose.itemTransform(side));
        // renderStatic(NONE) 烘焙薄片顶点范围是 0..1，应用内部居中平移。
        matrices.translate(-.5f, -.5f, -.5f);
        return matrices;
    }

    private static Vec3 project(PoseStack pose, double x, double y, double z) {
        Vector3f v = pose.last().pose().transformPosition((float)x/16, (float)y/16, (float)z/16, new Vector3f());
        return new Vec3(v.x, v.y, v.z);
    }
    private static Vec3 oriented(Direction facing, double x, double y, double z) {
        double sx = facing.getStepX(), sz = facing.getStepZ();
        return new Vec3(8 + sz*(x-8) + sx*(z-8), y, 8 - sx*(x-8) + sz*(z-8)).scale(1./16);
    }

    @Test void actualPoseStackPutsTipShoulderAndHandleOnRightForEveryFacing() {
        for (Direction face : Direction.Plane.HORIZONTAL) {
            PoseStack p = pose(face);
            assertEquals(0, project(p, 16, 11, 8.5).distanceTo(oriented(face, 12.9, 1.75, 5.7)), 1e-6);
            assertEquals(0, project(p, 2.5, 3.5, 8).distanceTo(oriented(face, 13.49716601, 10.30858505, 6.82517321)), 1e-6);
            assertEquals(0, project(p, 12.5, 13.5, 8).distanceTo(oriented(face, 12.37879149, 3.09597696, 3.75149090)), 1e-6);
            assertEquals(1.25, 3 - project(p, 16, 11, 8.5).y*16, 1e-5);
        }
    }

    @Test void selectionEnclosesActualVisibleSpriteWithoutClaimingFoodOrAirAboveHandle() throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/assets/orients_hotpot_chronicles/textures/item/iron_kitchen_knife.png")) {
            assertNotNull(in);
            var image = ImageIO.read(in);
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                PoseStack p = pose(facing);
                List<AABB> boxes = BoardKnifePose.hitShape(facing).toAabbs();
                assertFalse(boxes.isEmpty());
                var food = new AABB(4./16, 3./16, 4./16, 12./16, 4.5/16, 12./16);
                for (AABB box : boxes) {
                    assertFalse(box.intersects(food));
                    assertTrue(box.minY >= 3./16 && box.maxY < 12./16);
                }
                int count = 0;
                for (int row=0; row<16; row++) for (int col=0; col<16; col++) {
                    if ((image.getRGB(col, row) >>> 24) <= 16) continue;
                    count++;
                    for (int dx=0; dx<=1; dx++) for (int dy=0; dy<=1; dy++) for (double z : new double[]{7.5,8.5}) {
                        Vec3 v = project(p, col+dx, 16-row-dy, z);
                        if (v.y >= 3./16) assertTrue(boxes.stream().anyMatch(b -> b.inflate(1e-6).contains(v)), () -> facing+" "+v);
                    }
                }
                assertEquals(67, count);
            }
        }
    }

    @Test void emptySocketOnlyAcceptsRightSideWoodAtTabletopHeight() {
        for (Direction face : Direction.Plane.HORIZONTAL) {
            assertTrue(BoardKnifePose.atSocket(face, oriented(face, 12.586, 3, 4.971)));
            assertTrue(BoardKnifePose.atSocket(face, oriented(face, 12.9, 3, 5.7)));
            assertFalse(BoardKnifePose.atSocket(face, oriented(face, 8, 3, 8)));
            assertFalse(BoardKnifePose.atSocket(face, oriented(face, 3, 3, 5.7)));
            assertFalse(BoardKnifePose.atSocket(face, oriented(face, 13.5, 3, 3.5)));
            assertFalse(BoardKnifePose.atSocket(face, oriented(face, 12.9, 2.5, 5.7)));
        }
    }
}
