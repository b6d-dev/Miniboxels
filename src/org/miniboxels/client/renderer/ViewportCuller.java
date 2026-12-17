package org.miniboxels.client.renderer;

import org.miniboxels.client.math.Matrix4f;

public class ViewportCuller {
    private static final ViewportCuller INSTANCE = new ViewportCuller();
    public static final int LEFT = 0;
    public static final int RIGHT = 1;
    public static final int BOTTOM = 2;
    public static final int TOP = 3;
    public static final int A = 0;
    public static final int B = 1;
    public static final int C = 2;
    private static final float[][] planes = new float[4][3];
    private static final Matrix4f clipMatrix = new Matrix4f();
    private static final float CULL_MARGIN = 8.0F;

    private ViewportCuller() {
    }

    public void update(Matrix4f projection, Matrix4f view) {
        System.arraycopy(projection.getValues(), 0, clipMatrix.getValues(), 0, 16);
        clipMatrix.multiply(view);
        float[] m = clipMatrix.getValues();
        this.setPlane(LEFT, m[3] + m[0], m[7] + m[4], m[15] + m[12]);
        this.setPlane(RIGHT, m[3] - m[0], m[7] - m[4], m[15] - m[12]);
        this.setPlane(BOTTOM, m[3] + m[1], m[7] + m[5], m[15] + m[13]);
        this.setPlane(TOP, m[3] - m[1], m[7] - m[5], m[15] - m[13]);
    }

    private void setPlane(int side, float a, float b, float c) {
        float magnitude = (float)Math.sqrt(a * a + b * b);
        if (magnitude != 0.0F) {
            a /= magnitude;
            b /= magnitude;
            c /= magnitude;
        }
        float[] plane = planes[side];
        plane[A] = a;
        plane[B] = b;
        plane[C] = c;
    }

    public boolean boxInViewport(float x1, float y1, float x2, float y2) {
        x1 -= CULL_MARGIN; y1 -= CULL_MARGIN;
        x2 += CULL_MARGIN; y2 += CULL_MARGIN;
        for (float[] p : planes) {
            float x = p[0] >= 0.0F ? x2 : x1;
            float y = p[1] >= 0.0F ? y2 : y1;
            if (p[0] * x + p[1] * y + p[2] < 0.0F) {
                return false;
            }
        }
        return true;
    }

    public static ViewportCuller getInstance() {
        return INSTANCE;
    }
}