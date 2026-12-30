# Architecture

Base package: `com.mikrolabs.geneticengineering`.

| Package | Contents |
|---|---|
| `core` | Pure rules without Minecraft: families, promoters, formulas and De Novo. This is what the tests cover |
| `data` | Codecs, `Protein` (datapack registry), `ProteinData` (ampoule component), `Genome` (player data) and `Extraction` (data map) |
| `machine` | One block, one block entity and one menu for the three machines; `MachineKind` selects the rules |
| `item` | Items with their own behavior |
| `client` | Screens, HUD and keys |
| `compat.jei` | JEI plugin, loaded only when JEI is present |

`GenomeEvents` applies proteins on the server once per second. Genes with a promoter are re-evaluated every 5 ticks. `ProteinEvents` reacts to damage, death, experience, effects and the void.

The only mixin, `LivingEntityMixin`, exists for Glidin: the game only glides with a worn item and has no event for it.

## Decisions

- **Immutable genome:** every change creates a new object, so saving and syncing have no special cases.
- **Server side only:** the client just sends "key pressed". The exception is the push of Glidin, because the client moves the player. The blink is computed and validated on the server.
- **Transient attributes:** if the mod is removed, nothing stays stuck on the player.
- **Data in JSON:** proteins and extraction change without recompiling.

## Tools

| Command | Purpose |
|---|---|
| `python tools/gen_data.py` | Generates recipes, tags, proteins, models, translations and the book's protein page. **Edit the tables there, not the JSON files** |
| `python tools/gen_assets.py` | Generates textures and sounds (Pillow, numpy and ffmpeg) |
| `python tools/validate.py` | Checks references and simulates the progression |
| `python tools/pack_test.py` | Opens ATM11 and tests AE2, Pipez, Ender IO, JEI and the book (code in `src/packtest`, not in the published jar) |
| `gradlew test` | Formula tests |
| `test.bat` or `gradlew runGameTestServer` | Tests on a real server, in `gametest/GameTests.java` |
| `gradlew runClient` | Opens the game with the mod |
