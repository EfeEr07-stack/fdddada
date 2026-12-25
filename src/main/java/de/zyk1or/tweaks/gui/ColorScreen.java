package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.util.ColorMath;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;

/** Farbfenster: Farbfläche, Farbton, Transparenz, RGB und HEX. Änderungen wirken sofort. */
final class ColorScreen extends FrostScreen {
    private static final int SQ_X = 16;
    private static final int SQ_Y = 32;
    private static final int SQ_W = 160;
    private static final int SQ_H = 160;
    private static final int HUE_X = 184;
    private static final int ALPHA_X = 204;
    private static final int BAR_W = 12;
    private static final int PANEL = 232;
    /** Felder 0..2 = R, G, B, 3 = Alpha, 4 = HEX. */
    private static final int HEX = 4;
    private static final String[] NAMES = {"Rot", "Grün", "Blau", "Alpha (0-255)", "HEX"};

    private final ColorTarget target;
    private final Runnable undo;
    private final float[] hsv = new float[3];
    private final float[] before = new float[3];
    private float alpha;
    private final int oldColor;

    private final int[] columns = new int[SQ_W];
    private float columnsHue = -1.0F;
    private final String[] values = new String[5];
    private int color;
    private int field = -1;
    private String typed = "";
    /** 0 nichts, 1 Fläche, 2 Farbton, 3 Alpha. */
    private int dragging;

    ColorScreen(Screen parent, ColorTarget target) {
        super(parent, target.title());
        this.target = target;
        this.undo = target.snapshot();
        load(target.read());
        this.oldColor = argb();
        this.before[0] = this.hsv[0];
        this.before[1] = this.hsv[1];
        this.before[2] = this.hsv[2];
        update();
    }

    private void load(float[] v) {
        this.hsv[0] = ColorMath.clamp01(v[0]);
        this.hsv[1] = ColorMath.clamp01(v[1]);
        this.hsv[2] = ColorMath.clamp01(v[2]);
        this.alpha = ColorMath.clamp01(v[3]);
    }

    private int rgb() {
        return ColorMath.hsvToRgb(this.hsv[0], this.hsv[1], this.hsv[2]);
    }

    private int argb() {
        return Math.round(this.alpha * 255.0F) << 24 | rgb();
    }

    /** Anzeige-Werte neu bauen, nur nach einer Änderung. */
    private void update() {
        this.color = argb();
        this.values[0] = Integer.toString(this.color >> 16 & 255);
        this.values[1] = Integer.toString(this.color >> 8 & 255);
        this.values[2] = Integer.toString(this.color & 255);
        this.values[3] = Integer.toString(this.color >>> 24);
        this.values[HEX] = ColorMath.hex(this.color & 0xFFFFFF);
    }

    private void apply() {
        this.target.write(this.hsv[0], this.hsv[1], this.hsv[2], this.alpha);
        update();
    }

    // Lage der fünf Eingabefelder.
    private static int fieldX(int i) {
        return i < 3 ? PANEL + i * 52 : i == 3 ? PANEL : PANEL + 80;
    }

    private static int fieldY(int i) {
        return i < 3 ? 100 : 136;
    }

    private static int fieldW(int i) {
        return i < 3 ? 48 : i == 3 ? 70 : 72;
    }

