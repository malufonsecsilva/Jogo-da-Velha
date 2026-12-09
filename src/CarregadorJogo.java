import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Supplier;

public class CarregadorJogo {
    private static final Gson GSON = new GsonBuilder()
            .setStrictness(Strictness.STRICT)
            .create();

    @FunctionalInterface
    public interface FabricaCondicaoVitoria {
        CondicaoVitoria criar(JsonObject config, int linhas, int colunas);
    }

    private static final Map<String, Supplier<RegraPosicionamento>> POSICIONAMENTOS = Map.of(
            "EMPTY_POSITION", PosicaoLivre::new,
            "GRAVITY", Gravidade::new
    );

    private static final Map<String, Function<JsonObject, RegraMovimentacao>> MOVIMENTACOES = Map.of(
            "ORTHOGONAL_STEP", cfg -> new MovimentoOrtogonal(inteiroOpcional(cfg, "maxSteps", 1)),
            "DIAGONAL_STEP", cfg -> new MovimentoDiagonal(inteiroOpcional(cfg, "maxSteps", 1))
    );

    private static final Map<String, Supplier<RegraCaptura>> CAPTURAS = Map.of(
            "NONE", SemCaptura::new,
            "JUMP_CAPTURE", CapturaPorSalto::new
    );

    private static final Map<String, FabricaCondicaoVitoria> CONDICOES_VITORIA = Map.of(
            "ALIGNMENT", (cfg, linhas, colunas) -> {
                int quantidade = inteiro(cfg.get("quantity"), "winCondition.quantity");
                if (quantidade < 2 || quantidade > Math.max(linhas, colunas)) {
                    throw new ExcecaoConfiguracaoInvalida(
                            "A quantidade para vencer (" + quantidade + ") deve caber no tabuleiro.");
                }
                return new Alinhamento(quantidade);
            },
            "ELIMINATION", (cfg, linhas, colunas) -> new Eliminacao(),
            "REACH_POSITION", (cfg, linhas, colunas) -> {
                int row = inteiro(cfg.get("row"), "winCondition.row");
                int col = inteiro(cfg.get("col"), "winCondition.col");
                if (row < 0 || row >= linhas || col < 0 || col >= colunas) {
                    throw new ExcecaoConfiguracaoInvalida(
                            "Posição alvo de vitória fora dos limites do tabuleiro.");
                }
                return new AlcancarPosicao(row, col);
            }
    );

    public record PecaInicial(int linha, int coluna, Peca peca) {}

    public static final class Configuracao {
        public final String nome;
        public final int linhas;
        public final int colunas;
        public final List<Peca> pecasJogadores;
        public final List<PecaInicial> pecasIniciais;
        public final RegraPosicionamento posicionamento;
        public final RegraMovimentacao movimentacao;
        public final RegraCaptura captura;
        public final CondicaoVitoria condicaoVitoria;
        public final boolean permitirEmpate;

        private Configuracao(String nome, int linhas, int colunas,
                             List<Peca> pecasJogadores,
                             List<PecaInicial> pecasIniciais,
                             RegraPosicionamento posicionamento,
                             RegraMovimentacao movimentacao,
                             RegraCaptura captura,
                             CondicaoVitoria condicaoVitoria,
                             boolean permitirEmpate) {
            this.nome = nome;
            this.linhas = linhas;
            this.colunas = colunas;
            this.pecasJogadores = pecasJogadores;
            this.pecasIniciais = pecasIniciais;
            this.posicionamento = posicionamento;
            this.movimentacao = movimentacao;
            this.captura = captura;
            this.condicaoVitoria = condicaoVitoria;
            this.permitirEmpate = permitirEmpate;
        }

        public boolean isModoMovimentacao() {
            return movimentacao != null;
        }
    }

