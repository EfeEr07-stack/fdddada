package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.math.MathHelper;

/** Die animierten Effekte der Designs: hinter dem Inhalt, auf jeder Karte und am Fensterrand. */
public class Deco {
    public enum Kind {
        GLASS, VANILLA, FIREFLIES, SNOW, WATER, STARS, AURORA, LIGHTNING, FIRE, SAKURA, ICE, CHRISTMAS,
        HALLOWEEN, AUTUMN, GALAXY, SYNTHWAVE, MATRIX, HEARTS, RAIN, GOLD, FROSTBLOOM
    }

    private static double time() {
        return System.currentTimeMillis() / 1000.0 * Zyk.cfg.particleSpeed;
    }

    private static int mod(double v, int m) {
        return (int) Math.floorMod((long) Math.floor(v), (long) Math.max(1, m));
    }

    private static void px(DrawContext g, int x, int y, int w, int h, int color) {
        g.fill(x, y, x + w, y + h, color);
    }

    /** Fünfblättrige Blüte, 9x9 Pixel. */
    private static void blossom(DrawContext g, int x, int y, int petal) {
        px(g, x + 3, y, 3, 3, petal);
        px(g, x, y + 3, 3, 2, petal);
        px(g, x + 6, y + 3, 3, 2, petal);
        px(g, x + 1, y + 6, 3, 3, petal);
        px(g, x + 5, y + 6, 3, 3, petal);
        px(g, x + 3, y + 3, 3, 3, 0xFFFFF0F6);
        px(g, x + 4, y + 4, 1, 1, 0xFFE8508C);
    }

    private static void petal(DrawContext g, int x, int y, int phase, int color) {
        if (phase == 0) {
            px(g, x, y, 3, 2, color);
            px(g, x + 1, y + 2, 3, 1, color);
        } else if (phase == 1) {
            px(g, x + 1, y, 2, 4, color);
        } else {
            px(g, x, y + 1, 4, 2, color);
            px(g, x + 1, y, 2, 1, color);
        }
    }

    private static void flake(DrawContext g, int x, int y, int color) {
        px(g, x + 2, y, 1, 5, color);
        px(g, x, y + 2, 5, 1, color);
        px(g, x + 1, y + 1, 1, 1, color);
        px(g, x + 3, y + 1, 1, 1, color);
        px(g, x + 1, y + 3, 1, 1, color);
        px(g, x + 3, y + 3, 1, 1, color);
    }

    private static void heart(DrawContext g, int x, int y, int color) {
        px(g, x + 1, y, 2, 1, color);
        px(g, x + 4, y, 2, 1, color);
        px(g, x, y + 1, 7, 2, color);
        px(g, x + 1, y + 3, 5, 1, color);
        px(g, x + 2, y + 4, 3, 1, color);
        px(g, x + 3, y + 5, 1, 1, color);
    }

    /** Eiszapfen hängen von der Oberkante. */
    private static void icicles(DrawContext g, int x, int y, int w, int max) {
        px(g, x, y - 2, w, 3, 0xF0EAF8FF);
        for (int i = 1; i < w - 3; i += 5) {
            int len = 2 + (i * 31 + w) % max;
            px(g, x + i, y + 1, 3, len / 2, 0xE0CDEBFF);
            px(g, x + i + 1, y + 1 + len / 2, 1, len - len / 2, 0xD0A8DCFF);
        }
    }

    private static void snowcap(DrawContext g, int x, int y, int w) {
        for (int i = 0; i < w; i += 3) {
            int h = 2 + (int) (Math.abs(Math.sin(i * 0.37)) * 3);
            px(g, x + i, y - 2, Math.min(3, w - i), h, 0xF4F8FCFF);
        }
    }

    private static void flames(DrawContext g, int x, int bottom, int w, int max, double t) {
        for (int i = 0; i < w - 1; i += 3) {
            int h = 2 + (int) (max * Math.abs(Math.sin(i * 0.53 + t * 5.0) * Math.cos(i * 0.21 - t * 3.0)));
            px(g, x + i, bottom - h, 3, h, 0xB0E03A08);
            px(g, x + i, bottom - h * 2 / 3, 3, h * 2 / 3, 0xC8FF8A14);
            px(g, x + i + 1, bottom - h / 3, 1, h / 3, 0xE0FFE066);
        }
    }

