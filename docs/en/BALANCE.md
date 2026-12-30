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

Matrix VI uses Unobtainium and raises potency and speed. In the endgame, Unobtainium armor remains the main defense; proteins complement it.

## Formulas

They live in `core/Balance.java` and `core/DeNovo.java`, with tests.

- **Time:** base x (1 - 0.14 x matrix). Base: Extractor 80 ticks, Sequencer 300, Synthesizer 200
- **Without power:** tiers 1 and 2 only, at 25% speed
- **Extractor batch:** 2^matrix items per operation, up to 64
- **Extractor cost:** 1/8 of the table value per item
- **Potency:** 1 + (matrix + 1 - tier) / 2, rounded down, maximum 3. It is fixed, never random, so autocrafting stays reliable
- **Potency bonus:** +50% to attributes per level, +25% load
- **Load:** instability x potency x 0.6 with a promoter x 1.25 with a graft

## Proteins

| Tier | Name | Source | Amino acids | Load | Duration | Effect |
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
| 3 | Levitin | `minecraft:shulker_shell` | 16 Ender, 16 Organic | 30 | 15 min | No fall damage, higher jumps and full-block steps. |
| 3 | Draconin | `minecraft:dragon_breath` | 24 Ender, 24 Volatile | 40 | 15 min | +6 damage and 20% faster attacks. |
| 3 | Fluixin | `ae2:fluix_crystal`, `minecraft:end_rod` | 16 Ender, 32 Conductive | 30 | 20 min | Longer reach: +3 for blocks, +1 for creatures. |
| 3 | Sonarin | `minecraft:echo_shard` | 16 Ender, 24 Crystalline | 25 | 20 min | Reveals monsters through walls and clears Darkness. |
| 4 | Modin | `#c:ingots/allthemodium` | 24 Stellar, 48 Structural, 32 Volatile | 60 | 20 min | +10 hearts, +6 armor and fire immunity. |
| 4 | Netherin | `minecraft:netherite_block` | 16 Stellar, 64 Structural | 50 | 20 min | +8 toughness and 50% knockback resistance. |
| 5 | Vibranin | `#c:ingots/vibranium` | 64 Stellar, 64 Conductive, 48 Ender | 75 | 20 min | Kinetic body: far higher speed, damage and mining, no fall damage. |
| 6 | Unobtin | `#c:ingots/unobtainium` | 64 Stellar, 64 Ender, 64 Crystalline, 64 Organic | 110 | 30 min | Creative flight, +20 hearts, +12 toughness and regeneration. |

## Extraction

