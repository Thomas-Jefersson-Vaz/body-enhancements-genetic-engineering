# Balance

## Curve

Progression follows the main ATM11 chapters.

| Tier | Moment in ATM11 | Matrix required | FE per operation |
|---|---|---|---|
| 1 | Chapter 1: first mines | none | 2,000 |
| 2 | Chapter 1: Nether | I | 8,000 |
| 3 | Chapter 1: End and Dragon | II | 32,000 |
| 4 | Chapter 2: Allthemodium | III | 128,000 |
| 5 | Chapter 2: The Other, Vibranium | IV | 512,000 |
| 6 | Chapter 2: The Beyond, Unobtainium | V | 2,048,000 |

Matrix VI uses Unobtainium and unlocks every level and raises speed. In the endgame, Unobtainium armor remains the main defense; proteins complement it.

## Formulas

They live in `core/Balance.java` and `core/DeNovo.java`, with tests.

- **Time:** base x (1 - 0.14 x matrix). Base: Extractor 80 ticks, Sequencer 300, Synthesizer 200
- **Without power:** tiers 1 and 2 only, at 25% speed
- **Extractor batch:** 2^matrix items per operation, up to 64
- **Extractor cost:** 1/8 of the table value per item
- **Level:** that of the weakest amino acid used. It is fixed, never random, so autocrafting stays reliable
- **Matrix for a level:** each level above I counts as one tier more, for the matrix and the energy. Matrix VI makes them all
- **Extractor:** needs the matrix of the higher of the family tier and the material level
- **Level bonus:** +50% to bonuses and +50% to load per level
- **Repeating ampoules:** two doses of the same level make the next one, up to I with 0 or 1 Genome Expanders, II with 2 or 3 and III with 4 to 6. With level I doses alone it never passes II
- **Load:** instability x (1 + 0.5 x (level - 1)) x 0.6 with a promoter x 1.25 with a graft
- **Harmonin:** takes 15%, 25% or 35% off the load of each other protein

## Proteins

