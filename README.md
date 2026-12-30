# Body Enhancements - Genetic Engineering

[English](README.en.md)

Mod de engenharia genética para **Minecraft 26.1.2 / NeoForge**, balanceado pela curva do **All the Mods 11**.
Você extrai aminoácidos de materiais, sequencia itens raros, sintetiza proteínas e reescreve o próprio genoma.

## Compilar

No Windows, dê dois cliques em `build.bat`. O `.jar` aparece em `dist/`. Em outros sistemas, rode `./gradlew build`.
O Gradle baixa o Java 25 sozinho. Se falhar, veja `build-log.txt`.
Para rodar os testes dentro do jogo, use `test.bat`.

Para instalar, copie o `.jar` para a pasta `mods` da instância do ATM11. Em servidor, o mod vai no cliente **e** no servidor.

## Documentação

- [Guia do jogador](docs/GUIA.md): como jogar, do primeiro dia ao fim do jogo. Com o GuideME instalado, há um livro dentro do jogo
- [Balanceamento](docs/BALANCEAMENTO.md): curva, fórmulas e tabelas completas
- [Integração](docs/INTEGRACAO.md): mods do ATM11, automação e como adicionar proteínas por datapack
- [Funcionalidades essenciais](docs/FUNCIONALIDADES.md): o que toda versão precisa manter e como verificar
- [Arquitetura](docs/ARQUITETURA.md): como o código é organizado

## Estado

Versão 0.1.1. Compila no NeoForge 26.1.2, passa nos testes automáticos do servidor e foi testado no cliente dentro do ATM11 1.0.0. O multiplayer **ainda precisa de teste**; veja `CHANGELOG.md`.

Licença MIT. Código, texturas e sons originais, feitos com a ajuda de um assistente de IA (Claude).
