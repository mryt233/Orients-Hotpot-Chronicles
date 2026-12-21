// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import java.util.List;

/** 不依赖客户端模型类的陈列尺寸计算；模型的绝对尺寸保留，不归一化为同样大。 */
public final class PrepRackDisplay {
    public static final double BASE_SCALE = 0.5;
    public static final double GAP = .0035;
    private static final double MIN_DISPLAY_FRACTION = .7;

    private PrepRackDisplay() { }

    public static final class Shelf {
        private final int count;
        private final double scale;
        private final double height;
        private final double step;
        private final double stagger;
        public Shelf(int count, double scale, double height, double step, double stagger) {
            this.count = count;
            this.scale = scale;
            this.height = height;
            this.step = step;
            this.stagger = stagger;
        }
        public int count() { return count; }
        public double scale() { return scale; }
        public double height() { return height; }
        public double step() { return step; }
        public double stagger() { return stagger; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Shelf value = (Shelf) other;
            return true && java.util.Objects.equals(count, value.count) && java.util.Objects.equals(scale, value.scale) && java.util.Objects.equals(height, value.height) && java.util.Objects.equals(step, value.step) && java.util.Objects.equals(stagger, value.stagger);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(count);
            hash = 31 * hash + java.util.Objects.hashCode(scale);
            hash = 31 * hash + java.util.Objects.hashCode(height);
            hash = 31 * hash + java.util.Objects.hashCode(step);
            hash = 31 * hash + java.util.Objects.hashCode(stagger);
            return hash;
        }
        @Override public String toString() { return "Shelf[" + "count=" + count + ", scale=" + scale + ", height=" + height + ", step=" + step + ", stagger=" + stagger + "]"; }
 }
    public static final class Point {
        private final double x;
        private final double y;
        public Point(double x, double y) {
            this.x = x;
            this.y = y;
        }
        public double x() { return x; }
        public double y() { return y; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Point value = (Point) other;
            return true && java.util.Objects.equals(x, value.x) && java.util.Objects.equals(y, value.y);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(x);
            hash = 31 * hash + java.util.Objects.hashCode(y);
            return hash;
        }
        @Override public String toString() { return "Point[" + "x=" + x + ", y=" + y + "]"; }
 }
    /** 锚点是模型坐标；尺寸按旋转后从锚点开始的真实不透明范围计算。 */
    public static final class Hanger {
        private final cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackDisplay.Point anchor;
        private final double angle;
        private final double halfWidth;
        private final double height;
        public Hanger(cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackDisplay.Point anchor, double angle, double halfWidth, double height) {
            this.anchor = anchor;
            this.angle = angle;
            this.halfWidth = halfWidth;
            this.height = height;
        }
        public cn.blockforge.generated.orientshotpotchronicles.hotpot.PrepRackDisplay.Point anchor() { return anchor; }
        public double angle() { return angle; }
        public double halfWidth() { return halfWidth; }
        public double height() { return height; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            Hanger value = (Hanger) other;
            return true && java.util.Objects.equals(anchor, value.anchor) && java.util.Objects.equals(angle, value.angle) && java.util.Objects.equals(halfWidth, value.halfWidth) && java.util.Objects.equals(height, value.height);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(anchor);
            hash = 31 * hash + java.util.Objects.hashCode(angle);
            hash = 31 * hash + java.util.Objects.hashCode(halfWidth);
            hash = 31 * hash + java.util.Objects.hashCode(height);
            return hash;
        }
        @Override public String toString() { return "Hanger[" + "anchor=" + anchor + ", angle=" + angle + ", halfWidth=" + halfWidth + ", height=" + height + "]"; }
 }

    public static Shelf shelf(PrepRackGeometry.Cell cell, RackRuleDef.Layout layout, int count,
                              double w, double h, double d, double tilt, double target, double spacing) {
        double height = Math.abs(h * Math.cos(tilt)) + Math.abs(d * Math.sin(tilt));
        double depth = Math.abs(d * Math.cos(tilt)) + Math.abs(h * Math.sin(tilt));
        double roomW = 2 * (cell.halfWidth() - GAP);
        double roomH = 2 * (cell.halfHeight() - GAP);
        double roomD = 2 * (cell.halfDepth() - GAP);
        double single = Math.min(target, Math.min(roomW / w, Math.min(roomH / height, roomD / depth)));
        double extent;
        double room;
        switch (layout) {
            case ROW_DEPTH : { { extent = depth; room = roomD; } break; }
            case FLAT_PILE : { { extent = height; room = roomH; } break; }
            case UPRIGHT : { { extent = w; room = roomW; } break; }
            default : { { return new Shelf(1, single, height, 0, 0); } }
        }
        // 优先保住尺寸，再减少多余的视觉副本；不是库存上限。
        int shown = Math.max(1, Math.min(count, (int) ((room + GAP) / (extent * single * MIN_DISPLAY_FRACTION + GAP))));
        double scale = Math.min(single, (room - (shown - 1) * GAP) / (shown * extent));
        double step = shown <= 1 ? 0 : Math.min((room - extent * scale) / (shown - 1), Math.max(extent * scale + GAP, spacing));
        double stagger = shown > 1 && layout == RackRuleDef.Layout.ROW_DEPTH
            ? Math.min(.007, Math.max(0, roomH - height * scale) / (shown - 1)) : 0;
        return new Shelf(shown, scale, height, step, stagger);
    }

