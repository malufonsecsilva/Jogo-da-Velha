import java.util.List;

public class AlcancarPosicao implements CondicaoVitoria {
    private final int linhaAlvo;
    private final int colunaAlvo;

    public AlcancarPosicao(int linhaAlvo, int colunaAlvo) {
        this.linhaAlvo = linhaAlvo;
        this.colunaAlvo = colunaAlvo;
    }

    @Override
    public boolean atingida(Tabuleiro tabuleiro, Jogada ultimaJogada, Peca pecaAtual, List<Jogador> todosJogadores) {
        return ultimaJogada != null
                && ultimaJogada.getLinha() == linhaAlvo
                && ultimaJogada.getColuna() == colunaAlvo;
    }
}
