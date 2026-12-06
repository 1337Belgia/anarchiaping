# Anarchia Ping - odtworzony kod zrodlowy (z jara 1.21.4)

Kod odzyskany z anarchiaping-1_21_4-pin-relay.jar (dekompilacja + nazwy Yarn 1.21.4).
To NIE jest gotowy projekt do budowania i NIE jest jeszcze przeniesiony na 26.2.

## Co dalej (najprosciej)
1. Zainstaluj Claude Code (albo inne AI z dostepem do plikow) na swoim komputerze.
2. Wygeneruj pusty projekt Fabric dla Minecraft 26.2 na https://fabricmc.net/develop
3. Skopiuj do niego folder src/ z tego ZIP-a (java + resources).
4. Daj AI polecenie:
   "To mod Fabric napisany pod Minecraft 1.21.4 (nazwy Yarn). Przenies go na Minecraft 26.2,
    niczego nie zmieniajac w dzialaniu. Buduj (./gradlew build) i poprawiaj bledy, az sie zbuduje.
    Zaktualizuj tez fabric.mod.json (minecraft ~26.2, java, fabricloader)."
5. Gotowy jar bedzie w build/libs/.

## Gdzie beda zmiany
Pliki dotykajace API Minecrafta/Fabrica sa wypisane w mc-files.txt.
Pakiety proto/, core/ (w wiekszosci) i net/ to zwykla logika Javy - powinny przejsc prawie bez zmian.
Najwiecej pracy: gui/, hud/, compat/ (rysowanie, HUD, tekstury, kamera, klawisze).