    /** 普通单位立方体在架板上的缩略排布，最后一排只有一件时居中。 */
    public static final class CubeGrid {
        private final int count;
        private final double scale;
        public CubeGrid(int count, double scale) {
            this.count = count;
            this.scale = scale;
        }
        public int count() { return count; }
        public double scale() { return scale; }
        @Override public boolean equals(Object other) {
            if (this == other) return true;
            if (other == null || other.getClass() != getClass()) return false;
            CubeGrid value = (CubeGrid) other;
            return true && java.util.Objects.equals(count, value.count) && java.util.Objects.equals(scale, value.scale);
        }
        @Override public int hashCode() {
            int hash = 0;
            hash = 31 * hash + java.util.Objects.hashCode(count);
            hash = 31 * hash + java.util.Objects.hashCode(scale);
            return hash;
        }
        @Override public String toString() { return "CubeGrid[" + "count=" + count + ", scale=" + scale + "]"; }

        public double x(int i) {
            int columns = Math.min(2, count - i / 2 * 2);
            return (i % 2 - (columns - 1) * .5) * (scale + GAP);
        }
        public double z(int i) { return (i / 2 - ((count + 1) / 2 - 1) * .5) * (scale + GAP); }
    }

    public static CubeGrid cubeGrid(PrepRackGeometry.Cell cell, int count, int budget, double target) {
        int n = Math.max(1, Math.min(4, Math.min(count, budget)));
        int cols = Math.min(2, n), rows = (n + 1) / 2;
        double scale = Math.min(target, Math.min(2 * (cell.halfHeight() - GAP), Math.min(
            (2 * (cell.halfWidth() - GAP) - (cols - 1) * GAP) / cols,
            (2 * (cell.halfDepth() - GAP) - (rows - 1) * GAP) / rows)));
        return new CubeGrid(n, scale);
    }

    public static boolean autoCube(PrepRackBlock.Kind kind, boolean blockItem, boolean unitCube, RackRuleDef.Layout explicit) {
        return kind != PrepRackBlock.Kind.HANGING && blockItem && unitCube && explicit == null;
    }

    /** 返回单位立方体指定面上的角编号；形似立方体但只有外包框相同的模型不能多显。 */
    public static int faceCorner(net.minecraft.core.Direction face, double x, double y, double z) {
        int a = axisEnd(x), b = axisEnd(y), c = axisEnd(z);
        if (a < 0 || b < 0 || c < 0) return -1;
        switch (face) {
            case DOWN : return  b == 0 ? a * 2 + c : -1;
            case UP : return  b == 1 ? a * 2 + c : -1;
            case WEST : return  a == 0 ? b * 2 + c : -1;
            case EAST : return  a == 1 ? b * 2 + c : -1;
            case NORTH : return  c == 0 ? a * 2 + b : -1;
            case SOUTH : return  c == 1 ? a * 2 + b : -1;
        default: throw new IllegalStateException("Unhandled value");
}
    }

    private static int axisEnd(double v) { return Math.abs(v) < 1e-6 ? 0 : Math.abs(v-1) < 1e-6 ? 1 : -1; }

    public static double hungScale(PrepRackGeometry.Cell cell, Hanger hanger, double depth, double target) {
        return Math.min(target, Math.min((cell.halfWidth() - GAP) / Math.max(.01, hanger.halfWidth()),
            Math.min((2 * cell.halfHeight() - GAP) / Math.max(.02, hanger.height()), 2 * (cell.halfDepth() - GAP) / depth)));
    }

    /** 让工具沿着抓握端自然垂下；转正后钩尖仍贴在真实轮廓，不贴透明画布。 */
    public static Hanger hanger(List<Point> outline, Point edge, double cx, double cy, boolean swing) {
        double angle = swing ? Math.atan2(edge.x() - cx, edge.y() - cy) : 0;
        double c = Math.cos(angle), s = Math.sin(angle);
        double loX = Double.POSITIVE_INFINITY, hiX = Double.NEGATIVE_INFINITY;
        double loY = Double.POSITIVE_INFINITY, hiY = Double.NEGATIVE_INFINITY;
        // 先旋转轮廓，再取最上缘；倾斜的细长工具不必为一大块透明边缩小。
        double ax = edge.x() * c - edge.y() * s;
        double ay = edge.x() * s + edge.y() * c;
        for (Point p : outline) {
            double x = p.x() * c - p.y() * s, y = p.x() * s + p.y() * c;
            loX = Math.min(loX, x); hiX = Math.max(hiX, x);
            loY = Math.min(loY, y); hiY = Math.max(hiY, y);
        }
        if (hiY - ay > 1e-7) {
            double distance = Double.POSITIVE_INFINITY;
            double target = ax;
            for (Point p : outline) {
                double x = p.x() * c - p.y() * s, y = p.x() * s + p.y() * c;
                if (hiY - y <= 1e-7 && Math.abs(x - target) < distance) {
                    distance = Math.abs(x - target);
                    ax = x;
                }
            }
            ay = hiY;
        }
        return new Hanger(new Point(ax * c + ay * s, -ax * s + ay * c), angle,
            Math.max(ax - loX, hiX - ax), ay - loY);
    }
}
