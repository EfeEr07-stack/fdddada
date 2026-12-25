package de.zyk1or.tweaks.gui;

import net.minecraft.client.gui.DrawContext;

/** Kristallform: ein Rechteck mit schräg geschliffenen Ecken (groß oben links und unten rechts). */
final class Shape {
    private Shape() {
    }

    private static int inset(int row, int h, int topCut, int bottomCut) {
        if (row < topCut) return topCut - row;
        if (row >= h - bottomCut) return bottomCut - (h - 1 - row);
        return 0;
    }

    /** Füllung mit senkrechtem Verlauf und Umriss. a/b = Schnitt an den großen bzw. kleinen Ecken. */
    static void crystal(DrawContext g, int x, int y, int w, int h, int a, int b, int top, int bottom, int line) {
        int cut = Math.max(a, b);
        for (int i = 0; i < cut; i++) {
            int upper = i;
            int lower = h - 1 - i;
            row(g, x, y + upper, w, Math.max(0, a - i), Math.max(0, b - i), Anim.mix(top, bottom, upper / (float) h));
            row(g, x, y + lower, w, Math.max(0, b - i), Math.max(0, a - i), Anim.mix(top, bottom, lower / (float) h));
        }
        if (h > cut * 2) {
            g.fillGradient(x, y + cut, x + w, y + h - cut,
                    Anim.mix(top, bottom, cut / (float) h), Anim.mix(top, bottom, (h - cut) / (float) h));
        }
        outline(g, x, y, w, h, a, b, line);
    }

    private static void row(DrawContext g, int x, int y, int w, int left, int right, int color) {
        g.fill(x + left, y, x + w - right, y + 1, color);
    }

    static void outline(DrawContext g, int x, int y, int w, int h, int a, int b, int color) {
        g.fill(x + a, y, x + w - b, y + 1, color);
        g.fill(x + b, y + h - 1, x + w - a, y + h, color);
        g.fill(x, y + a, x + 1, y + h - b, color);
        g.fill(x + w - 1, y + b, x + w, y + h - a, color);
        for (int i = 1; i < a; i++) {
            g.fill(x + i, y + a - i, x + i + 1, y + a - i + 1, color);
            g.fill(x + w - 1 - i, y + h - a + i - 1, x + w - i, y + h - a + i, color);
        }
        for (int i = 1; i < b; i++) {
            g.fill(x + w - 1 - i, y + b - i, x + w - i, y + b - i + 1, color);
            g.fill(x + i, y + h - b + i - 1, x + i + 1, y + h - b + i, color);
        }
    }

    /** Raute, als Fassung hinter den Modul-Icons. */
    static void diamond(DrawContext g, int cx, int cy, int r, int fill, int line) {
        for (int i = -r; i <= r; i++) {
            int half = r - Math.abs(i);
            g.fill(cx - half, cy + i, cx + half + 1, cy + i + 1, fill);
            g.fill(cx - half, cy + i, cx - half + 1, cy + i + 1, line);
            g.fill(cx + half, cy + i, cx + half + 1, cy + i + 1, line);
        }
    }
}
