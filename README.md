# Zyk1or's Essential Tweaks

Client-Mod für Fabric 1.21.11 (benötigt Fabric API). Menü: **rechte Shift-Taste**.

## Bauen
GitHub: Dateien hochladen, Tab **Actions**, fertige Jar unter **Artifacts**.
Lokal: JDK 21 + Gradle 9.2.1, dann `gradle build` (Jar liegt in `build/libs/`).

## Module
Auktion, Giveaway, Geld-Tracker, Statistik, Effects, Totem Pop, Totem-Wächter, Todespunkt, Rüstungs-HUD,
Clean Hit, Info-HUD, Trank-Timer, Spielzeit, Tempo & Elytra, Fadenkreuz, Hand-Item, Dropped Items, Drop Protection,
Inventar, Item-Zähler, Haltbarkeit, Chat-Ping, Schnellbefehle, GUI-Design (21 Designs, neu: Frostblüte), Fonts (17).

## Neu in 2.4.0
- Frostblüte-Menü: Kategorien links, Modul-Kristalle, Knospe = aus, Blüte = an.
  Wird beim ersten Start einmal aktiviert; unter Einstellungen kann man wieder ein anderes Design wählen.
- Item-/Block-Auswahl mit Suche (Name oder ID, mehrere Wörter), Reiter Alle/Items/Blöcke/Inventar/Gewählt.
- Farbfenster mit Farbfläche, Farbton, Alpha, RGB und HEX für Effekte und Fadenkreuz.
- Auktions- und Giveaway-Item bleiben auch nach einem Neustart erhalten.

## Zugriff einschränken
In `src/main/resources/zyk1or_allowed.txt` Namen eintragen. Leer = jeder darf die Mod nutzen.

## Schriften
Siehe `licenses/`: Die Schriften stehen unter OFL bzw. Apache 2.0.
