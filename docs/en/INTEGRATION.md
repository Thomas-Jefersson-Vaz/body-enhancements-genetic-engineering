# Integration

No other mod is required. Every external item is optional in the tags.

| Mods | What works |
|---|---|
| AE2, Refined Storage, Modern Dynamics, LaserIO, XNet, Pipez | Items enter through input slots and leave only through output slots, from any side or only the ones you choose |
| Powah, Ender IO, Oritech, Energized Power and other FE mods | Power from any side |
| JEI | Three recipe categories; proteins whose source does not exist stay hidden |
| GuideME | The mod's book inside the game; you get one with your first Extractor. Holding the GuideME key over one of the mod's items opens its page |
| Jade | Shows machine power and items through its generic support |
| Mystical Agriculture and Agradditions | Essences are the main organic source, from 1 to 32 per item |
| AllTheModium and AllTheTweaks | Tiers 4 to 6, Piglich Heart, Dragon Soul and ATM Star Shard |
| Oritech, Powah, AE2, Refined Storage, Ender IO and Endergy | Silicon, crystals and alloys as sources, mostly conductive; Fluix also gives Fluixin |
| Twilight Forest, Undergarden, Aether II, Ice and Fire, Bumblezone | Dimension materials work as sources |
| Occultism, Theurgy, Thaumaturge, Forbidden & Arcanus, Apotheosis, EvilCraft, Just Dire Things, Silent Gear | Metals, gems and reagents |
| Magnetism | Ferromagnetin respects the `PreventRemoteMovement` mark used by machines from other mods |

## Automation

The Synthesizer accepts **one family per slot**, so pipes cannot clog it. The Sequence stays inside.
The arrow button next to the outputs turns on **auto-eject**: the machine pushes its result into any neighbouring block that takes it, such as a chest, a pipe or another machine. It starts switched off.

**AE2 with a single block:** put the Pattern Provider against the Synthesizer, leave the Sequence inside, turn auto-eject on and create the pattern from JEI. The provider delivers the amino acids and gets the ampoule back, with no Import Bus.
The level comes from the amino acids in the pattern, so the result is predictable. JEI has one recipe per level.
Use one machine per protein.

## Machine sides

The cube button opens the six faces of the machine. Left click moves to the next function and right click goes back. Every face starts as "everything".

| Function | What passes |
|---|---|
| Everything | Ingredients and the template or Sequence go in, results come out, power goes in; the matrix only enters through an extra face |
| Item input | Only ingredients go in |
| Item output | Only results come out |
| Extra | Matrix and template or Sequence, in and out |
| Energy | Only FE |
| Off | Nothing |

Left and right are as seen by someone looking at the front of the machine, and the setup turns with it. Auto-eject only uses output faces and "everything" faces.

## Customizing with a datapack

This also works inside KubeJS. Nothing here requires recompiling.

**New protein**, in `data/mypack/geneticengineering/protein/turbine.json`:

```json
{
  "tier": 3,
  "color": 16755200,
  "source": "mypack:turbine_source",
  "sequence": { "conductive": 32, "ender": 8 },
  "instability": 30,
  "seconds": 900,
  "attributes": [{ "attribute": "minecraft:movement_speed", "amount": 0.25, "multiply": true }],
  "effects": [{ "effect": "minecraft:haste", "amplifier": 1 }],
  "abilities": ["magnet"]
}
```

`source` is an item tag, in `data/mypack/tags/item/turbine_source.json`. The name comes from the key `protein.mypack.turbine`.

Abilities: `regeneration`, `teleport`, `no_fall`, `magnet`, `photosynthesis`, `sonar`, `hydrophobic`, `cleansing`, `fire_healing`, `water_healing`, `clear_sight`, `ignition`, `death_save`, `camouflage`, `experience`, `lifesteal`, `reflection`, `crop_growth`, `glide`, `immunity`, `void_return`, `harmony`.

**New amino acid source**, in `data/geneticengineering/data_maps/item/extraction.json`:

```json
{ "values": { "mymod:crystal": { "amino": "crystalline", "amount": 4 } } }
```

`level` is optional and goes from 1 to 3: `{"amino": "structural", "amount": 8, "level": 3}`. Without it the amino acid is level I.

In the attributes of a protein, `growth` is how much the bonus grows per level: 0.5 unless you say otherwise, 1 to double at II and triple at III.

To add an item to a yield that already exists, add it to the tag `geneticengineering:extract/<family>_<yield>`.

Crafting recipes are vanilla JSON, so a pack can replace them freely.
