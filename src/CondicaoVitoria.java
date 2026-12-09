import java.util.List;

public interface CondicaoVitoria {
    boolean atingida(Tabuleiro tabuleiro, Jogada ultimaJogada, Peca pecaAtual, List<Jogador> todosJogadores);
}