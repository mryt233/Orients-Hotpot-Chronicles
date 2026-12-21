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

    public static final class Surface {
        private final float y;
        private final float u0;
        private final float v0;
        private final float u1;
        private final float v1;
        private final int turns;
        public Surface(float y, float u0, float v0, float u1, float v1, int turns) {
            this.y = y;
            this.u0 = u0;
            this.v0 = v0;
            this.u1 = u1;
            this.v1 = v1;
            this.turns = turns;
        }
        public float y() { return y; }
        public float u0() { return u0; }
        public float v0() { return v0; }
        public float u1() { return u1; }
        public float v1() { return v1; }
        public int turns() { return turns; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Surface value = (Surface) other;
            return true && java.util.Objects.equals(y, value.y) && java.util.Objects.equals(u0, value.u0) && java.util.Objects.equals(v0, value.v0) && java.util.Objects.equals(u1, value.u1) && java.util.Objects.equals(v1, value.v1) && java.util.Objects.equals(turns, value.turns);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(y);
            hash = 31 * hash + java.util.Objects.hashCode(u0);
            hash = 31 * hash + java.util.Objects.hashCode(v0);
            hash = 31 * hash + java.util.Objects.hashCode(u1);
            hash = 31 * hash + java.util.Objects.hashCode(v1);
            hash = 31 * hash + java.util.Objects.hashCode(turns);
            return hash;
        }
        @Override public String toString() { return "Surface[" + "y=" + y + ", u0=" + u0 + ", v0=" + v0 + ", u1=" + u1 + ", v1=" + v1 + ", turns=" + turns + "]"; }

        private Surface(float[] values) {
            this(values[0], values[1], values[2], values[3], values[4], (int) values[5]);
        }
    }

    public static final class Bowl {
        private final float x0;
        private final float z0;
        private final float x1;
        private final float z1;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Surface surface;
        private final java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Surface> garnish;
        public Bowl(float x0, float z0, float x1, float z1, cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Surface surface, java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Surface> garnish) {
            this.x0 = x0;
            this.z0 = z0;
            this.x1 = x1;
            this.z1 = z1;
            this.surface = surface;
            this.garnish = garnish;
        }
        public float x0() { return x0; }
        public float z0() { return z0; }
        public float x1() { return x1; }
        public float z1() { return z1; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Surface surface() { return surface; }
        public java.util.List<cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Surface> garnish() { return garnish; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Bowl value = (Bowl) other;
            return true && java.util.Objects.equals(x0, value.x0) && java.util.Objects.equals(z0, value.z0) && java.util.Objects.equals(x1, value.x1) && java.util.Objects.equals(z1, value.z1) && java.util.Objects.equals(surface, value.surface) && java.util.Objects.equals(garnish, value.garnish);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(x0);
            hash = 31 * hash + java.util.Objects.hashCode(z0);
            hash = 31 * hash + java.util.Objects.hashCode(x1);
            hash = 31 * hash + java.util.Objects.hashCode(z1);
            hash = 31 * hash + java.util.Objects.hashCode(surface);
            hash = 31 * hash + java.util.Objects.hashCode(garnish);
            return hash;
        }
        @Override public String toString() { return "Bowl[" + "x0=" + x0 + ", z0=" + z0 + ", x1=" + x1 + ", z1=" + z1 + ", surface=" + surface + ", garnish=" + garnish + "]"; }

        private Bowl(BowlFile file) {
            this(file.inner()[0], file.inner()[1], file.inner()[2], file.inner()[3],
                new Surface(file.surface()), cn.blockforge.orient.framework.pure.Java8.toList(Arrays.stream(file.garnish()).map(Surface::new)));
        }
    }

    private static final class BowlFile {
        private final double[] bounds;
        private final float[] inner;
        private final float[] surface;
        private final float[][] garnish;
        private BowlFile(double[] bounds, float[] inner, float[] surface, float[][] garnish) {
            this.bounds = bounds;
            this.inner = inner;
            this.surface = surface;
            this.garnish = garnish;
        }
        public double[] bounds() { return bounds; }
        public float[] inner() { return inner; }
        public float[] surface() { return surface; }
        public float[][] garnish() { return garnish; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            BowlFile value = (BowlFile) other;
            return true && java.util.Objects.equals(bounds, value.bounds) && java.util.Objects.equals(inner, value.inner) && java.util.Objects.equals(surface, value.surface) && java.util.Objects.equals(garnish, value.garnish);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(bounds);
            hash = 31 * hash + java.util.Objects.hashCode(inner);
            hash = 31 * hash + java.util.Objects.hashCode(surface);
            hash = 31 * hash + java.util.Objects.hashCode(garnish);
            return hash;
        }
        @Override public String toString() { return "BowlFile[" + "bounds=" + bounds + ", inner=" + inner + ", surface=" + surface + ", garnish=" + garnish + "]"; }
 }
    /** mryt233 改：开放式底层搁板的可见净空；以朝北模型的像素为坐标。 */
    public static final class Shelf {
        private final float x0;
        private final float floor;
        private final float z0;
        private final float x1;
        private final float ceiling;
        private final float z1;
        public Shelf(float x0, float floor, float z0, float x1, float ceiling, float z1) {
            this.x0 = x0;
            this.floor = floor;
            this.z0 = z0;
            this.x1 = x1;
            this.ceiling = ceiling;
            this.z1 = z1;
        }
        public float x0() { return x0; }
        public float floor() { return floor; }
        public float z0() { return z0; }
        public float x1() { return x1; }
        public float ceiling() { return ceiling; }
        public float z1() { return z1; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Shelf value = (Shelf) other;
            return true && java.util.Objects.equals(x0, value.x0) && java.util.Objects.equals(floor, value.floor) && java.util.Objects.equals(z0, value.z0) && java.util.Objects.equals(x1, value.x1) && java.util.Objects.equals(ceiling, value.ceiling) && java.util.Objects.equals(z1, value.z1);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(x0);
            hash = 31 * hash + java.util.Objects.hashCode(floor);
            hash = 31 * hash + java.util.Objects.hashCode(z0);
            hash = 31 * hash + java.util.Objects.hashCode(x1);
            hash = 31 * hash + java.util.Objects.hashCode(ceiling);
            hash = 31 * hash + java.util.Objects.hashCode(z1);
            return hash;
        }
        @Override public String toString() { return "Shelf[" + "x0=" + x0 + ", floor=" + floor + ", z0=" + z0 + ", x1=" + x1 + ", ceiling=" + ceiling + ", z1=" + z1 + "]"; }

        // 正面朝北，面对搁板时左边是东（较大的 x），和九碗编号一致。
        public float centerX(int cell) { return x0 + (x1 - x0) * (cell % 2 == 0 ? .75F : .25F); }
        public float centerZ(int cell) { return z0 + (z1 - z0) * (cell < 2 ? .25F : .75F); }
        public float cellWidth() { return (x1 - x0) / 2F; }
        public float cellDepth() { return (z1 - z0) / 2F; }
    }

    private static final class LayoutFile {
        private final double[][] body;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.BowlFile[] bowls;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Shelf shelf;
        private LayoutFile(double[][] body, cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.BowlFile[] bowls, cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Shelf shelf) {
            this.body = body;
            this.bowls = bowls;
            this.shelf = shelf;
        }
        public double[][] body() { return body; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.BowlFile[] bowls() { return bowls; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.Shelf shelf() { return shelf; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            LayoutFile value = (LayoutFile) other;
            return true && java.util.Objects.equals(body, value.body) && java.util.Objects.equals(bowls, value.bowls) && java.util.Objects.equals(shelf, value.shelf);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(body);
            hash = 31 * hash + java.util.Objects.hashCode(bowls);
            hash = 31 * hash + java.util.Objects.hashCode(shelf);
            return hash;
        }
        @Override public String toString() { return "LayoutFile[" + "body=" + body + ", bowls=" + bowls + ", shelf=" + shelf + "]"; }
 }
    private static final class GeometryFile {
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.LayoutFile cabinet;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.LayoutFile open;
        private GeometryFile(cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.LayoutFile cabinet, cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.LayoutFile open) {
            this.cabinet = cabinet;
            this.open = open;
        }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.LayoutFile cabinet() { return cabinet; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry.LayoutFile open() { return open; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            GeometryFile value = (GeometryFile) other;
            return true && java.util.Objects.equals(cabinet, value.cabinet) && java.util.Objects.equals(open, value.open);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(cabinet);
            hash = 31 * hash + java.util.Objects.hashCode(open);
            return hash;
        }
        @Override public String toString() { return "GeometryFile[" + "cabinet=" + cabinet + ", open=" + open + "]"; }
 }
    private static final class Layouts {
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry cabinet;
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry open;
        private Layouts(cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry cabinet, cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry open) {
            this.cabinet = cabinet;
            this.open = open;
        }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry cabinet() { return cabinet; }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.SauceStationGeometry open() { return open; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Layouts value = (Layouts) other;
            return true && java.util.Objects.equals(cabinet, value.cabinet) && java.util.Objects.equals(open, value.open);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(cabinet);
            hash = 31 * hash + java.util.Objects.hashCode(open);
            return hash;
        }
        @Override public String toString() { return "Layouts[" + "cabinet=" + cabinet + ", open=" + open + "]"; }
 }
    private static final class FacingShapes {
        private final net.minecraft.world.phys.shapes.VoxelShape body;
        private final net.minecraft.world.phys.shapes.VoxelShape lowerCollision;
        private final net.minecraft.world.phys.shapes.VoxelShape upperCollision;
        private final net.minecraft.world.phys.shapes.VoxelShape lowerOutline;
        private final net.minecraft.world.phys.shapes.VoxelShape upperOutline;
        private final java.util.List<net.minecraft.world.phys.shapes.VoxelShape> bowls;
        private FacingShapes(net.minecraft.world.phys.shapes.VoxelShape body, net.minecraft.world.phys.shapes.VoxelShape lowerCollision, net.minecraft.world.phys.shapes.VoxelShape upperCollision, net.minecraft.world.phys.shapes.VoxelShape lowerOutline, net.minecraft.world.phys.shapes.VoxelShape upperOutline, java.util.List<net.minecraft.world.phys.shapes.VoxelShape> bowls) {
            this.body = body;
            this.lowerCollision = lowerCollision;
            this.upperCollision = upperCollision;
            this.lowerOutline = lowerOutline;
            this.upperOutline = upperOutline;
            this.bowls = bowls;
        }
        public net.minecraft.world.phys.shapes.VoxelShape body() { return body; }
        public net.minecraft.world.phys.shapes.VoxelShape lowerCollision() { return lowerCollision; }
        public net.minecraft.world.phys.shapes.VoxelShape upperCollision() { return upperCollision; }
        public net.minecraft.world.phys.shapes.VoxelShape lowerOutline() { return lowerOutline; }
        public net.minecraft.world.phys.shapes.VoxelShape upperOutline() { return upperOutline; }
        public java.util.List<net.minecraft.world.phys.shapes.VoxelShape> bowls() { return bowls; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            FacingShapes value = (FacingShapes) other;
            return true && java.util.Objects.equals(body, value.body) && java.util.Objects.equals(lowerCollision, value.lowerCollision) && java.util.Objects.equals(upperCollision, value.upperCollision) && java.util.Objects.equals(lowerOutline, value.lowerOutline) && java.util.Objects.equals(upperOutline, value.upperOutline) && java.util.Objects.equals(bowls, value.bowls);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(body);
            hash = 31 * hash + java.util.Objects.hashCode(lowerCollision);
            hash = 31 * hash + java.util.Objects.hashCode(upperCollision);
            hash = 31 * hash + java.util.Objects.hashCode(lowerOutline);
            hash = 31 * hash + java.util.Objects.hashCode(upperOutline);
            hash = 31 * hash + java.util.Objects.hashCode(bowls);
            return hash;
        }
        @Override public String toString() { return "FacingShapes[" + "body=" + body + ", lowerCollision=" + lowerCollision + ", upperCollision=" + upperCollision + ", lowerOutline=" + lowerOutline + ", upperOutline=" + upperOutline + ", bowls=" + bowls + "]"; }
 }

    private final BowlFile[] bowlFiles;
    private final List<Bowl> bowls;
    private final Shelf shelf;
    private final FacingShapes[] shapes = new FacingShapes[4];

    private SauceStationGeometry(LayoutFile file) {
        this.bowlFiles = file.bowls();
        this.shelf = file.shelf();
        this.bowls = cn.blockforge.orient.framework.pure.Java8.toList(Arrays.stream(bowlFiles).map(Bowl::new));
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape body = Shapes.empty();
            for (double[] box : file.body()) {
                body = Shapes.or(body, rotated(facing, box));
            }
            List<VoxelShape> parts = cn.blockforge.orient.framework.pure.Java8.toList(Arrays.stream(bowlFiles).map(b -> rotated(facing, b.bounds())));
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
        switch (facing) {
            case EAST : return  Block.box(16 - b[5], b[1], b[0], 16 - b[2], b[4], b[3]);
            case SOUTH : return  Block.box(16 - b[3], b[1], 16 - b[5], 16 - b[0], b[4], 16 - b[2]);
            case WEST : return  Block.box(b[2], b[1], 16 - b[3], b[5], b[4], 16 - b[0]);
            default : return  Block.box(b[0], b[1], b[2], b[3], b[4], b[5]);
        }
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
            case EAST : { { lx = z; lz = 16 - x; } break; }
            case SOUTH : { { lx = 16 - x; lz = 16 - z; } break; }
            case WEST : { { lx = 16 - z; lz = x; } break; }
            default : { { lx = x; lz = z; } break; }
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
