// 作者：mryt233
// mryt233 改：内容侧适配 0.2.2。
package cn.blockforge.generated.orientshotpotchronicles.client.config;

/** 滚动条与内容之间的纯几何快照；各长度使用调用方相同的坐标单位。 */
public final class ScrollMetrics {
    private final double maxScroll;
    private final double scroll;
    private final double thumbHeight;
    private final double thumbTravel;

    /**
     * 负尺寸按零，非有限尺寸拒绝。无正视口时不滚动也不显示滑块；
     * 只有轨道不可用时仍可滚动内容。内容不足一页时滑块填满可用轨道。
     */
    public ScrollMetrics(double contentHeight, double viewportHeight, double scroll,
                         double trackHeight, double minThumbHeight) {
        double content = dimension(contentHeight);
        double viewport = dimension(viewportHeight);
        double track = dimension(trackHeight);
        double minimum = dimension(minThumbHeight);
        maxScroll = viewport > 0 ? Math.max(0, content - viewport) : 0;
        this.scroll = clampScroll(scroll);
        if (track == 0 || viewport == 0) {
            thumbHeight = 0;
            thumbTravel = 0;
        } else if (maxScroll == 0) {
            thumbHeight = track;
            thumbTravel = 0;
        } else {
            thumbHeight = Math.min(track, Math.max(minimum, track * (viewport / content)));
            thumbTravel = track - thumbHeight;
        }
    }

    public double maxScroll() {
        return maxScroll;
    }

    public double scroll() {
        return scroll;
    }

    /** 无穷大回到对应端点；NaN 不是有效位置。 */
    public double clampScroll(double position) {
        requirePosition(position);
        return Math.max(0.0, Math.min(position, maxScroll));
    }

    public double thumbHeight() {
        return thumbHeight;
    }

    /** 滑块顶部相对轨道顶部的距离。 */
    public double thumbOffset() {
        return thumbTravel == 0 ? 0 : (scroll / maxScroll) * thumbTravel;
    }

    /**
     * 由轨道相对坐标中的滑块顶部反算滚动量；调用方先从指针位置减去抓取点偏移。
     * 滑块无法移动时保留当前滚动量。
     */
    public double scrollForThumbOffset(double offset) {
        requirePosition(offset);
        if (thumbTravel == 0) return scroll;
        if (offset <= 0) return 0;
        if (offset >= thumbTravel) return maxScroll;
        return (offset / thumbTravel) * maxScroll;
    }

    /** 将自当前快照起算的滑块位移换算为目标滚动量。 */
    public double scrollForDragDelta(double delta) {
        requirePosition(delta);
        return delta == 0 ? scroll : scrollForThumbOffset(thumbOffset() + delta);
    }

    private static double dimension(double value) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException("non-finite scroll dimension");
        return Math.max(0, value);
    }

    private static void requirePosition(double value) {
        if (Double.isNaN(value)) throw new IllegalArgumentException("scroll position is NaN");
    }
}
