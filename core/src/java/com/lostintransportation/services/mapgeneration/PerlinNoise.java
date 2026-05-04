package com.lostintransportation.services.mapgeneration;

import java.util.Random;

/**
 * Classic Ken Perlin improved-noise implementation.
 *
 * The permutation table is seeded from a {@link java.util.Random} so that
 * different {@code seed} values produce visually distinct noise fields.
 * Output values are normalised to the range {@code [0, 1]}.
 */
final class PerlinNoise {

    private final int[] p = new int[512];

    /**
     * Constructs a new noise generator with the given seed.
     *
     * @param seed controls the random permutation table
     */
    PerlinNoise(long seed) {
        int[] perm = new int[256];
        for (int i = 0; i < 256; i++) {
            perm[i] = i;
        }
        Random rng = new Random(seed);
        for (int i = 255; i > 0; i--) {
            int j = rng.nextInt(i + 1);
            int tmp = perm[i];
            perm[i] = perm[j];
            perm[j] = tmp;
        }
        for (int i = 0; i < 256; i++) {
            p[i] = perm[i];
            p[256 + i] = perm[i];
        }
    }

    /**
     * Samples 3-D Perlin noise at the given coordinates.
     *
     * @param x x coordinate
     * @param y y coordinate
     * @param z z coordinate (used as a slice offset; vary slowly for smooth
     *          multi-octave blending)
     * @return a value in {@code [0, 1]}
     */
    double noise(double x, double y, double z) {
        int xi = (int) Math.floor(x) & 255;
        int yi = (int) Math.floor(y) & 255;
        int zi = (int) Math.floor(z) & 255;

        x -= Math.floor(x);
        y -= Math.floor(y);
        z -= Math.floor(z);

        double u = fade(x);
        double v = fade(y);
        double w = fade(z);

        int a  = p[xi]     + yi;
        int aa = p[a]      + zi;
        int ab = p[a + 1]  + zi;
        int b  = p[xi + 1] + yi;
        int ba = p[b]      + zi;
        int bb = p[b + 1]  + zi;

        return (lerp(w,
            lerp(v,
                lerp(u, grad(p[aa],     x,     y,     z),
                        grad(p[ba],     x - 1, y,     z)),
                lerp(u, grad(p[ab],     x,     y - 1, z),
                        grad(p[bb],     x - 1, y - 1, z))),
            lerp(v,
                lerp(u, grad(p[aa + 1], x,     y,     z - 1),
                        grad(p[ba + 1], x - 1, y,     z - 1)),
                lerp(u, grad(p[ab + 1], x,     y - 1, z - 1),
                        grad(p[bb + 1], x - 1, y - 1, z - 1))))
        + 1.0) / 2.0;
    }

    /**
     * Evaluates fractional Brownian motion (fBm) by summing {@code octaves}
     * layers of Perlin noise at increasing frequencies and decreasing
     * amplitudes.
     *
     * @param perlin    the noise generator to sample
     * @param x         x coordinate
     * @param y         y coordinate
     * @param octaves   number of noise layers
     * @param lacunarity frequency multiplier per octave (typically 2.0)
     * @param gain      amplitude multiplier per octave (typically 0.5)
     * @return amplitude-normalised fBm value in approximately {@code [0, 1]}
     */
    static double fbm(PerlinNoise perlin, double x, double y, int octaves, double lacunarity, double gain) {
        double sum    = 0.0;
        double amp    = 1.0;
        double freq   = 1.0;
        double ampSum = 0.0;
        for (int i = 0; i < octaves; i++) {
            sum    += amp * perlin.noise(x * freq, y * freq, 0.5 + i * 0.11);
            ampSum += amp;
            amp    *= gain;
            freq   *= lacunarity;
        }
        return sum / ampSum;
    }

    private double fade(double t) {
        return t * t * t * (t * (t * 6 - 15) + 10);
    }

    private double lerp(double t, double a, double b) {
        return a + t * (b - a);
    }

    private double grad(int hash, double x, double y, double z) {
        int    h = hash & 15;
        double u = h < 8 ? x : y;
        double v = h < 4 ? y : (h == 12 || h == 14 ? x : z);
        return ((h & 1) == 0 ? u : -u) + ((h & 2) == 0 ? v : -v);
    }
}
