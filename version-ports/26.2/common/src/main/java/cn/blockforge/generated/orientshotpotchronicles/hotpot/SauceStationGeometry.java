// mryt233 改：0.4.2-beta 适配 26.2。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import com.google.gson.Gson;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

/** 内置布局由蘸料台生成器与模型一起生成，不从世界或数据包热加载。坐标为模型像素，正面朝北。 */
public final class SauceStationGeometry {
    private static final VoxelShape LOWER_CELL = Block.box(0, 0, 0, 16, 16, 16);
    private static final VoxelShape UPPER_CELL = Block.box(0, 16, 0, 16, 32, 16);
    private static final Layouts LAYOUTS = load();

    public enum Style {
        CABINET, OPEN;

        SauceStationGeometry layout() {
            return this == CABINET ? LAYOUTS.cabinet() : LAYOUTS.open();
        }
    }

    public record Surface(float y, float u0, float v0, float u1, float v1, int turns) {
        private Surface(float[] values) {
            this(values[0], values[1], values[2], values[3], values[4], (int) values[5]);
        }
    }

    public record Bowl(float x0, float z0, float x1, float z1, Surface surface, List<Surface> garnish) {
        private Bowl(BowlFile file) {
            this(file.inner()[0], file.inner()[1], file.inner()[2], file.inner()[3],
                new Surface(file.surface()), Arrays.stream(file.garnish()).map(Surface::new).toList());
        }
    }

    private record BowlFile(double[] bounds, float[] inner, float[] surface, float[][] garnish) { }
    /** mryt233 改：开放式底层搁板的可见净空；以朝北模型的像素为坐标。 */
    public record Shelf(float x0, float floor, float z0, float x1, float ceiling, float z1) {
        // 正面朝北，面对搁板时左边是东（较大的 x），和九碗编号一致。
        public float centerX(int cell) { return x0 + (x1 - x0) * (cell % 2 == 0 ? .75F : .25F); }
        public float centerZ(int cell) { return z0 + (z1 - z0) * (cell < 2 ? .25F : .75F); }
        public float cellWidth() { return (x1 - x0) / 2F; }
        public float cellDepth() { return (z1 - z0) / 2F; }
    }

    private record LayoutFile(double[][] body, BowlFile[] bowls, Shelf shelf) { }
    private record GeometryFile(LayoutFile cabinet, LayoutFile open) { }
    private record Layouts(SauceStationGeometry cabinet, SauceStationGeometry open) { }
    private record FacingShapes(VoxelShape body, VoxelShape lowerCollision, VoxelShape upperCollision,
                                VoxelShape lowerOutline, VoxelShape upperOutline, List<VoxelShape> bowls) { }

    private final BowlFile[] bowlFiles;
    private final List<Bowl> bowls;
    private final Shelf shelf;
    private final FacingShapes[] shapes = new FacingShapes[4];

    private SauceStationGeometry(LayoutFile file) {
        this.bowlFiles = file.bowls();
        this.shelf = file.shelf();
        this.bowls = Arrays.stream(bowlFiles).map(Bowl::new).toList();
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape body = Shapes.empty();
            for (double[] box : file.body()) {
                body = Shapes.or(body, rotated(facing, box));
            }
            List<VoxelShape> parts = Arrays.stream(bowlFiles).map(b -> rotated(facing, b.bounds())).toList();
            VoxelShape outline = body;
            for (VoxelShape part : parts) {
                outline = Shapes.or(outline, part);
            }
            shapes[facing.get2DDataValue()] = new FacingShapes(body.optimize(), lower(body), upper(body),
                lower(outline), upper(outline), parts);
        }
    }

    private static Layouts load() {
        String resource = "/assets/" + HotPot.MOD_ID + "/geometry/sauce_stations.json";
        try (InputStream bytes = SauceStationGeometry.class.getResourceAsStream(resource)) {
            if (bytes == null) {
                throw new IllegalStateException("Missing built-in sauce station geometry: " + resource);
            }
            GeometryFile file = new Gson().fromJson(new InputStreamReader(bytes, StandardCharsets.UTF_8), GeometryFile.class);
            return new Layouts(new SauceStationGeometry(file.cabinet()), new SauceStationGeometry(file.open()));
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read built-in sauce station geometry: " + resource, e);
        }
    }

    private static VoxelShape lower(VoxelShape whole) {
        return Shapes.join(whole, LOWER_CELL, BooleanOp.AND);
    }

    private static VoxelShape upper(VoxelShape whole) {
        return Shapes.join(whole, UPPER_CELL, BooleanOp.AND).move(0, -1, 0);
    }

    private static VoxelShape rotated(Direction facing, double[] b) {
        return switch (facing) {
            case EAST -> Block.box(16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]);
            case SOUTH -> Block.box(16 - b[3], b[1], 16 - b[5], 16 - b[0], b[4], 16 - b[2]);
            case WEST -> Block.box(b[2], b[1], 16 - b[3], b[5], b[4], 16 - b[0]);
            default -> Block.box(b[0], b[1], b[2], b[3], b[4], b[5]);
        };
    }

    public Bowl bowl(int i) { return bowls.get(i); }
    public Shelf shelf() { return shelf; }

    VoxelShape outline(Direction facing, boolean upper) {
        FacingShapes s = shapes[facing.get2DDataValue()];
        return upper ? s.upperOutline() : s.lowerOutline();
    }

    VoxelShape collision(Direction facing, boolean upper) {
        FacingShapes s = shapes[facing.get2DDataValue()];
        return upper ? s.upperCollision() : s.lowerCollision();
    }

    VoxelShape part(Direction facing, int i) {
        FacingShapes s = shapes[facing.get2DDataValue()];
        return i < 0 ? s.body() : s.bowls().get(i);
    }

    int aimed(Direction facing, double x, double y, double z) {
        double lx, lz;
        switch (facing) {
            case EAST -> { lx = z; lz = 16 - x; }
            case SOUTH -> { lx = 16 - x; lz = 16 - z; }
            case WEST -> { lx = 16 - z; lz = x; }
            default -> { lx = x; lz = z; }
        }
        for (int i = 0; i < bowlFiles.length; i++) {
            double[] b = bowlFiles[i].bounds();
            if (lx >= b[0] && lx <= b[3] && y >= b[1] && y <= b[4] && lz >= b[2] && lz <= b[5]) {
                return i;
            }
        }
        return -1;
    }
}
