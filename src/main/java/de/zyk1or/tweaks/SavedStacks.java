package de.zyk1or.tweaks;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;

/**
 * Speichert Auktions- und Giveaway-Item samt Anzahl und Verzauberungen in der Config.
 * Verzauberungen gehören zu den Registries der Welt, darum geht Laden und Speichern nur in einer Welt.
 */
public final class SavedStacks {
    private static boolean restored;

    private SavedStacks() {
    }

    public static void setAuction(ItemStack stack) {
        Auction.item = stack;
        Zyk.cfg.auctionItem = encode(stack);
        Zyk.cfg.save();
    }

    public static void setPrize(ItemStack stack) {
        Giveaway.prize = stack;
        Zyk.cfg.giveawayItem = encode(stack);
        Zyk.cfg.save();
    }

    /** Jeden Tick aufgerufen; lädt einmal pro Server-Beitritt. */
    static void tick(MinecraftClient mc) {
        if (mc.world == null || mc.player == null) {
            restored = false;
            return;
        }
        if (restored) return;
        restored = true;
        if (Auction.item.isEmpty()) Auction.item = decode(Zyk.cfg.auctionItem);
        if (Giveaway.prize.isEmpty()) Giveaway.prize = decode(Zyk.cfg.giveawayItem);
    }

    private static String encode(ItemStack stack) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (stack.isEmpty() || mc.world == null) return "";
        return ItemStack.CODEC
                .encodeStart(mc.world.getRegistryManager().getOps(JsonOps.INSTANCE), stack)
                .result().map(Object::toString).orElse("");
    }

    /** Passt der Eintrag nicht zum Server, bleibt das Feld leer und der gespeicherte Text erhalten. */
    private static ItemStack decode(String json) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (json == null || json.isEmpty() || mc.world == null) return ItemStack.EMPTY;
        try {
            return ItemStack.CODEC
                    .parse(mc.world.getRegistryManager().getOps(JsonOps.INSTANCE), JsonParser.parseString(json))
                    .result().orElse(ItemStack.EMPTY);
        } catch (RuntimeException e) {
            System.err.println("[Zyk1or] Gespeichertes Item unlesbar: " + e);
            return ItemStack.EMPTY;
        }
    }
}
