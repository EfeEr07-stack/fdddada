package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Gemeinsame Basis der Auswahlfenster: Skalierung, weiches Einblenden, Zurück zum Hauptmenü. */
abstract class FrostScreen extends Screen {
    static final int W = 400;
    static final int H = 244;

    private final Screen parent;
    private final long opened = System.currentTimeMillis();
    private long lastFrame = this.opened;
    private float scale = 1.0F;
    /** Sekunden seit dem letzten Frame, für gleichmäßige Animationen. */
    protected float dt;
    protected double mouseGuiX;
    protected double mouseGuiY;

    protected FrostScreen(Screen parent, String title) {
        super(Text.literal(title));
        this.parent = parent;
    }

    protected int left() {
        return (this.width - W) / 2;
    }

    protected int top() {
        return (this.height - H) / 2;
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
        // Kein Blur, wie im Hauptmenü.
    }

    @Override
    public void close() {
        if (this.client != null) this.client.setScreen(this.parent);
    }

    @Override
    public void removed() {
        Zyk.cfg.save();
    }

    @Override
    public void render(DrawContext g, int mouseX, int mouseY, float delta) {
        long now = System.currentTimeMillis();
        this.dt = Math.min(0.05F, (now - this.lastFrame) / 1000.0F);
        this.lastFrame = now;
        float t = Math.min(1.0F, (now - this.opened) / 180.0F);
        float ease = 1.0F - (1.0F - t) * (1.0F - t) * (1.0F - t);
        this.scale = Math.min(Zyk.cfg.uiScale, Math.min((this.width - 36.0F) / W, (this.height - 36.0F) / H));
        float shown = this.scale * (0.94F + 0.06F * ease);
        this.mouseGuiX = (mouseX - this.width / 2.0) / shown + this.width / 2.0;
        this.mouseGuiY = (mouseY - this.height / 2.0) / shown + this.height / 2.0;

        g.fill(0, 0, this.width, this.height, (int) (ease * Math.max(0.35F, Zyk.cfg.worldDim) * 255) << 24 | 0x080A20);
        g.getMatrices().pushMatrix();
        g.getMatrices().translate(this.width / 2.0F, this.height / 2.0F + (1.0F - ease) * 8.0F);
        g.getMatrices().scale(shown, shown);
        g.getMatrices().translate(-this.width / 2.0F, -this.height / 2.0F);
        int x = left();
        int y = top();
        Frost.window(g, x, y, W, H);
        Deco.back(g, Theme.ALL[Theme.ALL.length - 1], x + 2, y + 2, W - 4, H - 4);
        Frost.centered(g, this.title.getString(), x + W / 2, y + 12, Frost.PINK);
        Frost.button(g, x + 10, y + 8, 30, "<", over(x + 10, y + 8, 30, 16), false);
        Frost.button(g, x + W - 28, y + 8, 18, "x", over(x + W - 28, y + 8, 18, 16), false);
        content(g, x, y, this.mouseGuiX, this.mouseGuiY);
        Frost.decorate(g, x, y, W, H);
        g.getMatrices().popMatrix();
        overlay(g, mouseX, mouseY);
    }

    protected abstract void content(DrawContext g, int x, int y, double mx, double my);

    /** Tooltips: in echten Bildschirm-Koordinaten. */
    protected void overlay(DrawContext g, int mouseX, int mouseY) {
    }

    protected boolean over(int x, int y, int w, int h) {
        return Frost.over(this.mouseGuiX, this.mouseGuiY, x, y, w, h);
    }

    protected static void clickSound() {
        Ui.sound("click", 1.0F);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (click.button() != 0) return false;
        int x = left();
        int y = top();
        if (over(x + 10, y + 8, 30, 16) || over(x + W - 28, y + 8, 18, 16)) {
            boolean all = over(x + W - 28, y + 8, 18, 16);
            clickSound();
            // "x" schließt das ganze Menü, "<" geht nur eine Ebene zurück.
            if (all && this.client != null) {
                this.client.setScreen(null);
            } else {
                close();
            }
            return true;
        }
        pressed(x, y, this.mouseGuiX, this.mouseGuiY, doubled);
        return true;
    }

    protected abstract void pressed(int x, int y, double mx, double my, boolean doubled);
}
