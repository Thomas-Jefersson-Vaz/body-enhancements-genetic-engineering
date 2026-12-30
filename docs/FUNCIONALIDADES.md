# Funcionalidades essenciais

O que toda versão do mod precisa continuar fazendo, inclusive ao portar para outro Minecraft ou loader.
Se um item daqui parar de funcionar, a versão não está pronta. Mudar ou remover um deles é decisão do dono do projeto e entra no changelog.

**Como usar:** rode as verificações automáticas e depois confira no jogo cada item marcado como *manual*. Atualize a "Última verificação" no fim.

| Verificação | Comando | Cobre |
|---|---|---|
| Testes unitários | `gradlew test` | Fórmulas (`CoreTest`) |
| Testes no jogo | `test.bat` ou `gradlew runGameTestServer` | Servidor real, só com este mod (`GameTests`) |
| Dados | `python tools/validate.py` | Referências, traduções e progressão com e sem o ATM11 |
| Pack | `python tools/pack_test.py` | AE2, Pipez, Ender IO, os slots do JEI e o livro dentro do ATM11 (abre o jogo por alguns minutos e restaura a instância) |
| Manual | Mundo de um jogador no pack de destino | Telas, efeitos no jogador e outros mods |

## 1. Compatibilidade com outros mods

A compatibilidade é uma funcionalidade essencial, não um extra. Nenhum outro mod é obrigatório, e o jogo precisa abrir sem nenhum deles.

### Máquinas e logística

| # | Precisa continuar funcionando | Verificação |
|---|---|---|
| C1 | Itens e energia usam as capabilities padrão da plataforma, então qualquer cano ou cabo funciona sem código específico | `automation_rules`, `synthesizer_with_power` |
| C2 | Numa face liberada, canos inserem ingredientes e o molde ou Sequência, e só extraem resultados. Nunca roubam ingredientes | `automation_rules` |
| C3 | O Sintetizador aceita uma família de aminoácido por slot, para os canos não entupirem a máquina | `automation_rules` |
| C4 | Cada face pode ser tudo liberado, entrada, saída, extra, energia ou desligada. A configuração é salva e gira com a máquina | `side_modes` |
| C5 | Uma face extra recebe e devolve a matriz e o molde ou Sequência, e nada mais | `side_modes` para inserir; extrair é manual |
| C6 | Quando uma face muda, os canos conectados percebem sem precisar ser recolocados | Manual: mude uma face com um cano funcionando |
| C7 | A ejeção automática empurra só resultados, só por faces de saída ou liberadas, e começa desligada | `auto_eject` para os resultados e o começo desligado; as faces são manuais |
| C8 | As máquinas recebem FE e nunca devolvem | Receber: `synthesizer_with_power`; devolver é manual |
| C9 | As mesmas entradas e matriz dão sempre o mesmo resultado. Sem sorte, ou o autocraft quebra | `levels_follow_materials`, `deNovoIsDefinedByComposition` |
| C10 | A síntese nunca gasta a Sequência | `synthesizer_with_power` |

### Mods específicos

| # | Precisa continuar funcionando | Verificação |
|---|---|---|
| M1 | **AE2:** um Pattern Provider encostado no Sintetizador, com a Sequência dentro e a ejeção ligada, completa o craft sem Import Bus | `pack_test.py` ou Manual A |
| M2 | **Pipez:** canos de item e de energia alimentam a máquina e retiram os resultados | `pack_test.py` ou Manual B |
| M3 | **Ender IO:** conduítes de item e de energia fazem o mesmo | `pack_test.py` ou Manual B |
| M4 | **JEI:** três categorias com o custo real de FE; proteínas sem fonte no pack ficam ocultas; cada ampola e Sequência é uma entrada separada; clicar na câmara de progresso abre as receitas | Manual C |
| M5 | **JEI e codificadores de padrão:** a Sequência aparece como estação de trabalho, não como ingrediente. Senão, padrões de AE2 e Refined Storage pedem uma nova por ampola | `pack_test.py` para os slots; o botão de transferir é Manual C |
| M6 | **JEI:** a lista de itens não cobre o painel de lados aberto | Manual C |
| M7 | **Mods de ímã:** a Ferromagnetina ignora itens com a marca `PreventRemoteMovement` | Manual: use uma máquina que põe a marca |
| M8 | **Materiais do ATM11:** itens externos são opcionais nas tags, e os tiers 4 a 6 usam o AllTheModium quando ele existe | `validate.py`; se os IDs existem no pack é manual |
| M9 | **Sem o ATM11:** receitas alternativas mantêm os seis tiers alcançáveis | `data_loads`, `validate.py` |
| M10 | **Datapacks e KubeJS:** proteínas, fontes de extração e receitas mudam sem recompilar | Manual: carregue o exemplo de [Integração](INTEGRACAO.md) |

