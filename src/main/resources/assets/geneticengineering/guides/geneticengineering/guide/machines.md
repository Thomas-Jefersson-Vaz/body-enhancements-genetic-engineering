---
navigation:
  title: Machines and matrices
  icon: synthesizer
  position: 1
item_ids:
  - extractor
  - sequencer
  - synthesizer
  - blank_template
  - sequence
  - matrix_1
  - matrix_2
  - matrix_3
  - matrix_4
  - matrix_5
  - matrix_6
---

# Machines and matrices

## Extractor

Breaks materials into [amino acids](aminos.md). It has six input slots, so you can load different materials at once.

<RecipeFor id="extractor" />

## Sequencer

Reads one special material and writes its <ItemLink id="sequence" /> on a <ItemLink id="blank_template" />. Material and template are used up, but the Sequence can be used forever. Each protein has its own material, listed in [Proteins](proteins.md).

<Row>
  <RecipeFor id="sequencer" />
  <RecipeFor id="blank_template" />
</Row>

## Synthesizer

Follows a Sequence and turns amino acids into an <ItemLink id="ampoule" />. The Sequence stays inside. With a blank template instead of a Sequence, it [invents a protein](de_novo.md).

<RecipeFor id="synthesizer" />

## Tiers and matrices

Each machine has a slot for a Folding Matrix. Every matrix unlocks the next tier, and it also makes the machine faster and able to store more power.

| Tier | Matrix you need | FE per operation |
|---|---|---|
| 1 | none | 2,000 |
| 2 | Matrix I | 8,000 |
| 3 | Matrix II | 32,000 |
| 4 | Matrix III | 128,000 |
| 5 | Matrix IV | 512,000 |
| 6 | Matrix V | 2,048,000 |

- The Extractor pays one eighth of this per item, and each matrix doubles how many items it takes at once.
- From tier 3 on, machines need power.
- The **level** of a protein comes from its [amino acids](aminos.md), and each level above I works like one tier more: a tier 1 protein needs Matrix I for level II and Matrix II for level III. Matrix VI makes everything.

<Row>
  <RecipeFor id="matrix_1" />
  <RecipeFor id="matrix_2" />
  <RecipeFor id="matrix_3" />
</Row>
<Row>
  <RecipeFor id="matrix_4" />
  <RecipeFor id="matrix_5" />
  <RecipeFor id="matrix_6" />
</Row>

## The machine stopped

Look for the warning mark on its screen and hover the chamber: it says what is missing. Clicking the chamber opens the recipes in JEI.
