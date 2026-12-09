public class PosicaoLivre implements RegraPosicionamento {
    @Override
    public String instrucao() {
        return "informe linha e coluna (ex: 2 3)";
    }

    @Override
    public Jogada resolver(Tabuleiro tabuleiro, int[] entrada) {
        if (entrada.length != 2) {
            throw new ExcecaoJogadaInvalida("Informe exatamente linha e coluna (ex: 2 3).");
        }
        if (!tabuleiro.dentroDosLimites(entrada[0] - 1, entrada[1] - 1)) {
            throw new ExcecaoPosicaoInvalida("Informe uma linha e uma coluna dentro do tabuleiro.");
        }

        Jogada jogada = new Jogada(entrada[0] - 1, entrada[1] - 1);
        if (!tabuleiro.jogadaValida(jogada)) {
            throw new ExcecaoJogadaInvalida("Essa casa já está ocupada.");
        }

        return jogada;
    }
}