Refined Storage, Modern Dynamics, LaserIO e XNet devem funcionar por causa dos itens C1 a C8, mas ninguém testou ainda.

**Manual A, AE2**

1. Monte uma rede com energia, armazenamento, uma CPU de criação e um Pattern Provider encostado no Sintetizador.
2. Ponha a Sequência da Sucrase no Sintetizador, dê energia e ligue a ejeção automática.
3. Crie o padrão de processamento pelo JEI: 12 orgânicos e 6 condutivos, dando 1 Ampola de Sucrase I. A Sequência não pode aparecer nele.
4. Guarde 48 orgânicos e 24 condutivos e peça 4 ampolas.
5. **Passa se:** há 4 ampolas na rede, a máquina está vazia e a Sequência continua dentro.

**Manual B, Pipez e Ender IO** (uma vez com cada)

1. Ligue em linha baú, cano, Extrator, cano e baú, com uma fonte de energia em cima.
2. Configure as faces: entrada do lado do primeiro baú, saída do outro, energia em cima e extra atrás.
3. Ponha 8 ferros no primeiro baú. Atrás, conecte um baú com 1 matriz e 5 ouros.
4. **Passa se:** há 8 aminoácidos estruturais no último baú, a máquina tem energia, a matriz foi instalada e os 5 ouros continuam no baú.

**Manual C, JEI**

1. Abra os usos do ferro: o Extrator mostra 250 FE por item.
2. Abra a receita da ampola de Sucrase e crie um padrão com ela no terminal do AE2: só os aminoácidos são ingredientes.
3. Abra o painel de lados com a lista de favoritos do JEI visível: nada se sobrepõe.

## 2. Máquinas

| # | Precisa continuar funcionando | Verificação |
|---|---|---|
| F1 | O Extrator transforma materiais em sete famílias de aminoácidos | `data_loads`, `extractor_without_power` |
| F2 | O Sequenciador gasta o material e um molde vazio e faz uma Sequência reutilizável | `sequencer` |
| F3 | O Sintetizador usa uma Sequência e aminoácidos e faz a ampola | `synthesizer_with_power` |
| F4 | Até o tier 2, as máquinas funcionam sem energia, 4x mais devagar. Acima disso precisam de FE | `extractor_without_power`; o resto é manual |
| F5 | Uma matriz de tier N libera o tier N+1. Também aumenta velocidade, energia guardada e itens por operação | `tierOneNeedsNoMatrix`, `energyCurve`; velocidade e lote são manuais |
| F6 | A máquina nunca começa um trabalho cujo resultado não cabe, então nada se perde | Manual: encha as saídas |
| F7 | Itens, energia, progresso, ejeção e lados continuam depois de recarregar o mundo | `side_modes` para lados e ejeção; o resto é manual |
| F8 | Quebrar uma máquina derruba tudo o que há dentro | Manual |
| F9 | A tela mostra progresso, energia, ejeção e lados, e o shift-clique manda cada item para um slot válido | Manual |
| F10 | Uma máquina parada diz o motivo: falta de energia, matriz, molde ou Sequência, aminoácidos ou espaço na saída. Uma máquina vazia só espera | `stop_reasons` para os motivos; a marca e a dica são manuais |
| F11 | O material define o nível do aminoácido, e o aminoácido mais fraco define o da proteína: netherita dá III, ferro só I. Uma matriz fraca espera em vez de gastar aminoácidos bons | `levels_follow_materials`, `higherLevelsNeedBetterMatrices`, `data_loads` |

## 3. Proteínas e genoma

