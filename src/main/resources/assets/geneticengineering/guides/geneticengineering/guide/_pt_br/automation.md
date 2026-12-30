---
navigation:
  title: Automação
  icon: minecraft:hopper
  position: 7
---

# Automação

Qualquer cano, cabo ou funil funciona. Os itens entram nos slots de entrada, só o resultado sai, e a energia FE entra por qualquer lado.

<GameScene zoom="4" background="transparent">
  <Block id="minecraft:chest" x="2" p:facing="north" />
  <Block id="extractor" x="1" p:facing="north" p:lit="true" />
  <Block id="minecraft:barrel" x="0" p:facing="up" />
  <Block id="minecraft:hopper" x="1" y="1" />
</GameScene>

## Ejeção automática

O botão de seta ao lado das saídas faz a máquina empurrar o resultado para qualquer bloco encostado nela: baú, cano ou outra máquina. Vem desligado.

## Escolher os lados

O botão do cubo abre as seis faces. O clique esquerdo passa a face para o próximo modo, e o direito volta.

| Modo | O que passa |
|---|---|
| Tudo liberado | entram ingredientes, molde ou Sequência e energia; sai o resultado |
| Entrada de itens | só entram ingredientes |
| Saída de itens | só sai o resultado |
| Extra | matriz, molde e Sequência, entrando e saindo |
| Energia | só energia |
| Desligado | nada |

Esquerda e direita são como você vê de frente, e a configuração gira junto com a máquina. A matriz só entra por uma face Extra.

## Applied Energistics 2

Basta um Pattern Provider:

1. Encoste-o no <ItemLink id="synthesizer" />.
2. Deixe a Sequência dentro e ligue a ejeção automática.
3. Crie o padrão de processamento pela receita no JEI.

O provider manda os aminoácidos e recebe a ampola de volta, sem Import Bus. Use um Sintetizador por proteína.

O JEI tem uma receita para cada nível. Se a matriz for fraca demais para os aminoácidos que estão dentro, a máquina para em vez de gastá-los.

<OptionalSection modId="ae2">

<GameScene zoom="4" background="transparent">
  <Block id="ae2:pattern_provider" x="1" />
  <Block id="synthesizer" x="0" p:facing="north" p:lit="true" />
</GameScene>

</OptionalSection>
