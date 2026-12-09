# Board Game Engine — Entrega Final

Projeto da disciplina **Linguagem de Programação Orientada a Objetos (LPOO) — 2026.2**, Escola Politécnica de Pernambuco (POLI/UPE).

**Integrantes:** Maria Luiza Fonseca Silva e Julia de Andrade Leal.

---

## Sobre o Projeto

A **Board Game Engine** é uma infraestrutura reutilizável em Java capaz de interpretar arquivos de configuração em formato **JSON** e executar diferentes jogos de tabuleiro pelo terminal, sem que as regras específicas de cada jogo estejam fixadas no código-fonte da aplicação.

Novos jogos que utilizem comportamentos suportados pela Engine podem ser adicionados exclusivamente por meio da criação de um novo arquivo `.json` na pasta `games/`, sem necessidade de alterar ou recompilar o código Java.

---

## Jogos Configurados

| Arquivo (`games/`) | Jogo | Tabuleiro | Mecânica Principal | Condição de Vitória |
| :--- | :--- | :---: | :--- | :--- |
| `jogo_da_velha.json` | Jogo da Velha | 3x3 | Posicionamento em casa livre (`EMPTY_POSITION`) | Alinhamento de 3 peças (`ALIGNMENT`) |
| `ligue_4.json` / `connect_four.json` | Ligue 4 (Connect Four) | 6x7 | Posicionamento com gravidade na coluna (`GRAVITY`) | Alinhamento de 4 peças (`ALIGNMENT`) |
| `duelo_captura.json` | Duelo de Captura | 5x5 | Movimentação ortogonal + salto de captura (`ORTHOGONAL_STEP` + `JUMP_CAPTURE`) | Eliminação das peças adversárias (`ELIMINATION`) |

---

## Arquitetura e Conceitos de POO Aplicados

A solução separa claramente o núcleo genérico da **Engine** da **Configuração do Jogo**:

* **Encapsulamento:** `Tabuleiro` protege a matriz `Peca[][] casas` contra alterações diretas, expondo apenas operações validadas (`colocar`, `colocarInicial`, `mover`, `remover`, `getPeca`).
* **Interfaces e Polimorfismo:** `Jogo` opera exclusivamente sobre contratos abstratos (`RegraPosicionamento`, `RegraMovimentacao`, `RegraCaptura` e `CondicaoVitoria`), permitindo combinar diferentes comportamentos sem estruturas `if/else` acopladas a nomes de jogos.
* **Extensibilidade (Open/Closed Principle):** `CarregadorJogo` utiliza mapas de fábricas (`POSICIONAMENTOS`, `MOVIMENTACOES`, `CAPTURAS`, `CONDICOES_VITORIA`). Para adicionar uma nova condição de vitória ou movimentação, basta implementar a interface correspondente e registrar uma entrada no mapa.
* **Tratamento de Exceções:** Erros de leitura/validação de JSON e jogadas inválidas lançam exceções específicas de domínio (`ExcecaoConfiguracaoInvalida`, `ExcecaoJogadaInvalida`, `ExcecaoPosicaoInvalida`), exibindo mensagens claras no terminal sem expor *stack traces* ao usuário.
* **Persistência:** `RepositorioJogadores` salva e recupera os nomes e símbolos dos jogadores em `jogadores.json` entre partidas.

---

## Estrutura do Repositório

```text
Jogo-da-Velha/
├── games/
│   ├── jogo_da_velha.json
│   ├── connect_four.json
│   └── duelo_captura.json
├── lib/
│   └── gson-*.jar
├── src/
│   ├── Main.java
│   ├── Jogo.java
│   ├── Tabuleiro.java
│   ├── Jogador.java
│   ├── Peca.java
│   ├── Jogada.java
│   ├── StatusPartida.java
│   ├── Console.java
│   ├── CarregadorJogo.java
│   ├── RepositorioJogadores.java
│   ├── RegraPosicionamento.java
│   ├── PosicaoLivre.java
│   ├── Gravidade.java
│   ├── RegraMovimentacao.java
│   ├── MovimentoOrtogonal.java
│   ├── MovimentoDiagonal.java
│   ├── RegraCaptura.java
│   ├── SemCaptura.java
│   ├── CapturaPorSalto.java
│   ├── CondicaoVitoria.java
│   ├── Alinhamento.java
│   ├── Eliminacao.java
│   ├── AlcancarPosicao.java
│   ├── ExcecaoEngine.java
│   ├── ExcecaoConfiguracaoInvalida.java
│   ├── ExcecaoJogadaInvalida.java
│   └── ExcecaoPosicaoInvalida.java
├── diagrama_classes.md
└── README.md
```

---

## Especificação do Arquivo de Configuração (JSON)

### Chaves Suportadas

* **`game`** *(obrigatório)*: Nome do jogo exibido no terminal.
* **`board`** *(obrigatório)*: Objeto com `"rows"` e `"columns"` (inteiros entre `1` e `99`).
* **`players`** *(obrigatório)*: Objeto com `"count"` (mínimo `2`) e `"symbols"` (lista de caracteres únicos, um por jogador).
* **`initialPieces`** *(opcional; obrigatório em jogos com `movement`)*: Lista de objetos `{"symbol": "A", "row": 0, "col": 1}` (índices base 0).
* **`rules`** *(obrigatório)*:
  * **`placement`**: `"EMPTY_POSITION"` ou `"GRAVITY"` (usado em jogos de posicionamento).
  * **`movement`**: `{"type": "ORTHOGONAL_STEP" | "DIAGONAL_STEP", "maxSteps": 1}` (usado em jogos de movimentação de peças).
  * **`capture`** *(opcional)*: `"NONE"` ou `"JUMP_CAPTURE"` (captura ao saltar sobre peça adversária).
  * **`winCondition`** *(obrigatório)*:
    * `{"type": "ALIGNMENT", "quantity": 3}` — vence quem alinhar `quantity` peças na horizontal, vertical ou diagonal.
    * `{"type": "ELIMINATION"}` — vence quem eliminar todas as peças dos adversários.
    * `{"type": "REACH_POSITION", "row": 0, "col": 4}` — vence quem alcançar a coordenada alvo.
  * **`allowDraw`** *(opcional, padrão `true`)*: Define se tabuleiro cheio encerra a partida em empate.

---

## Como Compilar e Executar

### Pelo Terminal (Linux / macOS)
```bash
mkdir -p out
javac -cp "lib/*" -d out src/*.java
java -cp "out:lib/*" Main
```

### Pelo Terminal (Windows)
```powershell
mkdir out
javac -cp "lib/*" -d out src/*.java
java -cp "out;lib/*" Main
```

### Passando um arquivo diretamente por argumento
```bash
java -cp "out:lib/*" Main games/duelo_captura.json
```

Se nenhum argumento for informado, a Engine lista automaticamente todos os arquivos `.json` disponíveis na pasta `games/` para seleção no terminal.

