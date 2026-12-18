# 0tt3r Essentials (Fabric 1.21.11, Client-Mod)

Menü öffnen: **Rechte Shift-Taste** (in den Steuerungs-Einstellungen änderbar) oder `/otter`.

Enthalten: Design-Presets, Drop Protection, Item-Counter-HUD, Inventory Save (mit Export in die Zwischenablage).

## jar bauen
**Variante A, lokal:** JDK 21 installieren, im Projektordner `./gradlew build` (Windows: `gradlew.bat build`).
Die fertige Datei liegt dann in `build/libs/0tt3r-Essentials-1.0.0.jar`.

**Variante B, GitHub:** Ordner als neues Repository hochladen. Unter *Actions* läuft der Build automatisch,
die jar steht danach beim Lauf unter *Artifacts* ("0tt3r-Essentials") zum Download.

Die jar kommt in den `mods`-Ordner, zusammen mit Fabric Loader und Fabric API für 1.21.11.
