package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.Zyk;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

/** Der eisige Sakura-Stil der Auswahlfenster. Texte werden zwischengespeichert. */
final class Frost {
    static final int PINK = 0xFFFFA8CC;
    static final int ICE = 0xFFBFE4FF;
    static final int TEXT = 0xFFFFFFFF;
    static final int DIM = 0xFFC9C4EA;

    private record Label(Text text, int width) {
    }

    private static final Map<String, Label> LABELS = new HashMap<>();
    private static int labelFont = -1;

    private Frost() {
    }

    private static Label label(String s) {
        if (labelFont != Zyk.cfg.font || LABELS.size() > 512) {
            LABELS.clear();
            labelFont = Zyk.cfg.font;
        }
        Label l = LABELS.get(s);
        if (l == null) {
            Text t = Ui.text(s, labelFont);
            l = new Label(t, MinecraftClient.getInstance().textRenderer.getWidth(t));
            LABELS.put(s, l);
        }
        return l;
    }

    static int width(String s) {
        return label(s).width;
    }

    static void text(DrawContext g, String s, int x, int y, int color) {
        g.drawText(MinecraftClient.getInstance().textRenderer, label(s).text, x, y, color, Zyk.cfg.textShadow);
    }

    static void centered(DrawContext g, String s, int cx, int y, int color) {
        text(g, s, cx - width(s) / 2, y, color);
    }

    static void window(DrawContext g, int x, int y, int w, int h) {
        Shape.outline(g, x - 1, y - 1, w + 2, h + 2, 15, 7, 0x80BFE4FF);
        Shape.crystal(g, x, y, w, h, 14, 6, 0xEA162050, 0xEA2C1446, 0xFFDDF2FF);
        Shape.outline(g, x + 3, y + 3, w - 6, h - 6, 11, 4, 0x48FFA8CC);
    }

    /** Frost und Blüten auf dem Rand, nach dem Inhalt gezeichnet. */
    static void decorate(DrawContext g, int x, int y, int w, int h) {
        if (Zyk.cfg.decoLevel == 2) return;
        g.fill(x + 8, y - 1, x + w - 8, y + 1, 0xF0EAF8FF);
        for (int i = 46; i < w - 48; i += 9) {
            int len = 2 + (i * 31 + w) % 6;
            g.fill(x + i, y + 1, x + i + 3, y + 1 + len / 2, 0xC0CDEBFF);
            g.fill(x + i + 1, y + 1 + len / 2, x + i + 2, y + 1 + len, 0xB0A8DCFF);
        }
        Art.BLOSSOM.draw(g, x - 6, y - 5);
        Art.SMALL.draw(g, x + 8, y - 4);
        Art.BLOSSOM.draw(g, x + w - 9, y - 5);
        Art.CRYSTAL.draw(g, x - 4, y + h - 5);
        Art.SMALL.draw(g, x + w - 5, y + h - 6);
    }

    static void button(DrawContext g, int x, int y, int w, String label, boolean hover, boolean active) {
        int top = active ? 0xE0B0508C : hover ? 0xC8545CB0 : 0x90343C84;
        int bottom = active ? 0xE05C2C80 : hover ? 0xC86C3484 : 0x902A2058;
        Shape.crystal(g, x, y, w, 16, 5, 2, top, bottom, active ? PINK : hover ? ICE : 0x80BFE4FF);
        centered(g, label, x + w / 2, y + 4, TEXT);
    }

    static boolean over(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
