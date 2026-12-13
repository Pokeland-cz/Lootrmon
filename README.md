# Lootrmon – Pokeland fork

**English** · [Česky](#česky)

This is the [Pokeland](https://github.com/Pokeland-cz) fork of
[LootrMinecraft/Lootrmon](https://github.com/LootrMinecraft/Lootrmon), a small add-on that makes
[Lootr](https://modrinth.com/mod/lootr) work with Cobblemon's gilded chests. Every player gets their own
loot from a gilded chest in a structure, instead of the first player emptying it for everyone.

The fork is based on upstream release **0.0.0.3** (commit `d359363`, 20 February 2026). It is
**Fabric only** and is built against the versions the Pokeland server runs.

## Changes from upstream 0.0.0.3

### Built against Cobblemon 1.8.4

Upstream 0.0.0.3 is built against Cobblemon 1.7.1. This fork is built against:

| Dependency | Version |
|---|---|
| Minecraft | 1.21.1 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.116.19+1.21.1 |
| Cobblemon | 1.8.4+1.21.1 |
| Lootr | 1.21.1-1.11.38.127 |
| Fabric Language Kotlin | 1.14.4+kotlin.2.5.0 |

No code changes were needed for Cobblemon 1.8.4. `fabric.mod.json` now requires Cobblemon ≥ 1.8.4 and
Lootr ≥ 1.21.1-1.11.38.127.

### The open animation no longer loops

**Problem** ([upstream issue #3](https://github.com/LootrMinecraft/Lootrmon/issues/3)): while a player has the
chest open, Minecraft re-sends the "chest is open" block event every few ticks. Upstream treated every repeated
"open" event as a close, so the lid kept opening and closing until the player closed the inventory.

**Fix:** `GildedLootChestBlockEntity.triggerEvent` changes the pose only when the chest actually goes from
closed to open or from open to closed. Cobblemon's own gilded chest does the same.

### Behaviour fixes

The converted chest now behaves like Lootr's own containers and like Cobblemon's gilded chest:

- Other mods can no longer insert items into it through the Fabric Transfer API. Those items used to vanish
  when the chunk unloaded.
- It follows Lootr's `blast_immune` and `blast_resistant` settings.
- Breaking it drops a `cobblemon:gilded_chest`. It is mined faster with an axe and breaking it angers
  piglins.
- Lootr's refresh and decay particles show on it, and opening it grants Lootr's chest advancement.
- It rotates and mirrors with structures (structure blocks, WorldEdit, `/place`).
- It uses the gilded chest sounds instead of the wooden chest sounds.

### NeoForge removed

The `neoforge` module and every reference to it were removed from the build.

### Build changes

- `settings.gradle` now lists the Forge Maven repository. Architectury Loom needs it, and without it the build
  fails on a machine that doesn't already have those plugins cached.
- Publishing to CurseForge and Modrinth was removed. It pointed at the upstream projects.
- The build no longer calls git, so it also works from a source archive without a repository.
- Unused build configuration was removed (MixinExtras, the empty access widener, the `oxipng` task).

## How it works

- Gilded chests in all colours (`cobblemon:gilded_chest` and the green, blue, white, yellow, pink and black
  variants) that still have a loot table are converted to `lootrmon:gilded_chest`, a Lootr container.
- All colours become the standard gold chest.
- Gimmighoul chests (`cobblemon:gimmighoul_chest`) are **not** converted, so mimics keep working.
- A chest the player has already opened shows a different texture for that player.
- A chest that was opened before the mod was installed has no loot table any more, so it isn't converted.

## Installation

The mod adds a new block, so it has to be installed on **both the server and every client**. A player without
it can't join.

Requires Fabric API, Fabric Language Kotlin, Cobblemon and Lootr in the versions above or newer.

## Building

```sh
sh ./gradlew :fabric:build
```

Use `sh` because `gradlew` isn't marked executable in the repository. The jar is written to
`fabric/build/libs/lootrmon-fabric-1.21.1-<version>.jar`. Use the file without `-dev-shadow` or `-sources` in
its name.

`runServer` and `runClient` do not work, so the mod has to be tested on a real server and client:

- Lootr publishes no Fabric jar that this version of Architectury Loom (1.7) accepts. Its Maven only has a
  `-dev` jar, and Loom rejects the Modrinth release because it was built with a newer Loom.
- Cobblemon 1.8.4 crashes on startup in the development environment, because its Kotlin metadata is not
  remapped there.

## License

Code: MIT, see [LICENSE](LICENSE). Lootr assets: All Rights Reserved, see
[LICENSE_ASSETS.txt](LICENSE_ASSETS.txt).

---

## Česky

Tohle je fork módu [LootrMinecraft/Lootrmon](https://github.com/LootrMinecraft/Lootrmon) pro
[Pokeland](https://github.com/Pokeland-cz). Lootrmon je malý doplněk, který propojuje
[Lootr](https://modrinth.com/mod/lootr) s gilded chestami z Cobblemonu. Každý hráč dostane z gilded chesty ve
struktuře vlastní loot a první hráč ji nevybere za všechny.

Fork vychází z upstream verze **0.0.0.3** (commit `d359363`, 20. února 2026). Je **jen pro Fabric** a je
postavený proti verzím, které používá server Pokeland.

## Změny oproti upstream 0.0.0.3

### Postaveno proti Cobblemonu 1.8.4

Upstream 0.0.0.3 je postavený proti Cobblemonu 1.7.1. Tento fork je postavený proti:

| Závislost | Verze |
|---|---|
| Minecraft | 1.21.1 |
| Fabric Loader | 0.20.1 |
| Fabric API | 0.116.19+1.21.1 |
| Cobblemon | 1.8.4+1.21.1 |
| Lootr | 1.21.1-1.11.38.127 |
| Fabric Language Kotlin | 1.14.4+kotlin.2.5.0 |

Kód kvůli Cobblemonu 1.8.4 upravovat nebylo potřeba. `fabric.mod.json` teď vyžaduje Cobblemon ≥ 1.8.4 a
Lootr ≥ 1.21.1-1.11.38.127.

### Animace otevírání se už neopakuje

**Problém** ([upstream issue #3](https://github.com/LootrMinecraft/Lootrmon/issues/3)): dokud má hráč truhlu
otevřenou, Minecraft každých pár ticků znovu posílá block event „truhla je otevřená“. Upstream bral každý
opakovaný event „otevřeno“ jako zavření, takže se víko otevíralo a zavíralo pořád dokola, dokud hráč inventář
nezavřel.

**Oprava:** `GildedLootChestBlockEntity.triggerEvent` mění pózu jen tehdy, když se truhla opravdu otevře nebo
zavře. Vlastní gilded chesta Cobblemonu to dělá stejně.

### Opravy chování

Převedená truhla se teď chová jako vlastní kontejnery Lootru a jako gilded chesta z Cobblemonu:

- Jiné módy do ní už nemůžou vkládat předměty přes Fabric Transfer API. Takové předměty dřív zmizely, když se
  chunk odnačetl.
- Řídí se nastavením `blast_immune` a `blast_resistant` z Lootru.
- Po rozbití z ní vypadne `cobblemon:gilded_chest`. Sekerou se těží rychleji a její rozbití rozzlobí pigliny.
- Zobrazují se na ní částice Lootru pro refresh a decay a za její otevření hráč dostane advancement Lootru
  za truhlu.
- Otáčí a zrcadlí se spolu se strukturou (structure blocky, WorldEdit, `/place`).
- Má zvuky gilded chesty místo zvuků dřevěné truhly.

### Odebrán NeoForge

Modul `neoforge` a všechny odkazy na něj jsou z buildu odstraněné.

### Změny buildu

- V `settings.gradle` je teď Maven repozitář Forge. Potřebuje ho Architectury Loom a bez něj build selže na
  počítači, který tyto pluginy nemá v cache.
- Publikování na CurseForge a Modrinth je odstraněné. Mířilo na projekty upstreamu.
- Build už nevolá git, takže funguje i ze staženého archivu bez repozitáře.
- Nepoužívaná konfigurace buildu je pryč (MixinExtras, prázdný access widener, úloha `oxipng`).

## Jak to funguje

- Gilded chesty všech barev (`cobblemon:gilded_chest` a zelená, modrá, bílá, žlutá, růžová a černá varianta),
  které ještě mají loot table, se převedou na `lootrmon:gilded_chest`, což je Lootr kontejner.
- Všechny barvy se změní na základní zlatou truhlu.
- Truhly Gimmighoula (`cobblemon:gimmighoul_chest`) se **nepřevádějí**, takže mimicy fungují dál.
- Truhla, kterou už hráč otevřel, má pro něj jinou texturu.
- Truhla otevřená ještě před instalací módu už loot table nemá, takže se nepřevede.

## Instalace

Mód přidává nový blok, proto musí být **na serveru i u všech hráčů**. Hráč bez něj se nepřipojí.

Potřebuje Fabric API, Fabric Language Kotlin, Cobblemon a Lootr ve verzích výše nebo novějších.

## Sestavení

```sh
sh ./gradlew :fabric:build
```

`sh` je potřeba, protože `gradlew` nemá v repozitáři nastavený spustitelný bit. Jar najdete v
`fabric/build/libs/lootrmon-fabric-1.21.1-<verze>.jar`. Použijte soubor, který nemá v názvu `-dev-shadow` ani
`-sources`.

`runServer` a `runClient` nefungují, mód je proto potřeba zkoušet na skutečném serveru a klientu:

- Lootr nevydává jar pro Fabric, který by tahle verze Architectury Loomu (1.7) přijala. Na jeho Mavenu je jen
  `-dev` jar a vydání z Modrinthu Loom odmítne, protože je sestavené novějším Loomem.
- Cobblemon 1.8.4 ve vývojovém prostředí spadne při startu, protože se v něm nepřemapují jeho Kotlin metadata.

## Licence

Kód: MIT, viz [LICENSE](LICENSE). Assety Lootru: All Rights Reserved, viz
[LICENSE_ASSETS.txt](LICENSE_ASSETS.txt).
