package org.miniboxels.client.world;

import java.util.Random;

public class NoiseMap {
    private final long seed;
    private final int levels;

    public NoiseMap(int levels) {
        this(levels, new Random().nextLong());
    }

    public NoiseMap(int levels, long seed) {
        this.levels = Math.max(1, levels);
        this.seed = seed;
    }

    public int[] read(int width, int height) {
        int[] surface = new int[width];
        double baseHeight = height * 0.60;
        double amplitude = height * 0.12;
        for (int x = 0; x < width; x++) {
            double noise = 0.0;
            double totalAmplitude = 0.0;
            for (int y = 0; y < this.levels; y++) {
                double freq = Math.pow(2.0, y);
                double w = 1.0 / freq;
                noise += this.sample(x / (double)width * freq * 4.0, y) * w;
                totalAmplitude += w;
            }
            noise /= totalAmplitude;
            surface[x] = (int) (baseHeight + noise * amplitude);
        }
        return surface;
    }

    private double sample(double x, int y) {
        int x0 = (int)Math.floor(x);
        int x1 = x0 + 1;
        double t = x - x0;
        t = t * t * t * (t * (t * 6.0 - 15.0) + 10.0);
        double a = randomValue(x0, y);
        double b = randomValue(x1, y);
        return a + (b - a) * t;
    }

    private double randomValue(int x, int octave) {
        long h = this.getSeed();
        h ^= x * 0x9E3779B97F4A7C15L;
        h ^= octave * 0x632BE59BD9B4E019L;
        h ^= h >>> 30;
        h *= 0xBF58476D1CE4E5B9L;
        h ^= h >>> 27;
        h *= 0x94D049BB133111EBL;
        h ^= h >>> 31;
        return ((h & 0xFFFF) / 32767.5) - 1.0;
    }

    private long getSeed() {
        return this.seed;
    }
}
