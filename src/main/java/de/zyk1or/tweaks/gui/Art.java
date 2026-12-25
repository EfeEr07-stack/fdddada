package de.zyk1or.tweaks.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.DrawContext;

/**
 * Eigene Pixel-Art für das Frostblüte-Design. Jede Grafik wird einmal in waagerechte Streifen
 * zerlegt, beim Zeichnen entstehen dann keine neuen Objekte.
 */
final class Art {
    private record Run(int x, int y, int length, int color) {
    }

    final int width;
    final int height;
    private final Run[] runs;

    private Art(String... rows) {
        List<Run> list = new ArrayList<>();
        for (int y = 0; y < rows.length; y++) {
            String row = rows[y];
            for (int x = 0; x < row.length(); ) {
                int end = x + 1;
                while (end < row.length() && row.charAt(end) == row.charAt(x)) end++;
                int color = color(row.charAt(x));
                if (color != 0) list.add(new Run(x, y, end - x, color));
                x = end;
            }
        }
        this.width = rows[0].length();
        this.height = rows.length;
        this.runs = list.toArray(new Run[0]);
    }

    private static int color(char c) {
        return switch (c) {
            case 'p' -> 0xFFFFA8CC; // Blütenblatt
            case 'l' -> 0xFFFFD6E8; // helle Kante
            case 'd' -> 0xFFE8609C; // tiefes Rosa
            case 'y' -> 0xFFFFE9A8; // Staubgefäße
            case 'w' -> 0xFFFFFFFF;
            case 'i' -> 0xFFBFE4FF; // Eis
            case 'b' -> 0xFF78B4F0; // tiefes Eis
            case 'h' -> 0xFF5A3A5C; // Ast
            case 'H' -> 0xFF7E5478; // Ast, Licht
            default -> 0;
        };
    }

    void draw(DrawContext g, int x, int y) {
        for (Run r : this.runs) g.fill(x + r.x, y + r.y, x + r.x + r.length, y + r.y + 1, r.color);
    }

    void drawMirrored(DrawContext g, int x, int y) {
        for (Run r : this.runs) {
            int left = x + this.width - r.x - r.length;
            g.fill(left, y + r.y, left + r.length, y + r.y + 1, r.color);
        }
    }

    static final Art BLOSSOM = new Art(
            "....l...l....",
            "....lpppl....",
            "..lpppppppl..",
            ".lpllpppllpl.",
            ".pppldpdlppp.",
            ".ppppydypppp.",
            "dppppddwddppd",
            "ddpddywylldpd",
            ".ldppdydppll.",
            ".lpppplppppl.",
            ".dppppdppppd.",
            "...pppdppp...",
            "....dd.dd....");

    /** Schließen: ein Kreuz aus vier Blütenblättern. */
    static final Art CLOSE = new Art(
            "pp.......pp",
            "plp.....plp",
            ".plp...plp.",
            "..plp.plp..",
            "...pwpwp...",
            "....wyw....",
            "...pwpwp...",
            "..plp.plp..",
            ".plp...plp.",
            "plp.....plp",
            "pp.......pp");

    static final Art SMALL = new Art(
            "...lll...",
            "...ppp...",
            "lp.ppp.pd",
            "lpppypppd",
            ".ppywypp.",
            "...pyp...",
            ".lpp.ppd.",
            ".lp...pd.",
            ".........");

    static final Art BUD = new Art(
            ".........",
            "....l....",
            "...lpp...",
            "..lpppd..",
            "..ppdpd..",
            "..ppddd..",
            "...ddd...",
            "..hHhHh..",
            "....h....");

    static final Art CRYSTAL = new Art(
            "....w....",
            "..i.i.i..",
            "...iwi...",
            ".i..i..i.",
            "wiiiwiiiw",
            ".i..i..i.",
            "...iwi...",
            "..i.i.i..",
            "....w....");

    static final Art GLINT = new Art(
            "..i..",
            "..w..",
            "iwwwi",
            "..w..",
            "..i..");

    /** Kirschzweig für die linke obere Ecke (rechts gespiegelt). */
    static final Art BRANCH = new Art(
            ".lp.lp............................",
            "lpppppd...........................",
            ".ppyppHhh....lp.lp................",
            "lppywppdhhhhlpppppd...............",
            ".pdp.pd...hhhppypphh..............",
            "....h.......lpywpp.hhhhh..........",
            "....hh.......pd.pd.....hhhh.lp....",
            ".....h.lp.......h.........hlppd...",
            ".....hlpppd.....h..........hpyhh..",
            "......Hpypd....lpd..........pd.hh.",
            "......hhpd......d................h",
            ".......h..........................",
            "......lpd.........................",
            ".......d..........................");
}
