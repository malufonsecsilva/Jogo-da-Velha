public class Gravidade implements RegraPosicionamento {
    @Override
    public String instrucao() {
        return "informe a coluna (ex: 3)";
    }

    @Override
    public Jogada resolver(Tabuleiro tabuleiro, int[] entrada) {
        if (entrada.length != 1) {
            throw new ExcecaoJogadaInvalida("Informe apenas o número da coluna (ex: 3).");
        }
        if (entrada[0] < 1 || entrada[0] > tabuleiro.getColunas()) {
            throw new ExcecaoPosicaoInvalida("Informe uma coluna dentro do tabuleiro.");
        }

        int coluna = entrada[0] - 1;
        for (int linha = tabuleiro.getLinhas() - 1; linha >= 0; linha--) {
            Jogada jogada = new Jogada(linha, coluna);
            if (tabuleiro.jogadaValida(jogada)) {
                return jogada;
            }
        }

        throw new ExcecaoJogadaInvalida("Essa coluna está cheia.");
    }
}