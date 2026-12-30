# Arquitetura

Pacote base: `com.mikrolabs.geneticengineering`.

| Pacote | Conteúdo |
|---|---|
| `core` | Regras puras, sem Minecraft: famílias, promotores, fórmulas e De Novo. É o que os testes cobrem |
| `data` | Codecs, `Protein` (registro de datapack), `ProteinData` (componente da ampola), `Genome` (dados do jogador) e `Extraction` (data map) |
| `machine` | Um bloco, uma block entity e um menu para as três máquinas; `MachineKind` escolhe as regras |
| `item` | Itens com comportamento próprio |
| `client` | Telas, HUD e teclas |
| `compat.jei` | Plugin do JEI, carregado só quando ele existe |

`GenomeEvents` aplica as proteínas no servidor uma vez por segundo. Genes com promotor são reavaliados a cada 5 ticks. `ProteinEvents` reage a dano, morte, experiência, efeitos e vazio.

O único mixin, `LivingEntityMixin`, existe para a Glidina: o jogo só plana com um item vestido e não oferece evento para isso.

## Decisões

- **Genoma imutável:** toda mudança cria um novo objeto, então salvar e sincronizar não têm casos especiais.
- **Tudo no servidor:** o cliente só envia "apertei a tecla". A exceção é o impulso da Glidina, porque é o cliente que move o jogador. O teleporte é calculado e validado no servidor.
- **Atributos temporários:** se o mod for removido, nada fica preso no jogador.
- **Dados em JSON:** proteínas e extração mudam sem recompilar.

## Ferramentas

| Comando | Função |
|---|---|
| `python tools/gen_data.py` | Gera receitas, tags, proteínas, modelos, traduções e a página de proteínas do livro. **Edite as tabelas aqui, não os JSON** |
| `python tools/gen_assets.py` | Gera texturas e sons (Pillow, numpy e ffmpeg) |
| `python tools/validate.py` | Confere referências e simula a progressão |
| `python tools/pack_test.py` | Abre o ATM11 e testa AE2, Pipez, Ender IO, JEI e o livro (código em `src/packtest`, fora do jar publicado) |
| `gradlew test` | Testes das fórmulas |
| `test.bat` ou `gradlew runGameTestServer` | Testes em um servidor real, em `gametest/GameTests.java` |
| `gradlew runClient` | Abre o jogo com o mod |
