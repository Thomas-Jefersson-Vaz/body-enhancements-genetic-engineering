# Balanceamento

## Curva

A progressão segue os capítulos principais do ATM11.

| Tier | Momento no ATM11 | Matriz necessária | FE por operação |
|---|---|---|---|
| 1 | Capítulo 1: primeiras minas | nenhuma | 2.000 |
| 2 | Capítulo 1: Nether | I | 8.000 |
| 3 | Capítulo 1: End e Dragão | II | 32.000 |
| 4 | Capítulo 2: Allthemodium | III | 128.000 |
| 5 | Capítulo 2: The Other, Vibranium | IV | 512.000 |
| 6 | Capítulo 2: The Beyond, Unobtainium | V | 2.048.000 |

A Matriz VI usa Unobtainium e libera todos os níveis e aumenta a velocidade. No fim do jogo, a armadura de Unobtainium continua sendo a defesa principal; as proteínas entram como complemento.

## Fórmulas

Todas ficam em `core/Balance.java` e `core/DeNovo.java`, com testes.

- **Tempo:** base x (1 - 0,14 x matriz). Base: Extrator 80 ticks, Sequenciador 300, Sintetizador 200
- **Sem energia:** só tiers 1 e 2, a 25% da velocidade
- **Lote do Extrator:** 2^matriz itens por operação, até 64
- **Custo do Extrator:** 1/8 do valor da tabela por item
- **Nível:** o do aminoácido mais fraco usado. É fixo, sem sorte, para não quebrar autocraft
- **Matriz para o nível:** cada nível acima do I conta como um tier a mais, na matriz e na energia. A Matriz VI faz todos
- **Extrator:** pede a matriz do maior entre o tier da família e o nível do material
- **Bônus de nível:** +50% nos bônus e +50% na carga por nível
- **Repetir ampolas:** duas doses do mesmo nível fazem o próximo, até I com 0 ou 1 Expansor de Genoma, II com 2 ou 3 e III com 4 a 6. Só com doses I, nunca passa de II
- **Carga:** instabilidade x (1 + 0,5 x (nível - 1)) x 0,6 com promotor x 1,25 com enxerto
- **Harmonina:** tira 15%, 25% ou 35% da carga de cada uma das outras proteínas

## Proteínas

