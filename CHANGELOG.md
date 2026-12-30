# Changelog

## 0.1.1

### Novo

- Livro dentro do jogo, em português e inglês, quando o GuideME está instalado: primeiros passos, máquinas, aminoácidos, as 32 proteínas, genoma, promotores, De Novo e automação. Você ganha um ao fazer o primeiro Extrator, e pode refazer com um livro e um molde vazio
- 13 proteínas novas, 32 no total, com pelo menos cinco em cada tier:
  - Tier 3: Salamandrina cura você em chamas ou na lava, e Axolotina cura você na água
  - Tier 4: Telomerina salva da morte, Camuflina esconde você dos monstros, Fortunina dá sorte e experiência
  - Tier 5: Hemolisina cura você ao bater, Quitinase devolve dano, Auxina acelera as plantações, Glidina plana sem Élitro
  - Tier 6: Panaceína cura e bloqueia efeitos ruins, Voidina traz você de volta do vazio, Titanina deixa você maior e mais forte, Harmonina deixa as outras mais leves
- Aminoácidos têm nível I, II ou III, conforme o material: ferro dá I, aço dá II, netherita dá III. O JEI mostra uma receita para cada nível
- Duas ampolas do mesmo nível agora fazem o próximo: até II com 2 Expansores de Genoma e até III com 4. Agache ao injetar para só renovar o tempo. O livro mostra o que cada nível de cada proteína faz
- Opsina e Ignase ganharam níveis: Opsina II tira Cegueira e Escuridão e a III revela criaturas próximas; com Ignase II a água não machuca, e na III seus golpes põem fogo nos alvos
- A dica da ampola e a tela do genoma mostram o que a proteína faz no nível dela

### Mudou

- O nível da proteína vem do aminoácido mais fraco usado, e não mais da matriz. Uma proteína III pede materiais como netherita e bafo do dragão. Cada nível também pede uma matriz melhor
- Matrizes e Expansores de Genoma a partir do II pedem aminoácidos II ou III, e a Matriz III usa barras de netherita
- As Chaperonas agora se chamam Expansores de Genoma. Os itens que você já tem continuam funcionando
- Vibranina pesa 100 (era 75). Unobtina pesa 130 (era 110) e não regenera nem limpa efeitos: isso agora é da Panaceína
- Cada nível de proteína pesa 50% a mais, e não 25%, para acompanhar os bônus. Isso também vale para proteínas II e III que você já tem
- Levitina: reduz o dano de queda em 50% no nível I, 75% no II e 100% no III, em vez de sempre anulá-lo
- Uma dose mais fraca não rebaixa mais uma proteína forte, e uma ampola que não faria nada não é gasta

### Corrigido

- JEI: a linha de requisitos dizia "Tier 1, Matriz 0+" para todo metal. Agora diz só o que falta ter: "Sem matriz" ou "Matriz III+", e o custo em FE

## 0.1.0

- Três máquinas: Extrator, Sequenciador e Sintetizador
- Sete famílias de aminoácidos, 19 proteínas de catálogo e proteínas De Novo inventadas pelo jogador
- Regulação genética com sete promotores, enxertos permanentes e rejeição por sobrecarga
- Progressão em seis tiers, com receitas alternativas quando o AllTheModium não está instalado
- Integração com JEI, Common Tags, energia FE e automação de itens

### Novo

- Telas das três máquinas redesenhadas: o progresso agora mostra o que cada uma faz (tubos, gel e hélice)
- Ejeção automática das saídas, com botão na tela; fecha o ciclo do Pattern Provider do AE2 sem Import Bus
- Configuração de lados: cada face da máquina pode ser entrada, saída, extra (matriz e molde ou Sequência), energia ou desligada
- Uma máquina parada mostra um aviso, e a dica diz o motivo: energia, matriz, molde ou Sequência, aminoácidos ou saída cheia
- Passar o mouse na câmara mostra a porcentagem e o tempo que falta, e clicar nela abre as receitas no JEI; a barra de energia mostra o custo da operação
- Painel de lados: a dica diz para que modo cada clique vai, e os modos "tudo liberado" e "desligado" têm marcas claras
- Tela do genoma: cada linha mostra efeito ou condição e carga, os slots livres aparecem, e a barra explica a rejeição
- Cores novas para Sucrase, Lacrimina, Ferritina, Necrosina e Netherina, que eram difíceis de distinguir

### Corrigido

- JEI: a Sequência contava como ingrediente gasto, e padrões de AE2 e Refined Storage pediam uma nova por ampola
- Extrator: o slot de molde, que ele não usa, aparecia ao passar o mouse
- Genoma: nomes longos de proteínas De Novo saíam do painel e cobriam o tempo; agora são cortados e aparecem inteiros ao passar o mouse
- JEI: o Extrator mostrava 8x o custo real de energia por item

### Verificado

- Testes unitários das fórmulas
- Referências de todos os JSON, traduções e progressão simulada (`tools/validate.py`)
- IDs de outros mods conferidos nos arquivos públicos do ATM-11 e dos próprios mods
- Compilação contra o NeoForge 26.1.2.126
- Nove testes em um servidor real: dados, três máquinas, motivos de parada, automação, ejeção, lados e genoma
- AE2, Pipez, Ender IO e os slots do JEI dentro do ATM11, por script (`tools/pack_test.py`)

- Cliente dentro do ATM11 1.0.0 completo, em um jogador: três máquinas, telas, HUD, JEI, configuração, 19 proteínas, itens de genoma, morte e troca de dimensão

### Pendente

- Multiplayer
- Ouvir os sons: eles tocam sem erro, mas ninguém avaliou volume e qualidade
- Conflito da tecla V com o Iron Jetpacks no ATM11
- Ajuste fino do balanceamento depois de jogar
