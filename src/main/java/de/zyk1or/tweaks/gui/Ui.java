package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.Config;
import de.zyk1or.tweaks.Zyk;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.sound.SoundEvent;
import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

/** Zeichen-Helfer: Schriften, Bilder, Rahmen, Karten und Partikel. */
public class Ui {
    private static final Map<String, StyleSpriteSource.Font> SOURCES = new ConcurrentHashMap<>();
    public static final String[] FONTS = {"Minecraft", "Poppins", "Lora", "Mono", "Pixel 8-Bit", "Terminal", "Silkscreen",
            "Bebas", "Righteous", "Comic", "Pacifico", "Weihnacht", "Grusel", "Handschrift", "Bungee", "Audiowide", "Marcellus"};
    private static final String[] FONT_IDS = {null, "poppins", "lora", "mono", "pressstart", "vt323", "silkscreen",
            "bebas", "righteous", "bangers", "pacifico", "christmas", "creepster", "patrick", "bungee", "audiowide", "marcellus"};
    public static final String[] DECO = {"Fenster + Karten", "Nur Fenster", "Aus"};

    public static Theme theme() {
        return Theme.ALL[Math.floorMod(Zyk.cfg.theme, Theme.ALL.length)];
    }

    public static int accent() {
        if (Zyk.cfg.rainbow) {
            return 0xFF000000 | MathHelper.hsvToRgb((System.currentTimeMillis() % 6000L) / 6000.0F, 0.6F, 1.0F);
        }
        return theme().accent();
    }

    public static MutableText text(String s, int font) {
        return Text.literal(s).setStyle(Style.EMPTY.withFont(fontSource(font)));
    }

    /** Schrift 0 ist die normale Minecraft-Schrift, auch wenn fürs Spiel eine andere gewählt ist. */
    public static StyleSpriteSource.Font fontSource(int font) {
        String f = FONT_IDS[Math.floorMod(font, FONT_IDS.length)];
        return SOURCES.computeIfAbsent(f == null ? "vanilla" : f,
                name -> new StyleSpriteSource.Font(Identifier.of("zyk1or", name)));
    }

    public static void draw(DrawContext c, String s, int x, int y, int color) {
        c.drawText(MinecraftClient.getInstance().textRenderer, text(s, Zyk.cfg.font), x, y, color, Zyk.cfg.textShadow);
    }

    /** Text auf Karten: auf hellen Designs ohne Schatten, damit er lesbar bleibt. */
    public static void label(DrawContext c, String s, int x, int y, int color) {
        draw(c, s, x, y, color);
    }

    public static int width(String s) {
        return MinecraftClient.getInstance().textRenderer.getWidth(text(s, Zyk.cfg.font));
    }

    /** Kürzt Text mit ".." auf die gegebene Breite. */
    public static String fit(String s, int max) {
        if (width(s) <= max) return s;
        while (!s.isEmpty() && width(s + "..") > max) s = s.substring(0, s.length() - 1);
        return s + "..";
    }

    public static void sound(String name, float pitch) {
        if (Zyk.cfg.volume <= 0.0F) return;
        MinecraftClient.getInstance().getSoundManager().play(PositionedSoundInstance.ui(
                SoundEvent.of(Identifier.of("zyk1or", name)), pitch, Zyk.cfg.volume));
    }

    /** Modul-Bild: die echten Minecraft-Texturen aus dem Spiel, passt sich also auch Resource Packs an. */
    public static void icon(DrawContext g, String name, int x, int y, int size) {
        if (name.equals("protect")) {
            // Das Schloss aus den Welt-Einstellungen.
            vanilla(g, "textures/gui/sprites/widget/locked_button.png", x + 2, y + 2, size - 4, 0xFFFFFFFF);
        } else if (name.equals("effects")) {
            // Totem mit drehendem Ring aus den echten Funken-Partikeln.
            item(g, Items.TOTEM_OF_UNDYING, x + 4, y + 2, 16);
            double turn = System.currentTimeMillis() / 700.0;
            for (int i = 0; i < 10; i++) {
                double a = turn + i * Math.PI / 5.0;
                int px = x + size / 2 - 3 + (int) Math.round(Math.cos(a) * 11.0);
                int py = y + size / 2 + 2 + (int) Math.round(Math.sin(a) * 5.0);
                vanilla(g, "textures/particle/generic_7.png", px, py, 6, i % 2 == 0 ? 0xFFFFE14A : 0xFF6CE55A);
            }
        } else {
            item(g, iconItem(name), x, y, size);
        }
    }

