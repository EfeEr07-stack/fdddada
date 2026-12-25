package de.zyk1or.tweaks.util;

/** Farbrechnung ohne Minecraft-Abhängigkeit. Rundet, damit ein eingegebener HEX-Wert exakt erhalten bleibt. */
public final class ColorMath {
    private ColorMath() {
    }

    public static float clamp01(float v) {
        // NaN aus einer von Hand bearbeiteten Config wird 0.
        return v >= 1.0F ? 1.0F : v > 0.0F ? v : 0.0F;
    }

    /** Alle Werte 0..1, der Farbton läuft im Kreis. Ergebnis 0xRRGGBB. */
    public static int hsvToRgb(float h, float s, float v) {
        float hue = (h - (float) Math.floor(h)) * 6.0F;
        s = clamp01(s);
        v = clamp01(v);
        int sector = (int) hue % 6;
        float f = hue - (int) hue;
        float p = v * (1.0F - s);
        float q = v * (1.0F - f * s);
        float t = v * (1.0F - (1.0F - f) * s);
        return switch (sector) {
            case 0 -> rgb(v, t, p);
            case 1 -> rgb(q, v, p);
            case 2 -> rgb(p, v, t);
            case 3 -> rgb(p, q, v);
            case 4 -> rgb(t, p, v);
            default -> rgb(v, p, q);
        };
    }

    private static int rgb(float r, float g, float b) {
        return Math.round(r * 255.0F) << 16 | Math.round(g * 255.0F) << 8 | Math.round(b * 255.0F);
    }

    /** Schreibt h, s, v nach out. Bei Grau bleibt out[0] (Farbton) stehen, bei Schwarz auch out[1]. */
    public static void rgbToHsv(int rgb, float[] out) {
        int r = rgb >> 16 & 255;
        int g = rgb >> 8 & 255;
        int b = rgb & 255;
        int max = Math.max(r, Math.max(g, b));
        int d = max - Math.min(r, Math.min(g, b));
        out[2] = max / 255.0F;
        if (max == 0) return;
        out[1] = (float) d / max;
        if (d == 0) return;
        float h;
        if (max == r) {
            h = (float) (g - b) / d;
        } else if (max == g) {
            h = (float) (b - r) / d + 2.0F;
        } else {
            h = (float) (r - g) / d + 4.0F;
        }
        h /= 6.0F;
        out[0] = h < 0.0F ? h + 1.0F : h;
    }

    public static String hex(int rgb) {
        char[] out = new char[7];
        out[0] = '#';
        for (int i = 0; i < 6; i++) {
            out[1 + i] = "0123456789ABCDEF".charAt(rgb >> (20 - i * 4) & 15);
        }
        return new String(out);
    }

    /**
     * Liest #RGB, #RRGGBB oder #RRGGBBAA (das # ist optional).
     *
     * @return {rgb, alpha} mit alpha -1, wenn keins angegeben ist; null bei ungültiger Eingabe
     */
    public static int[] parseHex(String text) {
        if (text == null) return null;
        String s = text.trim();
        if (s.startsWith("#")) s = s.substring(1);
        int n = s.length();
        if (n != 3 && n != 6 && n != 8) return null;
        for (int i = 0; i < n; i++) {
            if (!isHex(s.charAt(i))) return null;
        }
        if (n == 3) {
            s = "" + s.charAt(0) + s.charAt(0) + s.charAt(1) + s.charAt(1) + s.charAt(2) + s.charAt(2);
        }
        int rgb = Integer.parseInt(s.substring(0, 6), 16);
        int alpha = n == 8 ? Integer.parseInt(s.substring(6), 16) : -1;
        return new int[]{rgb, alpha};
    }

    /** Nur ASCII: Character.digit würde auch Ziffern anderer Schriften annehmen. */
    public static boolean isHex(char c) {
        return c >= '0' && c <= '9' || c >= 'a' && c <= 'f' || c >= 'A' && c <= 'F';
    }
}
