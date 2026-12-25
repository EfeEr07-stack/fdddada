package de.zyk1or.tweaks.gui;

/** Ein GUI-Design: Glasfarben plus eigener Effekt (siehe {@link Deco}). */
public record Theme(String name, int glass, int card, int line, int accent, int text, int dim, Deco.Kind kind) {

    public static final Theme[] ALL = {
            new Theme("Liquid Glass", 0x90202A38, 0x60465468, 0xB0DCEBFF, 0xFFBFE3FF, 0xFFFFFFFF, 0xFFC4D2E2, Deco.Kind.GLASS),
            new Theme("Vanilla", 0xE0C6C6C6, 0xFF8B8B8B, 0xFF373737, 0xFFFFFF55, 0xFFFFFFFF, 0xFFE4E4E4, Deco.Kind.VANILLA),
            new Theme("Glühwürmchen", 0xB0121F1A, 0x80203A2C, 0x9086B86A, 0xFFE6FF70, 0xFFF4FFEA, 0xFFAECBA6, Deco.Kind.FIREFLIES),
            new Theme("Schneefall", 0xB01A2740, 0x80304464, 0xB0E8F4FF, 0xFFFFFFFF, 0xFFFFFFFF, 0xFFBDD0EA, Deco.Kind.SNOW),
            new Theme("Wasser", 0xA80A2C48, 0x80125074, 0xB060D8FF, 0xFF66E0FF, 0xFFFFFFFF, 0xFFA8DCF0, Deco.Kind.WATER),
            new Theme("Sternenlicht", 0xC00B0C22, 0x801E2048, 0x909AA4FF, 0xFFFFF0A8, 0xFFFFFFFF, 0xFFAEB2DE, Deco.Kind.STARS),
            new Theme("Polarlicht", 0xB80A1830, 0x80143050, 0xA05CFFC0, 0xFF66FFC4, 0xFFFFFFFF, 0xFFA6CCD8, Deco.Kind.AURORA),
            new Theme("Blitz", 0xC0141432, 0x8024245A, 0xB06E8CFF, 0xFF8FB4FF, 0xFFFFFFFF, 0xFFB0B8E4, Deco.Kind.LIGHTNING),
            new Theme("Feuer", 0xB8240A06, 0x8048180E, 0xC0FF7A20, 0xFFFFA630, 0xFFFFF2E0, 0xFFE0B098, Deco.Kind.FIRE),
            new Theme("Kirschblüte", 0xA83A1C48, 0x70603070, 0xA0E8A8D8, 0xFFFFA8CC, 0xFFFFFFFF, 0xFFE4C4E4, Deco.Kind.SAKURA),
            new Theme("Eiszapfen", 0x981C3C68, 0x70306090, 0xE0BFE4FF, 0xFFA8E4FF, 0xFFFFFFFF, 0xFFD0E8FF, Deco.Kind.ICE),
            new Theme("Weihnachten", 0xB8102C20, 0x8050181C, 0xC0F0F4FF, 0xFFFF6464, 0xFFFFFFFF, 0xFFD8E8D8, Deco.Kind.CHRISTMAS),
            new Theme("Halloween", 0xC0160A20, 0x80351848, 0xB0FF8C1A, 0xFFFF9A2E, 0xFFFFF0DC, 0xFFC8AAD8, Deco.Kind.HALLOWEEN),
            new Theme("Herbstlaub", 0xB0321A0C, 0x80593018, 0xB0E89040, 0xFFFFB238, 0xFFFFF4E4, 0xFFE4BC98, Deco.Kind.AUTUMN),
            new Theme("Galaxie", 0xC0100A28, 0x80241650, 0xA0C490FF, 0xFFD8A0FF, 0xFFFFFFFF, 0xFFBCAADC, Deco.Kind.GALAXY),
            new Theme("Synthwave", 0xC0180838, 0x80341060, 0xE0FF4FD0, 0xFF5FF2FF, 0xFFFFFFFF, 0xFFD0A8EC, Deco.Kind.SYNTHWAVE),
            new Theme("Matrix", 0xD0020A04, 0x80082A10, 0xA030E060, 0xFF50FF80, 0xFFE0FFE8, 0xFF80C890, Deco.Kind.MATRIX),
            new Theme("Herzen", 0xB0401028, 0x80702048, 0xB0FF80B0, 0xFFFF70A8, 0xFFFFFFFF, 0xFFF0C0D4, Deco.Kind.HEARTS),
            new Theme("Regen", 0xB8121A28, 0x80242E44, 0x9090B8E0, 0xFF80C8FF, 0xFFF0F6FF, 0xFFA4B4CC, Deco.Kind.RAIN),
            new Theme("Goldrausch", 0xC0241A06, 0x80483408, 0xD0FFD24A, 0xFFFFD23F, 0xFFFFF6D0, 0xFFD8C088, Deco.Kind.GOLD),
            new Theme("Frostblüte", 0xC8121638, 0x8C2E3474, 0xD0BFE4FF, 0xFFFFA8CC, 0xFFFFFFFF, 0xFFC9C4EA, Deco.Kind.FROSTBLOOM),
    };
}
