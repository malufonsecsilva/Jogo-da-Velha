import java.util.List;

/** controla a partida. */
public class Jogo {
    private Tabuleiro tabuleiro;
    private final List<Jogador> jogadores;
    private final Console console;
    private int indiceAtual;
    private StatusPartida status;
    private Jogador vencedor;
    private final CarregadorJogo.Configuracao config;

    public Jogo(List<Jogador> jogadores, Console console, CarregadorJogo.Configuracao config) {
        this.jogadores = List.copyOf(jogadores);
        this.console = console;
        this.config = config;
        reiniciar();
    }

    public void reiniciar() {
        this.tabuleiro = new Tabuleiro(config.linhas, config.colunas);
        for (CarregadorJogo.PecaInicial pi : config.pecasIniciais) {
            this.tabuleiro.colocarInicial(pi.linha(), pi.coluna(), pi.peca());
        }
        this.indiceAtual = 0;
        this.status = StatusPartida.EM_ANDAMENTO;
        this.vencedor = null;
    }

    public void iniciar() {
        boolean continuar = true;
        while (continuar) {
            reiniciar();
            jogarPartida();
            continuar = console.perguntarNovaPartida();
        }
        System.out.println("Partida encerrada. Obrigado por jogar!");
    }

    private void jogarPartida() {
        while (status == StatusPartida.EM_ANDAMENTO) {
            tabuleiro.exibir();
            Jogador atual = jogadores.get(indiceAtual);
            Jogada ultimaJogada = executarTurno(atual);
            atualizarStatus(atual, ultimaJogada);
            if (status == StatusPartida.EM_ANDAMENTO) {
                indiceAtual = (indiceAtual + 1) % jogadores.size();
            }
        }
        tabuleiro.exibir();
        if (status == StatusPartida.VITORIA) {
            System.out.println("Vitória de " + vencedor + "!");
        } else {
            System.out.println("Empate!");
        }
    }

    private Jogada executarTurno(Jogador atual) {
        while (true) {
            try {
                if (config.isModoMovimentacao()) {
                    int[] entrada = console.lerJogada(atual, config.movimentacao.instrucao());
                    Jogada jogada = config.movimentacao.resolver(tabuleiro, atual.getPeca(), entrada);
                    config.captura.aplicar(tabuleiro, jogada, atual.getPeca());
                    tabuleiro.mover(jogada);
                    return jogada;
                } else {
                    int[] entrada = console.lerJogada(atual, config.posicionamento.instrucao());
                    Jogada jogada = config.posicionamento.resolver(tabuleiro, entrada);
                    tabuleiro.colocar(jogada, atual.getPeca());
                    return jogada;
                }
            } catch (ExcecaoEngine | IllegalArgumentException e) {
                System.out.println("Jogada inválida: " + e.getMessage());
            }
        }
    }

    private void atualizarStatus(Jogador atual, Jogada ultimaJogada) {
        if (config.condicaoVitoria.atingida(tabuleiro, ultimaJogada, atual.getPeca(), jogadores)) {
            status = StatusPartida.VITORIA;
            vencedor = atual;
        } else if (config.permitirEmpate && tabuleiro.estaCheio()) {
            status = StatusPartida.EMPATE;
        }
    }
}