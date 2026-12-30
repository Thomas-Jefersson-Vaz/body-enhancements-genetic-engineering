# Core features

What every version of the mod must keep doing, including ports to another Minecraft or loader version.
If an item here stops working, the version is not ready. Changing or removing one is a decision for the project owner, and it goes in the changelog.

**How to use it:** run the automatic checks, then go through every item marked *manual* in the game. Update "Last check" at the end.

| Check | Command | Covers |
|---|---|---|
| Unit tests | `gradlew test` | Formulas (`CoreTest`) |
| Game tests | `test.bat` or `gradlew runGameTestServer` | Real server, only this mod installed (`GameTests`) |
| Data | `python tools/validate.py` | References, translations and progression with and without ATM11 |
| Pack | `python tools/pack_test.py` | AE2, Pipez, Ender IO, the JEI slots and the book inside ATM11 (opens the game for a few minutes and restores the instance) |
| Manual | Single player world in the target pack | Screens, player effects and other mods |

## 1. Compatibility with other mods

Compatibility is a core feature, not an extra. No other mod is ever required, and the game must start without any of them.

### Machines and logistics

| # | Must keep working | Check |
|---|---|---|
| C1 | Items and power use the platform's standard capabilities, so any pipe or cable works without specific code | `automation_rules`, `synthesizer_with_power` |
| C2 | On an open face, pipes insert ingredients and the template or Sequence, and extract only results. They never steal ingredients | `automation_rules` |
| C3 | The Synthesizer takes one amino acid family per slot, so pipes cannot clog it | `automation_rules` |
| C4 | Each face can be everything, input, output, extra, energy or off. The setup is saved and turns with the machine | `side_modes` |
| C5 | An extra face takes and returns the matrix and the template or Sequence, and nothing else | `side_modes` for inserting; extracting is manual |
| C6 | When a face changes, connected pipes notice without being replaced | Manual: change a face with a pipe running |
| C7 | Auto-eject pushes only results, only through output or open faces, and starts off | `auto_eject` for results and starting off; faces are manual |
| C8 | Machines accept FE and never give it back | Accepting: `synthesizer_with_power`; giving back is manual |
| C9 | The same inputs and matrix always give the same result. No luck, or autocrafting breaks | `levels_follow_materials`, `deNovoIsDefinedByComposition` |
| C10 | The Sequence is never consumed by synthesis | `synthesizer_with_power` |

### Specific mods

| # | Must keep working | Check |
|---|---|---|
| M1 | **AE2:** a Pattern Provider touching the Synthesizer, with the Sequence inside and auto-eject on, completes the craft with no Import Bus | `pack_test.py` or Manual A |
| M2 | **Pipez:** item and energy pipes feed the machine and take the results | `pack_test.py` or Manual B |
| M3 | **Ender IO:** item and energy conduits do the same | `pack_test.py` or Manual B |
| M4 | **JEI:** three categories with the real FE cost; proteins with no source in the pack are hidden; each ampoule and Sequence is a separate entry; clicking the progress chamber opens the recipes | Manual C |
| M5 | **JEI and pattern encoders:** the Sequence is shown as a crafting station, not an ingredient. Otherwise AE2 and Refined Storage patterns ask for a new one per ampoule | `pack_test.py` for the slots; the transfer button is Manual C |
| M6 | **JEI:** the item list does not cover the open sides panel | Manual C |
| M7 | **Magnet mods:** Ferromagnetin ignores items marked `PreventRemoteMovement` | Manual: use a machine that sets the mark |
| M8 | **ATM11 materials:** external items are optional in the tags, and tiers 4 to 6 use AllTheModium when it is present | `validate.py`; that the IDs exist in the pack is manual |
| M9 | **No ATM11:** alternative recipes keep all six tiers reachable | `data_loads`, `validate.py` |
| M10 | **Datapacks and KubeJS:** proteins, extraction sources and recipes change without recompiling | Manual: load the example in [Integration](INTEGRATION.md) |

Refined Storage, Modern Dynamics, LaserIO and XNet are expected to work through C1 to C8, but nobody has tested them yet.

**Manual A, AE2**

1. Build a powered network with storage, a crafting CPU and a Pattern Provider touching the Synthesizer.
2. Put the Sucrase Sequence in the Synthesizer, give it power and turn auto-eject on.
3. Create the processing pattern from JEI: 12 organic and 6 conductive, giving 1 Ampoule of Sucrase I. The Sequence must not be in it.
4. Store 48 organic and 24 conductive, then request 4 ampoules.
5. **Pass:** 4 ampoules in the network, the machine empty and the Sequence still inside.

**Manual B, Pipez and Ender IO** (once with each)

1. Connect chest, pipe, Extractor, pipe and chest in a line, with an energy source on top.
2. Set the faces: input on the first chest's side, output on the other, energy on top and extra at the back.
3. Put 8 iron in the first chest. At the back, connect a chest with 1 matrix and 5 gold.
4. **Pass:** 8 structural amino acids in the last chest, the machine powered, the matrix installed and the 5 gold still in their chest.

**Manual C, JEI**

1. Open the uses of iron: the Extractor shows 250 FE per item.
2. Open the recipe for a Sucrase ampoule and create a pattern from it in the AE2 terminal: only amino acids are ingredients.
3. Open the sides panel with the JEI bookmark list visible: nothing overlaps.

## 2. Machines

