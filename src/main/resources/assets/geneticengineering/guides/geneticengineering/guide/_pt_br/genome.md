---
navigation:
  title: Genoma e sobrecarga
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

# Genoma e sobrecarga

Segure o botão direito com uma <ItemLink id="ampoule" /> para injetar. Aperte <KeyBind id="key.geneticengineering.genome" /> para ver o seu genoma. A barra fina no canto esquerdo da tela mostra a carga.

- Cada proteína ocupa um slot e soma a carga dela. Você começa com **3 slots** e **100 de capacidade**.
- Injetar a mesma proteína de novo renova o tempo e pode deixá-la [mais forte](genome.md#doses-mais-fortes).
- Ao morrer, você perde as proteínas temporárias. Expansores de Genoma e [enxertos](promoters.md) ficam.

## Doses mais fortes

Duas ampolas do **mesmo nível** fazem o próximo: injete a I duas vezes e você tem a II, depois injete uma II e você tem a III. O tempo também recomeça. Até onde dá para ir depende dos seus Expansores de Genoma:

| Expansores de Genoma usados | Nível máximo repetindo |
|---|---|
| 0 ou 1 | I |
| 2 ou 3 | II |
| 4 a 6 | III |

- Só com ampolas de nível I você nunca chega ao III. Precisa de pelo menos uma de nível II, feita com [aminoácidos melhores](aminos.md).
- Cada nível soma 50% aos bônus **e** 50% à carga. Você economiza slots, não capacidade.
- Para renovar o tempo sem subir de nível, **agache** ao injetar.
- Uma ampola que já é II ou III sempre age no nível dela.
- Um enxerto só sobe com outra ampola enxertada do mesmo nível.

O que cada nível faz está em [Proteínas](proteins.md).

## Rejeição

Você pode passar da capacidade, mas o corpo reage:

| Carga | O que acontece |
|---|---|
| até 100% | nada |
| até 125% | fome |
| até 150% | fome, fraqueza e náusea |
| acima de 150% | tudo isso, e você perde vida |

## Expansores de Genoma

Cada um dá, para sempre, mais 1 slot e mais 50 de capacidade, até 9 slots e 400. Use em ordem, do I ao VI.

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

## Recomeçar

- O <ItemLink id="stabilizer" /> remove todas as proteínas temporárias.
- A <ItemLink id="genome_purge" /> remove tudo, inclusive enxertos. Só os Expansores de Genoma ficam.

<Row>
  <RecipeFor id="stabilizer" />
  <RecipeFor id="genome_purge" />
</Row>