| Tier | Name | Source | Amino acids | Load | Duration | Effect at level I |
|---|---|---|---|---|---|---|
| 1 | Ferritin | `minecraft:iron_block` | 16 Structural, 4 Organic | 20 | 20 min | Hardens the skin: +4 armor. |
| 1 | Sucrase | `minecraft:sugar` | 12 Organic, 6 Conductive | 15 | 20 min | Fast metabolism: +15% speed. |
| 1 | Keratin | `minecraft:amethyst_shard` | 8 Crystalline, 8 Structural | 20 | 20 min | Crystal claws: 25% faster mining. |
| 1 | Opsin | `minecraft:glow_ink_sac` | 8 Crystalline, 8 Conductive | 10 | 30 min | Enhanced retina: night vision. |
| 1 | Myoglobin | `minecraft:pufferfish`, `minecraft:turtle_scute` | 16 Organic, 4 Conductive | 15 | 20 min | Stores oxygen: water breathing and faster swimming. |
| 2 | Enderin | `minecraft:ender_pearl` | 12 Conductive, 8 Crystalline, 4 Volatile | 30 | 15 min | Press the express key (V) to blink to your crosshair. |
| 2 | Ignase | `minecraft:blaze_rod` | 12 Volatile, 8 Structural | 25 | 15 min | Immune to fire and lava, but water hurts. |
| 2 | Lacrimin | `minecraft:ghast_tear` | 24 Organic, 8 Volatile | 30 | 15 min | Constantly regenerates health. |
| 2 | Ferromagnetin | `minecraft:compass` | 16 Structural, 16 Conductive | 15 | 30 min | Pulls nearby items. Sneak to pause. |
| 2 | Photosynthase | `minecraft:glow_berries`, `mysticalagriculture:nature_essence` | 32 Organic, 8 Crystalline | 20 | 30 min | Sunlight feeds you. |
| 3 | Necrosin | `minecraft:wither_skeleton_skull` | 24 Volatile, 24 Structural | 35 | 15 min | +4 damage; clears Wither, Poison and Darkness. |
| 3 | Levitin | `minecraft:shulker_shell` | 16 Ender, 16 Organic | 30 | 15 min | Softer falls, higher jumps and full-block steps. |
| 3 | Draconin | `minecraft:dragon_breath` | 24 Ender, 24 Volatile | 40 | 15 min | +6 damage and 20% faster attacks. |
| 3 | Fluixin | `ae2:fluix_crystal`, `minecraft:end_rod` | 16 Ender, 32 Conductive | 30 | 20 min | Longer reach: +3 for blocks, +1 for creatures. |
| 3 | Sonarin | `minecraft:echo_shard` | 16 Ender, 24 Crystalline | 25 | 20 min | Reveals monsters through walls and clears Darkness. |
| 3 | Salamandrin | `minecraft:ancient_debris` | 32 Volatile, 16 Organic | 40 | 15 min | Immune to fire and lava, and heals you while you burn. Water hurts. |
| 3 | Axolotin | `minecraft:axolotl_bucket`, `minecraft:heart_of_the_sea` | 32 Organic, 16 Ender | 35 | 15 min | Breathe underwater, and heal while you are in it. |
| 4 | Modin | `#c:ingots/allthemodium` | 24 Stellar, 48 Structural, 32 Volatile | 60 | 20 min | +10 hearts, +6 armor and fire immunity. |
| 4 | Netherin | `minecraft:netherite_block` | 16 Stellar, 64 Structural | 50 | 20 min | +8 toughness and 50% knockback resistance. |
| 4 | Telomerin | `minecraft:totem_of_undying` | 16 Stellar, 64 Organic, 16 Volatile | 70 | 20 min | Saves you from death, then recharges for 15 minutes. Does not work during rejection. |
| 4 | Camouflin | `minecraft:sculk_catalyst` | 16 Stellar, 32 Ender, 32 Crystalline | 45 | 20 min | Monsters only notice you from half the distance. |
| 4 | Fortunin | `minecraft:emerald_block` | 16 Stellar, 48 Crystalline, 32 Conductive | 45 | 20 min | +1 luck and +25% experience from creatures and ores. |
| 5 | Vibranin | `#c:ingots/vibranium` | 64 Stellar, 64 Conductive, 48 Ender | 100 | 20 min | Kinetic body: far higher speed, damage and mining, no fall damage. |
| 5 | Hemolysin | `minecraft:nether_star` | 48 Stellar, 64 Organic, 48 Volatile | 80 | 20 min | Your hits heal you for 5% of the damage. |
| 5 | Chitinase | `minecraft:armadillo_scute` | 32 Stellar, 64 Structural, 32 Organic | 60 | 20 min | Returns 25% of melee damage to the attacker. |
| 5 | Auxin | `minecraft:sniffer_egg`, `mysticalagriculture:supremium_essence` | 32 Stellar, 64 Organic, 32 Crystalline | 50 | 30 min | Crops within 4 blocks grow about 4 times faster. |
| 5 | Glidin | `minecraft:elytra` | 48 Stellar, 64 Ender, 32 Structural | 65 | 20 min | Glides like an Elytra, without wearing one. |
| 6 | Unobtin | `#c:ingots/unobtainium` | 64 Stellar, 64 Ender, 64 Crystalline, 64 Organic | 130 | 30 min | Creative flight, +20 hearts and +12 toughness. |
| 6 | Panacein | `minecraft:enchanted_golden_apple` | 64 Stellar, 64 Organic, 64 Crystalline | 100 | 20 min | Heals 1 heart per second and blocks Poison, Wither and Darkness. |
| 6 | Voidin | `minecraft:end_crystal` | 64 Stellar, 64 Ender, 48 Conductive | 70 | 20 min | Fell into the void? Puts you back where you stood. Recharges for 10 minutes. |
| 6 | Titanin | `minecraft:heavy_core` | 64 Stellar, 64 Structural, 64 Organic | 90 | 20 min | 25% bigger, +10 hearts and longer reach. Sneak to return to normal size. |
| 6 | Harmonin | `minecraft:beacon` | 64 Stellar, 64 Crystalline, 64 Conductive, 32 Organic | 20 | 30 min | Your other proteins weigh 15% less. Does nothing with a promoter. |

