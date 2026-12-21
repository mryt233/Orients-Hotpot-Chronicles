// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

import com.mojang.math.Matrix4f;
import com.mojang.math.Vector3f;
import net.minecraft.core.Direction;

final class BoardKnifeRenderPose {
    private static final float PX = 1f / 16;
    private BoardKnifeRenderPose() {}

    // 1.16.5 的矩阵构造与乘法在专用服务端有裁剪，不能放在共有刀位几何类内。
    static Matrix4f itemTransform(Direction side) {
        float yaw;
        switch (side) {
            case WEST: yaw = -90; break;
            case NORTH: yaw = 180; break;
            case EAST: yaw = 90; break;
            default: yaw = 0;
        }
        Matrix4f pose = Matrix4f.createTranslateMatrix(.5f, 0, .5f);
        pose.multiply(Vector3f.YP.rotationDegrees(yaw));
        pose.multiply(Matrix4f.createTranslateMatrix((12.90f - 8) * PX, 1.75f * PX, (5.70f - 8) * PX));
        pose.multiply(Vector3f.YP.rotationDegrees(100));
        pose.multiply(Vector3f.XP.rotationDegrees(4.5f));
        pose.multiply(Vector3f.ZP.rotationDegrees(-111));
        pose.multiply(Matrix4f.createScaleMatrix(.56f, .56f, .56f));
        pose.multiply(Matrix4f.createTranslateMatrix(-8 * PX, -3 * PX, -.5f * PX));
        return pose;
    }
}