| Tier | Nome | Fonte | Aminoácidos | Carga | Duração | Efeito no nível I |
|---|---|---|---|---|---|---|
| 1 | Ferritina | `minecraft:iron_block` | 16 Estrutural, 4 Orgânico | 20 | 20 min | Endurece a pele: +4 de armadura. |
| 1 | Sucrase | `minecraft:sugar` | 12 Orgânico, 6 Condutivo | 15 | 20 min | Metabolismo rápido: +15% de velocidade. |
| 1 | Queratina | `minecraft:amethyst_shard` | 8 Cristalino, 8 Estrutural | 20 | 20 min | Unhas de cristal: mineração 25% mais rápida. |
| 1 | Opsina | `minecraft:glow_ink_sac` | 8 Cristalino, 8 Condutivo | 10 | 30 min | Retina reforçada: visão noturna. |
| 1 | Mioglobina | `minecraft:pufferfish`, `minecraft:turtle_scute` | 16 Orgânico, 4 Condutivo | 15 | 20 min | Guarda oxigênio: respira embaixo da água e nada mais rápido. |
| 2 | Enderina | `minecraft:ender_pearl` | 12 Condutivo, 8 Cristalino, 4 Volátil | 30 | 15 min | Pressione a tecla de expressão (V) para teleportar até a mira. |
| 2 | Ignase | `minecraft:blaze_rod` | 12 Volátil, 8 Estrutural | 25 | 15 min | Imune a fogo e lava, mas a água machuca. |
| 2 | Lacrimina | `minecraft:ghast_tear` | 24 Orgânico, 8 Volátil | 30 | 15 min | Regenera vida o tempo todo. |
| 2 | Ferromagnetina | `minecraft:compass` | 16 Estrutural, 16 Condutivo | 15 | 30 min | Atrai itens próximos. Agache para pausar. |
| 2 | Fotossintase | `minecraft:glow_berries`, `mysticalagriculture:nature_essence` | 32 Orgânico, 8 Cristalino | 20 | 30 min | A luz do sol alimenta você. |
| 3 | Necrosina | `minecraft:wither_skeleton_skull` | 24 Volátil, 24 Estrutural | 35 | 15 min | +4 de dano; limpa Decomposição, Veneno e Escuridão. |
| 3 | Levitina | `minecraft:shulker_shell` | 16 End, 16 Orgânico | 30 | 15 min | Quedas mais leves, pulo mais alto e passos de um bloco. |
| 3 | Draconina | `minecraft:dragon_breath` | 24 End, 24 Volátil | 40 | 15 min | +6 de dano e golpes 20% mais rápidos. |
| 3 | Fluixina | `ae2:fluix_crystal`, `minecraft:end_rod` | 16 End, 32 Condutivo | 30 | 20 min | Alcance maior: +3 para blocos, +1 para criaturas. |
| 3 | Sonarina | `minecraft:echo_shard` | 16 End, 24 Cristalino | 25 | 20 min | Revela monstros através das paredes e limpa Escuridão. |
| 3 | Salamandrina | `minecraft:ancient_debris` | 32 Volátil, 16 Orgânico | 40 | 15 min | Imune a fogo e lava, e cura você enquanto queima. A água machuca. |
| 3 | Axolotina | `minecraft:axolotl_bucket`, `minecraft:heart_of_the_sea` | 32 Orgânico, 16 End | 35 | 15 min | Respira embaixo da água, e cura você enquanto está nela. |
| 4 | Modina | `#c:ingots/allthemodium` | 24 Estelar, 48 Estrutural, 32 Volátil | 60 | 20 min | +10 corações, +6 de armadura e imunidade a fogo. |
| 4 | Netherina | `minecraft:netherite_block` | 16 Estelar, 64 Estrutural | 50 | 20 min | +8 de resistência e 50% menos repulsão. |
| 4 | Telomerina | `minecraft:totem_of_undying` | 16 Estelar, 64 Orgânico, 16 Volátil | 70 | 20 min | Salva você da morte e recarrega em 15 minutos. Não funciona durante a rejeição. |
| 4 | Camuflina | `minecraft:sculk_catalyst` | 16 Estelar, 32 End, 32 Cristalino | 45 | 20 min | Monstros só notam você da metade da distância. |
| 4 | Fortunina | `minecraft:emerald_block` | 16 Estelar, 48 Cristalino, 32 Condutivo | 45 | 20 min | +1 de sorte e +25% de experiência de criaturas e minérios. |
| 5 | Vibranina | `#c:ingots/vibranium` | 64 Estelar, 64 Condutivo, 48 End | 100 | 20 min | Corpo cinético: velocidade, dano e mineração muito maiores, sem dano de queda. |
| 5 | Hemolisina | `minecraft:nether_star` | 48 Estelar, 64 Orgânico, 48 Volátil | 80 | 20 min | Seus golpes curam você em 5% do dano. |
| 5 | Quitinase | `minecraft:armadillo_scute` | 32 Estelar, 64 Estrutural, 32 Orgânico | 60 | 20 min | Devolve 25% do dano corpo a corpo a quem bate em você. |
| 5 | Auxina | `minecraft:sniffer_egg`, `mysticalagriculture:supremium_essence` | 32 Estelar, 64 Orgânico, 32 Cristalino | 50 | 30 min | As plantações a até 4 blocos crescem cerca de 4 vezes mais rápido. |
| 5 | Glidina | `minecraft:elytra` | 48 Estelar, 64 End, 32 Estrutural | 65 | 20 min | Plana como com um Élitro, sem vestir um. |
| 6 | Unobtina | `#c:ingots/unobtainium` | 64 Estelar, 64 End, 64 Cristalino, 64 Orgânico | 130 | 30 min | Voo criativo, +20 corações e +12 de resistência. |
| 6 | Panaceína | `minecraft:enchanted_golden_apple` | 64 Estelar, 64 Orgânico, 64 Cristalino | 100 | 20 min | Cura 1 coração por segundo e bloqueia Veneno, Decomposição e Escuridão. |
| 6 | Voidina | `minecraft:end_crystal` | 64 Estelar, 64 End, 48 Condutivo | 70 | 20 min | Caiu no vazio? Volta para onde você pisava. Recarrega em 10 minutos. |
| 6 | Titanina | `minecraft:heavy_core` | 64 Estelar, 64 Estrutural, 64 Orgânico | 90 | 20 min | 25% maior, +10 corações e mais alcance. Agache para voltar ao tamanho normal. |
| 6 | Harmonina | `minecraft:beacon` | 64 Estelar, 64 Cristalino, 64 Condutivo, 32 Orgânico | 20 | 30 min | Suas outras proteínas pesam 15% menos. Com um promotor, não faz nada. |