    private static void wave(DrawContext g, int x, int y, int w, int amp, double t, int color) {
        for (int i = 0; i < w; i += 2) {
            int o = (int) Math.round(Math.sin(i / 11.0 + t) * amp);
            px(g, x + i, y + o, Math.min(2, w - i), 2, color);
        }
    }

    private static void bolt(DrawContext g, int x, int y, int len, int seed, int color) {
        int cx = x;
        for (int i = 0; i < len; i += 4) {
            int step = (seed * 7 + i * 13) % 7 - 3;
            px(g, cx - 1, y + i, 4, 4, color & 0x40FFFFFF);
            px(g, cx, y + i, 2, 4, color);
            px(g, Math.min(cx, cx + step), y + i + 3, Math.abs(step) + 2, 1, color);
            cx += step;
        }
    }

    private static void web(DrawContext g, int x, int y, int dx, int size) {
        int c = 0x90E8E8F0;
        for (int i = 0; i < size; i++) {
            px(g, x + dx * i, y, 1, 1, c);
            px(g, x, y + i, 1, 1, c);
            px(g, x + dx * i, y + i, 1, 1, c);
            px(g, x + dx * i, y + i / 2, 1, 1, c);
            px(g, x + dx * i / 2, y + i, 1, 1, c);
        }
        for (int r = size / 3; r <= size; r += size / 3) {
            for (int i = 0; i <= r; i += 2) px(g, x + dx * i, y + r - i, 1, 1, c);
        }
    }

    /** Effekt im Fensterhintergrund, unter allen Karten. */
    /** Frostblüte: Polarschimmer, fallende Blütenblätter und funkelnde Eiskristalle. */
    private static void frostBack(DrawContext g, int x, int y, int w, int h) {
        double t = time();
        for (int i = 0; i < w; i += 4) {
            int a = y + 18 + (int) (Math.sin(i / 55.0 + t * 0.5) * 12 + Math.sin(i / 21.0 - t * 0.8) * 4);
            g.fillGradient(x + i, a, x + i + 4, a + 34, 0x2466C8FF, 0x00000000);
            int b = y + h - 56 + (int) (Math.sin(i / 43.0 - t * 0.4) * 10);
            g.fillGradient(x + i, b, x + i + 4, b + 40, 0x00000000, 0x26E060B0);
        }
        if (!Zyk.cfg.particles) return;
        int n = Math.min(60, (int) (20 * Zyk.cfg.particleAmount));
        for (int i = 0; i < n; i++) {
            int fall = mod(i * 47 + t * (8 + i % 6), h + 12) - 6;
            int sway = (int) Math.round(Math.sin(t * 0.9 + i * 1.7) * 9);
            petal(g, x + mod(i * 89 + t * 3, w) + sway, y + fall, mod(t * 2 + i, 3), i % 3 == 0 ? 0x90FFD6E8 : 0x80FF8CC0);
        }
        for (int i = 0; i < n / 2; i++) {
            float glow = (float) Math.sin(t * 2.0 + i * 2.3);
            if (glow <= 0.0F) continue;
            int gx = x + mod(i * 131 + 29, w - 4);
            int gy = y + mod(i * 71 + 11, h - 4);
            int color = (int) (glow * 190) << 24 | 0xDDF2FF;
            px(g, gx + 2, gy, 1, 5, color);
            px(g, gx, gy + 2, 5, 1, color);
        }
    }

    private static void frostFront(DrawContext g, int x, int y, int w, int h) {
        // Gefrorene Oberkante mit Zapfen und Frostkristalle am unteren Rand.
        px(g, x + 8, y - 1, w - 16, 2, 0xF0EAF8FF);
        for (int i = 34; i < w - 38; i += 7) {
            int len = 1 + (i * 37 + i / 3) % 8;
            px(g, x + i, y + 1, 3, 1 + len / 3, 0xD8E4F6FF);
            px(g, x + i + 1, y + 1, 1, len, 0xB0A8DCFF);
        }
        for (int i = 14; i < w - 14; i += 5) {
            int len = 1 + (i * 13) % 4;
            px(g, x + i, y + h - len, 2, len - 1, 0x90CDEBFF);
        }
        // Die Zweige in doppelter Pixelgröße, damit sie als Zweige erkennbar sind.
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(x - 14, y - 15);
        g.getMatrices().scale(2.0F, 2.0F);
        Art.BRANCH.draw(g, 0, 0);
        g.getMatrices().popMatrix();
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(x + w + 14 - Art.BRANCH.width * 2, y - 15);
        g.getMatrices().scale(2.0F, 2.0F);
        Art.BRANCH.drawMirrored(g, 0, 0);
        g.getMatrices().popMatrix();
        Art.CRYSTAL.draw(g, x - 4, y + h - 5);
        Art.BLOSSOM.draw(g, x + w - 10, y + h - 9);
        Art.SMALL.draw(g, x + w - 19, y + h - 3);
    }

