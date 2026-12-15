package org.miniboxels.client.math;

import java.nio.FloatBuffer;
import java.util.Arrays;

public class Matrix4f {
    private float[] m;

    public Matrix4f() {
        this.m = new float[16];
        this.identity();
    }

    public Matrix4f(Matrix4f other) {
        this.m = other.m.clone();
    }

    public Matrix4f identity() {
        Arrays.fill(this.m, 0.0f);
        this.m[0] = 1.0f;
        this.m[5] = 1.0f;
        this.m[10] = 1.0f;
        this.m[15] = 1.0f;
        return this;
    }

    public Matrix4f setOrtho(float left, float right, float bottom, float top, float zNear, float zFar) {
        this.identity();
        this.m[0] = 2.0f / (right - left);
        this.m[5] = 2.0f / (top - bottom);
        this.m[10] = -2.0f / (zFar - zNear);
        this.m[12] = -(right + left) / (right - left);
        this.m[13] = -(top + bottom) / (top - bottom);
        this.m[14] = -(zFar + zNear) / (zFar - zNear);
        this.m[15] = 1.0f;
        return this;
    }

    public Matrix4f multiply(Matrix4f other) {
        float[] result = new float[16];

        for (int col = 0; col < 4; ++col) {
            for (int row = 0; row < 4; ++row) {
                result[col * 4 + row] =
                        this.m[row]       * other.m[col * 4] +
                                this.m[row + 4]   * other.m[col * 4 + 1] +
                                this.m[row + 8]   * other.m[col * 4 + 2] +
                                this.m[row + 12]  * other.m[col * 4 + 3];
            }
        }

        this.m = result;
        return this;
    }

    public Matrix4f translate(float x, float y) {
        this.m[12] += this.m[0] * x + this.m[4] * y;
        this.m[13] += this.m[1] * x + this.m[5] * y;
        this.m[14] += this.m[2] * x + this.m[6] * y;
        this.m[15] += this.m[3] * x + this.m[7] * y;
        return this;
    }

    public Matrix4f setScale(float scale) {
        this.m[0] = scale;
        this.m[5] = scale;
        return this;
    }

    public void store(FloatBuffer buffer) {
        buffer.put(this.m);
        buffer.flip();
    }

    public float[] getValues() {
        return this.m;
    }
}