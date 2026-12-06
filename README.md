# Board Game Engine — Em andamento - Jogo da velha + Ligue 4

Projeto da disciplina Linguagem de Programação Orientada a Objetos (LPOO), 2026.2.

**Integrantes:** Maria Luiza Fonseca Silva e Julia de Andrade Leal.

A aplicação executa o **Jogo da Velha** e o **Ligue 4** no terminal com o mesmo fluxo de partida. O arquivo JSON determina as dimensões do tabuleiro, a ordem das peças, a regra de posicionamento e a quantidade de peças necessárias para vencer.

## Jogos disponíveis

| Jogo | Arquivo | Tabuleiro | Entrada por turno | Vitória |
|---|---|---|---|---|
| Jogo da Velha | `games/jogo_da_velha.json` | 3 linhas × 3 colunas | Linha e coluna, como `2 3` | 3 peças alinhadas |
| Ligue 4 | `games/ligue_4.json` | 6 linhas × 7 colunas | Coluna, como `3` | 4 peças alinhadas |

Os jogadores se alternam após cada jogada válida. Uma jogada inválida mantém o turno da mesma pessoa. O alinhamento pode ser horizontal, vertical ou diagonal. Se o tabuleiro encher sem vitória, a partida termina em empate.

## Como compilar e executar

Use o **JDK 11 ou superior** e mantenha `gson-2.11.0.jar` na pasta `lib/`. Confira a instalação com `java -version` e `javac -version`. Abra o terminal na raiz do projeto, onde ficam `src/`, `games/` e `lib/`. O VS Code é opcional.

Compile uma vez:

```sh
javac -encoding UTF-8 -cp "lib/gson-2.11.0.jar" -d out src/*.java
```

No **Windows (PowerShell)**, execute um jogo por vez:

```powershell
java -cp "out;lib/gson-2.11.0.jar" Main games/jogo_da_velha.json
java -cp "out;lib/gson-2.11.0.jar" Main games/ligue_4.json
```

No **Linux ou macOS**, use:

```sh
java -cp "out:lib/gson-2.11.0.jar" Main games/jogo_da_velha.json
java -cp "out:lib/gson-2.11.0.jar" Main games/ligue_4.json
```

Sem o caminho do JSON, `Main` abre o Jogo da Velha. Se houver jogadores salvos em `jogadores.json` com as mesmas peças na mesma ordem, o programa oferece reutilizar seus nomes.

## Configuração dos jogos

O `CarregadorJogo` lê o JSON com Gson, valida os campos e instancia as regras que serão passadas a `Jogo`.

| Campo | Comportamento |
|---|---|
| `game` | Nome exibido no início. |
| `board.rows` e `board.columns` | Dimensões entre 1 e 99. |
| `players.count` e `players.symbols` | Esta versão aceita dois jogadores com símbolos distintos, `X` e `O`. A ordem da lista define quem joga primeiro. |
| `rules.placement` | `EMPTY_POSITION` seleciona uma casa livre. `GRAVITY` seleciona a casa livre mais baixa da coluna. |
| `rules.winCondition.type` e `quantity` | `ALIGNMENT` verifica o número configurado de peças consecutivas. |

## Arquitetura

- `Main` escolhe o arquivo, prepara os jogadores e inicia a partida. `Console` recebe as entradas do terminal.
- `CarregadorJogo` associa os identificadores do JSON às implementações. Ele usa um `Map` para selecionar a regra de posicionamento.
- `Jogo` reúne jogadores, tabuleiro e regras. Controla os turnos, consulta a condição de vitória e encerra ou reinicia a partida.
- `Tabuleiro` encapsula a matriz de peças e valida os limites e a ocupação das casas.
- `RegraPosicionamento` e `CondicaoVitoria` são contratos. O polimorfismo aparece quando `Jogo` chama a regra selecionada sem depender da classe concreta.
- Erros de leitura ou de configuração são tratados antes da partida. Entradas inválidas durante a partida geram uma mensagem e uma nova tentativa.

### Diagrama de classes

```mermaid
classDiagram
    direction TB
    Main ..> CarregadorJogo
    Main ..> Jogo : cria
    Main ..> RepositorioJogadores
    CarregadorJogo ..> Configuracao : cria
    Configuracao --> RegraPosicionamento
    Configuracao --> CondicaoVitoria
    Jogo *-- Tabuleiro
    Jogo --> Jogador : controla turnos
    Jogo --> Console
    Jogo --> StatusPartida
    Jogo --> RegraPosicionamento
    Jogo --> CondicaoVitoria
    Jogador --> Peca
    Tabuleiro --> Peca
    RegraPosicionamento ..> Jogada : resolve
    RegraPosicionamento <|.. PosicaoLivre
    RegraPosicionamento <|.. Gravidade
    CondicaoVitoria <|.. Alinhamento
    class RegraPosicionamento {
        <<interface>>
    }
    class CondicaoVitoria {
        <<interface>>
    }
```

As setas pontilhadas com triângulo mostram a implementação das interfaces. O losango preenchido indica que `Jogo` cria e mantém seu próprio `Tabuleiro`.

## Demonstração no terminal

Cadastre ou reutilize os jogadores. Digite uma jogada por linha e pressione Enter após cada uma.

| Cenário | Jogadas em ordem | Resultado esperado |
|---|---|---|
| Vitória no Jogo da Velha | `1 1`, `1 2`, `2 2`, `1 3`, `3 3` | O primeiro jogador vence na diagonal. |
| Vitória no Ligue 4 | `1`, `1`, `2`, `2`, `3`, `3`, `4` | O primeiro jogador vence com quatro peças na última linha. |
| Casa ocupada no Jogo da Velha | `1 1`, `1 1` | A segunda jogada é rejeitada e o segundo jogador continua com a vez. |

### Demonstração de uma nova configuração

1. Copie `games/jogo_da_velha.json` para `games/velha_5x5.json`.
2. Na cópia, mude `board.rows` e `board.columns` para `5` e `rules.winCondition.quantity` para `4`.
3. Execute o mesmo comando do Jogo da Velha com `games/velha_5x5.json` no final, usando as classes já compiladas.
4. Digite `5 1`, `4 1`, `5 2`, `4 2`, `5 3`, `4 3`, `5 4`. O tabuleiro deve ter 25 casas, e o primeiro jogador deve vencer apenas na última jogada, ao completar quatro peças.

## Histórico do projeto

- `checkpoint-1` preserva a versão anterior à mesclagem do Checkpoint 2.
- `checkpoint-2` registra a separação das regras, a parametrização da partida e o carregamento dos jogos por JSON.