    @Override
    protected void content(DrawContext g, int x, int y, double mx, double my) {
        if (this.dragging != 0) drag(x, y, mx, my);

        // Farbfläche: links->rechts Sättigung, oben->unten Helligkeit.
        if (this.columnsHue != this.hsv[0]) {
            this.columnsHue = this.hsv[0];
            for (int i = 0; i < SQ_W; i++) {
                this.columns[i] = 0xFF000000 | ColorMath.hsvToRgb(this.hsv[0], i / (SQ_W - 1.0F), 1.0F);
            }
        }
        int sx = x + SQ_X;
        int sy = y + SQ_Y;
        Ui.border(g, sx - 2, sy - 2, SQ_W + 4, SQ_H + 4, Frost.ICE);
        for (int i = 0; i < SQ_W; i++) {
            g.fillGradient(sx + i, sy, sx + i + 1, sy + SQ_H, this.columns[i], 0xFF000000);
        }
        int px = sx + Math.round(this.hsv[1] * (SQ_W - 1));
        int py = sy + Math.round((1.0F - this.hsv[2]) * (SQ_H - 1));
        Ui.border(g, px - 4, py - 4, 9, 9, 0xFF000000);
        Ui.border(g, px - 3, py - 3, 7, 7, 0xFFFFFFFF);

        // Farbton: sechs Verläufe.
        int hx = x + HUE_X;
        Ui.border(g, hx - 2, sy - 2, BAR_W + 4, SQ_H + 4, Frost.ICE);
        for (int i = 0; i < 6; i++) {
            g.fillGradient(hx, sy + i * SQ_H / 6, hx + BAR_W, sy + (i + 1) * SQ_H / 6,
                    0xFF000000 | ColorMath.hsvToRgb(i / 6.0F, 1.0F, 1.0F),
                    0xFF000000 | ColorMath.hsvToRgb((i + 1) / 6.0F, 1.0F, 1.0F));
        }
        marker(g, hx, sy + Math.round(this.hsv[0] * (SQ_H - 1)));

        // Transparenz über Schachbrett.
        int ax = x + ALPHA_X;
        Ui.border(g, ax - 2, sy - 2, BAR_W + 4, SQ_H + 4, Frost.ICE);
        checker(g, ax, sy, BAR_W, SQ_H);
        g.fillGradient(ax, sy, ax + BAR_W, sy + SQ_H, 0xFF000000 | this.color, this.color & 0xFFFFFF);
        marker(g, ax, sy + Math.round((1.0F - this.alpha) * (SQ_H - 1)));

        // Vorschau: alt und neu.
        Frost.text(g, "Vorher", x + PANEL, y + 32, Frost.DIM);
        Frost.text(g, "Neu", x + PANEL + 78, y + 32, Frost.DIM);
        checker(g, x + PANEL, y + 44, 152, 36);
        g.fill(x + PANEL, y + 44, x + PANEL + 76, y + 80, this.oldColor);
        g.fill(x + PANEL + 76, y + 44, x + PANEL + 152, y + 80, this.color);
        Ui.border(g, x + PANEL - 1, y + 43, 154, 38, Frost.ICE);

        boolean blink = System.currentTimeMillis() / 500 % 2 == 0;
        for (int i = 0; i < 5; i++) {
            int fx = x + fieldX(i);
            int fy = y + fieldY(i);
            boolean active = this.field == i;
            Frost.text(g, NAMES[i], fx, fy - 11, Frost.DIM);
            Ui.glass(g, fx, fy, fieldW(i), 16, 0x90080C24,
                    active ? Frost.PINK : over(fx, fy, fieldW(i), 16) ? Frost.ICE : 0x60BFE4FF);
            String s = active ? this.typed : this.values[i];
            Frost.text(g, s, fx + 6, fy + 4, Frost.TEXT);
            if (active && blink) {
                int caret = fx + 7 + Frost.width(s);
                g.fill(caret, fy + 3, caret + 1, fy + 13, Frost.ICE);
            }
        }
        Frost.text(g, "#RRGGBB oder #RRGGBBAA", x + PANEL, y + 160, 0xFF8C88B8);

        int by = y + H - 26;
        Frost.button(g, x + SQ_X, by, 100, "Standardfarbe", over(x + SQ_X, by, 100, 16), false);
        Frost.button(g, x + W - 156, by, 68, "Abbrechen", over(x + W - 156, by, 68, 16), false);
        Frost.button(g, x + W - 82, by, 68, "Fertig", over(x + W - 82, by, 68, 16), false);
    }

    private static void marker(DrawContext g, int x, int y) {
        g.fill(x - 3, y - 2, x + BAR_W + 3, y + 3, 0xFF000000);
        g.fill(x - 2, y - 1, x + BAR_W + 2, y + 2, 0xFFFFFFFF);
    }

