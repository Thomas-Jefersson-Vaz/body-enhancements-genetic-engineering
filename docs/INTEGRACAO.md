# Integração

Nenhum outro mod é obrigatório. Todo item externo entra como opcional nas tags.

| Mods | O que funciona |
|---|---|
| AE2, Refined Storage, Modern Dynamics, LaserIO, XNet, Pipez | Itens entram pelos slots de entrada e saem só pelos de saída, por qualquer lado ou só pelos que você escolher |
| Powah, Ender IO, Oritech, Energized Power e outros com FE | Energia por qualquer lado |
| JEI | Três categorias de receita; proteínas cuja fonte não existe ficam ocultas |
| GuideME | Livro do mod dentro do jogo; você ganha um ao fazer o primeiro Extrator. Segurar a tecla do GuideME sobre um item do mod abre a página dele |
| Jade | Mostra energia e itens das máquinas pelo suporte genérico dele |
| Mystical Agriculture e Agradditions | Essências são a principal fonte orgânica, de 1 a 32 por item |
| AllTheModium e AllTheTweaks | Tiers 4 a 6, Piglich Heart, Dragon Soul e ATM Star Shard |
| Oritech, Powah, AE2, Refined Storage, Ender IO e Endergy | Silício, cristais e ligas como fonte, sobretudo condutiva; Fluix também dá a Fluixina |
| Twilight Forest, Undergarden, Aether II, Ice and Fire, Bumblezone | Materiais das dimensões entram como fonte |
| Occultism, Theurgy, Thaumaturge, Forbidden & Arcanus, Apotheosis, EvilCraft, Just Dire Things, Silent Gear | Metais, gemas e reagentes |
| Magnetismo | A Ferromagnetina respeita a marca `PreventRemoteMovement`, usada por máquinas de outros mods |

## Automação

O Sintetizador aceita **uma família por slot**, para os canos não entupirem a máquina. A Sequência fica dentro dela.
O botão de seta ao lado das saídas liga a **ejeção automática**: a máquina empurra o resultado para qualquer bloco vizinho que aceite, como baú, cano ou outra máquina. Vem desligado.

**AE2 com um bloco só:** encoste o Pattern Provider no Sintetizador, deixe a Sequência dentro, ligue a ejeção automática e crie o padrão pelo JEI. O provider entrega os aminoácidos e recebe a ampola de volta, sem Import Bus.
O nível vem dos aminoácidos do padrão, então o resultado é previsível. O JEI tem uma receita para cada nível.
Use uma máquina por proteína.

## Lados da máquina

O botão do cubo abre as seis faces da máquina. Clique esquerdo passa para a próxima função e clique direito volta. Toda face começa em "tudo liberado".

| Função | O que passa |
|---|---|
| Tudo liberado | Ingredientes e molde ou Sequência entram, resultado sai, energia entra; a matriz só entra por uma face extra |
| Entrada de itens | Só os ingredientes entram |
| Saída de itens | Só o resultado sai |
| Extra | Matriz e molde ou Sequência, entrando e saindo |
| Energia | Só FE |
| Desligado | Nada |

Esquerda e direita valem para quem olha a frente da máquina, e a configuração gira junto com ela. A ejeção automática só usa faces de saída ou com tudo liberado.

## Personalizar por datapack

Funciona também dentro do KubeJS. Nada disso exige recompilar.

**Nova proteína**, em `data/meupack/geneticengineering/protein/turbina.json`:

```json
{
  "tier": 3,
  "color": 16755200,
  "source": "meupack:fonte_turbina",
  "sequence": { "conductive": 32, "ender": 8 },
  "instability": 30,
  "seconds": 900,
  "attributes": [{ "attribute": "minecraft:movement_speed", "amount": 0.25, "multiply": true }],
  "effects": [{ "effect": "minecraft:haste", "amplifier": 1 }],
  "abilities": ["magnet"]
}
```

`source` é uma tag de item, em `data/meupack/tags/item/fonte_turbina.json`. O nome vem da chave `protein.meupack.turbina`.

Habilidades: `regeneration`, `teleport`, `no_fall`, `magnet`, `photosynthesis`, `sonar`, `hydrophobic`, `cleansing`, `fire_healing`, `water_healing`, `clear_sight`, `ignition`, `death_save`, `camouflage`, `experience`, `lifesteal`, `reflection`, `crop_growth`, `glide`, `immunity`, `void_return`, `harmony`.

**Nova fonte de aminoácido**, em `data/geneticengineering/data_maps/item/extraction.json`:

```json
{ "values": { "meumod:cristal": { "amino": "crystalline", "amount": 4 } } }
```

`level` é opcional e vai de 1 a 3: `{"amino": "structural", "amount": 8, "level": 3}`. Sem ele, o aminoácido é de nível I.

Nos atributos de uma proteína, `growth` é quanto o bônus cresce por nível: 0,5 se você não disser nada, 1 para dobrar no II e triplicar no III.

Se só quiser incluir um item em um rendimento que já existe, adicione-o à tag `geneticengineering:extract/<familia>_<rendimento>`.

As receitas de bancada são JSON vanilla, então o pack pode trocá-las à vontade.
