![Extractor, Sequencer and Synthesizer in a lab](images/01_lab.png)

**12 Organic + 6 Conductive amino acids = Sucrase: 15% faster for 20 minutes.**

Genetic Engineering turns ordinary materials into proteins that change your body. Extract amino acids from food, metals and gems, use them to build one of 32 proteins or invent your own, then inject it. Your genome has limited room, so you choose who you want to be.

It is the first mod in the **Body Enhancements** series. The balance follows All the Mods 11, from first iron to Unobtainium, and the mod also works without that pack.

## From iron ingot to ampoule

1. The **Extractor** turns materials into seven families of amino acids. Iron gives Structural, food gives Organic, copper gives Conductive.
2. The **Sequencer** reads one special item, such as an ender pearl, and writes its Sequence. You keep that Sequence forever.
3. The **Synthesizer** follows the Sequence and fills an ampoule.
4. Hold right click to inject it.

![The Extractor, Sequencer and Synthesizer while working](images/02_machines.png)

Tiers 1 and 2 run without power, only 4x slower, so you can start on your first day.

## The 32 proteins

| Tier | Proteins |
|---|---|
| 1 | Ferritin (armor), Sucrase (speed), Keratin (mining), Opsin (night vision), Myoglobin (water breathing) |
| 2 | Enderin (blink to your crosshair), Ignase (fire immunity, but water hurts), Lacrimin (regeneration), Ferromagnetin (item magnet), Photosynthase (sunlight feeds you) |
| 3 | Necrosin (damage), Levitin (high jumps, soft falls), Draconin (stronger, faster attacks), Fluixin (reach), Sonarin (monsters glow through walls), Salamandrin (heals you while you burn), Axolotin (heals you in water) |
| 4 | Modin (health, armor and fire immunity), Netherin (toughness and knockback resistance), Telomerin (saves you from death), Camouflin (monsters barely notice you), Fortunin (luck and experience) |
| 5 | Vibranin (speed, damage and mining), Hemolysin (your hits heal you), Chitinase (returns melee damage), Auxin (crops around you grow faster), Glidin (glide without an Elytra) |
| 6 | Unobtin (creative flight and 20 extra hearts), Panacein (heals and blocks harmful effects), Voidin (brings you back from the void), Titanin (up to 75% bigger, with more health and reach), Harmonin (your other proteins weigh less) |

## Better materials, stronger proteins

Every protein has three levels, and the material decides which one you get. Iron makes a level I amino acid, steel makes level II and netherite makes level III. The protein comes out at the level of its weakest amino acid, so a level III protein needs top materials in every slot, plus a better matrix. The recipes ask for harder materials, not for more of them.

## Fitting it all in one genome

![The genome screen with five proteins](images/03_genome.png)

You start with 3 slots and 100 capacity, and six Genome Expanders raise that to 9 slots and 400. Go over capacity and your body rejects the proteins: first hunger, then weakness and nausea, then damage.

Two ampoules of the same level make the next one, up to level III with enough Genome Expanders. Each level also weighs 50% more.

There are three ways to get more out of the space:

- A **Promoter** makes a protein work only under one condition, such as falling, fighting or low health. It then weighs 40% less.
- A **Graft Vector** makes a protein permanent, even after death, for 25% more load.
- A **blank template** lets you mix amino acids freely and invent a De Novo protein. The same mix always gives the same protein.

## Automation

Each face of a machine can take ingredients, give results, handle the matrix and template, take power, or stay closed. The setup turns with the machine.

![Choosing what each side does](images/04_sides.png)

With **Applied Energistics 2**, place a Pattern Provider against the Synthesizer, turn on auto-eject and request ampoules from the terminal. You do not need an Import Bus, and results never depend on luck, so patterns do not break.

![An AE2 network with the Synthesizer at the end](images/05_ae2.png)

![Four crafted ampoules in the terminal](images/06_ae2_terminal.png)

**Pipez** and **Ender IO** lines were tested with items and power. JEI shows every machine recipe with the matrix it needs and its energy cost.

![Pipez and Ender IO feeding Extractors](images/07_pipes.png)

## Other mods and modpacks

No other mod is required. Materials from AllTheModium, Mystical Agriculture, Powah, Oritech, AE2, Ender IO, Twilight Forest, The Undergarden, Aether II, Ice and Fire and Occultism work as amino acid sources when those mods are installed. Without AllTheModium, tiers 4 to 6 use alternative recipes.

Proteins, amino acid sources and recipes are data, so a pack can change them with a datapack or KubeJS. The server config covers duration, energy cost, rejection and keeping grafts on death. You may use the mod in any modpack.

## Requirements

- Minecraft **26.1.2** and **NeoForge 26.1.2.126** or newer
- On a server, install it on the server **and** on every client
- Optional but recommended: **JEI** for the recipes, and **GuideME** for the in-game book, which you get with your first Extractor

## Before you install

This is an early version, tested in single player inside ATM11 1.0.0. Multiplayer has not been tested yet, so back up your world first.

**N** opens the genome and **V** is the Enderin blink. In ATM11, V is also the Iron Jetpacks engine key, so change one of them in Controls.

The mod is in English and Brazilian Portuguese.

## FAQ

**Is this part of Mekanism: Genetic Engineering?**
No, they are unrelated. That addon collects DNA from mobs and reproduces their drops with Mekanism chemicals. This mod makes proteins from materials and changes the player, and it does not need Mekanism.

**What happens if I remove the mod?**
Its effects are temporary modifiers, so none should stay on your character. Its blocks and items are removed.

## Credits

By MikroLabs. The source code is on [GitHub](https://github.com/Thomas-Jefersson-Vaz/body-enhancements-genetic-engineering) under the MIT license; report problems in its Issues tab. Original textures and sounds. The code and assets were made with the help of an AI assistant (Claude). All screenshots were taken in the game.
