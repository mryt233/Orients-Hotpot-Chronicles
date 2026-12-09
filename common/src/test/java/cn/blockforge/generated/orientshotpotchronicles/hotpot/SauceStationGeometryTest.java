// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Arrays;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

class SauceStationGeometryTest {
    @BeforeAll static void bootstrap() { Opt3AttributesTest.bootstrapMinecraft(); }

    @Test void everyBowlRimCanBeHitInBothCellsAndAllOrientations() {
        BlockPos origin = new BlockPos(12, 75, -15);
        for (var style : SauceStationGeometry.Style.values()) {
            var layout = style.layout();
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                for (int slot = 0; slot < 9; slot++) {
                    var bowl = layout.bowl(slot);
                    double x = (bowl.x0() + bowl.x1()) / 2;
                    double z = (bowl.z0() + bowl.z1()) / 2;
                    double[] rotated = turn(facing, x, z);
                    double wx = origin.getX() + rotated[0] / 16;
                    double wz = origin.getZ() + rotated[1] / 16;
                    Vec3 start = new Vec3(wx, origin.getY() + 2, wz);
                    Vec3 end = new Vec3(wx, origin.getY(), wz);
                    var part = layout.part(facing, slot);
                    boolean upper = part.max(Direction.Axis.Y) > 1;
                    var hit = layout.outline(facing, upper).clip(start, end, upper ? origin.above() : origin);
                    String context = style + " " + facing + " slot " + slot;
                    assertNotNull(hit, context);
                    assertEquals(part.max(Direction.Axis.Y), hit.getLocation().y - origin.getY(), 1e-6, context);
                    assertEquals(slot, layout.aimed(facing, rotated[0], (hit.getLocation().y - origin.getY()) * 16 - 0.001,
                        rotated[1]), context);
                    assertEquals(4, bowl.garnish().size(), context);
                    assertTrue(bowl.garnish().stream().allMatch(layer -> layer.y() / 16 < part.max(Direction.Axis.Y)), context);
                    assertTrue(bowl.surface().y() / 16 < part.max(Direction.Axis.Y), context);
                }
            }
        }
    }

    @Test void openCabinetHasLegsAndGapAndTopNeverIncludesLowerCell() {
        var open = SauceStationGeometry.Style.OPEN.layout();
        var cabinet = SauceStationGeometry.Style.CABINET.layout();
        Vec3 frontGap = new Vec3(.5, .42, -.5), backGap = new Vec3(.5, .42, 1.5);
        Vec3 frontLeg = new Vec3(1.5 / 16, .42, -.5), backLeg = new Vec3(1.5 / 16, .42, 1.5);
        assertNull(open.collision(Direction.NORTH, false).clip(frontGap, backGap, BlockPos.ZERO));
        assertNotNull(cabinet.collision(Direction.NORTH, false).clip(frontGap, backGap, BlockPos.ZERO));
        assertNotNull(open.collision(Direction.NORTH, false).clip(frontLeg, backLeg, BlockPos.ZERO));
        for (var style : SauceStationGeometry.Style.values()) {
            var layout = style.layout();
            assertTrue(layout.outline(Direction.NORTH, true).min(Direction.Axis.Y) >= 0);
            assertTrue(layout.outline(Direction.NORTH, false).max(Direction.Axis.Y) <= 1);
            assertEquals(-1, layout.aimed(Direction.NORTH, 8, 12, 0.3));
        }
    }

    // mryt233 改：用游戏的 VoxelShape.clip 逐向检查细护板和留空，不能只抽查盒数。
    @Test void cabinetSkirtAndGuardsMatchVisibleEdges() {
        var cabinet = SauceStationGeometry.Style.CABINET.layout();
        for (var facing : Direction.Plane.HORIZONTAL) {
            var lower = cabinet.outline(facing, false);
            assertNull(lower.clip(point(facing, 3, .7, -.5), point(facing, 3, .7, .5), BlockPos.ZERO), facing.name());
            var rail = lower.clip(point(facing, 7.8, 11.2, -1), point(facing, 7.8, 11.2, 4), BlockPos.ZERO);
            assertNotNull(rail, facing.name());
            assertEquals(0, rail.getLocation().distanceTo(point(facing, 7.8, 11.2, .4)), 1e-7);
            assertEquals(-1, cabinet.aimed(facing, rail.getLocation().x * 16, 11.2, rail.getLocation().z * 16));
            var side = lower.clip(point(facing, .7, 15, 3), point(facing, .7, 15, 8), BlockPos.ZERO);
            assertNotNull(side, facing.name());
            assertEquals(0, side.getLocation().distanceTo(point(facing, .7, 15, 5.4)), 1e-7);
        }
    }

    @Test void openShelfPreservesCeilingLegsAndRearOpeningInAllOrientations() {
        var open = SauceStationGeometry.Style.OPEN.layout();
        for (var facing : Direction.Plane.HORIZONTAL) {
            var collision = open.collision(facing, false);
            assertNull(collision.clip(point(facing, 8, 7, 8), point(facing, 8, 9.45, 8), BlockPos.ZERO));
            var ceiling = collision.clip(point(facing, 8, 7, 8), point(facing, 8, 9.8, 8), BlockPos.ZERO);
            assertNotNull(ceiling);
            assertEquals(9.5 / 16, ceiling.getLocation().y, 1e-7);
            assertNotNull(collision.clip(point(facing, 8, 4, 8), point(facing, 8, 3, 8), BlockPos.ZERO));
            for (double x : new double[]{1.5, 14.5}) {
                for (double z : new double[]{1.5, 14.5}) {
                    assertNotNull(collision.clip(point(facing, x, 7, z - 2), point(facing, x, 7, z), BlockPos.ZERO));
                }
            }
            var upper = open.outline(facing, true);
            assertNull(upper.clip(point(facing, 8, 18, 17), point(facing, 8, 18, 15.25), BlockPos.ZERO.above()));
            for (double x : new double[]{1.1, 14.9}) {
                var post = upper.clip(point(facing, x, 18, 17), point(facing, x, 18, 15.1), BlockPos.ZERO.above());
                assertNotNull(post, facing.name());
                assertEquals(0, post.getLocation().distanceTo(point(facing, x, 18, 15.4)), 1e-7);
            }
        }
    }

    // mryt233 改：全架收齐至 0.6..15.4，外侧 0.55 处不应有看不见的命中，0.6 开始命中且维持 y<9.9 储物分流。
    @Test void splitDeckKeepsItsNewOuterEdgeAndStorageBoundary() {
        var open = SauceStationGeometry.Style.OPEN.layout();
        for (var facing : Direction.Plane.HORIZONTAL) {
            var outline = open.outline(facing, false);
            var collision = open.collision(facing, false);
            for (double y : new double[]{9.8, 9.9, 10}) {
                var outside = point(facing, .55, y, -1);
                var outsideEnd = point(facing, .55, y, 17);
                assertNull(outline.clip(outside, outsideEnd, BlockPos.ZERO), facing.name());
                assertNull(collision.clip(outside, outsideEnd, BlockPos.ZERO), facing.name());
                var from = point(facing, 8, y, -1);
                var to = point(facing, 8, y, 7);
                var front = outline.clip(from, to, BlockPos.ZERO);
                assertNotNull(front, facing.name());
                assertEquals(0, front.getLocation().distanceTo(point(facing, 8, y, .6)), 1e-8);
                assertEquals(y < 9.9, SauceStationBlock.isStorageHit(BlockPos.ZERO, front.getLocation()));
                var atSeam = collision.clip(point(facing, 8, 9, 5.5), point(facing, 8, 10, 5.5), BlockPos.ZERO);
                assertNotNull(atSeam, facing.name());
                assertEquals(9.5 / 16, atSeam.getLocation().y, 1e-8);
            }
        }
    }

    private static Vec3 point(Direction facing, double x, double y, double z) {
        double[] rotated = turn(facing, x, z);
        return new Vec3(rotated[0] / 16, y / 16, rotated[1] / 16);
    }

    @Test void oldTopPropertyValuesArePreservedBeforeNewOnes() {
        List<String> values = Arrays.stream(SauceStationTopBlock.Below.values())
            .map(SauceStationTopBlock.Below::getSerializedName).toList();
        assertEquals(List.of("none", "north", "east", "south", "west", "open_north", "open_east", "open_south", "open_west"), values);
    }

    private static double[] turn(Direction facing, double x, double z) {
        return switch (facing) {
            case EAST -> new double[]{16 - z, x};
            case SOUTH -> new double[]{16 - x, 16 - z};
            case WEST -> new double[]{z, 16 - x};
            default -> new double[]{x, z};
        };
    }
}