| # | Precisa continuar funcionando | Verificação |
|---|---|---|
| G1 | As 32 proteínas do catálogo carregam, e os efeitos de cada uma funcionam | `data_loads` para carregar; `pack_test.py` para os tiers 4 a 6 novos e parte do tier 3; o resto é manual |
| G2 | Injetar adiciona uma proteína temporária. A mesma proteína renova o tempo, e duas doses do mesmo nível fazem o próximo, até I, II ou III com 0, 2 ou 4 Expansores de Genoma; doses I sozinhas nunca chegam ao III, e agachar só renova. Todo nível muda alguma coisa | `ampoules_stack`, `weakDosesNeverReachThree`; injetar com o item é manual |
| G3 | 3 slots e 100 de capacidade no começo; cada Expansor de Genoma, em ordem, dá +1 slot e +50 | Manual |
| G4 | Sobrecarga causa rejeição em três estágios, acima de 100%, 125% e 150% | `rejectionStages` para os limites; os efeitos são manuais |
| G5 | Os sete promotores fazem a proteína agir só na condição deles, com 40% menos carga | `promotersAndGraftsChangeLoad` para a carga; as condições são manuais |
| G6 | O enxerto é permanente, pesa 25% a mais e uma dose temporária nunca o substitui | `promotersAndGraftsChangeLoad` para a carga; o resto é manual |
| G7 | De Novo: duas ou mais famílias criam uma proteína inventada, e a mesma mistura dá sempre a mesma | `deNovoIsDefinedByComposition`, `pointsAreClampedAndStellarAmplifies` |
| G8 | Na morte ficam os enxertos (configurável) e os Expansores de Genoma, e as temporárias somem. Trocar de dimensão não perde nada | Manual |
| G9 | O Soro Estabilizador remove as temporárias; a Purga remove tudo, menos os Expansores de Genoma | Manual |
| G10 | O genoma é o mesmo depois de salvar e carregar | `genome_round_trip` |
| G11 | O servidor decide tudo, inclusive o teleporte. O cliente só avisa que a tecla foi apertada | Manual, em multiplayer |
| G12 | Remover o mod não deixa nenhum atributo preso no jogador | Manual |
| G13 | Telomerina e Voidina recarregam pelo tempo do mundo: morrer ou sair do jogo não zera a espera, e a Telomerina não age durante a rejeição. Ao salvar, os itens ficam com o jogador, mesmo com um mod de túmulos | `pack_test.py` para a segunda morte e os itens; sair do jogo e a rejeição são manuais |

## 4. Progressão e apresentação

| # | Precisa continuar funcionando | Verificação |
|---|---|---|
| P1 | Seis tiers que dá para completar em ordem, com e sem o ATM11 | `validate.py` |
| P2 | Todo texto existe em português e inglês | `validate.py` |
| P3 | Tela do genoma (N) com carga, condição e efeito de cada proteína, teleporte (V), barra de carga, sons e tela de configuração | Manual |
| P4 | A configuração do servidor controla duração, energia, enxertos na morte, rejeição, alcance do teleporte e som das máquinas | Manual |
| P5 | **Livro (GuideME, opcional):** as páginas abrem sem erros nos dois idiomas, com os números do jogo, e o primeiro Extrator dá um exemplar. Sem o GuideME, o mod funciona igual | `pack_test.py` para o presente e as páginas em inglês, `validate.py` para os dois idiomas terem os mesmos itens e links, testes no jogo para a falta do GuideME |

## 5. Mundos salvos

Mundos e packs dependem destes nomes. Mudar um deles sem migração apaga itens, genomas ou configurações.

- Mod id `geneticengineering` e o id de cada bloco, item, proteína e tag
- Componentes de item `protein`, `sequence` e `level`, e os attachments `genome` e `cooldowns` do jogador com seus campos. O Expansor de Genoma continua com o id `chaperone_N`
- Campos da máquina `items`, `battery`, `work`, `autoEject` e `sides`, e a ordem dos slots: 0 a 5 entrada, 6 matriz, 7 molde ou Sequência, 8 a 10 saída
- A ordem de `Face` e `SideMode`: `sides` guarda posições, então **valores novos só entram no fim**
- Os nomes de famílias, promotores, habilidades e chaves de configuração
- Os formatos do registro `geneticengineering/protein` e do data map `extraction`, que outros packs escrevem

## Última verificação

| Data | Versão | Onde | Resultado |
|---|---|---|---|
| 30/12/2026 | 0.1.0 | Servidor só com este mod | Todas as verificações automáticas passam |
| 30/12/2026 | 0.1.0 | ATM11 1.0.0, um jogador | `pack_test.py`: as 9 verificações passam. O padrão do AE2 é montado com os slots que o JEI entrega aos codificadores, sem clicar no botão de transferir |
| 30/12/2026 | 0.1.1 | Servidor só com este mod; ATM11 1.0.0, um jogador | Todas as verificações automáticas passam, e as 31 do `pack_test.py`. O livro foi aberto e visto nos dois idiomas |
| | | **Ainda não verificado** | O botão de transferir do JEI (M5), M6, M7, um cano extraindo por uma face extra (C5), máquina quebrada ou recarregada no meio do trabalho (F7, F8), saída cheia (F6), remover o mod (G12), o exemplo no KubeJS (M10), multiplayer (G11) e a qualidade dos sons |
