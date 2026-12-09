import java.util.Objects;

public class Tabuleiro {
    private final int linhas;
    private final int colunas;
    private final Peca[][] casas;

    public Tabuleiro(int linhas, int colunas) {
        this.linhas = linhas;
        this.colunas = colunas;
        this.casas = new Peca[linhas][colunas];

        for (int linha = 0; linha < linhas; linha++) {
            for (int coluna = 0; coluna < colunas; coluna++) {
                casas[linha][coluna] = Peca.VAZIA;
            }
        }
    }

    public int getLinhas() {
        return linhas;
    }

    public int getColunas() {
        return colunas;
    }

    public boolean dentroDosLimites(Jogada jogada) {
        return dentroDosLimites(jogada.getLinha(), jogada.getColuna());
    }

    public boolean dentroDosLimites(int linha, int coluna) {
        return linha >= 0 && linha < linhas
                && coluna >= 0 && coluna < colunas;
    }

    public Peca getPeca(int linha, int coluna) {
        if (!dentroDosLimites(linha, coluna)) {
            throw new ExcecaoPosicaoInvalida(
                    "Posição fora dos limites do tabuleiro (" + linhas + "x" + colunas + ").");
        }
        return casas[linha][coluna];
    }

    public boolean jogadaValida(Jogada jogada) {
        return dentroDosLimites(jogada)
                && Objects.equals(casas[jogada.getLinha()][jogada.getColuna()], Peca.VAZIA);
    }

    public void colocar(Jogada jogada, Peca peca) {
        if (!jogadaValida(jogada)) {
            throw new ExcecaoJogadaInvalida("Posição inválida ou já ocupada.");
        }
        casas[jogada.getLinha()][jogada.getColuna()] = peca;
    }

    public void colocarInicial(int linha, int coluna, Peca peca) {
        if (!dentroDosLimites(linha, coluna)) {
            throw new ExcecaoConfiguracaoInvalida(
                    "Peça inicial fora dos limites: (" + (linha + 1) + ", " + (coluna + 1) + ").");
        }
        if (!casas[linha][coluna].isVazia()) {
            throw new ExcecaoConfiguracaoInvalida(
                    "Posição inicial duplicada: (" + (linha + 1) + ", " + (coluna + 1) + ").");
        }
        casas[linha][coluna] = peca;
    }

    public Peca remover(int linha, int coluna) {
        Peca removida = getPeca(linha, coluna);
        casas[linha][coluna] = Peca.VAZIA;
        return removida;
    }

    public void mover(Jogada jogada) {
        if (!jogada.possuiOrigem()) {
            throw new ExcecaoJogadaInvalida("Movimento exige origem e destino.");
        }
        Peca peca = remover(jogada.getLinhaOrigem(), jogada.getColunaOrigem());
        colocar(jogada, peca);
    }

    public int contarPecas(Peca peca) {
        int total = 0;
        for (int l = 0; l < linhas; l++) {
            for (int c = 0; c < colunas; c++) {
                if (Objects.equals(casas[l][c], peca)) {
                    total++;
                }
            }
        }
        return total;
    }

    public boolean estaCheio() {
        for (Peca[] linha : casas) {
            for (Peca peca : linha) {
                if (peca.isVazia()) {
                    return false;
                }
            }
        }
        return true;
    }

    public void exibir() {
        System.out.println();
        System.out.print("    ");

        for (int coluna = 1; coluna <= colunas; coluna++) {
            System.out.printf(" %2d ", coluna);
        }
        System.out.println();

        String separador = "    " + "+---".repeat(colunas) + "+";

        for (int linha = 0; linha < linhas; linha++) {
            System.out.println(separador);
            System.out.printf("%3d |", linha + 1);

            for (int coluna = 0; coluna < colunas; coluna++) {
                System.out.printf(" %c |", casas[linha][coluna].getSimbolo());
            }
            System.out.println();
        }
        System.out.println(separador);
    }
}