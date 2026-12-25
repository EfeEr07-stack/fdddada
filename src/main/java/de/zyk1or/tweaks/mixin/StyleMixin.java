package de.zyk1or.tweaks.mixin;

import de.zyk1or.tweaks.Zyk;
import de.zyk1or.tweaks.gui.Ui;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Gewählte Schrift für das ganze Spiel: ersetzt überall die Standard-Schrift. */
@Mixin(Style.class)
public class StyleMixin {
    @Inject(method = "getFont", at = @At("RETURN"), cancellable = true)
    private void zyk$font(CallbackInfoReturnable<StyleSpriteSource> cir) {
        if (Zyk.cfg == null || !Zyk.cfg.modEnabled || Zyk.cfg.font == 0) return;
        if (StyleSpriteSource.DEFAULT.equals(cir.getReturnValue())) {
            cir.setReturnValue(Ui.fontSource(Zyk.cfg.font));
        }
    }
}