| Family | Yield | Items and tags |
|---|---|---|
| Structural | 1 | `#c:ingots/iron`, `#c:ingots/tin`, `#c:ingots/zinc`, `#c:ingots/lead`, `#c:ingots/aluminum`, `#c:ingots/nickel`, `minecraft:bone`, `minecraft:flint` |
| Structural | 2 | `#c:ingots/steel`, `#c:ingots/bronze`, `#c:ingots/brass`, `#c:ingots/invar`, `#c:ingots/constantan`, `#c:ingots/osmium`, `#c:ingots/uranium`, `twilightforest:ironwood_ingot`, `undergarden:cloggrum_ingot`, `undergarden:froststeel_ingot`, `enderio:dark_steel_ingot`, `thaumaturge:ingot_thaumium` |
| Structural | 4 | `#c:ingots/titanium`, `#c:ingots/tungsten`, `#c:ingots/platinum`, `#c:ingots/iridium`, `#c:ingots/iesnium`, `twilightforest:knightmetal_ingot`, `aether_ii:gravitite_plate`, `oritech:adamant_ingot`, `oritech:biosteel_ingot`, `iceandfire:dragonbone`, `silentgear:crimson_iron_ingot` |
| Structural | 8 | `#c:ingots/netherite`, `oritech:duratium_ingot`, `forbidden_arcanus:stygian_steel_ingot`, `justdirethings:eclipsealloy_ingot` |
| Conductive | 1 | `#c:ingots/copper`, `#c:dusts/redstone`, `#c:ingots/silver`, `evilcraft:dark_gem` |
| Conductive | 2 | `#c:ingots/gold`, `#c:ingots/electrum`, `#c:ingots/signalum`, `ae2:silicon`, `powah:steel_energized`, `enderio:conductive_alloy_ingot`, `enderio:energetic_alloy_ingot`, `forbidden_arcanus:deorum_ingot`, `#c:silicon`, `enderio:redstone_alloy_ingot` |
| Conductive | 4 | `ae2:fluix_crystal`, `oritech:fluxite`, `oritech:energite_ingot`, `powah:crystal_niotic`, `enderio:vibrant_alloy_ingot`, `powah:uraninite`, `ae2:fluix_dust`, `enderio:vibrant_crystal`, `enderio_endergy:vivid_alloy_ingot` |
| Conductive | 8 | `powah:crystal_spirited`, `oritech:prometheum_ingot` |
| Conductive | 16 | `powah:crystal_nitro` |
| Organic | 1 | `#c:foods`, `#c:crops`, `#c:leathers`, `minecraft:rotten_flesh`, `minecraft:kelp`, `minecraft:bone_meal`, `minecraft:slime_ball`, `mysticalagriculture:inferium_essence` |
| Organic | 2 | `minecraft:honeycomb`, `minecraft:nautilus_shell`, `mysticalagriculture:prudentium_essence`, `occultism:datura`, `twilightforest:steeleaf_ingot` |
| Organic | 4 | `mysticalagriculture:tertium_essence`, `mysticalagriculture:nature_essence`, `the_bumblezone:royal_jelly_bottle`, `oritech:raw_biopolymer` |
| Organic | 8 | `mysticalagriculture:imperium_essence`, `twilightforest:naga_scale` |
| Organic | 16 | `mysticalagriculture:supremium_essence` |
| Organic | 32 | `mysticalagradditions:insanium_essence` |
| Crystalline | 1 | `#c:gems/lapis`, `#c:gems/quartz`, `#c:gems/amethyst`, `minecraft:prismarine_crystals`, `mysticalagriculture:prosperity_shard`, `#c:gems/salt` |
| Crystalline | 2 | `ae2:certus_quartz_crystal`, `#c:gems/ruby`, `#c:gems/sapphire`, `#c:gems/peridot`, `#c:gems/fluorite`, `#c:gems/cinnabar`, `aether_ii:zanite_gemstone`, `apotheosis:gem_dust`, `theurgy:mercury_crystal`, `ae2:charged_certus_quartz_crystal`, `ae2:certus_quartz_dust`, `enderio_endergy:crystalline_alloy_ingot` |
| Crystalline | 4 | `#c:gems/diamond`, `#c:gems/emerald`, `forbidden_arcanus:arcane_crystal`, `undergarden:utherium_crystal`, `occultism:spirit_attuned_gem` |
| Crystalline | 8 | `undergarden:regalium_crystal`, `justdirethings:celestigem` |
| Volatile | 1 | `#c:dusts/glowstone`, `minecraft:blaze_powder`, `minecraft:nether_wart`, `minecraft:magma_cream`, `minecraft:fire_charge`, `#c:dusts/sulfur`, `aether_ii:ambrosium_shard` |
| Volatile | 2 | `minecraft:blaze_rod`, `enderio:soularium_ingot`, `mysticalagriculture:nether_essence`, `mysticalagriculture:fire_essence`, `justdirethings:blazegold_ingot` |
| Volatile | 4 | `minecraft:ghast_tear`, `minecraft:breeze_rod`, `powah:crystal_blazing`, `twilightforest:fiery_ingot`, `minecraft:wither_rose` |
| Volatile | 16 | `iceandfire:fire_dragon_blood`, `iceandfire:ice_dragon_blood`, `iceandfire:lightning_dragon_blood`, `minecraft:wither_skeleton_skull` |
| Ender | 1 | `minecraft:chorus_fruit`, `minecraft:popped_chorus_fruit`, `#c:dusts/ender_pearl` |
| Ender | 2 | `minecraft:ender_pearl`, `enderio:pulsating_alloy_ingot`, `theurgy:mercury_shard`, `enderio:end_steel_ingot` |
| Ender | 4 | `minecraft:shulker_shell`, `minecraft:dragon_breath`, `minecraft:echo_shard`, `#c:ingots/enderium`, `enderio:ender_crystal`, `thaumaturge:ingot_void`, `enderio_endergy:melodic_alloy_ingot` |
| Ender | 16 | `allthetweaks:dragon_soul`, `minecraft:dragon_head` |
| Stellar | 1 | `#c:nuggets/allthemodium` |
| Stellar | 2 | `#c:nuggets/vibranium` |
| Stellar | 4 | `#c:nuggets/unobtainium`, `enderio_endergy:stellar_alloy_ingot` |
| Stellar | 8 | `minecraft:nether_star` |
| Stellar | 12 | `#c:ingots/allthemodium` |
| Stellar | 24 | `#c:ingots/vibranium` |
| Stellar | 48 | `#c:ingots/unobtainium` |
| Stellar | 64 | `allthetweaks:atm_star_shard`, `allthemodium:piglich_heart` |

## Configuration

`serverconfig/geneticengineering-server.toml`: duration, energy cost, keeping grafts on death, rejection, blink range and machine sound.
