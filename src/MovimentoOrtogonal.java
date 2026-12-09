
    public class MovimentoOrtogonal implements RegraMovimentacao {
        private final int maxPassos;

        public MovimentoOrtogonal(int maxPassos) {
            this.maxPassos = maxPassos;
        }

        @Override
        public String instrucao() {
            return "informe origem e destino: linOrig colOrig linDest colDest (ex: 1 2 2 2)";
        }

        @Override
        public Jogada resolver(Tabuleiro tabuleiro, Peca pecaAtual, int[] entrada) {
            if (entrada.length != 4) {
                throw new ExcecaoJogadaInvalida("Informe 4 números: linhaOrigem colunaOrigem linhaDestino colunaDestino.");
            }

            int lOrig = entrada[0] - 1;
            int cOrig = entrada[1] - 1;
            int lDest = entrada[2] - 1;
            int cDest = entrada[3] - 1;

            if (!tabuleiro.dentroDosLimites(lOrig, cOrig) || !tabuleiro.dentroDosLimites(lDest, cDest)) {
                throw new ExcecaoPosicaoInvalida("Origem ou destino fora dos limites do tabuleiro.");
            }
            if (!tabuleiro.getPeca(lOrig, cOrig).equals(pecaAtual)) {
                throw new ExcecaoJogadaInvalida("Você não possui uma peça na posição de origem.");
            }
            if (!tabuleiro.getPeca(lDest, cDest).isVazia()) {
                throw new ExcecaoJogadaInvalida("A casa de destino já está ocupada.");
            }

            int dLinha = Math.abs(lDest - lOrig);
            int dColuna = Math.abs(cDest - cOrig);
            boolean ortogonal = (dLinha == 0 && dColuna > 0) || (dColuna == 0 && dLinha > 0);
            int passos = Math.max(dLinha, dColuna);

            if (!ortogonal || (passos > maxPassos && passos != 2)) {
                throw new ExcecaoJogadaInvalida(
                        "Movimento ortogonal inválido (máximo de " + maxPassos + " casa(s), ou salto de captura).");
            }

            return new Jogada(lOrig, cOrig, lDest, cDest);
        }
    }

