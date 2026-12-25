package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.Zyk;
import de.zyk1or.tweaks.util.ItemSearch;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.ItemStack;

/** Auswahlfenster für Items und Blöcke. Gezeichnet werden nur die sichtbaren Zeilen. */
final class PickerScreen extends FrostScreen {
    static final int ALL = 0;
    static final int ITEMS = 1;
    static final int BLOCKS = 2;
    static final int INVENTORY = 3;
    static final int SELECTED = 4;
    private static final String[] TABS = {"Alle", "Items", "Blöcke", "Inventar", "Gewählt"};

    private static final int COLS = 16;
    private static final int CELL = 23;
    private static final int GRID_X = 14;
    private static final int GRID_Y = 68;
    private static final int GRID_H = 140;

    private final Selection selection;
    private final List<Catalog.Entry> catalog;
    private final List<Catalog.Entry> inventory = new ArrayList<>();
    private final List<Catalog.Entry> source = new ArrayList<>();
    private final List<Catalog.Entry> results = new ArrayList<>();
    private final float[] hover;
    private String query = "";
    private int tab;
    private float scroll;
    private float scrollTarget;
    private boolean draggingBar;
    private Catalog.Entry hovered;

    // Nur bei Änderungen neu berechnet, nicht pro Frame.
    private String queryShown = "";
    private String footer = "";
    private ItemStack preview = ItemStack.EMPTY;
    private boolean confirmReset;

    PickerScreen(Screen parent, Selection selection, int tab, String title) {
        super(parent, title);
        this.selection = selection;
        this.tab = tab;
        this.catalog = Catalog.entries();
        readInventory();
        // Je eine Animations-Zahl pro Katalog-Eintrag und Inventarplatz.
        this.hover = new float[this.catalog.size() + this.inventory.size()];
        refresh();
        updateFooter();
    }

    private void readInventory() {
        var mc = net.minecraft.client.MinecraftClient.getInstance();
        if (mc.player == null) return;
        for (ItemStack s : mc.player.getInventory().getMainStacks()) {
            if (s.isEmpty()) continue;
            ItemStack copy = s.copy();
            this.inventory.add(new Catalog.Entry(copy, Zyk.id(copy), copy.getName().getString(), false, true,
                    this.catalog.size() + this.inventory.size()));
        }
    }

    /** Neu filtern: nur bei neuer Suche, Tab-Wechsel oder geänderter Auswahl. */
    private void refresh() {
        this.source.clear();
        if (this.tab == INVENTORY) {
            this.source.addAll(this.inventory);
        } else if (this.tab == SELECTED) {
            if (this.selection.multiple()) {
                for (String id : this.selection.ids()) {
                    Catalog.Entry e = Catalog.byId(id);
                    if (e != null) this.source.add(e);
                }
            } else if (this.selection.count() > 0) {
                Catalog.Entry e = Catalog.byId(Zyk.id(this.selection.single()));
                if (e != null) this.source.add(e);
            }
        } else {
            for (int i = 0; i < this.catalog.size(); i++) {
                Catalog.Entry e = this.catalog.get(i);
                if (this.tab == ALL || e.block == (this.tab == BLOCKS)) this.source.add(e);
            }
        }
        ItemSearch.filter(this.source, e -> e.key, this.query, this.results);
    }

    private void search(String q) {
        this.query = q;
        this.queryShown = q;
        while (Frost.width(this.queryShown) > W - 90) this.queryShown = this.queryShown.substring(1);
        // Die Suche soll alles finden, nicht nur das eigene Inventar.
        if (!q.isBlank() && this.tab == INVENTORY) this.tab = ALL;
        this.scroll = this.scrollTarget = 0;
        this.confirmReset = false;
        refresh();
        updateFooter();
    }

    private void updateFooter() {
        String text;
        if (this.selection.multiple()) {
            this.preview = ItemStack.EMPTY;
            text = this.selection.count() + " ausgewählt";
        } else {
            this.preview = this.selection.single();
            text = this.preview.isEmpty() ? "Nichts ausgewählt"
                    : this.preview.getCount() + "x " + this.preview.getName().getString();
        }
        text += "  ·  " + this.results.size() + " Treffer";
        while (text.length() > 4 && Frost.width(text) > 198) text = text.substring(0, text.length() - 1);
        this.footer = text;
    }

    private int rows() {
        return (this.results.size() + COLS - 1) / COLS;
    }

    private int maxScroll() {
        return Math.max(0, rows() * CELL - GRID_H);
    }

