package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.Config;

/** Eine Farbe in der Config, die der {@link ColorScreen} bearbeiten kann. Werte: h, s, v, alpha von 0 bis 1. */
interface ColorTarget {
    String title();

    float[] read();

    void write(float h, float s, float v, float a);

    float[] standard();

    /** Merkt den jetzigen Stand; der Rückgabewert stellt ihn wieder her (Abbrechen). */
    Runnable snapshot();

    static ColorTarget effect(String title, Config.Effect e) {
        return new ColorTarget() {
            @Override
            public String title() {
                return title;
            }

            @Override
            public float[] read() {
                return new float[]{e.hue, e.sat, e.bri, e.alpha};
            }

            @Override
            public void write(float h, float s, float v, float a) {
                e.hue = h;
                e.sat = s;
                e.bri = v;
                e.alpha = a;
                e.rainbow = false;
            }

            @Override
            public float[] standard() {
                Config.Effect d = new Config.Effect();
                return new float[]{d.hue, d.sat, d.bri, d.alpha};
            }

            @Override
            public Runnable snapshot() {
                float[] old = read();
                boolean rainbow = e.rainbow;
                return () -> {
                    write(old[0], old[1], old[2], old[3]);
                    e.rainbow = rainbow;
                };
            }
        };
    }

    static ColorTarget crosshair(Config c) {
        return new ColorTarget() {
            @Override
            public String title() {
                return "Fadenkreuz-Farbe";
            }

            @Override
            public float[] read() {
                return c.crossWhite ? new float[]{c.crossHue, 0.0F, 1.0F, c.crossAlpha}
                        : new float[]{c.crossHue, c.crossSat, c.crossBri, c.crossAlpha};
            }

            @Override
            public void write(float h, float s, float v, float a) {
                c.crossHue = h;
                c.crossSat = s;
                c.crossBri = v;
                c.crossAlpha = a;
                c.crossWhite = false;
            }

            @Override
            public float[] standard() {
                Config d = new Config();
                return new float[]{d.crossHue, d.crossSat, d.crossBri, d.crossAlpha};
            }

            @Override
            public Runnable snapshot() {
                float h = c.crossHue;
                float s = c.crossSat;
                float v = c.crossBri;
                float a = c.crossAlpha;
                boolean white = c.crossWhite;
                return () -> {
                    write(h, s, v, a);
                    c.crossWhite = white;
                };
            }
        };
    }
}
