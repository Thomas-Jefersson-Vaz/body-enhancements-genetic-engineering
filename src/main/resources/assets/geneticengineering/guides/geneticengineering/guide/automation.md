---
navigation:
  title: Automation
  icon: minecraft:hopper
  position: 7
---

# Automation

Any pipe, cable or hopper works. Items go into the input slots, only results come out, and FE power enters from any side.

<GameScene zoom="4" background="transparent">
  <Block id="minecraft:chest" x="2" p:facing="north" />
  <Block id="extractor" x="1" p:facing="north" p:lit="true" />
  <Block id="minecraft:barrel" x="0" p:facing="up" />
  <Block id="minecraft:hopper" x="1" y="1" />
</GameScene>

## Auto-eject

The arrow button beside the outputs makes the machine push results into any block next to it: a chest, a pipe or another machine. It starts switched off.

## Choosing the sides

The cube button opens the six faces. Left click changes a face to the next mode, and right click goes back.

| Mode | What passes |
|---|---|
| Everything | ingredients, template or Sequence and power in, results out |
| Item input | only ingredients, in |
| Item output | only results, out |
| Extra | matrix, template and Sequence, in and out |
| Energy | only power |
| Off | nothing |

Left and right are as you see them from the front, and the setup turns with the machine. The matrix enters only through an Extra face.

## Applied Energistics 2

One Pattern Provider is enough:

1. Put it against the <ItemLink id="synthesizer" />.
2. Leave the Sequence inside and turn auto-eject on.
3. Make the processing pattern from the recipe in JEI.

The provider sends the amino acids and gets the ampoule back, with no Import Bus. Use one Synthesizer per protein.

JEI has one recipe per level. If the matrix is too weak for the amino acids inside, the machine stops instead of wasting them.

<OptionalSection modId="ae2">

<GameScene zoom="4" background="transparent">
  <Block id="ae2:pattern_provider" x="1" />
  <Block id="synthesizer" x="0" p:facing="north" p:lit="true" />
</GameScene>

</OptionalSection>