    @Override
    protected void content(DrawContext g, int x, int y, double mx, double my) {
        boolean blink = System.currentTimeMillis() / 500 % 2 == 0;
        int sx = x + GRID_X;
        Ui.glass(g, sx, y + 28, W - GRID_X * 2, 16, 0x90080C24, Frost.PINK);
        if (this.query.isEmpty()) {
            Frost.text(g, "Suche nach Name oder ID ...", sx + 8, y + 32, 0xFF8C88B8);
        } else {
            Frost.text(g, this.queryShown, sx + 8, y + 32, Frost.TEXT);
        }
        int caret = sx + 8 + (this.query.isEmpty() ? 0 : Frost.width(this.queryShown)) + 1;
        if (blink) g.fill(caret, y + 31, caret + 1, y + 41, Frost.ICE);
        if (!this.query.isEmpty()) Frost.text(g, "x", sx + W - GRID_X * 2 - 12, y + 32, Frost.DIM);

        for (int i = 0; i < TABS.length; i++) {
            int tx = x + GRID_X + i * 75;
            Frost.button(g, tx, y + 48, 72, TABS[i], over(tx, y + 48, 72, 16), this.tab == i);
        }

        if (this.draggingBar) dragBar(y, my);
        this.scrollTarget = Math.max(0, Math.min(this.scrollTarget, maxScroll()));
        this.scroll += (this.scrollTarget - this.scroll) * Math.min(1.0F, this.dt * 18.0F);
        if (Math.abs(this.scrollTarget - this.scroll) < 0.5F) this.scroll = this.scrollTarget;

        int top = y + GRID_Y;
        int bottom = top + GRID_H;
        this.hovered = entryAt(x, y, mx, my);
        g.enableScissor(x + 3, top, x + W - 3, bottom);
        int offset = Math.round(this.scroll);
        int first = offset / CELL * COLS;
        int last = Math.min(this.results.size(), first + (GRID_H / CELL + 2) * COLS);
        for (int i = first; i < last; i++) {
            cell(g, this.results.get(i), x + GRID_X + i % COLS * CELL, top + i / COLS * CELL - offset);
        }
        g.disableScissor();

        if (this.results.isEmpty()) {
            String head = this.query.isEmpty() ? "Hier ist noch nichts" : "Keine Treffer";
            Frost.centered(g, head, x + W / 2, top + 52, Frost.PINK);
            Frost.centered(g, this.query.isEmpty() ? "Wähle oben einen anderen Reiter." : "Probier einen kürzeren Begriff.",
                    x + W / 2, top + 66, Frost.DIM);
        }

        int max = maxScroll();
        if (max > 0) {
            int h = Math.max(14, GRID_H * GRID_H / (rows() * CELL));
            int by = top + (GRID_H - h) * offset / max;
            g.fill(x + W - 11, top, x + W - 7, bottom, 0x50000000);
            g.fill(x + W - 11, by, x + W - 7, by + h, this.draggingBar ? Frost.ICE : Frost.PINK);
        }

        int fy = y + H - 26;
        g.fill(x + GRID_X, fy - 5, x + W - GRID_X, fy - 4, 0x60FFA8CC);
        int textX = x + GRID_X;
        if (!this.preview.isEmpty()) {
            g.drawItem(this.preview, textX, fy);
            textX += 20;
        }
        Frost.text(g, this.footer, textX, fy + 4, Frost.TEXT);
        Frost.button(g, x + W - 158, fy, 78, this.confirmReset ? "Sicher?" : "Zurücksetzen",
                over(x + W - 158, fy, 78, 16), this.confirmReset);
        Frost.button(g, x + W - 74, fy, 60, "Fertig", over(x + W - 74, fy, 60, 16), false);
    }

    private void cell(DrawContext g, Catalog.Entry e, int cx, int cy) {
        boolean enabled = this.selection.accepts(e);
        boolean selected = enabled && this.selection.isSelected(e.id, e.icon, this.tab == INVENTORY);
        float a = this.hover[e.index];
        a = Math.max(0.0F, Math.min(1.0F, a + (e == this.hovered && enabled ? this.dt : -this.dt) * 8.0F));
        this.hover[e.index] = a;

        int fill = selected ? 0xD08A3C7C : 0x60283060 + ((int) (a * 0x50) << 24) + ((int) (a * 0x30) << 16);
        g.fill(cx + 1, cy + 1, cx + CELL - 1, cy + CELL - 1, fill);
        g.fill(cx + 1, cy + 1, cx + CELL - 1, cy + 2, 0x40CDEBFF);
        int lift = a > 0.5F ? 1 : 0;
        g.drawItem(e.icon, cx + 3, cy + 3 - lift);
        if (this.tab == INVENTORY) g.drawStackOverlay(this.textRenderer, e.icon, cx + 3, cy + 3 - lift);
        if (!enabled) {
            g.fill(cx + 1, cy + 1, cx + CELL - 1, cy + CELL - 1, 0x90101430);
        } else if (selected) {
            Ui.border(g, cx, cy, CELL, CELL, Frost.PINK);
            g.fill(cx + CELL - 6, cy, cx + CELL, cy + 6, Frost.PINK);
            g.fill(cx + CELL - 4, cy + 2, cx + CELL - 2, cy + 4, 0xFFFFFFFF);
        } else if (a > 0.0F) {
            Ui.border(g, cx, cy, CELL, CELL, Ui.alpha(Frost.ICE, a));
        }
    }

