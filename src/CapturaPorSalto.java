
    public class CapturaPorSalto implements RegraCaptura {
        @Override
        public void aplicar(Tabuleiro tabuleiro, Jogada jogada, Peca pecaAtual) {
            if (!jogada.possuiOrigem()) {
                return;
            }
            int dLinha = jogada.getLinha() - jogada.getLinhaOrigem();
            int dColuna = jogada.getColuna() - jogada.getColunaOrigem();

            if (Math.abs(dLinha) == 2 || Math.abs(dColuna) == 2) {
                int meioLinha = jogada.getLinhaOrigem() + Integer.signum(dLinha);
                int meioColuna = jogada.getColunaOrigem() + Integer.signum(dColuna);
                Peca pecaMeio = tabuleiro.getPeca(meioLinha, meioColuna);

                if (pecaMeio.isVazia() || pecaMeio.equals(pecaAtual)) {
                    throw new ExcecaoJogadaInvalida("Salto inválido: é preciso pular sobre uma peça adversária.");
                }
                tabuleiro.remover(meioLinha, meioColuna);
            }
        }
    }

