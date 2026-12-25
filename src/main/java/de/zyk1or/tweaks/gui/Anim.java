package de.zyk1or.tweaks.gui;

import java.util.HashMap;
import java.util.Map;

/** Weiche Übergänge, unabhängig von der Bildrate. Schlüssel sind feste UI-Elemente. */
final class Anim {
    private static final Map<String, float[]> VALUES = new HashMap<>();
    private static float step = 1.0F;
    private static long last;

    private Anim() {
    }

    /** Einmal pro Frame aufrufen. */
    static float frame() {
        long now = System.nanoTime();
        float dt = Math.min(0.05F, (now - last) / 1.0e9F);
        last = now;
        step = Math.min(1.0F, dt * 14.0F);
        return dt;
    }

    static float to(String key, float target) {
        float[] v = VALUES.get(key);
        if (v == null) {
            // Neue Elemente starten am Ziel, nichts "fliegt" beim ersten Zeichnen.
            v = new float[]{target};
            VALUES.put(key, v);
        }
        v[0] += (target - v[0]) * step;
        if (Math.abs(target - v[0]) < 0.004F) v[0] = target;
        return v[0];
    }

    static int mix(int a, int b, float t) {
        int out = 0;
        for (int shift = 0; shift < 32; shift += 8) {
            int ca = a >>> shift & 255;
            int cb = b >>> shift & 255;
            out |= Math.round(ca + (cb - ca) * t) << shift;
        }
        return out;
    }
}
