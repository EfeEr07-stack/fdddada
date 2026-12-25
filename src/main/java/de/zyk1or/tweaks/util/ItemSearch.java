package de.zyk1or.tweaks.util;

import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Schnelle Namenssuche. Keine regulären Ausdrücke, Sonderzeichen sind also harmlos. */
public final class ItemSearch {
    private ItemSearch() {
    }

    /** Suchschlüssel eines Eintrags. Einmal beim Aufbau berechnen, nicht bei jeder Suche. */
    public static String key(String name, String id) {
        return normalize(name) + '\n' + normalize(id);
    }

    public static String normalize(String s) {
        return s == null ? "" : s.toLowerCase(Locale.ROOT).trim();
    }

    /**
     * Füllt out mit den Treffern. Jedes Wort der Anfrage muss im Namen oder in der ID vorkommen.
     * Reihenfolge: exakter Name/ID, dann Anfang des Namens/der ID, dann der Rest; darin Original-Reihenfolge.
     */
    public static <T> void filter(List<T> source, Function<T, String> keyOf, String query, List<T> out) {
        out.clear();
        String q = normalize(query);
        if (q.isEmpty()) {
            out.addAll(source);
            return;
        }
        String[] words = q.split("\\s+");
        String underscored = String.join("_", words);
        String spaced = String.join(" ", words);
        int exact = 0;
        int prefix = 0;
        for (int i = 0; i < source.size(); i++) {
            T item = source.get(i);
            String key = keyOf.apply(item);
            if (!containsAll(key, words)) continue;
            int rank = rank(key, spaced, underscored);
            if (rank == 0) {
                out.add(exact++, item);
                prefix++;
            } else if (rank == 1) {
                out.add(prefix++, item);
            } else {
                out.add(item);
            }
        }
    }

    private static boolean containsAll(String key, String[] words) {
        for (String w : words) {
            if (!key.contains(w)) return false;
        }
        return true;
    }

    private static int rank(String key, String spaced, String underscored) {
        int cut = key.indexOf('\n');
        String name = key.substring(0, cut);
        String id = key.substring(cut + 1);
        String path = id.substring(id.indexOf(':') + 1);
        if (name.equals(spaced) || path.equals(underscored) || id.equals(underscored)) return 0;
        return name.startsWith(spaced) || path.startsWith(underscored) ? 1 : 2;
    }
}
