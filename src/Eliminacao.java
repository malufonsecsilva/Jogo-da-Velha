
    import java.util.List;

    public class Eliminacao implements CondicaoVitoria {
        @Override
        public boolean atingida(Tabuleiro tabuleiro, Jogada ultimaJogada, Peca pecaAtual, List<Jogador> todosJogadores) {
            for (Jogador jogador : todosJogadores) {
                if (!jogador.getPeca().equals(pecaAtual)
                        && tabuleiro.contarPecas(jogador.getPeca()) > 0) {
                    return false;
                }
            }
            return true;
        }
    }

