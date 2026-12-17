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

    public float getVariation(int x, int y, int id) {
        return this.hash(x, y, id);
    }

    private float hash(int x, int y, int seed) {
        int h = x * 73856093 ^ y * 19349663 ^ seed * 83492791;
        h *= 0x9E3779B1;
        h ^= h >>> 15;
        h *= 0x85EBCA6B;
        h ^= h >>> 13;
        return 0.85F + (h & 0xFFFFFF) / 16777216.0F * 0.30F;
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
