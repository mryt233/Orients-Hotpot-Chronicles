// 作者：mryt233
// 根据备菜架模型的轴对齐部件生成，请勿手改。
package cn.blockforge.generated.orientshotpotchronicles.hotpot;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.VoxelShape;

final class PrepRackFrames {
    private PrepRackFrames() { }

    private static final VoxelShape[] MULTI = PrepRackGeometry.frames(new double[][] {
        { 1.0, 0.0, 2.0, 2.0, 16.0, 3.0 },
        { 14.0, 0.0, 2.0, 15.0, 16.0, 3.0 },
        { 1.0, 0.0, 13.0, 2.0, 16.0, 14.0 },
        { 14.0, 0.0, 13.0, 15.0, 16.0, 14.0 },
        { 2.0, 14.8, 2.0, 14.0, 15.8, 2.8 },
        { 1.0, 0.5, 3.0, 1.8, 1.5, 13.0 },
        { 14.2, 0.5, 3.0, 15.0, 1.5, 13.0 },
        { 1.8, 0.5, 2.5, 14.2, 1.5, 13.5 },
        { 1.0, 6.0, 3.0, 1.8, 7.0, 13.0 },
        { 14.2, 6.0, 3.0, 15.0, 7.0, 13.0 },
        { 1.8, 6.0, 2.5, 14.2, 7.0, 13.5 },
        { 1.0, 11.5, 3.0, 1.8, 12.5, 13.0 },
        { 14.2, 11.5, 3.0, 15.0, 12.5, 13.0 },
        { 1.8, 11.5, 2.5, 14.2, 12.5, 13.5 },
    });

    private static final VoxelShape[] DESK = PrepRackGeometry.frames(new double[][] {
        { 1.0, 0.0, 3.0, 1.8, 10.6, 4.0 },
        { 14.2, 0.0, 3.0, 15.0, 10.6, 4.0 },
        { 1.0, 0.0, 12.0, 1.8, 2.0, 13.0 },
        { 14.2, 0.0, 12.0, 15.0, 2.0, 13.0 },
        { 1.0, 0.5, 4.0, 1.8, 1.5, 12.0 },
        { 14.2, 0.5, 4.0, 15.0, 1.5, 12.0 },
        { 1.0, 5.2, 4.0, 1.8, 6.2, 8.4 },
        { 14.2, 5.2, 4.0, 15.0, 6.2, 8.4 },
        { 1.0, 1.5, 7.5, 1.8, 5.2, 8.4 },
        { 14.2, 1.5, 7.5, 15.0, 5.2, 8.4 },
        { 1.8, 0.5, 7.7, 14.2, 1.5, 12.9 },
        { 1.8, 5.2, 3.1, 14.2, 6.2, 8.3 },
    });

    private static final VoxelShape[] WALL = PrepRackGeometry.frames(new double[][] {
        { 1.0, 12.6, 0.0, 15.0, 14.8, 4.5 },
        { 1.5, 10.6, 0.0, 2.4, 15.0, 1.0 },
        { 13.6, 10.6, 0.0, 14.5, 15.0, 1.0 },
        { 1.6, 11.2, 1.0, 2.4, 12.6, 3.3 },
        { 13.6, 11.2, 1.0, 14.4, 12.6, 3.3 },
        { 1.5, 10.6, 2.3, 14.5, 11.4, 3.3 },
        { 4.1, 9.35, 2.65, 4.9, 10.6, 3.35 },
        { 4.1, 9.0, 2.65, 4.9, 9.35, 4.35 },
        { 4.1, 9.35, 3.65, 4.9, 9.85, 4.35 },
        { 11.1, 9.35, 2.65, 11.9, 10.6, 3.35 },
        { 11.1, 9.0, 2.65, 11.9, 9.35, 4.35 },
        { 11.1, 9.35, 3.65, 11.9, 9.85, 4.35 },
    });

    private static final VoxelShape[] CEILING = PrepRackGeometry.frames(new double[][] {
        { 2.0, 10.8, 7.5, 3.0, 16.0, 8.5 },
        { 13.0, 10.8, 7.5, 14.0, 16.0, 8.5 },
        { 1.0, 11.4, 6.5, 15.0, 13.2, 9.5 },
        { 1.5, 10.6, 7.5, 14.5, 11.4, 8.5 },
        { 4.1, 9.35, 7.65, 4.9, 10.6, 8.35 },
        { 4.1, 9.0, 7.65, 4.9, 9.35, 9.15 },
        { 4.1, 9.35, 8.450000000000001, 4.9, 9.85, 9.15 },
        { 11.1, 9.35, 7.65, 11.9, 10.6, 8.35 },
        { 11.1, 9.0, 7.65, 11.9, 9.35, 9.15 },
        { 11.1, 9.35, 8.450000000000001, 11.9, 9.85, 9.15 },
    });

    static VoxelShape get(PrepRackBlock.Kind kind, PrepRackBlock.Mount mount, Direction facing) {
        return (cn.blockforge.orient.framework.pure.Java8.evaluate(() -> { switch (kind) {
            case MULTI_TIER : return  MULTI;
            case DESKTOP : return  DESK;
            case HANGING : return  mount == PrepRackBlock.Mount.CEILING ? CEILING : WALL;
        default: throw new IllegalStateException("Unhandled value");
} }))[facing.get2DDataValue()];
    }
}
