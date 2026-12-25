package de.zyk1or.tweaks.gui;

import java.util.Set;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.item.ItemStack;

/** Wohin eine Auswahl aus dem {@link PickerScreen} geht. Für jedes Modul wiederverwendbar. */
interface Selection {
    /** true: beliebig viele Items an- und abwählen. false: genau eins. */
    boolean multiple();

    boolean accepts(Catalog.Entry entry);

    /** exact: auch Anzahl und Verzauberungen vergleichen (Items aus dem Inventar). */
    boolean isSelected(String id, ItemStack stack, boolean exact);

    void choose(String id, ItemStack stack);

    void reset();

    int count();

    /** Das gewählte Item bei Einzelauswahl, sonst leer. */
    ItemStack single();

    /** Gespeicherte IDs bei Mehrfachauswahl. */
    Iterable<String> ids();

    /** Liste von Item-IDs, z.B. geschützte Items. onAdd läuft nach jedem Hinzufügen. */
    static Selection list(Set<String> ids, Runnable onAdd) {
        return new Selection() {
            @Override
            public boolean multiple() {
                return true;
            }

            @Override
            public boolean accepts(Catalog.Entry entry) {
                return entry.hasItem;
            }

            @Override
            public boolean isSelected(String id, ItemStack stack, boolean exact) {
                return ids.contains(id);
            }

            @Override
            public void choose(String id, ItemStack stack) {
                if (!ids.remove(id)) {
                    ids.add(id);
                    onAdd.run();
                }
            }

            @Override
            public void reset() {
                ids.clear();
            }

            @Override
            public int count() {
                return ids.size();
            }

            @Override
            public ItemStack single() {
                return ItemStack.EMPTY;
            }

            @Override
            public Iterable<String> ids() {
                return ids;
            }
        };
    }

    /** Genau ein Item samt Anzahl und Eigenschaften, z.B. das Auktions-Item. */
    static Selection stack(Supplier<ItemStack> get, Consumer<ItemStack> set) {
        return new Selection() {
            @Override
            public boolean multiple() {
                return false;
            }

            @Override
            public boolean accepts(Catalog.Entry entry) {
                return entry.hasItem;
            }

            @Override
            public boolean isSelected(String id, ItemStack stack, boolean exact) {
                ItemStack now = get.get();
                if (now.isEmpty() || now.getItem() != stack.getItem()) return false;
                return !exact || now.getCount() == stack.getCount() && ItemStack.areItemsAndComponentsEqual(now, stack);
            }

            @Override
            public void choose(String id, ItemStack stack) {
                set.accept(stack.copy());
            }

            @Override
            public void reset() {
                set.accept(ItemStack.EMPTY);
            }

            @Override
            public int count() {
                return get.get().isEmpty() ? 0 : 1;
            }

            @Override
            public ItemStack single() {
                return get.get();
            }

            @Override
            public Iterable<String> ids() {
                return java.util.List.of();
            }
        };
    }
}
