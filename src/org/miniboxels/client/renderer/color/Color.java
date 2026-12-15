package org.miniboxels.client.renderer.color;

public class Color {
    private final float r, g, b, a;

    public Color(float r, float g, float b, float a) {
        this.r = r;
        this.g = g;
        this.b = b;
        this.a = a;
    }

    public static Color fromARGB(int argb) {
        int a = (argb >> 24) & 0xFF;
        int r =  (argb >> 16) & 0xFF;
        int g = (argb >> 8) & 0xFF;
        int b = argb & 0xFF;
        return putColor(r, g, b, a);
    }

    private static Color putColor(int r, int g, int b, int a) {
        float rr = r / 255.0F;
        float gg = g / 255.0F;
        float bb = b / 255.0F;
        float aa = a / 255.0F;
        return new Color(rr, gg, bb, aa);
    }

    public int getShadeLevel(int x, int y, int id) {
        float coarse = this.valueNoise(x / 5.0F, y / 5.0F, id + 500);
        float fine = this.hash(x, y, id + 1000);
        float speckle = this.hash(x, y, id + 2000);
        int level = coarse > 0.55F ? 2 : 1;
        if (fine < 0.08F) {
            level = 0;
        }

        if (speckle > 0.98F) {
            level = 3;
        }
        return level;
    }

    private float valueNoise(float x, float y, int seed) {
        int x0 = (int)Math.floor(x);
        int y0 = (int)Math.floor(y);
        float xs = this.smooth(x - x0);
        float ys = this.smooth(y - y0);
        float a = this.hash(x0, y0, seed);
        float b = this.hash(x0 + 1, y0, seed);
        float c = this.hash(x0, y0 + 1, seed);
        float d = this.hash(x0 + 1, y0 + 1, seed);
        float top = this.lerp(a, b, xs);
        float bottom = this.lerp(c, d, xs);
        return this.lerp(top, bottom, ys);
    }

    private float smooth(float t) {
        return t * t * (3.0F - 2.0F * t);
    }

    private static float hash(int x, int y, int seed) {
        int h = x * 73856093 ^ y * 19349663 ^ seed * 83492791;
        h *= 0x9E3779B1;
        h ^= h >>> 15;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        return (h & 0xFFFFFF) / 16777216.0F;
    }

    private float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    public float getR() {
        return this.r;
    }

    public float getG() {
        return this.g;
    }

    public float getB() {
        return this.b;
    }

    public float getA() {
        return this.a;
    }
}