    private static void checker(DrawContext g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, 0xFFB8B8C8);
        for (int cy = 0; cy < h; cy += 6) {
            for (int cx = cy % 12; cx < w; cx += 12) {
                g.fill(x + cx, y + cy, x + Math.min(cx + 6, w), y + Math.min(cy + 6, h), 0xFF707088);
            }
        }
    }

    private void drag(int x, int y, double mx, double my) {
        float fy = ColorMath.clamp01((float) ((my - y - SQ_Y) / (SQ_H - 1)));
        float h = this.hsv[0];
        float s = this.hsv[1];
        float v = this.hsv[2];
        float a = this.alpha;
        if (this.dragging == 1) {
            s = ColorMath.clamp01((float) ((mx - x - SQ_X) / (SQ_W - 1)));
            v = 1.0F - fy;
        } else if (this.dragging == 2) {
            h = Math.min(0.999F, fy);
        } else {
            a = 1.0F - fy;
        }
        // Nur schreiben, wenn sich wirklich etwas bewegt hat.
        if (h == this.hsv[0] && s == this.hsv[1] && v == this.hsv[2] && a == this.alpha) return;
        this.hsv[0] = h;
        this.hsv[1] = s;
        this.hsv[2] = v;
        this.alpha = a;
        apply();
    }

    @Override
    protected void pressed(int x, int y, double mx, double my, boolean doubled) {
        commit();
        int by = y + H - 26;
        if (over(x + SQ_X, by, 100, 16)) {
            clickSound();
            load(this.target.standard());
            apply();
        } else if (over(x + W - 156, by, 68, 16)) {
            clickSound();
            cancel();
        } else if (over(x + W - 82, by, 68, 16)) {
            clickSound();
            close();
        } else if (over(x + SQ_X, y + SQ_Y, SQ_W, SQ_H)) {
            this.dragging = 1;
        } else if (over(x + HUE_X - 3, y + SQ_Y, BAR_W + 6, SQ_H)) {
            this.dragging = 2;
        } else if (over(x + ALPHA_X - 3, y + SQ_Y, BAR_W + 6, SQ_H)) {
            this.dragging = 3;
        } else {
            for (int i = 0; i < 5; i++) {
                if (over(x + fieldX(i), y + fieldY(i), fieldW(i), 16)) {
                    clickSound();
                    focus(i);
                }
            }
        }
        if (this.dragging != 0) drag(x, y, mx, my);
    }

    private void cancel() {
        this.field = -1;
        this.undo.run();
        close();
    }

    private void focus(int i) {
        this.field = i;
        // Die erste Eingabe ersetzt den alten Wert.
        this.typed = "";
    }

    /** Eingabe abschließen. Ein kurzer HEX-Wert (#RGB) gilt erst hier. */
    private void commit() {
        if (this.field == HEX) {
            int[] parsed = ColorMath.parseHex(this.typed);
            if (parsed != null) setRgb(parsed[0], parsed[1]);
        }
        this.field = -1;
    }

    private void setRgb(int rgb, int a) {
        // Gleiche Farbe: Farbton nicht durch Rundung verschieben.
        if (rgb != rgb()) ColorMath.rgbToHsv(rgb, this.hsv);
        if (a >= 0) this.alpha = a / 255.0F;
        apply();
    }

    /** Wirkt schon beim Tippen, sobald der Wert vollständig ist. */
    private void input(String s) {
        if (this.field == HEX) {
            if (s.length() > 9) return;
            this.typed = s;
            int[] parsed = ColorMath.parseHex(s);
            int digits = s.startsWith("#") ? s.length() - 1 : s.length();
            if (parsed != null && digits >= 6) setRgb(parsed[0], parsed[1]);
            return;
        }
        if (s.length() > 3) return;
        this.typed = s;
        if (s.isEmpty()) return;
        int n = Math.min(255, Integer.parseInt(s));
        if (n != Integer.parseInt(s)) this.typed = "255";
        if (this.field == 3) {
            this.alpha = n / 255.0F;
            apply();
        } else {
            int shift = 16 - this.field * 8;
            setRgb(rgb() & ~(255 << shift) | n << shift, -1);
        }
    }

    private void type(String text) {
        for (int i = 0; i < text.length() && this.field >= 0; i++) {
            char c = text.charAt(i);
            boolean ok = this.field == HEX
                    ? ColorMath.isHex(c) || c == '#' && this.typed.isEmpty()
                    : c >= '0' && c <= '9';
            if (ok) input(this.typed + c);
        }
    }

    @Override
    public boolean mouseReleased(Click click) {
        this.dragging = 0;
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        type(input.asString());
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.getKeycode();
        if (key == 258) {
            int next = (this.field + (input.hasShift() ? 4 : 1)) % 5;
            if (this.field < 0) next = 0;
            commit();
            focus(next);
            return true;
        }
        if (input.isPaste() && this.client != null) {
            String clip = this.client.keyboard.getClipboard().trim();
            // Ein HEX-Wert mit # gehört immer ins HEX-Feld, auch wenn gerade ein RGB-Feld aktiv ist.
            if (this.field < 0 || clip.startsWith("#")) focus(HEX);
            this.typed = "";
            type(clip);
            return true;
        }
        if (this.field >= 0) {
            if (key == 259 && !this.typed.isEmpty()) {
                input(this.typed.substring(0, this.typed.length() - 1));
            } else if (key == 257 || key == 256) {
                commit();
            }
            return true;
        }
        if (key == 257) {
            close();
            return true;
        }
        return super.keyPressed(input);
    }

    @Override
    public void removed() {
        commit();
        super.removed();
    }
}
