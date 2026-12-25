package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.Config;
import de.zyk1or.tweaks.Zyk;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Das Hauptmenü: links Wappen und Kategorien, rechts Suche und Modul-Kristalle.
 * Ein Modul öffnet sich im rechten Bereich, die Navigation links bleibt stehen.
 */
public class ZykScreen extends Screen {
    private static final int W = 468;
    private static final int H = 276;
    private static final int SIDE = 100;
    /** Linke Kante und Breite des rechten Bereichs. */
    private static final int MAIN = SIDE + 8;
    private static final int MAIN_W = W - MAIN - 14;
    private static final String SEARCH = "search";
    private static final ItemStack[] CATEGORY_ICONS = new ItemStack[6];
    private static String focused;

    private record Tile(Module module, String found) {
    }

    private final List<Hit> hits = new ArrayList<>();
    /** Gefilterte Kacheln; nur bei neuer Suche oder Kategorie neu berechnet. */
    private final List<Tile> tiles = new ArrayList<>();
    private String tilesKey;
    private Module module;
    private String search = "";
    private int category;
    private int scroll;
    private int homeScroll;
    private float shownScroll;
    private int contentHeight;
    private int viewHeight;
    private Supplier<String> focusGet;
    private Consumer<String> focusSet;
    private Drag dragging;
    private float scale = 1.0F;
    private final long opened = System.currentTimeMillis();
    private long switched = this.opened;
    private List<Text> tooltip;
    /** Mausposition aus dem letzten Frame, schon auf die GUI-Größe umgerechnet. */
    private double mouseGuiX;
    private double mouseGuiY;

    public ZykScreen() {
        super(Text.literal("Zyk1or"));
        focused = null;
    }

    public ZykScreen(String moduleId) {
        this();
        this.module = Modules.byId(moduleId);
    }

    static boolean isFocused(String id) {
        return id.equals(focused);
    }

    void focus(String id, Supplier<String> get, Consumer<String> set) {
        focused = id;
        this.focusGet = get;
        this.focusSet = set;
    }

    private void focusSearch() {
        focus(SEARCH, () -> this.search, s -> {
            this.search = s;
            this.scroll = 0;
            this.homeScroll = 0;
        });
    }

    static ItemStack stack(String id) {
        Identifier key = Identifier.tryParse(id);
        if (key == null) return ItemStack.EMPTY;
        Item item = Registries.ITEM.get(key);
        return new ItemStack(item);
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Kein Blur: die Welt bleibt scharf, abgedunkelt wird in render().
    }

