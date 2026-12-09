Diagrama de Classes 
O diagrama abaixo representa a arquitetura orientada a objetos da entrega final, destacando a separação entre o núcleo da Engine (Jogo, Tabuleiro, CarregadorJogo), os contratos polimórficos (RegraPosicionamento, RegraMovimentacao, RegraCaptura, CondicaoVitoria) e a hierarquia de exceções de domínio.
classDiagram
    direction TB

    class Main {
        +main(String[] args) void
        -escolherArquivo(String[] args, Console console) Path
        -prepararJogadores(Configuracao config, Console console, RepositorioJogadores repo) List~Jogador~
    }

    class CarregadorJogo {
        -Gson GSON$
        -Map~String, Supplier~RegraPosicionamento~~ POSICIONAMENTOS$
        -Map~String, Function~JsonObject, RegraMovimentacao~~ MOVIMENTACOES$
        -Map~String, Supplier~RegraCaptura~~ CAPTURAS$
        -Map~String, FabricaCondicaoVitoria~ CONDICOES_VITORIA$
        +carregar(Path arquivo) Configuracao
    }

    class Configuracao {
        +String nome
        +int linhas
        +int colunas
        +List~Peca~ pecasJogadores
        +List~PecaInicial~ pecasIniciais
        +RegraPosicionamento posicionamento
        +RegraMovimentacao movimentacao
        +RegraCaptura captura
        +CondicaoVitoria condicaoVitoria
        +boolean permitirEmpate
        +isModoMovimentacao() boolean
    }

    class Jogo {
        -Tabuleiro tabuleiro
        -List~Jogador~ jogadores
        -Console console
        -int indiceAtual
        -StatusPartida status
        -Jogador vencedor
        -Configuracao config
        +iniciar() void
        +reiniciar() void
        -jogarPartida() void
        -executarTurno(Jogador atual) Jogada
        -atualizarStatus(Jogador atual, Jogada ultimaJogada) void
    }

    class Tabuleiro {
        -int linhas
        -int colunas
        -Peca[][] casas
        +getLinhas() int
        +getColunas() int
        +dentroDosLimites(int linha, int coluna) boolean
        +getPeca(int linha, int coluna) Peca
        +jogadaValida(Jogada jogada) boolean
        +colocar(Jogada jogada, Peca peca) void
        +colocarInicial(int linha, int coluna, Peca peca) void
        +remover(int linha, int coluna) Peca
        +mover(Jogada jogada) void
        +contarPecas(Peca peca) int
        +estaCheio() boolean
        +exibir() void
    }

    class Jogador {
        -String nome
        -Peca peca
        +getNome() String
        +getPeca() Peca
    }

    class Peca {
        +Peca VAZIA$
        -char simbolo
        +of(char simbolo)$ Peca
        +getSimbolo() char
        +isVazia() boolean
    }

    class Jogada {
        -int linhaOrigem
        -int colunaOrigem
        -int linha
        -int coluna
        -boolean possuiOrigem
        +possuiOrigem() boolean
        +getLinhaOrigem() int
        +getColunaOrigem() int
        +getLinha() int
        +getColuna() int
    }

    class StatusPartida {
        <<enumeration>>
        EM_ANDAMENTO
        VITORIA
        EMPATE
    }

    class Console {
        -Scanner scanner
        +lerNome(String mensagem) String
        +lerJogada(Jogador jogador, String instrucao) int[]
        +perguntarNovaPartida() boolean
        +perguntarSimNao(String mensagem) boolean
    }

    class RepositorioJogadores {
        -Path arquivo
        +salvar(List~Jogador~ jogadores) void
        +carregar() List~Jogador~
    }

    class RegraPosicionamento {
        <<interface>>
        +instrucao() String
        +resolver(Tabuleiro tabuleiro, int[] entrada) Jogada
    }

    class PosicaoLivre {
        +instrucao() String
        +resolver(Tabuleiro tabuleiro, int[] entrada) Jogada
    }

    class Gravidade {
        +instrucao() String
        +resolver(Tabuleiro tabuleiro, int[] entrada) Jogada
    }

    class RegraMovimentacao {
        <<interface>>
        +instrucao() String
        +resolver(Tabuleiro tabuleiro, Peca pecaAtual, int[] entrada) Jogada
    }

    class MovimentoOrtogonal {
        -int maxPassos
        +instrucao() String
        +resolver(Tabuleiro tabuleiro, Peca pecaAtual, int[] entrada) Jogada
    }

    class MovimentoDiagonal {
        -int maxPassos
        +instrucao() String
        +resolver(Tabuleiro tabuleiro, Peca pecaAtual, int[] entrada) Jogada
    }

    class RegraCaptura {
        <<interface>>
        +aplicar(Tabuleiro tabuleiro, Jogada jogada, Peca pecaAtual) void
    }

    class SemCaptura {
        +aplicar(Tabuleiro tabuleiro, Jogada jogada, Peca pecaAtual) void
    }

    class CapturaPorSalto {
        +aplicar(Tabuleiro tabuleiro, Jogada jogada, Peca pecaAtual) void
    }

    class CondicaoVitoria {
        <<interface>>
        +atingida(Tabuleiro tabuleiro, Jogada ultimaJogada, Peca pecaAtual, List~Jogador~ todosJogadores) boolean
    }

    class Alinhamento {
        -int quantidade
        +atingida(Tabuleiro tabuleiro, Jogada ultimaJogada, Peca pecaAtual, List~Jogador~ todosJogadores) boolean
    }

    class Eliminacao {
        +atingida(Tabuleiro tabuleiro, Jogada ultimaJogada, Peca pecaAtual, List~Jogador~ todosJogadores) boolean
    }

    class AlcancarPosicao {
        -int linhaAlvo
        -int colunaAlvo
        +atingida(Tabuleiro tabuleiro, Jogada ultimaJogada, Peca pecaAtual, List~Jogador~ todosJogadores) boolean
    }

    class ExcecaoEngine {
        <<RuntimeException>>
    }
    class ExcecaoConfiguracaoInvalida
    class ExcecaoPosicaoInvalida
    class ExcecaoJogadaInvalida

    Main --> CarregadorJogo : carrega configuração
    Main --> Jogo : inicia partida
    Main --> Console : lê entradas
    Main --> RepositorioJogadores : persiste jogadores

    CarregadorJogo +-- Configuracao
    Jogo --> Configuracao : utiliza regras
    Jogo *-- Tabuleiro : gerencia
    Jogo o-- Jogador : gerencia turnos
    Jogo --> StatusPartida : controla estado
    Jogo --> Console : solicita jogada

    Tabuleiro o-- Peca : armazena
    Jogador --> Peca : possui

    Configuracao --> RegraPosicionamento
    Configuracao --> RegraMovimentacao
    Configuracao --> RegraCaptura
    Configuracao --> CondicaoVitoria

    PosicaoLivre ..|> RegraPosicionamento
    Gravidade ..|> RegraPosicionamento

    MovimentoOrtogonal ..|> RegraMovimentacao
    MovimentoDiagonal ..|> RegraMovimentacao

    SemCaptura ..|> RegraCaptura
    CapturaPorSalto ..|> RegraCaptura

    Alinhamento ..|> CondicaoVitoria
    Eliminacao ..|> CondicaoVitoria
    AlcancarPosicao ..|> CondicaoVitoria

    ExcecaoConfiguracaoInvalida --|> ExcecaoEngine
    ExcecaoPosicaoInvalida --|> ExcecaoEngine
    ExcecaoJogadaInvalida --|> ExcecaoEngine
