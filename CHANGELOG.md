# Changelog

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