O que os níveis II e III fazem está no livro, na página Proteínas.

## Extração

Quem define o nível do aminoácido é o material: 1 por item é nível I, de 2 a 7 é II e 8 ou mais é III. O Estelar segue o metal: Allthemodium I, Vibranium II, Unobtainium III.

Sem o AllTheModium, `minecraft:beacon` dá 12 Estelares II e `minecraft:heavy_core` dá 16 Estelares III.

| Família | Nível | Rendimento | Itens e tags |
|---|---|---|---|
| Estrutural | I | 1 | `#c:ingots/iron`, `#c:ingots/tin`, `#c:ingots/zinc`, `#c:ingots/lead`, `#c:ingots/aluminum`, `#c:ingots/nickel`, `minecraft:bone`, `minecraft:flint` |
| Estrutural | II | 2 | `#c:ingots/steel`, `#c:ingots/bronze`, `#c:ingots/brass`, `#c:ingots/invar`, `#c:ingots/constantan`, `#c:ingots/osmium`, `#c:ingots/uranium`, `twilightforest:ironwood_ingot`, `undergarden:cloggrum_ingot`, `undergarden:froststeel_ingot`, `enderio:dark_steel_ingot`, `thaumaturge:ingot_thaumium` |
| Estrutural | II | 4 | `#c:ingots/titanium`, `#c:ingots/tungsten`, `#c:ingots/platinum`, `#c:ingots/iridium`, `#c:ingots/iesnium`, `twilightforest:knightmetal_ingot`, `aether_ii:gravitite_plate`, `oritech:adamant_ingot`, `oritech:biosteel_ingot`, `iceandfire:dragonbone`, `silentgear:crimson_iron_ingot` |
| Estrutural | III | 8 | `#c:ingots/netherite`, `oritech:duratium_ingot`, `forbidden_arcanus:stygian_steel_ingot`, `justdirethings:eclipsealloy_ingot` |
| Condutivo | I | 1 | `#c:ingots/copper`, `#c:dusts/redstone`, `#c:ingots/silver`, `evilcraft:dark_gem` |
| Condutivo | II | 2 | `#c:ingots/gold`, `#c:ingots/electrum`, `#c:ingots/signalum`, `ae2:silicon`, `#c:silicon`, `enderio:redstone_alloy_ingot`, `powah:steel_energized`, `enderio:conductive_alloy_ingot`, `enderio:energetic_alloy_ingot`, `forbidden_arcanus:deorum_ingot` |
| Condutivo | II | 4 | `ae2:fluix_crystal`, `ae2:fluix_dust`, `enderio:vibrant_crystal`, `enderio_endergy:vivid_alloy_ingot`, `oritech:fluxite`, `oritech:energite_ingot`, `powah:crystal_niotic`, `enderio:vibrant_alloy_ingot`, `powah:uraninite` |
| Condutivo | III | 8 | `minecraft:recovery_compass`, `powah:crystal_spirited`, `oritech:prometheum_ingot` |
| Condutivo | III | 16 | `minecraft:conduit`, `powah:crystal_nitro` |
| Orgânico | I | 1 | `#c:foods`, `#c:crops`, `#c:leathers`, `minecraft:rotten_flesh`, `minecraft:kelp`, `minecraft:bone_meal`, `minecraft:slime_ball`, `mysticalagriculture:inferium_essence` |
| Orgânico | II | 2 | `minecraft:honeycomb`, `minecraft:nautilus_shell`, `mysticalagriculture:prudentium_essence`, `occultism:datura`, `twilightforest:steeleaf_ingot` |
| Orgânico | II | 4 | `mysticalagriculture:tertium_essence`, `mysticalagriculture:nature_essence`, `the_bumblezone:royal_jelly_bottle`, `oritech:raw_biopolymer`, `twilightforest:naga_scale` |
| Orgânico | III | 8 | `minecraft:sniffer_egg`, `mysticalagriculture:imperium_essence` |
| Orgânico | III | 16 | `minecraft:enchanted_golden_apple`, `mysticalagriculture:supremium_essence` |
| Orgânico | III | 32 | `mysticalagradditions:insanium_essence` |
| Cristalino | I | 1 | `#c:gems/lapis`, `#c:gems/quartz`, `#c:gems/amethyst`, `minecraft:prismarine_crystals`, `mysticalagriculture:prosperity_shard`, `#c:gems/salt` |
| Cristalino | II | 2 | `ae2:certus_quartz_crystal`, `ae2:charged_certus_quartz_crystal`, `ae2:certus_quartz_dust`, `enderio_endergy:crystalline_alloy_ingot`, `#c:gems/ruby`, `#c:gems/sapphire`, `#c:gems/peridot`, `#c:gems/fluorite`, `#c:gems/cinnabar`, `aether_ii:zanite_gemstone`, `apotheosis:gem_dust`, `theurgy:mercury_crystal` |
| Cristalino | II | 4 | `#c:gems/diamond`, `#c:gems/emerald`, `forbidden_arcanus:arcane_crystal`, `undergarden:utherium_crystal`, `occultism:spirit_attuned_gem` |
| Cristalino | III | 8 | `minecraft:end_crystal`, `undergarden:regalium_crystal`, `justdirethings:celestigem` |
| Volátil | I | 1 | `#c:dusts/glowstone`, `minecraft:blaze_powder`, `minecraft:nether_wart`, `minecraft:magma_cream`, `minecraft:fire_charge`, `#c:dusts/sulfur`, `aether_ii:ambrosium_shard` |
| Volátil | II | 2 | `minecraft:blaze_rod`, `enderio:soularium_ingot`, `mysticalagriculture:nether_essence`, `mysticalagriculture:fire_essence`, `justdirethings:blazegold_ingot` |
| Volátil | II | 4 | `minecraft:ghast_tear`, `minecraft:breeze_rod`, `powah:crystal_blazing`, `twilightforest:fiery_ingot`, `minecraft:wither_rose` |
| Volátil | III | 16 | `iceandfire:fire_dragon_blood`, `iceandfire:ice_dragon_blood`, `iceandfire:lightning_dragon_blood`, `minecraft:wither_skeleton_skull` |
| End | I | 1 | `minecraft:chorus_fruit`, `minecraft:popped_chorus_fruit`, `#c:dusts/ender_pearl` |
| End | II | 2 | `minecraft:ender_pearl`, `enderio:pulsating_alloy_ingot`, `enderio:end_steel_ingot`, `theurgy:mercury_shard` |
| End | II | 4 | `minecraft:shulker_shell`, `minecraft:echo_shard`, `#c:ingots/enderium`, `enderio:ender_crystal`, `enderio_endergy:melodic_alloy_ingot`, `thaumaturge:ingot_void` |
| End | III | 8 | `minecraft:dragon_breath` |
| End | III | 16 | `allthetweaks:dragon_soul`, `minecraft:dragon_head` |
| Estelar | I | 1 | `#c:nuggets/allthemodium` |
| Estelar | I | 8 | `minecraft:nether_star` |
| Estelar | I | 12 | `#c:ingots/allthemodium` |
| Estelar | II | 2 | `#c:nuggets/vibranium` |
| Estelar | II | 3 | `enderio_endergy:stellar_alloy_ingot` |
| Estelar | II | 24 | `#c:ingots/vibranium` |
| Estelar | II | 32 | `allthemodium:piglich_heart` |
| Estelar | III | 4 | `#c:nuggets/unobtainium` |
| Estelar | III | 48 | `#c:ingots/unobtainium` |
| Estelar | III | 64 | `allthetweaks:atm_star_shard` |

## Configuração

`serverconfig/geneticengineering-server.toml`: duração, custo de energia, manter enxertos ao morrer, rejeição, alcance do teleporte e som das máquinas.
