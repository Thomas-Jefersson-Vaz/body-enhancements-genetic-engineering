# Changelog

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