What levels II and III do is in the book, on the Proteins page.

## Extraction

The material sets the level of the amino acid: 1 per item is level I, 2 to 7 is II and 8 or more is III. Stellar follows the metal: Allthemodium I, Vibranium II, Unobtainium III.

Without AllTheModium, `minecraft:beacon` gives 12 Stellar II and `minecraft:heavy_core` gives 16 Stellar III.

| Family | Level | Yield | Items and tags |
|---|---|---|---|
| Structural | I | 1 | `#c:ingots/iron`, `#c:ingots/tin`, `#c:ingots/zinc`, `#c:ingots/lead`, `#c:ingots/aluminum`, `#c:ingots/nickel`, `minecraft:bone`, `minecraft:flint` |
| Structural | II | 2 | `#c:ingots/steel`, `#c:ingots/bronze`, `#c:ingots/brass`, `#c:ingots/invar`, `#c:ingots/constantan`, `#c:ingots/osmium`, `#c:ingots/uranium`, `twilightforest:ironwood_ingot`, `undergarden:cloggrum_ingot`, `undergarden:froststeel_ingot`, `enderio:dark_steel_ingot`, `thaumaturge:ingot_thaumium` |
| Structural | II | 4 | `#c:ingots/titanium`, `#c:ingots/tungsten`, `#c:ingots/platinum`, `#c:ingots/iridium`, `#c:ingots/iesnium`, `twilightforest:knightmetal_ingot`, `aether_ii:gravitite_plate`, `oritech:adamant_ingot`, `oritech:biosteel_ingot`, `iceandfire:dragonbone`, `silentgear:crimson_iron_ingot` |
| Structural | III | 8 | `#c:ingots/netherite`, `oritech:duratium_ingot`, `forbidden_arcanus:stygian_steel_ingot`, `justdirethings:eclipsealloy_ingot` |
| Conductive | I | 1 | `#c:ingots/copper`, `#c:dusts/redstone`, `#c:ingots/silver`, `evilcraft:dark_gem` |
| Conductive | II | 2 | `#c:ingots/gold`, `#c:ingots/electrum`, `#c:ingots/signalum`, `ae2:silicon`, `#c:silicon`, `enderio:redstone_alloy_ingot`, `powah:steel_energized`, `enderio:conductive_alloy_ingot`, `enderio:energetic_alloy_ingot`, `forbidden_arcanus:deorum_ingot` |
| Conductive | II | 4 | `ae2:fluix_crystal`, `ae2:fluix_dust`, `enderio:vibrant_crystal`, `enderio_endergy:vivid_alloy_ingot`, `oritech:fluxite`, `oritech:energite_ingot`, `powah:crystal_niotic`, `enderio:vibrant_alloy_ingot`, `powah:uraninite` |
| Conductive | III | 8 | `minecraft:recovery_compass`, `powah:crystal_spirited`, `oritech:prometheum_ingot` |
| Conductive | III | 16 | `minecraft:conduit`, `powah:crystal_nitro` |
| Organic | I | 1 | `#c:foods`, `#c:crops`, `#c:leathers`, `minecraft:rotten_flesh`, `minecraft:kelp`, `minecraft:bone_meal`, `minecraft:slime_ball`, `mysticalagriculture:inferium_essence` |
| Organic | II | 2 | `minecraft:honeycomb`, `minecraft:nautilus_shell`, `mysticalagriculture:prudentium_essence`, `occultism:datura`, `twilightforest:steeleaf_ingot` |
| Organic | II | 4 | `mysticalagriculture:tertium_essence`, `mysticalagriculture:nature_essence`, `the_bumblezone:royal_jelly_bottle`, `oritech:raw_biopolymer`, `twilightforest:naga_scale` |
| Organic | III | 8 | `minecraft:sniffer_egg`, `mysticalagriculture:imperium_essence` |
| Organic | III | 16 | `minecraft:enchanted_golden_apple`, `mysticalagriculture:supremium_essence` |
| Organic | III | 32 | `mysticalagradditions:insanium_essence` |
| Crystalline | I | 1 | `#c:gems/lapis`, `#c:gems/quartz`, `#c:gems/amethyst`, `minecraft:prismarine_crystals`, `mysticalagriculture:prosperity_shard`, `#c:gems/salt` |
| Crystalline | II | 2 | `ae2:certus_quartz_crystal`, `ae2:charged_certus_quartz_crystal`, `ae2:certus_quartz_dust`, `enderio_endergy:crystalline_alloy_ingot`, `#c:gems/ruby`, `#c:gems/sapphire`, `#c:gems/peridot`, `#c:gems/fluorite`, `#c:gems/cinnabar`, `aether_ii:zanite_gemstone`, `apotheosis:gem_dust`, `theurgy:mercury_crystal` |
| Crystalline | II | 4 | `#c:gems/diamond`, `#c:gems/emerald`, `forbidden_arcanus:arcane_crystal`, `undergarden:utherium_crystal`, `occultism:spirit_attuned_gem` |
| Crystalline | III | 8 | `minecraft:end_crystal`, `undergarden:regalium_crystal`, `justdirethings:celestigem` |
| Volatile | I | 1 | `#c:dusts/glowstone`, `minecraft:blaze_powder`, `minecraft:nether_wart`, `minecraft:magma_cream`, `minecraft:fire_charge`, `#c:dusts/sulfur`, `aether_ii:ambrosium_shard` |
| Volatile | II | 2 | `minecraft:blaze_rod`, `enderio:soularium_ingot`, `mysticalagriculture:nether_essence`, `mysticalagriculture:fire_essence`, `justdirethings:blazegold_ingot` |
| Volatile | II | 4 | `minecraft:ghast_tear`, `minecraft:breeze_rod`, `powah:crystal_blazing`, `twilightforest:fiery_ingot`, `minecraft:wither_rose` |
| Volatile | III | 16 | `iceandfire:fire_dragon_blood`, `iceandfire:ice_dragon_blood`, `iceandfire:lightning_dragon_blood`, `minecraft:wither_skeleton_skull` |
| Ender | I | 1 | `minecraft:chorus_fruit`, `minecraft:popped_chorus_fruit`, `#c:dusts/ender_pearl` |
| Ender | II | 2 | `minecraft:ender_pearl`, `enderio:pulsating_alloy_ingot`, `enderio:end_steel_ingot`, `theurgy:mercury_shard` |
| Ender | II | 4 | `minecraft:shulker_shell`, `minecraft:echo_shard`, `#c:ingots/enderium`, `enderio:ender_crystal`, `enderio_endergy:melodic_alloy_ingot`, `thaumaturge:ingot_void` |
| Ender | III | 8 | `minecraft:dragon_breath` |
| Ender | III | 16 | `allthetweaks:dragon_soul`, `minecraft:dragon_head` |
| Stellar | I | 1 | `#c:nuggets/allthemodium` |
| Stellar | I | 8 | `minecraft:nether_star` |
| Stellar | I | 12 | `#c:ingots/allthemodium` |
| Stellar | II | 2 | `#c:nuggets/vibranium` |
| Stellar | II | 3 | `enderio_endergy:stellar_alloy_ingot` |
| Stellar | II | 24 | `#c:ingots/vibranium` |
| Stellar | II | 32 | `allthemodium:piglich_heart` |
| Stellar | III | 4 | `#c:nuggets/unobtainium` |
| Stellar | III | 48 | `#c:ingots/unobtainium` |
| Stellar | III | 64 | `allthetweaks:atm_star_shard` |

## Configuration

`serverconfig/geneticengineering-server.toml`: duration, energy cost, keeping grafts on death, rejection, blink range and machine sound.