    public static void back(DrawContext g, Theme th, int x, int y, int w, int h) {
        double t = time();
        if (th.kind() == Kind.FROSTBLOOM) {
            g.enableScissor(x, y, x + w, y + h);
            frostBack(g, x, y, w, h);
            g.disableScissor();
            return;
        }
        g.enableScissor(x, y, x + w, y + h);
        int n = Math.max(1, (int) (34 * Zyk.cfg.particleAmount));
        if (!Zyk.cfg.particles) n = 0;
        switch (th.kind()) {
            case GLASS -> {
                int sheen = mod(t * 40.0, w * 2) - w / 2;
                for (int i = 0; i < h; i += 3) px(g, x + sheen - i / 2, y + i, 26, 3, 0x14FFFFFF);
                px(g, x + 2, y + 2, w - 4, h / 6, 0x14FFFFFF);
            }
            case VANILLA -> {
            }
            case AURORA -> {
                for (int i = 0; i < w; i += 3) {
                    int a = y + h / 5 + (int) (Math.sin(i / 37.0 + t) * 14 + Math.sin(i / 13.0 - t * 1.4) * 5);
                    px(g, x + i, a, 3, 16, 0x383DFFB0);
                    px(g, x + i, a + 16, 3, 14, 0x203DA8FF);
                    px(g, x + i, a + h / 3, 3, 10, 0x249A6AFF);
                }
            }
            case SYNTHWAVE -> {
                int horizon = y + h * 2 / 3;
                for (int i = 0; i < 24; i += 3) px(g, x + w / 2 - 30 + i / 2, horizon - 26 + i, 60 - i, 2, 0x70FFB23F);
                for (int i = 0; i < 7; i++) {
                    int ly = horizon + (int) Math.pow((i + (t % 1.0)) * 1.3, 2);
                    if (ly < y + h) px(g, x, ly, w, 1, 0x70FF4FD0);
                }
                for (int i = -10; i <= 10; i++) {
                    for (int row = 0; row < h / 3; row += 2) {
                        px(g, x + w / 2 + i * (14 + row), horizon + row, 1, 2, 0x50FF4FD0);
                    }
                }
            }
            case MATRIX -> {
                for (int i = 0; i < w / 11; i++) {
                    int top = mod(t * (30 + i * 17 % 40) + i * 71, h + 60) - 60;
                    for (int k = 0; k < 7; k++) {
                        px(g, x + 4 + i * 11, y + top + k * 8, 3 + (i + k) % 3, 5, (20 + k * 20) << 24 | 0x30E060);
                    }
                }
            }
            case GALAXY -> {
                for (int i = 0; i < 40; i++) {
                    double a = i * 0.45 + t * 0.15;
                    int r = 10 + i * 4;
                    int gx = x + w / 2 + (int) (Math.cos(a) * r);
                    int gy = y + h / 2 + (int) (Math.sin(a) * r * 0.45);
                    px(g, gx - 8, gy - 4, 18, 9, 0x109A50FF);
                    px(g, gx, gy, 2, 2, 0xA0E0C0FF);
                }
            }
            default -> {
            }
        }
        for (int i = 0; i < n; i++) {
            int sx = x + mod(i * 97 + i * i * 13, w - 6);
            int sy = y + mod(i * 53 + i * i * 7, h - 6);
            int sway = (int) (Math.sin(t * 1.3 + i) * 9);
            int fall = y + mod(i * 53 + t * (12 + i % 11), h);
            switch (th.kind()) {
                case FIREFLIES -> {
                    int fx = sx + (int) (Math.sin(t * 0.7 + i) * 14);
                    int fy = sy + (int) (Math.cos(t * 0.9 + i * 2) * 10);
                    int a = (int) (110 + 110 * Math.sin(t * 2.4 + i * 3));
                    px(g, fx - 2, fy - 2, 6, 6, (a / 5) << 24 | 0xDFFF60);
                    px(g, fx, fy, 2, 2, a << 24 | 0xF2FFA0);
                }
                case SNOW -> {
                    if (i % 4 == 0) flake(g, sx + sway, fall, 0xD0FFFFFF);
                    else px(g, sx + sway, fall, 2, 2, 0xC0FFFFFF);
                }
                case ICE, CHRISTMAS -> px(g, sx + sway, fall, 2, 2, 0x90FFFFFF);
                case SAKURA -> petal(g, x + mod(i * 97 + t * 14 + sway, w), fall, mod(t * 4 + i, 3), i % 2 == 0 ? 0xE0FFAACB : 0xC0FF86B4);
                case AUTUMN -> petal(g, x + mod(i * 97 + t * 20 + sway, w), fall, mod(t * 3 + i, 3),
                        i % 3 == 0 ? 0xE0D9481C : i % 3 == 1 ? 0xE0F08A1D : 0xE0F5B82E);
                case WATER -> {
                    int by = y + h - mod(i * 41 + t * (10 + i % 9), h);
                    Ui.border(g, sx + sway / 2, by, 3 + i % 3, 3 + i % 3, 0x90BFF4FF);
                }
                case STARS, GALAXY -> {
                    int a = (int) (140 + 110 * Math.sin(t * 2.0 + i * 5));
                    px(g, sx, sy, 1, 1, a << 24 | 0xFFFFFF);
                    if (i % 7 == 0) {
                        px(g, sx - 2, sy, 5, 1, (a / 2) << 24 | 0xFFFFFF);
                        px(g, sx, sy - 2, 1, 5, (a / 2) << 24 | 0xFFFFFF);
                    }
                }
                case FIRE -> px(g, sx + sway, y + h - mod(i * 41 + t * (18 + i % 13), h), 2, 2, i % 2 == 0 ? 0xC0FF9A2E : 0xC0FFE066);
                case HEARTS -> heart(g, sx + sway, y + h - mod(i * 41 + t * (11 + i % 9), h), i % 2 == 0 ? 0x90FF70A8 : 0x70FFB0D0);
                case RAIN -> px(g, x + mod(i * 97 - t * 30, w), y + mod(i * 53 + t * (130 + i % 50), h), 1, 7, 0x709FD0FF);
                case GOLD -> {
                    int cw = 1 + (int) (Math.abs(Math.sin(t * 3.0 + i)) * 3);
                    px(g, sx, fall, cw, 4, 0xC0FFD23F);
                }
                case HALLOWEEN -> {
                    if (i % 5 == 0) {
                        int bx = x + mod(i * 97 + t * (22 + i), w);
                        int flap = mod(t * 6 + i, 2) * 2;
                        px(g, bx + 4, sy, 2, 3, 0xE0050208);
                        px(g, bx, sy - 1 + flap, 4, 2, 0xE0050208);
                        px(g, bx + 6, sy - 1 + flap, 4, 2, 0xE0050208);
                    } else {
                        px(g, sx + sway, sy, 2, 2, 0x60FF8C1A);
                    }
                }
                case LIGHTNING -> px(g, x + mod(i * 97, w), y + mod(i * 53 + t * 60, h), 1, 4, 0x508FB4FF);
                default -> {
                }
            }
        }
        if (th.kind() == Kind.STARS && Zyk.cfg.particles) {
            double p = (t % 3.0) / 0.8;
            if (p < 1.0) {
                for (int k = 0; k < 12; k++) {
                    px(g, x + (int) (w * 0.1 + p * w * 0.6) - k * 4, y + (int) (10 + p * h * 0.5) - k * 2, 3, 2, (220 - k * 18) << 24 | 0xFFF0A8);
                }
            }
        }
        if (th.kind() == Kind.LIGHTNING) {
            double p = t % 2.2;
            if (p < 0.25 || p > 0.4 && p < 0.5) {
                int seed = (int) (t / 2.2);
                px(g, x, y, w, h, 0x18A0C0FF);
                bolt(g, x + 30 + mod(seed * 131, w - 60), y, h * 2 / 3, seed, 0xE0C8DCFF);
            }
        }
        g.disableScissor();
    }

