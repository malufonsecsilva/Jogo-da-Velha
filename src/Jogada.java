public class Jogada {
    private final int linhaOrigem;
    private final int colunaOrigem;
    private final int linha;
    private final int coluna;
    private final boolean possuiOrigem;

    /** construtor se for jogo de posicionamento: jogo da velha, connect 4.. */
    public Jogada(int linha, int coluna) {
        this.linhaOrigem = -1;
        this.colunaOrigem = -1;
        this.linha = linha;
        this.coluna = coluna;
        this.possuiOrigem = false;
    }

    /** construtor se for algum jogo de movimentaçao(partida -> fim) */
    public Jogada(int linhaOrigem, int colunaOrigem, int linhaDestino, int colunaDestino) {
        this.linhaOrigem = linhaOrigem;
        this.colunaOrigem = colunaOrigem;
        this.linha = linhaDestino;
        this.coluna = colunaDestino;
        this.possuiOrigem = true;
    }

    public boolean possuiOrigem() {
        return possuiOrigem;
    }

    public int getLinhaOrigem() {
        return linhaOrigem;
    }

    public int getColunaOrigem() {
        return colunaOrigem;
    }

    public int getLinha() {
        return linha;
    }

    public int getColuna() {
        return coluna;
    }
}