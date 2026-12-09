
    public class SemCaptura implements RegraCaptura {
        @Override
        public void aplicar(Tabuleiro tabuleiro, Jogada jogada, Peca pecaAtual) {
            if (jogada.possuiOrigem()) {
                int dLinha = Math.abs(jogada.getLinha() - jogada.getLinhaOrigem());
                int dColuna = Math.abs(jogada.getColuna() - jogada.getColunaOrigem());
                if (dLinha > 1 || dColuna > 1) {
                    throw new ExcecaoJogadaInvalida("Saltos de captura não são permitidos neste jogo.");
                }
            }
        }
    }