    /** Deko auf einer einzelnen Karte. */
    public static void card(DrawContext g, Theme th, int x, int y, int w, int h, boolean hover) {
        if (Zyk.cfg.decoLevel != 0) return;
        double t = time();
        boolean big = h >= 30;
        switch (th.kind()) {
            case FROSTBLOOM -> {
                // Zurückhaltend: ein Frosthauch oben, eine Blüte nur unter der Maus.
                for (int i = 8; i < w - 8; i += 9) px(g, x + i, y + 1, 2, 1 + (i + w) % 3, 0x70DDF2FF);
                if (hover && big) Art.SMALL.draw(g, x + w - 7, y - 3);
            }
            case ICE -> icicles(g, x + 1, y + 1, w - 2, big ? 6 : 3);
            case SNOW -> snowcap(g, x + 1, y + 1, big ? w - 2 : Math.min(w - 2, 24));
            case CHRISTMAS -> snowcap(g, x + 1, y + 1, w - 2);
            case SAKURA -> {
                if (big) {
                    blossom(g, x - 3, y - 3, 0xE0FFAACB);
                    blossom(g, x + w - 7, y + h - 7, 0xC0FF8CBC);
                }
            }
            case FIRE -> flames(g, x + 1, y + h - 1, w - 2, big ? 5 : 2, t + x);
            case WATER -> wave(g, x + 1, y + h - (big ? 7 : 4), w - 2, big ? 2 : 1, t * 3.0 + x, 0x9060D8FF);
            case LIGHTNING -> {
                if (hover) bolt(g, x + w - 8, y + 1, h - 2, mod(t * 12, 50), 0xE0C8DCFF);
            }
            case HALLOWEEN -> {
                if (big) web(g, x + 1, y + 1, 1, 12);
            }
            case AUTUMN -> {
                petal(g, x + 3, y - 1, 0, 0xFFF08A1D);
                petal(g, x + w - 9, y + h - 3, 2, 0xFFD9481C);
            }
            case HEARTS -> heart(g, x + w - 9, y - 2, 0xE0FF70A8);
            case GLASS -> {
                px(g, x + 2, y + 1, w - 4, h / 3, 0x18FFFFFF);
                if (hover) px(g, x + 2, y + h - 3, w - 4, 1, 0x80FFFFFF);
            }
            case SYNTHWAVE -> px(g, x + 1, y + h - 2, w - 2, 1, 0xC05FF2FF);
            case FIREFLIES -> {
                int fx = x + mod(t * 18 + y, w);
                px(g, fx, y - 1, 2, 2, 0xD0F2FFA0);
            }
            case STARS, GALAXY -> {
                if (Math.sin(t * 3.0 + x + y) > 0.6) flake(g, x + w - 8, y + 2, 0xD0FFFFFF);
            }
            case AURORA -> {
                for (int i = 2; i < w - 2; i += 3) px(g, x + i, y, 3, 2, Math.sin(i / 9.0 + t * 2) > 0 ? 0xC05CFFC0 : 0xC08A7AFF);
            }
            case MATRIX -> px(g, x + 2, y + mod(t * 25 + x, h - 3), w - 4, 1, 0x6050FF80);
            case RAIN -> {
                for (int i = 6; i < w - 3; i += 19) px(g, x + i, y + h + mod(t * 9 + i + x, 5), 1, 2, 0xC09FD0FF);
            }
            case GOLD -> {
                int sx = x + mod(t * 40 + y * 3, w * 3);
                if (sx < x + w - 6) flake(g, sx, y - 2, 0xE0FFF6C0);
            }
            default -> {
            }
        }
    }

