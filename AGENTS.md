# Contexto para continuar o projeto

Mod **Body Enhancements - Genetic Engineering** para Minecraft 26.1.2 / NeoForge 26.1.2.126, Java 25, pensado para o All the Mods 11.
Mod id `geneticengineering`, pacote `com.mikrolabs.geneticengineering`. O nome antigo, Proteomancy, foi descartado.
O usuário fala português. Documentação e textos do jogo existem em português e inglês: mude sempre os dois.

## Estado (30/12/2026)

- Versão 0.1.1 compila; o `.jar` fica em `dist/`
- `test.bat`: 9 testes do mod passam em servidor real, só com este mod instalado
- Testado no cliente em 30/12/2026, dentro do ATM11 1.0.0 (instância do Prism "ATM11 - Project Genetics"): telas, HUD, texturas, JEI, proteínas e genoma
- Nunca testado: multiplayer e a qualidade dos sons (tocam sem erro)
- No ATM11 a tecla V também é a do motor do Iron Jetpacks; falta o usuário decidir a tecla

## Decisões do usuário

- "Body Enhancements" é uma série: este é o primeiro mod, e outros podem vir depois, como "Body Enhancements - Robotics". O mod id continua `geneticengineering`, porque os mundos dependem dele, e os textos dentro do jogo usam o nome curto, Genetic Engineering
- Extrair aminoácidos de materiais básicos e criar proteínas de materiais raros, como engenharia genética
- Ampolas temporárias, com enxerto permanente e caro no fim do jogo
- Integrar o maior número possível de mods do ATM11 e ser útil no dia a dia
- Dificuldade e benefícios seguem a curva do ATM11, do início ao fim
- Programação das proteínas inspirada no Psi. Hoje são promotores simples; uma grade visual fica para depois
- Não copiar código nem arte do Psi

## Regras do projeto

- `docs/FUNCIONALIDADES.md` lista o que nenhuma versão pode quebrar, incluindo a compatibilidade com AE2, Pipez, Ender IO e JEI. Confira a lista antes de lançar ou portar, e atualize-a quando criar uma funcionalidade essencial
- Receitas, tags, proteínas, modelos e traduções são gerados: edite `tools/gen_data.py`, não os JSON, e rode de novo
- O livro do jogo (GuideME, opcional) fica em `assets/geneticengineering/guides`. As páginas são escritas à mão nos dois idiomas (`_pt_br/`), menos `proteins.md`, que `tools/gen_data.py` gera. Se mudar uma mecânica, mude o livro também
- Texturas e sons vêm de `tools/gen_assets.py`
- Depois de mudar automação, lados ou JEI, rode `tools/pack_test.py`: ele abre o ATM11 e testa AE2, Pipez, Ender IO e o livro. Nunca publique o jar `packtest`
- Depois de mudar dados, rode `tools/validate.py`. Os testes de `GameTests.java` conferem 32 proteínas e 26 receitas ativas; atualize esses números se mudarem
- `core/` não importa nada do Minecraft
- Nível sem sorte, para não quebrar autocraft
- A API é a da 26.1: `Identifier`, `GuiGraphicsExtractor`, `ResourceHandler` e `Transaction`. Exemplos de versões antigas não servem

## Próximos passos

1. Testar multiplayer
2. Ajustar o balanceamento depois de jogar
3. Avaliar a grade de programação

Mais detalhes em `docs/`.
