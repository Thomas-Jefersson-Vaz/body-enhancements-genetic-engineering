# Changelog

## 0.1.1

### New

- In-game book, in English and Portuguese, when GuideME is installed: getting started, machines, amino acids, the 32 proteins, genome, promoters, De Novo and automation. You get one with your first Extractor, and can craft another with a book and a blank template
- 13 new proteins, 32 in total, with at least five in every tier:
  - Tier 3: Salamandrin heals you on fire or in lava, and Axolotin heals you in water
  - Tier 4: Telomerin saves you from death, Camouflin hides you from monsters, Fortunin gives luck and experience
  - Tier 5: Hemolysin heals you when you hit, Chitinase returns damage, Auxin speeds up crops, Glidin glides without an Elytra
  - Tier 6: Panacein heals and blocks harmful effects, Voidin brings you back from the void, Titanin makes you bigger and tougher, Harmonin makes the others lighter
- Amino acids have level I, II or III, set by the material: iron gives I, steel gives II, netherite gives III. JEI shows one recipe per level
- Two ampoules of the same level now make the next one: up to II with 2 Genome Expanders and up to III with 4. Sneak while injecting to only renew the time. The book shows what each level of each protein does
- Opsin and Ignase now have levels: Opsin II removes Blindness and Darkness, and III reveals nearby creatures; with Ignase II water no longer hurts, and at III your hits set targets on fire
- The ampoule tooltip and the genome screen show what the protein does at its level

### Changed

- The level of a protein now comes from the weakest amino acid used, not from the matrix. A level III protein needs materials such as netherite and dragon's breath. Each level also needs a better matrix
- Matrices and Genome Expanders from II on need amino acids of level II or III, and Matrix III uses netherite ingots
- Chaperones are now called Genome Expanders. The ones you already have keep working
- Vibranin weighs 100 (was 75). Unobtin weighs 130 (was 110) and no longer regenerates or clears effects: Panacein does that now
- Each protein level weighs 50% more instead of 25%, to match the bonuses. This also applies to level II and III proteins you already have
- Levitin: cuts fall damage by 50% at level I, 75% at II and 100% at III, instead of always removing it
- A weaker dose no longer lowers a strong protein, and an ampoule that would do nothing is not used up

### Fixed

- JEI: the requirements line said "Tier 1, Matrix 0+" for every metal. It now says only what you need, "No matrix" or "Matrix III+", and the FE cost

## 0.1.0

- Three machines: Extractor, Sequencer and Synthesizer
- Seven amino acid families, 19 catalogued proteins and De Novo proteins invented by the player
- Gene regulation with seven promoters, permanent grafts and overload rejection
- Six-tier progression, with alternative recipes when AllTheModium is not installed
- Integration with JEI, Common Tags, FE power and item automation

### New

- Redesigned screens for the three machines: progress now shows what each one does (tubes, gel and helix)
- Auto-eject for outputs, with a button on the screen; it closes the AE2 Pattern Provider loop without an Import Bus
- Side configuration: each machine face can be input, output, extra (matrix and template or Sequence), energy or off
- A stopped machine shows a warning, and the tooltip says why: power, matrix, template or Sequence, amino acids or a full output
- Hovering the chamber shows the percentage and the time left, and clicking it opens the recipes in JEI; the energy bar shows the cost of the operation
- Sides panel: the tooltip says which mode each click goes to, and "everything" and "off" have clear marks
- Genome screen: every row shows the effect or condition and the load, free slots are visible, and the bar explains rejection
- New colours for Sucrase, Lacrimin, Ferritin, Necrosin and Netherin, which were hard to tell apart

### Fixed

- JEI: the Sequence counted as a consumed ingredient, so AE2 and Refined Storage patterns asked for a new one per ampoule
- Extractor: the template slot, which it does not use, showed up on hover
- Genome: long De Novo protein names ran out of the panel and over the timer; they are now cut and shown in full on hover
- JEI: the Extractor showed 8x the real energy cost per item

### Verified

- Unit tests for the formulas
- References in every JSON file, translations and a simulated progression (`tools/validate.py`)
- Item IDs from other mods, checked against the public files of ATM-11 and of the mods themselves
- Build against NeoForge 26.1.2.126
- Nine tests on a real server: data, the three machines, stop reasons, automation, auto-eject, sides and genome
- AE2, Pipez, Ender IO and the JEI slots inside ATM11, by script (`tools/pack_test.py`)

- Client inside the full ATM11 1.0.0 pack, single player: the three machines, screens, HUD, JEI, configuration, 19 proteins, genome items, death and dimension change

### Pending

- Multiplayer
- Listening to the sounds: they play without errors, but nobody has judged volume and quality
- V key conflict with Iron Jetpacks in ATM11
- Balance tuning after real play