    private static void vanilla(DrawContext g, String path, int x, int y, int size, int color) {
        g.drawTexture(RenderPipelines.GUI_TEXTURED, Identifier.ofVanilla(path), x, y, 0.0F, 0.0F,
                size, size, size, size, color);
    }

    private static void item(DrawContext g, Item item, int x, int y, int size) {
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(x, y);
        g.getMatrices().scale(size / 16.0F, size / 16.0F);
        g.drawItem(new ItemStack(item), 0, 0);
        g.getMatrices().popMatrix();
    }

    private static Item iconItem(String name) {
        return switch (name) {
            case "auction" -> Items.GOLD_INGOT;
            case "giveaway" -> Items.CAKE;
            case "money" -> Items.EMERALD;
            case "stats" -> Items.BOOK;
            case "totemwarn" -> Items.SHIELD;
            case "death" -> Items.SKELETON_SKULL;
            case "armor" -> Items.DIAMOND_CHESTPLATE;
            case "info" -> Items.COMPASS;
            case "potion" -> Items.POTION;
            case "timer" -> Items.CLOCK;
            case "elytra" -> Items.ELYTRA;
            case "crosshair" -> Items.TARGET;
            case "hand" -> Items.DIAMOND_SWORD;
            case "dropped" -> Items.DIAMOND;
            case "inventory" -> Items.CHEST;
            case "counter" -> Items.SPYGLASS;
            case "durability" -> Items.ANVIL;
            case "chatping" -> Items.BELL;
            case "quick" -> Items.ENDER_PEARL;
            case "design" -> Items.PAINTING;
            case "fonts" -> Items.NAME_TAG;
            default -> Items.TOTEM_OF_UNDYING;
        };
    }

    public static int alpha(int color, float a) {
        return (int) ((color >>> 24) * MathHelper.clamp(a, 0.0F, 1.0F)) << 24 | (color & 0xFFFFFF);
    }

    public static void border(DrawContext c, int x, int y, int w, int h, int color) {
        c.fill(x, y, x + w, y + 1, color);
        c.fill(x, y + h - 1, x + w, y + h, color);
        c.fill(x, y + 1, x + 1, y + h - 1, color);
        c.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
    }

    /** Rechteck mit abgeschrägten Ecken und Umriss: das Glas für Fenster und Karten. */
    public static void glass(DrawContext g, int x, int y, int w, int h, int fill, int line) {
        g.fill(x + 3, y, x + w - 3, y + 1, fill);
        g.fill(x + 1, y + 1, x + w - 1, y + 3, fill);
        g.fill(x, y + 3, x + w, y + h - 3, fill);
        g.fill(x + 1, y + h - 3, x + w - 1, y + h - 1, fill);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, fill);
        g.fill(x + 3, y, x + w - 3, y + 1, line);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, line);
        g.fill(x, y + 3, x + 1, y + h - 3, line);
        g.fill(x + w - 1, y + 3, x + w, y + h - 3, line);
        for (int i = 1; i < 3; i++) {
            g.fill(x + i, y + 3 - i, x + i + 1, y + 4 - i, line);
            g.fill(x + w - 1 - i, y + 3 - i, x + w - i, y + 4 - i, line);
            g.fill(x + i, y + h - 4 + i, x + i + 1, y + h - 3 + i, line);
            g.fill(x + w - 1 - i, y + h - 4 + i, x + w - i, y + h - 3 + i, line);
        }
    }

    public static void card(DrawContext g, int x, int y, int w, int h, boolean hover) {
        Theme t = theme();
        float a = Zyk.cfg.cardAlpha;
        if (t.kind() == Deco.Kind.FROSTBLOOM) {
            Shape.crystal(g, x, y, w, h, h >= 30 ? 7 : 4, 2,
                    alpha(hover ? 0xC8545CB0 : 0x9C343C84, a), alpha(hover ? 0xC86C3484 : 0x9C2A2058, a),
                    hover ? accent() : 0x80BFE4FF);
        } else {
            glass(g, x, y, w, h, alpha(t.card(), hover ? a * 1.6F : a), hover ? accent() : alpha(t.line(), 0.65F));
        }
        Deco.card(g, t, x, y, w, h, hover);
    }
}
