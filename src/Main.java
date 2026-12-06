import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import com.google.gson.JsonParseException;

public class Main {
    public static void main(String[] args) {
        String caminho = args.length == 0 ? "games/jogo_da_velha.json" : args[0];

        CarregadorJogo.Configuracao config;
            try {
                config = new CarregadorJogo().carregar(Path.of(caminho));
            } catch (IOException | JsonParseException | IllegalArgumentException e) {
                System.out.println("Erro ao carregar o jogo: " + e.getMessage());
                return;
            }

        Console console = new Console();
        RepositorioJogadores repo = new RepositorioJogadores(Path.of("jogadores.json"));

        System.out.println("=== " + config.nome + " ===");

        List<Jogador> salvos = carregarSalvos(repo);
        boolean pecasCompativeis = salvos.size() == 2
            && salvos.get(0).getPeca() == config.peca1
            && salvos.get(1).getPeca() == config.peca2;

        boolean reutilizar = pecasCompativeis && console.perguntarSimNao("Usar os jogadores da última partida (" + salvos.get(0) + " e " + salvos.get(1) + ")? (s/n): ");

        Jogador j1;
        Jogador j2;
        if (reutilizar) {
            j1 = salvos.get(0);
            j2 = salvos.get(1);
        } else {
            j1 = new Jogador(console.lerNome(
                "Nome do Jogador 1 (" + config.peca1.getSimbolo() + "): "), config.peca1);
            j2 = new Jogador(console.lerNome(
                "Nome do Jogador 2 (" + config.peca2.getSimbolo() + "): "), config.peca2);
            salvar(repo, j1, j2);
        }

        new Jogo(j1, j2, console, config.linhas, config.colunas, config.posicionamento, config.condicaoVitoria).iniciar();
    }

    private static List<Jogador> carregarSalvos(RepositorioJogadores repo) {
        try {
            return repo.carregar();
        } catch (IOException e) {
            System.out.println("Não foi possível ler os jogadores salvos: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    private static void salvar(RepositorioJogadores repo, Jogador j1, Jogador j2) {
        try {
            repo.salvar(List.of(j1, j2));
        } catch (IOException e) {
            System.out.println("Não foi possível salvar os jogadores: " + e.getMessage());
        }
    }
}