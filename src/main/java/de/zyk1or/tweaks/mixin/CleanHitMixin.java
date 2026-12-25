package de.zyk1or.tweaks.mixin;

import de.zyk1or.tweaks.Zyk;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Clean Hit ("Bedrock Hit"): Das Item in der Hand taucht nach einem Schlag nicht mehr nach unten weg.
 * Rein optisch, der Angriffs-Cooldown selbst bleibt unverändert.
 */
@Mixin(HeldItemRenderer.class)
public class CleanHitMixin {
    @Shadow
    private ItemStack mainHand;
    @Shadow
    private float equipProgressMainHand;
    @Shadow
    private float lastEquipProgressMainHand;

    @Inject(method = "updateHeldItems", at = @At("TAIL"))
    private void zyk$cleanHit(CallbackInfo ci) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return;
        ItemStack held = mc.player.getMainHandStack();
        // Beim Wechsel auf ein anderes Item bleibt die normale Animation.
        if (!Zyk.cleanHit(held) || !ItemStack.areItemsEqual(this.mainHand, held)) return;
        this.mainHand = held;
        this.equipProgressMainHand = 1.0F;
        this.lastEquipProgressMainHand = 1.0F;
    }
}