    public Configuracao carregar(Path arquivo) throws IOException {
        JsonObject raiz = GSON.fromJson(Files.readString(arquivo), JsonObject.class);
        if (raiz == null) {
            throw new ExcecaoConfiguracaoInvalida("O arquivo deve conter um objeto JSON.");
        }

        String nome = texto(raiz.get("game"), "game");

        JsonObject tabuleiro = objeto(raiz, "board");
        int linhas = inteiro(tabuleiro.get("rows"), "board.rows");
        int colunas = inteiro(tabuleiro.get("columns"), "board.columns");
        if (linhas < 1 || linhas > 99 || colunas < 1 || colunas > 99) {
            throw new ExcecaoConfiguracaoInvalida(
                    "As dimensões do tabuleiro devem estar entre 1 e 99.");
        }

        JsonObject jogadores = objeto(raiz, "players");
        int qtdJogadores = inteiro(jogadores.get("count"), "players.count");
        if (qtdJogadores < 2) {
            throw new ExcecaoConfiguracaoInvalida("O jogo deve ter pelo menos dois jogadores.");
        }

        JsonElement simbolos = jogadores.get("symbols");
        if (simbolos == null || !simbolos.isJsonArray()) {
            throw new ExcecaoConfiguracaoInvalida("players.symbols deve ser uma lista.");
        }

        JsonArray lista = simbolos.getAsJsonArray();
        if (lista.size() != qtdJogadores) {
            throw new ExcecaoConfiguracaoInvalida(
                    "Informe exatamente " + qtdJogadores + " símbolo(s) em players.symbols.");
        }

        List<Peca> pecasJogadores = new ArrayList<>();
        Set<Peca> unicas = new HashSet<>();
        for (JsonElement elem : lista) {
            Peca p = peca(elem);
            if (!unicas.add(p)) {
                throw new ExcecaoConfiguracaoInvalida("Símbolo duplicado entre jogadores: " + p.getSimbolo());
            }
            pecasJogadores.add(p);
        }

        List<PecaInicial> pecasIniciais = new ArrayList<>();
        if (raiz.has("initialPieces") && !raiz.get("initialPieces").isJsonNull()) {
            if (!raiz.get("initialPieces").isJsonArray()) {
                throw new ExcecaoConfiguracaoInvalida("initialPieces deve ser uma lista.");
            }
            for (JsonElement elem : raiz.getAsJsonArray("initialPieces")) {
                if (!elem.isJsonObject()) {
                    throw new ExcecaoConfiguracaoInvalida("Cada item de initialPieces deve ser um objeto JSON.");
                }
                JsonObject item = elem.getAsJsonObject();
                Peca p = peca(item.get("symbol"));
                if (!unicas.contains(p)) {
                    throw new ExcecaoConfiguracaoInvalida(
                            "Peça inicial usa símbolo não pertencente a nenhum jogador: " + p.getSimbolo());
                }
                int r = inteiro(item.get("row"), "initialPieces.row");
                int c = inteiro(item.get("col"), "initialPieces.col");
                pecasIniciais.add(new PecaInicial(r, c, p));
            }
        }

        JsonObject regras = objeto(raiz, "rules");

        RegraPosicionamento posicionamento = null;
        RegraMovimentacao movimentacao = null;

        if (regras.has("movement") && !regras.get("movement").isJsonNull()) {
            JsonObject movObj = objeto(regras, "movement");
            String tipoMov = texto(movObj.get("type"), "rules.movement.type");
            Function<JsonObject, RegraMovimentacao> criarMov = MOVIMENTACOES.get(tipoMov);
            if (criarMov == null) {
                throw new ExcecaoConfiguracaoInvalida("Regra de movimentação '" + tipoMov + "' não reconhecida.");
            }
            movimentacao = criarMov.apply(movObj);
            if (pecasIniciais.isEmpty()) {
                throw new ExcecaoConfiguracaoInvalida(
                        "Jogos com movimentação exigem 'initialPieces' no arquivo de configuração.");
            }
        } else {
            String tipoPosicao = texto(regras.get("placement"), "rules.placement");
            Supplier<RegraPosicionamento> criarRegra = POSICIONAMENTOS.get(tipoPosicao);
            if (criarRegra == null) {
                throw new ExcecaoConfiguracaoInvalida("Regra de posicionamento '" + tipoPosicao + "' não reconhecida.");
            }
            posicionamento = criarRegra.get();
        }

        RegraCaptura captura = new SemCaptura();
        if (regras.has("capture") && !regras.get("capture").isJsonNull()) {
            String tipoCaptura = texto(regras.get("capture"), "rules.capture");
            Supplier<RegraCaptura> criarCap = CAPTURAS.get(tipoCaptura);
            if (criarCap == null) {
                throw new ExcecaoConfiguracaoInvalida("Regra de captura '" + tipoCaptura + "' não reconhecida.");
            }
            captura = criarCap.get();
        }

        JsonObject vitoria = objeto(regras, "winCondition");
        String tipoVitoria = texto(vitoria.get("type"), "winCondition.type");
        FabricaCondicaoVitoria criarVitoria = CONDICOES_VITORIA.get(tipoVitoria);
        if (criarVitoria == null) {
            throw new ExcecaoConfiguracaoInvalida("Regra de vitória '" + tipoVitoria + "' não reconhecida.");
        }
        CondicaoVitoria condicaoVitoria = criarVitoria.criar(vitoria, linhas, colunas);

        boolean permitirEmpate = !regras.has("allowDraw")
                || (regras.get("allowDraw").isJsonPrimitive() && regras.get("allowDraw").getAsBoolean());

        return new Configuracao(nome, linhas, colunas, pecasJogadores, pecasIniciais,
                posicionamento, movimentacao, captura, condicaoVitoria, permitirEmpate);
    }

    private static JsonObject objeto(JsonObject pai, String campo) {
        JsonElement valor = pai.get(campo);
        if (valor == null || !valor.isJsonObject()) {
            throw new ExcecaoConfiguracaoInvalida(campo + " deve ser um objeto JSON.");
        }
        return valor.getAsJsonObject();
    }

    private static String texto(JsonElement valor, String campo) {
        if (valor == null || !valor.isJsonPrimitive()
                || !valor.getAsJsonPrimitive().isString()
                || valor.getAsString().isBlank()) {
            throw new ExcecaoConfiguracaoInvalida(campo + " deve ser um texto preenchido.");
        }
        return valor.getAsString().trim();
    }

    private static int inteiro(JsonElement valor, String campo) {
        if (valor != null && valor.isJsonPrimitive()
                && valor.getAsJsonPrimitive().isNumber()) {
            try {
                return valor.getAsBigDecimal().intValueExact();
            } catch (ArithmeticException | NumberFormatException e) {
                throw new ExcecaoConfiguracaoInvalida(campo + " deve ser um inteiro.", e);
            }
        }
        throw new ExcecaoConfiguracaoInvalida(campo + " deve ser um inteiro.");
    }

    private static int inteiroOpcional(JsonObject obj, String campo, int padrao) {
        if (!obj.has(campo) || obj.get(campo).isJsonNull()) {
            return padrao;
        }
        int val = inteiro(obj.get(campo), campo);
        if (val < 1) {
            throw new ExcecaoConfiguracaoInvalida(campo + " deve ser maior que zero.");
        }
        return val;
    }

    private static Peca peca(JsonElement valor) {
        String simbolo = texto(valor, "símbolo da peça");
        if (simbolo.length() != 1) {
            throw new ExcecaoConfiguracaoInvalida("Cada símbolo de peça deve ter exatamente 1 caractere.");
        }
        return Peca.of(simbolo.charAt(0));
    }
}