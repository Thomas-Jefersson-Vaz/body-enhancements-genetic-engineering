---
navigation:
  title: Máquinas e matrizes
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

# Máquinas e matrizes

## Extrator

Quebra materiais em [aminoácidos](aminos.md). Ele tem seis slots de entrada, então aceita materiais diferentes ao mesmo tempo.

<RecipeFor id="extractor" />

## Sequenciador

Lê um material especial e grava a <ItemLink id="sequence" /> dele em um <ItemLink id="blank_template" />. O material e o molde são gastos, mas a Sequência serve para sempre. Cada proteína tem o seu material, listado em [Proteínas](proteins.md).

<Row>
  <RecipeFor id="sequencer" />
  <RecipeFor id="blank_template" />
</Row>

## Sintetizador

Segue uma Sequência e transforma aminoácidos em uma <ItemLink id="ampoule" />. A Sequência fica dentro dele. Com um molde vazio no lugar da Sequência, ele [inventa uma proteína](de_novo.md).

<RecipeFor id="synthesizer" />

## Tiers e matrizes

A Matriz de Dobramento tem um slot só dela em cada máquina. Cada matriz libera o tier seguinte e também deixa a máquina mais rápida e capaz de guardar mais energia.

| Tier | Matriz necessária | FE por operação |
|---|---|---|
| 1 | nenhuma | 2.000 |
| 2 | Matriz I | 8.000 |
| 3 | Matriz II | 32.000 |
| 4 | Matriz III | 128.000 |
| 5 | Matriz IV | 512.000 |
| 6 | Matriz V | 2.048.000 |

- O Extrator paga um oitavo disso por item, e cada matriz dobra quantos itens ele usa de uma vez.
- A partir do tier 3, as máquinas precisam de energia.
- O **nível** da proteína vem dos [aminoácidos](aminos.md), e cada nível acima do I conta como um tier a mais: uma proteína de tier 1 pede a Matriz I para o nível II e a Matriz II para o III. A Matriz VI faz tudo.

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

## A máquina parou

Procure o aviso na tela dela e passe o mouse na câmara: ela diz o que falta. Clicar na câmara abre as receitas no JEI.
