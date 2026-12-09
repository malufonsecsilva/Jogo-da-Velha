public interface RegraMovimentacao {
    String instrucao();

    Jogada resolver(Tabuleiro tabuleiro, Peca pecaAtual, int[] entrada);
}
