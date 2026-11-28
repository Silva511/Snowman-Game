# Snowman Game ☃️

Jogo de puzzle em **Java + JavaFX**, inspirado em *A Good Snowman Is Hard To Build*.
Trabalho prático de **Programação Orientada a Objetos II** (Licenciatura em Engenharia Informática, IPBeja, 2024/2025).

O jogador controla um monstro que empurra bolas de neve pelo tabuleiro. As bolas crescem ao rolar sobre a neve, e o objetivo é empilhá-las pela ordem certa (grande, média, pequena) para construir um boneco de neve.

![Captura de ecrã do jogo](docs/screenshot.jpg)

## Funcionalidades

- Movimento com as **setas do teclado**; as bolas crescem ao passar pela neve
- Empilhar e desempilhar bolas até completar o boneco de neve
- **Undo / Redo** (Ctrl+Z / Ctrl+Y) e reinício do nível (tecla R)
- Vários níveis, com carregamento de níveis a partir de ficheiro
- **Guardar e carregar** o jogo
- Histórico de movimentos e relatório de cada jogo concluído (pasta `reports/`)
- Pontuações e música de fundo (com opção de silenciar)

## Arquitetura

Organizado segundo o padrão **MVC**:

```
src/main/java/pt/ipbeja/po2/snowman/
├── model/   # Lógica do jogo: BoardModel, Monster, Snowball, Level, GameSaver, ...
└── ui/      # Interface JavaFX: Main, GameView, GameController, AudioManager
```

Inclui testes unitários com **JUnit 5** (`src/test`).

## Como executar

Requisitos: **Java 17** ou superior.

```bash
git clone https://github.com/Silva511/Snowman-Game.git
cd Snowman-Game
./mvnw clean javafx:run        # Windows: mvnw.cmd clean javafx:run
```

Também pode ser aberto diretamente no **IntelliJ IDEA** (projeto Maven) e executado a partir da classe `Main`.

## Autores

- **Evandro Rocha** — [GitHub](https://github.com/Silva511)
- **José Castigo**
