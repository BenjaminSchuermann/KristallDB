# Kristallkammer

Android-App zum Katalogisieren einer persönlichen Kristall-, Edelstein- und Mineraliensammlung.

## Funktionen

- **Kategorien** mit Titelbild (Kamera, Galerie oder Foto eines eigenen Steins)
- **Steine mit beliebig vielen Fotos** – Hauptfoto festlegen, Reihenfolge ändern, Vollbild mit Wischen & Zoom
- **Details pro Stein:** Steinart, Form, Farbe, Reinheit, Transparenz, Qualität (Sterne), Mohs-Härte,
  Kristallsystem, Gewicht (g / Karat), Größe, Wert, Kaufpreis, Herkunft, Fundort, Land,
  Aufbewahrungsort, Favorit, freie Notizen
- **Steinlexikon** mit ~60 Mineralen: füllt Härte und Kristallsystem automatisch aus und zeigt einen Fakt
- **Inventarnummern** (#0001 …) zum Beschriften von Schachteln, durchsuchbar
- **Suche, Filter & Sortierung**, große/kleine Bildkacheln
- **Statistik:** Gesamtwert, wertvollste/schwerste Steine, Härte-Rekorde, Verteilungen
- **Sicherung/Wiederherstellung** als ZIP (Daten + Fotos), Anzeige der letzten Sicherung
- Währung CHF (Standard), EUR, USD
- Keine Berechtigungen nötig (Kamera-App und System-Fotoauswahl)

## Technik

Kotlin, Jetpack Compose (Material 3), Room, Navigation Compose, Coil. `minSdk 26` (Android 8), `targetSdk 35`.

## Bauen

Benötigt JDK 17 und das Android SDK (Plattform 35, Build-Tools 35.0.0).

```bash
echo "sdk.dir=/pfad/zum/android-sdk" > local.properties
./gradlew assembleRelease
# APK: app/build/outputs/apk/release/app-release.apk
```

Für eine signierte Release-APK wird `keystore/keystore.properties` erwartet (nicht im Repo):

```properties
storeFile=keystore/kristallkammer.jks
storePassword=…
keyAlias=kristallkammer
keyPassword=…
```

Ohne diese Datei wird eine unsignierte Release-APK gebaut.