| # | Must keep working | Check |
|---|---|---|
| F1 | The Extractor turns materials into seven amino acid families | `data_loads`, `extractor_without_power` |
| F2 | The Sequencer uses the material and a blank template and makes a reusable Sequence | `sequencer` |
| F3 | The Synthesizer uses a Sequence and amino acids and makes the ampoule | `synthesizer_with_power` |
| F4 | Up to tier 2, machines work without power, 4x slower. Above that they need FE | `extractor_without_power`; the rest is manual |
| F5 | A tier N matrix unlocks tier N+1. It also raises speed, power storage and items per operation | `tierOneNeedsNoMatrix`, `energyCurve`; speed and batch are manual |
| F6 | A machine never starts a job whose result does not fit, so nothing is lost | Manual: fill the outputs |
| F7 | Items, power, progress, auto-eject and sides survive a world reload | `side_modes` for sides and auto-eject; the rest is manual |
| F8 | Breaking a machine drops everything inside | Manual |
| F9 | The screen shows progress, power, auto-eject and sides, and shift-click sends each item to a valid slot | Manual |
| F10 | A stopped machine says why: missing power, matrix, template or Sequence, amino acids or output space. An empty machine only waits | `stop_reasons` for the reasons; the mark and the tooltip are manual |
| F11 | The material sets the level of the amino acid, and the weakest amino acid sets the level of the protein: netherite gives III, iron only I. A weak matrix waits instead of wasting good amino acids | `levels_follow_materials`, `higherLevelsNeedBetterMatrices`, `data_loads` |

## 3. Proteins and genome

| # | Must keep working | Check |
|---|---|---|
| G1 | The 32 catalogue proteins load, and each one's effects work | `data_loads` for loading; `pack_test.py` for the new ones of tiers 4 to 6 and part of tier 3; the rest is manual |
| G2 | Injecting adds a temporary protein. The same protein renews the time, and two doses of the same level make the next one, up to I, II or III with 0, 2 or 4 Genome Expanders; level I doses alone never reach III, and sneaking only renews. Every level changes something | `ampoules_stack`, `weakDosesNeverReachThree`; injecting with the item is manual |
| G3 | 3 slots and 100 capacity at the start; each Genome Expander, in order, gives +1 slot and +50 | Manual |
| G4 | Overload causes rejection in three stages, above 100%, 125% and 150% | `rejectionStages` for the limits; effects are manual |
| G5 | The seven promoters make a protein act only in their condition, for 40% less load | `promotersAndGraftsChangeLoad` for the load; conditions are manual |
| G6 | A graft is permanent, costs 25% more load and a temporary dose never replaces it | `promotersAndGraftsChangeLoad` for the load; the rest is manual |
| G7 | De Novo: two or more families make an invented protein, and the same mix always gives the same one | `deNovoIsDefinedByComposition`, `pointsAreClampedAndStellarAmplifies` |
| G8 | On death, grafts (configurable) and Genome Expanders stay, and temporary proteins go. Changing dimension loses nothing | Manual |
| G9 | The Stabilizer removes temporary proteins; the Purge removes everything except Genome Expanders | Manual |
| G10 | The genome is the same after saving and loading | `genome_round_trip` |
| G11 | The server decides everything, including the teleport. The client only reports the key press | Manual, in multiplayer |
| G12 | Removing the mod leaves no attribute stuck on the player | Manual |
| G13 | Telomerin and Voidin recharge by world time: dying or leaving the game does not reset the wait, and Telomerin does nothing during rejection. When it saves, the items stay with the player, even with a grave mod | `pack_test.py` for the second death and the items; leaving the game and rejection are manual |

## 4. Progression and presentation

| # | Must keep working | Check |
|---|---|---|
| P1 | Six tiers that can be completed in order, with and without ATM11 | `validate.py` |
| P2 | Every text exists in Portuguese and English | `validate.py` |
| P3 | Genome screen (N) with load, condition and effect of each protein, teleport (V), load bar, sounds and the config screen | Manual |
| P4 | Server config controls duration, energy, grafts on death, rejection, teleport range and machine sound | Manual |
| P5 | **Book (GuideME, optional):** the pages open without errors in both languages, with the numbers of the game, and the first Extractor gives a copy. Without GuideME the mod works the same | `pack_test.py` for the gift and the English pages, `validate.py` for both languages having the same items and links, game tests for GuideME being absent |

## 5. Saved worlds

Worlds and packs depend on these names. Changing one without a migration deletes items, genomes or settings.

- Mod id `geneticengineering` and every block, item, protein and tag id
- Item components `protein`, `sequence` and `level`, and the player attachments `genome` and `cooldowns` with their fields. The Genome Expander keeps the id `chaperone_N`
- Machine fields `items`, `battery`, `work`, `autoEject` and `sides`, and the slot order: 0 to 5 input, 6 matrix, 7 template or Sequence, 8 to 10 output
- The order of `Face` and `SideMode`: `sides` stores positions, so **new values only go at the end**
- The names of families, promoters, abilities and config keys
- The formats of the `geneticengineering/protein` registry and the `extraction` data map, which other packs write

## Last check

| Date | Version | Where | Result |
|---|---|---|---|
| 2026-12-30 | 0.1.0 | Server with only this mod | All automatic checks pass |
| 2026-12-30 | 0.1.0 | ATM11 1.0.0, single player | `pack_test.py`: all 9 checks pass. The AE2 pattern is built from the slots JEI gives to encoders, without clicking the transfer button |
| 2026-12-30 | 0.1.1 | Server with only this mod; ATM11 1.0.0, single player | All automatic checks pass, and all 31 in `pack_test.py`. The book was opened and looked at in both languages |
| | | **Not checked yet** | The JEI transfer button (M5), M6, M7, a pipe extracting from an extra face (C5), a machine breaking or reloading halfway (F7, F8), a full output (F6), removing the mod (G12), the KubeJS example (M10), multiplayer (G11) and how the sounds sound |
