package de.zyk1or.tweaks.gui;

import de.zyk1or.tweaks.util.ItemSearch;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.block.Block;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

/**
 * Alle Items und Blöcke, jeder genau einmal. Wird beim ersten Öffnen gebaut und nur bei einem
 * Sprachwechsel erneuert. Nur vom Client-Thread benutzen. Hält keine Welt- oder Bildschirm-Referenzen.
 */
final class Catalog {
    static final class Entry {
        final ItemStack icon;
        final String id;
        final String name;
        final String key;
        final boolean block;
        /** false: reiner Block ohne Item (Wasser, Feuer, Portal ...), das Icon ist nur ein Platzhalter. */
        final boolean hasItem;
        /** Fortlaufende Nummer, für die Hover-Animation. */
        final int index;
        private List<Text> tooltip;

        Entry(ItemStack icon, String id, String name, boolean block, boolean hasItem, int index) {
            this.icon = icon;
            this.id = id;
            this.name = name;
            this.key = ItemSearch.key(name, id);
            this.block = block;
            this.hasItem = hasItem;
            this.index = index;
        }

        List<Text> tooltip() {
            if (this.tooltip == null) {
                List<Text> lines = new ArrayList<>(3);
                lines.add(Text.literal(this.name));
                lines.add(Text.literal("§8" + this.id));
                if (!this.hasItem) lines.add(Text.literal("§7Block ohne Item: hier nicht wählbar"));
                this.tooltip = lines;
            }
            return this.tooltip;
        }
    }

    private static List<Entry> entries;
    private static Map<String, Entry> byId;
    private static String language;

    private Catalog() {
    }

    static List<Entry> entries() {
        String now = MinecraftClient.getInstance().getLanguageManager().getLanguage();
        if (entries == null || !now.equals(language)) {
            build();
            language = now;
        }
        return entries;
    }

    static Entry byId(String id) {
        entries();
        return byId.get(id);
    }

    private static void build() {
        List<Entry> list = new ArrayList<>(2800);
        Map<String, Entry> map = new HashMap<>(4096);
        for (Item item : Registries.ITEM) {
            if (item == Items.AIR) continue;
            ItemStack stack = new ItemStack(item);
            String id = Registries.ITEM.getId(item).toString();
            add(list, map, new Entry(stack, id, stack.getName().getString(), item instanceof BlockItem, true, list.size()));
        }
        // Blöcke mit Item sind oben schon dabei. Hier nur die ohne eigenes Item.
        for (Block block : Registries.BLOCK) {
            if (block.asItem() != Items.AIR || block.getDefaultState().isAir()) continue;
            String id = Registries.BLOCK.getId(block).toString();
            add(list, map, new Entry(new ItemStack(placeholder(id)), id, block.getName().getString(), true, false,
                    list.size()));
        }
        entries = Collections.unmodifiableList(list);
        byId = map;
    }

    private static void add(List<Entry> list, Map<String, Entry> map, Entry e) {
        if (map.putIfAbsent(e.id, e) == null) list.add(e);
    }

    private static Item placeholder(String id) {
        return switch (id) {
            case "minecraft:water" -> Items.WATER_BUCKET;
            case "minecraft:lava" -> Items.LAVA_BUCKET;
            case "minecraft:fire", "minecraft:soul_fire" -> Items.FLINT_AND_STEEL;
            default -> Items.BARRIER;
        };
    }
}
