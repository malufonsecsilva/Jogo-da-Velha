import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Stream;

public class Main {
    public static void main(String[] args) {
        Console console = new Console();
        Path caminhoArquivo = escolherArquivo(args, console);
        if (caminhoArquivo == null) {
            return;
        }

        CarregadorJogo.Configuracao config;
        try {
            config = new CarregadorJogo().carregar(caminhoArquivo);
        } catch (IOException | JsonParseException | ExcecaoEngine | IllegalArgumentException e) {
            System.out.println("Erro ao carregar o jogo:");
            System.out.println(e.getMessage());
            return;
        }

        RepositorioJogadores repo = new RepositorioJogadores(Path.of("jogadores.json"));
        System.out.println("=== " + config.nome + " ===");

        List<Jogador> jogadores = prepararJogadores(config, console, repo);
        new Jogo(jogadores, console, config).iniciar();
    }

    private static Path escolherArquivo(String[] args, Console console) {
        if (args.length > 0) {
            return Path.of(args[0]);
        }

        Path pastaGames = Path.of("games");
        if (!Files.isDirectory(pastaGames)) {
            System.out.println("Erro ao carregar o jogo:\nPasta 'games/' não encontrada.");
            return null;
        }

        List<Path> arquivos;
        try (Stream<Path> stream = Files.list(pastaGames)) {
            arquivos = stream
                    .filter(p -> p.toString().endsWith(".json"))
                    .sorted(Comparator.comparing(p -> p.getFileName().toString()))
                    .toList();
        } catch (IOException e) {
            System.out.println("Erro ao ler a pasta 'games/': " + e.getMessage());
            return null;
        }

        if (arquivos.isEmpty()) {
            System.out.println("Nenhum arquivo .json encontrado em 'games/'.");
            return null;
        }

        System.out.println("Selecione o jogo:");
        for (int i = 0; i < arquivos.size(); i++) {
            System.out.println((i + 1) + " - " + arquivos.get(i).getFileName());
        }

        while (true) {
            try {
                int[] escolha = console.lerJogada(
                        new Jogador("Menu", Peca.VAZIA), "digite o número do jogo");
                if (escolha.length == 1 && escolha[0] >= 1 && escolha[0] <= arquivos.size()) {
                    return arquivos.get(escolha[0] - 1);
                }
            } catch (IllegalArgumentException ignored) {
            }
            System.out.println("Opção inválida. Escolha entre 1 e " + arquivos.size() + ".");
        }
    }

    private static List<Jogador> prepararJogadores(CarregadorJogo.Configuracao config,
                                                   Console console,
                                                   RepositorioJogadores repo) {
        List<Jogador> salvos = carregarSalvos(repo);
        boolean compativeis = salvos.size() == config.pecasJogadores.size();
        for (int i = 0; compativeis && i < salvos.size(); i++) {
            if (!salvos.get(i).getPeca().equals(config.pecasJogadores.get(i))) {
                compativeis = false;
            }
        }

        if (compativeis && console.perguntarSimNao(
                "Usar os jogadores da última partida (" + salvos + ")? (s/n): ")) {
            return salvos;
        }

        List<Jogador> novos = new ArrayList<>();
        for (int i = 0; i < config.pecasJogadores.size(); i++) {
            Peca peca = config.pecasJogadores.get(i);
            String nome = console.lerNome("Nome do Jogador " + (i + 1) + " (" + peca.getSimbolo() + "): ");
            novos.add(new Jogador(nome, peca));
        }
        salvar(repo, novos);
        return novos;
    }

    private static List<Jogador> carregarSalvos(RepositorioJogadores repo) {
        try {
            return repo.carregar();
        } catch (IOException e) {
            return new ArrayList<>();
        }
    }

    private static void salvar(RepositorioJogadores repo, List<Jogador> jogadores) {
        try {
            repo.salvar(jogadores);
        } catch (IOException e) {
            System.out.println("Não foi possível salvar os jogadores: " + e.getMessage());
        }
    }
}