    /** Deko am Fensterrand, über allem. Bleibt am Rand, damit nichts verdeckt wird. */
    public static void front(DrawContext g, Theme th, int x, int y, int w, int h) {
        if (Zyk.cfg.decoLevel == 2) return;
        double t = time();
        switch (th.kind()) {
            case FROSTBLOOM -> frostFront(g, x, y, w, h);
            case ICE -> icicles(g, x + 4, y + 1, w - 8, 14);
            case SNOW -> {
                snowcap(g, x + 4, y, w - 8);
                px(g, x + 3, y + h - 2, w - 6, 3, 0xF4F8FCFF);
            }
            case SAKURA -> {
                int[][] spots = {{-5, -5}, {6, -3}, {-2, 8}, {17, -6}, {w - 6, -5}, {w - 17, -3}, {w - 8, 9}, {w - 28, -6}};
                for (int i = 0; i < spots.length; i++) {
                    int bob = (int) Math.round(Math.sin(t * 1.5 + i));
                    blossom(g, x + spots[i][0], y + spots[i][1] + bob, i % 2 == 0 ? 0xFFFFAACB : 0xFFF588B8);
                }
                blossom(g, x - 4, y + h - 6, 0xFFF588B8);
                blossom(g, x + w - 5, y + h - 6, 0xFFFFAACB);
            }
            case FIRE -> flames(g, x + 3, y + h + 2, w - 6, 13, t);
            case WATER -> {
                wave(g, x + 3, y, w - 6, 2, t * 2.0, 0xD060D8FF);
                wave(g, x + 3, y + h - 3, w - 6, 2, -t * 2.4, 0xD060D8FF);
            }
            case CHRISTMAS -> {
                snowcap(g, x + 4, y - 1, w - 8);
                int[] colors = {0xFFFF4D4D, 0xFFFFD23F, 0xFF4DE36A, 0xFF4DA6FF};
                for (int i = 0; i < w / 20; i++) {
                    int lx = x + 10 + i * 20;
                    int sag = (int) Math.round(Math.abs(Math.sin(i * 0.8)) * 4.0);
                    px(g, lx - 9, y + 2 + sag / 2, 20, 1, 0xFF1F5A32);
                    boolean on = mod(t * 2 + i, 3) != 0;
                    if (on) px(g, lx - 2, y + 3 + sag, 7, 8, colors[i % 4] & 0x40FFFFFF);
                    px(g, lx, y + 4 + sag, 3, 5, on ? colors[i % 4] : colors[i % 4] & 0xFF7F7F7F);
                }
            }
            case HALLOWEEN -> {
                web(g, x + 1, y + 1, 1, 30);
                web(g, x + w - 2, y + 1, -1, 30);
                for (int px0 : new int[]{x + 4, x + w - 18}) {
                    px(g, px0, y + h - 9, 14, 10, 0xFFE8761C);
                    px(g, px0 + 6, y + h - 12, 2, 3, 0xFF3D7A2A);
                    px(g, px0 + 3, y + h - 6, 2, 2, 0xFFFFF08A);
                    px(g, px0 + 9, y + h - 6, 2, 2, 0xFFFFF08A);
                    px(g, px0 + 3, y + h - 2, 8, 1, 0xFFFFF08A);
                }
            }
            case AUTUMN -> {
                for (int i = 0; i < 26; i++) {
                    int c = i % 3 == 0 ? 0xFFD9481C : i % 3 == 1 ? 0xFFF08A1D : 0xFFF5B82E;
                    petal(g, i < 13 ? x - 3 + i * 4 : x + w - 1 - (i - 13) * 4, y - 3 + i * 7 % 6, i % 3, c);
                }
            }
            case HEARTS -> {
                heart(g, x - 3, y - 3, 0xFFFF70A8);
                heart(g, x + w - 4, y - 3, 0xFFFF70A8);
                heart(g, x + 7, y - 4, 0xFFFFB0D0);
                heart(g, x + w - 14, y - 4, 0xFFFFB0D0);
            }
            case LIGHTNING -> {
                if (mod(t * 8, 5) == 0) bolt(g, x + 1, y + mod(t * 90, h - 30), 24, mod(t * 8, 90), 0xE0C8DCFF);
                if (mod(t * 7, 4) == 0) bolt(g, x + w - 3, y + mod(t * 70, h - 30), 24, mod(t * 7, 90), 0xE0C8DCFF);
            }
            case GOLD -> {
                for (int i = 0; i < 14; i++) {
                    int cx = i < 7 ? x + 2 + i * 6 : x + w - 9 - (i - 7) * 6;
                    px(g, cx, y + h - 3 - (i % 7 < 3 ? 3 : 0), 7, 3, 0xFFFFD23F);
                    px(g, cx, y + h - (i % 7 < 3 ? 3 : 0), 7, 1, 0xFF9A6A0A);
                }
            }
            case MATRIX -> {
                for (int i = 0; i < w; i += 6) {
                    int len = mod(t * 9 + i * 37, 11);
                    px(g, x + i, y + 1, 2, len, 0xA030E060);
                }
            }
            case GLASS -> {
                px(g, x + 6, y + 1, w - 12, 1, 0x90FFFFFF);
                px(g, x + 1, y + 6, 1, h / 2, 0x60FFFFFF);
            }
            case VANILLA -> {
                px(g, x + 3, y + 1, w - 6, 2, 0xFFFFFFFF);
                px(g, x + 1, y + 3, 2, h - 6, 0xFFFFFFFF);
                px(g, x + 3, y + h - 3, w - 6, 2, 0xFF555555);
                px(g, x + w - 3, y + 3, 2, h - 6, 0xFF555555);
            }
            default -> {
            }
        }
    }
}
