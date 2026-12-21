// mryt233 改：0.4.2-beta 适配 26.3。
// 作者：mryt233
package cn.blockforge.generated.orientshotpotchronicles.client;

/** 手绘盒体的外向 CCW 面。四角 UV 依次是 (0,0)、(0,1)、(1,1)、(1,0)。 */
final class OutwardBoxFaces {
    private OutwardBoxFaces() { }

    @FunctionalInterface
    interface Face {
        void draw(float nx, float ny, float nz, float uw, float vh,
                  float x0, float y0, float z0, float x1, float y1, float z1,
                  float x2, float y2, float z2, float x3, float y3, float z3);
    }

    static void emit(float a, float b, float c, float d, float f, float g, Face face) {
        float w = d - a, h = f - b, t = g - c;
        face.draw(0, 0, -1, w, h, d,f,c, d,b,c, a,b,c, a,f,c);
        face.draw(0, 0, 1, w, h, a,f,g, a,b,g, d,b,g, d,f,g);
        face.draw(-1, 0, 0, t, h, a,f,c, a,b,c, a,b,g, a,f,g);
        face.draw(1, 0, 0, t, h, d,f,g, d,b,g, d,b,c, d,f,c);
        face.draw(0, 1, 0, w, t, a,f,c, a,f,g, d,f,g, d,f,c);
        face.draw(0, -1, 0, w, t, a,b,g, a,b,c, d,b,c, d,b,g);
    }
}
