---
navigation:
  title: Genome and overload
  icon: chaperone_1
  position: 4
item_ids:
  - ampoule
  - stabilizer
  - genome_purge
  - chaperone_1
  - chaperone_2
  - chaperone_3
  - chaperone_4
  - chaperone_5
  - chaperone_6
---

# Genome and overload

Hold right click with an <ItemLink id="ampoule" /> to inject it. Press <KeyBind id="key.geneticengineering.genome" /> to see your genome. The thin bar on the left edge of the screen shows the load.

- Each protein takes one slot and adds its load. You start with **3 slots** and **100 capacity**.
- Injecting the same protein again renews its time and can make it [stronger](genome.md#stronger-doses).
- When you die, temporary proteins are lost. Genome Expanders and [grafts](promoters.md) stay.

## Stronger doses

Two ampoules of the **same level** make the next one: inject I twice and you have II, then inject a II and you have III. The time starts again too. How far you can go depends on your Genome Expanders:

| Genome Expanders used | Highest level by repeating |
|---|---|
| 0 or 1 | I |
| 2 or 3 | II |
| 4 to 6 | III |

- Level I ampoules alone never reach III. You need at least one ampoule of level II, made with [better amino acids](aminos.md).
- Each level adds 50% to the bonuses **and** 50% to the load. You save slots, not capacity.
- To renew the time without raising the level, **sneak** while injecting.
- An ampoule that is already II or III always works at its own level.
- A graft only goes up with another grafted ampoule of the same level.

What each level does is in [Proteins](proteins.md).

## Rejection

You can go over your capacity, but your body reacts:

| Load | What happens |
|---|---|
| up to 100% | nothing |
| up to 125% | hunger |
| up to 150% | hunger, weakness and nausea |
| above 150% | all of that, and you lose health |

## Genome Expanders

Each one permanently gives 1 more slot and 50 more capacity, up to 9 slots and 400. Use them in order, from I to VI.

<Row>
  <RecipeFor id="chaperone_1" />
  <RecipeFor id="chaperone_2" />
  <RecipeFor id="chaperone_3" />
</Row>
<Row>
  <RecipeFor id="chaperone_4" />
  <RecipeFor id="chaperone_5" />
  <RecipeFor id="chaperone_6" />
</Row>

## Starting over

- The <ItemLink id="stabilizer" /> removes all temporary proteins.
- The <ItemLink id="genome_purge" /> removes everything, grafts included. Only Genome Expanders stay.

<Row>
  <RecipeFor id="stabilizer" />
  <RecipeFor id="genome_purge" />
</Row>