    @Override
    public void removed() {
        focused = null;
        Zyk.cfg.save();
    }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float delta) {
        Config c = Zyk.cfg;
        Anim.frame();
        float t = Math.min(1.0F, (System.currentTimeMillis() - this.opened) / 220.0F);
        float ease = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
        // Passt sich an kleine Fenster an. Während eines Ziehens bleibt die Größe stehen.
        if (this.dragging == null) {
            this.scale = Math.min(c.uiScale, Math.min((this.width - 36.0F) / W, (this.height - 36.0F) / H));
        }
        float shown = this.scale * (0.93F + 0.07F * ease);
        double mx = (mouseX - this.width / 2.0) / shown + this.width / 2.0;
        double my = (mouseY - this.height / 2.0) / shown + this.height / 2.0;
        this.mouseGuiX = mx;
        this.mouseGuiY = my;
        // Schieberegler folgen der Maus, solange gezogen wird.
        if (this.dragging != null) this.dragging.click.at(mx, my);
        this.hits.clear();
        this.tooltip = null;
        g.fill(0, 0, this.width, this.height, (int) (c.worldDim * ease * 255) << 24 | 0x05061A);

        g.getMatrices().pushMatrix();
        g.getMatrices().translate(this.width / 2.0F, this.height / 2.0F + (1.0F - ease) * 10.0F);
        g.getMatrices().scale(shown, shown);
        g.getMatrices().translate(-this.width / 2.0F, -this.height / 2.0F);

        int x = (this.width - W) / 2;
        int y = (this.height - H) / 2;
        Theme theme = Ui.theme();
        window(g, theme, x, y);
        Deco.back(g, theme, x + 2, y + 2, W - 4, H - 4);
        sidebar(g, x, y, mx, my);
        topBar(g, x, y, mx, my);
        if (this.module != null) {
            module(g, x, y, mx, my);
        } else {
            home(g, x, y, mx, my);
        }
        Deco.front(g, theme, x, y, W, H);
        closeButton(g, x + W - 31, y + 11, mx, my);
        g.getMatrices().popMatrix();
        if (this.tooltip != null) g.drawTooltip(this.textRenderer, this.tooltip, mouseX, mouseY);
    }

    private static void window(DrawContext g, Theme theme, int x, int y) {
        if (theme.kind() == Deco.Kind.FROSTBLOOM) {
            // Äußerer Eisschein, Glaskörper, innerer Rosarand.
            Shape.outline(g, x - 2, y - 2, W + 4, H + 4, 18, 8, 0x3078B4F0);
            Shape.outline(g, x - 1, y - 1, W + 2, H + 2, 17, 7, 0x80BFE4FF);
            Shape.crystal(g, x, y, W, H, 16, 6, 0xD6162050, 0xD62C1446, 0xFFDDF2FF);
            Shape.outline(g, x + 3, y + 3, W - 6, H - 6, 13, 4, 0x48FFA8CC);
        } else {
            Ui.glass(g, x, y, W, H, theme.glass(), theme.line());
        }
    }

    private void hit(int x, int y, int w, int h, Runnable run) {
        this.hits.add(new Hit(x, y, w, h, (a, b) -> run.run(), null));
    }

    private boolean over(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private void button(DrawContext g, int x, int y, int w, String label, double mx, double my, Runnable run) {
        Ui.card(g, x, y, w, 16, over(mx, my, x, y, w, 16));
        String s = Ui.fit(label, w - 6);
        Ui.label(g, s, x + (w - Ui.width(s)) / 2, y + 4, Ui.theme().text());
        hit(x, y, w, 16, run);
    }

    /** Schließen-Symbol: eine Blüte im Eisring mit Kreuz. */
    private void closeButton(DrawContext g, int x, int y, double mx, double my) {
        boolean hover = over(mx, my, x, y, 19, 19);
        float a = Anim.to("close", hover ? 1.0F : 0.0F);
        Shape.diamond(g, x + 9, y + 9, 10, Anim.mix(0xC0202858, 0xF0A03C78, a), Anim.mix(0xC0BFE4FF, 0xFFFFD6E8, a));
        Art.CLOSE.draw(g, x + 4, y + 4);
        hit(x, y, 19, 19, this::close);
    }

    private void sidebar(DrawContext g, int x, int y, double mx, double my) {
        Config c = Zyk.cfg;
        Theme theme = Ui.theme();
        g.fill(x + 6, y + 14, x + SIDE, y + H - 10, 0x38000018);
        g.fillGradient(x + SIDE + 2, y + 14, x + SIDE + 3, y + H / 2, 0x00BFE4FF, 0xC0BFE4FF);
        g.fillGradient(x + SIDE + 2, y + H / 2, x + SIDE + 3, y + H - 14, 0xC0BFE4FF, 0x00FFA8CC);
        Art.CRYSTAL.draw(g, x + SIDE - 2, y + H / 2 - 4);

        // Wappen: Kristallraute mit Blüte, darunter der Name.
        int cx = x + 53;
        Shape.diamond(g, cx, y + 32, 17, 0xA0283068, 0xFFBFE4FF);
        Shape.diamond(g, cx, y + 32, 13, 0x804C2060, 0x80FFA8CC);
        Art.BLOSSOM.draw(g, cx - 7, y + 26);
        Art.GLINT.draw(g, cx - 24, y + 24);
        Art.GLINT.draw(g, cx + 20, y + 36);
        centered(g, "Zyk1or", cx, y + 52, Ui.accent());
        centered(g, "ESSENTIALS", cx, y + 62, theme.dim());

        int top = y + 77;
        int target = this.module == null && this.search.isEmpty() ? this.category : -1;
        if (target < 0 && this.module != null) target = categoryOf(this.module);
        if (target >= 0) {
            // Die Markierung gleitet zur gewählten Kategorie.
            int iy = top + Math.round(Anim.to("nav", target * 22));
            Shape.crystal(g, x + 9, iy, SIDE - 12, 20, 7, 2, 0xE0B0508C, 0xE05C2C80, 0xFFFFD6E8);
            Art.SMALL.draw(g, x + 3, iy + 6);
        }
        for (int i = 0; i < Modules.CATEGORIES.length; i++) {
            int n = i;
            int cy = top + i * 22;
            boolean hover = over(mx, my, x + 9, cy, SIDE - 12, 20);
            float a = Anim.to("cat" + i, hover ? 1.0F : 0.0F);
            if (a > 0.0F) g.fill(x + 12, cy + 18, x + 12 + Math.round(a * (SIDE - 20)), cy + 19, 0xC0BFE4FF);
            g.drawItem(categoryIcon(i), x + 14 + Math.round(a * 2), cy + 2);
            Ui.label(g, Ui.fit(Modules.CATEGORIES[i], SIDE - 44), x + 34 + Math.round(a * 2), cy + 6,
                    target == i ? 0xFFFFFFFF : theme.dim());
            hit(x + 9, cy, SIDE - 12, 20, () -> {
                this.category = n;
                this.module = null;
                this.search = "";
                this.homeScroll = 0;
                this.shownScroll = 0;
                this.switched = System.currentTimeMillis();
            });
        }

        button(g, x + 10, y + H - 49, SIDE - 16, "Einstellungen", mx, my, () -> open(Modules.byId("design"), false));

        int sy = y + H - 29;
        Ui.card(g, x + 10, sy, SIDE - 16, 18, over(mx, my, x + 10, sy, SIDE - 16, 18));
        Ui.label(g, c.modEnabled ? "Mod an" : "Mod aus", x + 16, sy + 5, c.modEnabled ? 0xFF9CFFD0 : 0xFFFF9CB0);
        Opt.bloomSwitch(g, x + SIDE - 40, sy + 3, c.modEnabled, "mod");
        hit(x + 10, sy, SIDE - 16, 18, () -> c.modEnabled = !c.modEnabled);
    }

    private static ItemStack categoryIcon(int i) {
        if (CATEGORY_ICONS[i] == null) {
            Item item = switch (i) {
                case 1 -> Items.EMERALD;
                case 2 -> Items.DIAMOND_SWORD;
                case 3 -> Items.SPYGLASS;
                case 4 -> Items.CHEST;
                case 5 -> Items.COMPARATOR;
                default -> Items.PINK_PETALS;
            };
            CATEGORY_ICONS[i] = new ItemStack(item);
        }
        return CATEGORY_ICONS[i];
    }

    private static int categoryOf(Module m) {
        for (int i = 1; i < Modules.CATEGORIES.length; i++) {
            if (Modules.CATEGORIES[i].equals(m.category())) return i;
        }
        return 0;
    }

    private static void centered(DrawContext g, String s, int cx, int y, int color) {
        Ui.draw(g, s, cx - Ui.width(s) / 2, y, color);
    }

    private void open(Module m, boolean keepSearch) {
        this.module = m;
        this.scroll = 0;
        this.shownScroll = 0;
        this.switched = System.currentTimeMillis();
        if (!keepSearch) this.search = "";
    }

    private void topBar(DrawContext g, int x, int y, double mx, double my) {
        int sx = x + MAIN;
        int sw = MAIN_W - 24;
        if (this.module != null) {
            button(g, sx, y + 12, 26, "<", mx, my, this::back);
            sx += 30;
            sw -= 30;
        }
        boolean on = SEARCH.equals(focused);
        Shape.crystal(g, sx, y + 11, sw, 18, 7, 3, 0xC0080C28, 0xC01C1040,
                on ? Ui.accent() : over(mx, my, sx, y + 11, sw, 18) ? 0xFFDDF2FF : 0x80BFE4FF);
        // Lupe als kleine Pixel-Grafik.
        Ui.border(g, sx + 8, y + 15, 7, 7, on ? Ui.accent() : 0xFFBFE4FF);
        g.fill(sx + 14, y + 21, sx + 16, y + 23, on ? Ui.accent() : 0xFFBFE4FF);
        g.fill(sx + 16, y + 23, sx + 18, y + 25, on ? Ui.accent() : 0xFFBFE4FF);

        String shown = this.search;
        while (shown.length() > 1 && Ui.width(shown) > sw - 34) shown = shown.substring(1);
        if (shown.isEmpty() && !on) {
            Ui.draw(g, Ui.fit(this.module == null ? "Module und Optionen suchen..." : "Optionen suchen...", sw - 34),
                    sx + 23, y + 16, Ui.theme().dim());
        } else {
            Ui.draw(g, shown + (on && System.currentTimeMillis() / 500 % 2 == 0 ? "_" : ""), sx + 23, y + 16, 0xFFFFFFFF);
        }
        hit(sx, y + 11, sw, 18, this::focusSearch);
    }

    private static boolean matches(String text, String query) {
        return text.toLowerCase(Locale.ROOT).contains(query);
    }

    private void filterTiles() {
        String q = this.search.toLowerCase(Locale.ROOT).trim();
        String key = this.category + "|" + q;
        if (key.equals(this.tilesKey)) return;
        this.tilesKey = key;
        this.tiles.clear();
        for (Module m : Modules.all()) {
            if (this.category != 0 && q.isEmpty() && !m.category().equals(Modules.CATEGORIES[this.category])) continue;
            String found = null;
            if (!q.isEmpty() && !matches(m.name() + " " + m.description(), q)) {
                for (Opt o : m.options()) {
                    if (o.searchable() && matches(o.label, q)) {
                        found = o.label;
                        break;
                    }
                }
                if (found == null) continue;
            }
            this.tiles.add(new Tile(m, found));
        }
    }

    private float scrolled(int target) {
        this.shownScroll += (target - this.shownScroll) * 0.35F;
        if (Math.abs(target - this.shownScroll) < 0.6F) this.shownScroll = target;
        return this.shownScroll;
    }

    private void home(DrawContext g, int x, int y, double mx, double my) {
        Config c = Zyk.cfg;
        Theme theme = Ui.theme();
        filterTiles();

        int active = 0;
        for (Tile tile : this.tiles) {
            if (tile.module.enabled() != null && tile.module.enabled().getAsBoolean()) active++;
        }
        String heading = !this.search.isBlank() ? "Suchergebnisse"
                : this.category == 0 ? "Alle Module" : Modules.CATEGORIES[this.category];
        Art.GLINT.draw(g, x + MAIN + 1, y + 36);
        Ui.label(g, heading, x + MAIN + 10, y + 35, 0xFFFFFFFF);
        String count = this.tiles.size() + " Module  ·  " + active + " aktiv";
        Ui.label(g, count, x + MAIN + MAIN_W - 66 - Ui.width(count), y + 35, theme.dim());
        button(g, x + MAIN + MAIN_W - 56, y + 31, 56, Math.round(c.uiScale * 100.0F) + "%", mx, my,
                () -> c.uiScale = c.uiScale >= 1.35F ? 0.6F : Math.round(c.uiScale * 10.0F + 1) / 10.0F);

        int top = y + 50;
        int bottom = y + H - (c.quick ? 34 : 11);
        int cols = c.columns;
        int cw = (MAIN_W - (cols - 1) * 6) / cols;
        int ch = 68;
        this.viewHeight = bottom - top;
        this.contentHeight = (this.tiles.size() + cols - 1) / cols * (ch + 6) + 2;
        this.homeScroll = Math.max(0, Math.min(this.homeScroll, this.contentHeight - this.viewHeight));
        int offset = Math.round(scrolled(this.homeScroll));
        long since = System.currentTimeMillis() - this.switched;

        g.enableScissor(x + MAIN - 3, top, x + MAIN + MAIN_W + 3, bottom);
        for (int i = 0; i < this.tiles.size(); i++) {
            int cx = x + MAIN + i % cols * (cw + 6);
            // Die Kacheln gleiten nacheinander herein.
            float in = Math.max(0.0F, Math.min(1.0F, (since - i % 12 * 22) / 180.0F));
            int cy = top + 4 + i / cols * (ch + 6) - offset + Math.round((1.0F - in) * (1.0F - in) * 14.0F);
            if (cy + ch < top || cy > bottom) continue;
            tile(g, this.tiles.get(i), cx, cy, cw, ch, top, bottom, mx, my);
        }
        g.disableScissor();
        if (this.tiles.isEmpty()) {
            Art.BUD.draw(g, x + MAIN + MAIN_W / 2 - 4, top + 34);
            centered(g, "Nichts gefunden.", x + MAIN + MAIN_W / 2, top + 48, Ui.accent());
            centered(g, "Probier einen anderen Begriff.", x + MAIN + MAIN_W / 2, top + 60, theme.dim());
        }
        scrollbar(g, x, top, bottom, offset);

        if (c.quick) {
            int n = c.quickCommands.size();
            int bw = (MAIN_W - (n - 1) * 4) / n;
            for (int i = 0; i < n; i++) {
                String cmd = c.quickCommands.get(i);
                button(g, x + MAIN + i * (bw + 4), y + H - 28, bw, c.quickNames.get(i), mx, my, () -> {
                    this.close();
                    Zyk.command(cmd);
                });
            }
        }
    }

    private void tile(DrawContext g, Tile tile, int cx, int cy, int cw, int ch, int top, int bottom, double mx, double my) {
        Module m = tile.module;
        Theme theme = Ui.theme();
        boolean inside = my >= top && my < bottom;
        boolean hover = inside && over(mx, my, cx, cy, cw, ch);
        boolean toggleable = m.enabled() != null;
        boolean active = toggleable && m.enabled().getAsBoolean();
        float a = Anim.to("tile:" + m.id(), hover ? 1.0F : 0.0F);
        int lift = Math.round(a * 2.0F);
        cy -= lift;

        if (a > 0.0F) Shape.outline(g, cx - 1, cy - 1, cw + 2, ch + 2, 10, 4, Ui.alpha(Ui.accent(), a * 0.55F));
        Ui.card(g, cx, cy, cw, ch, hover);

        // Icon in einer Kristallfassung; aktive Module leuchten rosa.
        int mid = cx + cw / 2;
        Shape.diamond(g, mid, cy + 16, 13 + Math.round(a * 2),
                active ? 0x80A83C80 : 0x60182050, active ? 0xFFFFA8CC : 0x80BFE4FF);
        Ui.icon(g, m.icon(), mid - 10, cy + 6, 20);

        String name = Ui.fit(m.name(), cw - 6);
        centered(g, name, mid, cy + 33, theme.text());
        String sub = tile.found != null ? tile.found : Zyk.cfg.descriptions ? m.description() : "";
        String shortSub = Ui.fit(sub, cw - 8);
        centered(g, shortSub, mid, cy + 43, tile.found != null ? Ui.accent() : theme.dim());
        if (hover && (!name.equals(m.name()) || !shortSub.equals(sub))) {
            this.tooltip = List.of(Text.literal(m.name()), Text.literal("§7" + (tile.found != null ? tile.found : m.description())));
        }

        g.fill(cx + 6, cy + ch - 14, cx + cw - 6, cy + ch - 13, 0x40DDF2FF);
        if (toggleable) {
            (active ? Art.SMALL : Art.BUD).draw(g, cx + 7, cy + ch - 11);
            Ui.label(g, active ? "Aktiv" : "Aus", cx + 19, cy + ch - 11, active ? 0xFF9CFFD0 : theme.dim());
        } else {
            centered(g, "Öffnen  »", mid, cy + ch - 11, a > 0.5F ? Ui.accent() : theme.dim());
        }

        boolean keepQuery = tile.found != null;
        clipped(cx, cy, cw, ch, top, bottom, () -> open(m, keepQuery));
        // Die untere Leiste schaltet direkt um. Später hinzugefügt, gewinnt also beim Klick.
        if (toggleable) clipped(cx, cy + ch - 14, cw, 14, top, bottom, m.flip());
    }

    /** Klickfläche auf den sichtbaren Bereich beschnitten. Später hinzugefügte gewinnen. */
    private void clipped(int x, int y, int w, int h, int top, int bottom, Runnable run) {
        int y0 = Math.max(y, top);
        int y1 = Math.min(y + h, bottom);
        if (y1 > y0) hit(x, y0, w, y1 - y0, run);
    }

    private void scrollbar(DrawContext g, int x, int top, int bottom, int pos) {
        if (this.contentHeight <= this.viewHeight) return;
        int h = Math.max(14, this.viewHeight * this.viewHeight / this.contentHeight);
        int max = this.contentHeight - this.viewHeight;
        int sy = top + (this.viewHeight - h) * Math.max(0, Math.min(pos, max)) / max;
        g.fill(x + W - 10, top, x + W - 9, bottom, 0x50BFE4FF);
        g.fillGradient(x + W - 11, sy, x + W - 8, sy + h, 0xFFBFE4FF, Ui.accent());
    }

    private void module(DrawContext g, int x, int y, double mx, double my) {
        Theme theme = Ui.theme();
        Module m = this.module;
        int hx = x + MAIN;
        Ui.card(g, hx, y + 34, MAIN_W, 34, false);
        Shape.diamond(g, hx + 21, y + 51, 14, 0x80A83C80, 0xFFFFA8CC);
        Ui.icon(g, m.icon(), hx + 11, y + 41, 20);
        Ui.label(g, m.name(), hx + 42, y + 41, 0xFFFFFFFF);
        Ui.label(g, Ui.fit(m.description() + "  ·  " + m.category(), MAIN_W - 130), hx + 42, y + 53, theme.dim());
        if (m.enabled() != null) {
            boolean active = m.enabled().getAsBoolean();
            String state = active ? "Aktiv" : "Aus";
            Ui.label(g, state, hx + MAIN_W - 46 - Ui.width(state), y + 47, active ? 0xFF9CFFD0 : theme.dim());
            Opt.bloomSwitch(g, hx + MAIN_W - 40, y + 45, active, "head:" + m.id());
            hit(hx + MAIN_W - 80, y + 38, 74, 26, m.flip());
        }

        String q = this.search.toLowerCase(Locale.ROOT).trim();
        List<Opt> options = m.options();
        if (!q.isEmpty()) options.removeIf(o -> !o.searchable() || !matches(o.label, q));

        int top = y + 73;
        int bottom = y + H - 11;
        int total = 4;
        for (Opt o : options) total += o.height();
        this.viewHeight = bottom - top;
        this.contentHeight = total;
        this.scroll = Math.max(0, Math.min(this.scroll, total - this.viewHeight));
        int offset = Math.round(scrolled(this.scroll));

        int ox = hx;
        int ow = MAIN_W;
        int oy = top + 2 - offset;
        g.enableScissor(x + MAIN - 3, top, x + MAIN + MAIN_W + 3, bottom);
        for (Opt o : options) {
            if (oy + o.height() >= top && oy <= bottom) {
                boolean inside = my >= top && my < bottom;
                o.draw(g, ox, oy, ow, inside ? mx : -1, inside ? my : -1);
                int y0 = Math.max(oy, top);
                int y1 = Math.min(oy + o.height() - 2, bottom);
                if (y1 > y0) {
                    int rowY = oy;
                    ClickAt click = (a, b) -> o.click(this, a, b, ox, rowY, ow);
                    this.hits.add(new Hit(ox, y0, ow, y1 - y0, click, o.draggable() ? new Drag(click) : null));
                }
            }
            oy += o.height();
        }
        g.disableScissor();
        if (options.isEmpty()) Ui.draw(g, "Keine Option passt zur Suche.", ox + 4, top + 8, 0xFFFFFFFF);
        scrollbar(g, x, top, bottom, offset);
    }

    private void back() {
        focused = null;
        this.search = "";
        this.scroll = 0;
        this.shownScroll = this.homeScroll;
        this.module = null;
        this.switched = System.currentTimeMillis();
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        double a = this.mouseGuiX;
        double b = this.mouseGuiY;
        focused = null;
        for (int i = this.hits.size() - 1; i >= 0; i--) {
            Hit h = this.hits.get(i);
            if (over(a, b, h.x, h.y, h.w, h.h)) {
                Ui.sound("click", 0.95F + (float) Math.random() * 0.1F);
                this.dragging = h.drag;
                h.click.at(a, b);
                return true;
            }
        }
        return true;
    }

    @Override
    public boolean mouseReleased(Click click) {
        this.dragging = null;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        int max = Math.max(0, this.contentHeight - this.viewHeight);
        if (this.module == null) {
            this.homeScroll = Math.max(0, Math.min(this.homeScroll - (int) (vertical * 26.0), max));
        } else {
            this.scroll = Math.max(0, Math.min(this.scroll - (int) (vertical * 20.0), max));
        }
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        // Einfach lostippen öffnet die Suche.
        if (focused == null) {
            if (input.asString().isBlank()) return false;
            focusSearch();
        }
        String s = this.focusGet.get();
        if (s.length() < 64) this.focusSet.accept(s + input.asString());
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.getKeycode();
        if (focused != null) {
            if (key == 259) {
                String s = this.focusGet.get();
                if (!s.isEmpty()) this.focusSet.accept(s.substring(0, s.length() - 1));
            } else if (key == 257 || key == 256) {
                focused = null;
            }
            return true;
        }
        if (key == 256 && (this.module != null || !this.search.isEmpty())) {
            back();
            return true;
        }
        return super.keyPressed(input);
    }

    private interface ClickAt {
        void at(double x, double y);
    }

    private record Drag(ClickAt click) {
    }

    private record Hit(int x, int y, int w, int h, ClickAt click, Drag drag) {
    }
}