    private Catalog.Entry entryAt(int x, int y, double mx, double my) {
        if (!Frost.over(mx, my, x + GRID_X, y + GRID_Y, COLS * CELL, GRID_H)) return null;
        int col = (int) (mx - x - GRID_X) / CELL;
        int row = (int) (my - y - GRID_Y + Math.round(this.scroll)) / CELL;
        int i = row * COLS + col;
        return i < this.results.size() ? this.results.get(i) : null;
    }

    @Override
    protected void overlay(DrawContext g, int mouseX, int mouseY) {
        if (this.hovered != null) g.drawTooltip(this.textRenderer, this.hovered.tooltip(), mouseX, mouseY);
    }

    private void dragBar(int y, double my) {
        double f = (my - y - GRID_Y) / GRID_H;
        this.scrollTarget = (float) (Math.max(0.0, Math.min(1.0, f)) * maxScroll());
        this.scroll = this.scrollTarget;
    }

    @Override
    protected void pressed(int x, int y, double mx, double my, boolean doubled) {
        for (int i = 0; i < TABS.length; i++) {
            if (over(x + GRID_X + i * 75, y + 48, 72, 16)) {
                clickSound();
                this.tab = i;
                if (i == INVENTORY) this.query = this.queryShown = "";
                this.scroll = this.scrollTarget = 0;
                this.confirmReset = false;
                refresh();
                updateFooter();
                return;
            }
        }
        if (!this.query.isEmpty() && over(x + W - GRID_X - 16, y + 28, 16, 16)) {
            clickSound();
            search("");
            return;
        }
        int fy = y + H - 26;
        if (over(x + W - 158, fy, 78, 16)) {
            clickSound();
            // Eine ganze Liste erst nach Nachfrage leeren.
            if (this.selection.multiple() && this.selection.count() > 0 && !this.confirmReset) {
                this.confirmReset = true;
            } else {
                this.selection.reset();
                this.confirmReset = false;
                changed();
            }
            return;
        }
        this.confirmReset = false;
        if (over(x + W - 74, fy, 60, 16)) {
            clickSound();
            close();
            return;
        }
        if (maxScroll() > 0 && over(x + W - 13, y + GRID_Y, 8, GRID_H)) {
            this.draggingBar = true;
            dragBar(y, my);
            return;
        }
        Catalog.Entry e = entryAt(x, y, mx, my);
        if (e == null || !this.selection.accepts(e)) return;
        clickSound();
        // Bei Einzelauswahl wählt der Klick, der Doppelklick schließt zusätzlich.
        this.selection.choose(e.id, e.icon);
        changed();
        if (doubled && !this.selection.multiple()) close();
    }

    private void changed() {
        if (this.tab == SELECTED) refresh();
        updateFooter();
    }

    @Override
    public boolean mouseReleased(Click click) {
        this.draggingBar = false;
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        this.scrollTarget = (float) Math.max(0.0, Math.min(this.scrollTarget - vertical * CELL * 2, maxScroll()));
        return true;
    }

    @Override
    public boolean charTyped(CharInput input) {
        String s = input.asString();
        if (this.query.length() + s.length() <= 64) search(this.query + s);
        return true;
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        int key = input.getKeycode();
        if (input.isPaste() && this.client != null) {
            String clip = this.client.keyboard.getClipboard().replaceAll("[\\r\\n\\t§]", " ");
            String all = this.query + clip;
            search(all.substring(0, Math.min(64, all.length())));
            return true;
        }
        if (key == 259) {
            if (!this.query.isEmpty()) {
                search(this.query.substring(0, this.query.offsetByCodePoints(this.query.length(), -1)));
            }
            return true;
        }
        if (key == 261) {
            search("");
            return true;
        }
        if (key == 257) {
            close();
            return true;
        }
        // Escape: erst die Suche leeren, dann zurück.
        if (key == 256 && !this.query.isEmpty()) {
            search("");
            return true;
        }
        return super.keyPressed(input);
    }
}
