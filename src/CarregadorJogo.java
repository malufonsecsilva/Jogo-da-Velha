import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.Strictness;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.function.Supplier;

public class CarregadorJogo {
    private static final Gson GSON = new GsonBuilder()
            .setStrictness(Strictness.STRICT)
            .create();

    private static final Map<String, Supplier<RegraPosicionamento>> POSICIONAMENTOS =
            Map.of(
                    "EMPTY_POSITION", PosicaoLivre::new,
                    "GRAVITY", Gravidade::new
            );

    public static final class Configuracao {
        public final String nome;
        public final int linhas;
        public final int colunas;
        public final Peca peca1;
        public final Peca peca2;
        public final RegraPosicionamento posicionamento;
        public final CondicaoVitoria condicaoVitoria;

        private Configuracao(String nome, int linhas, int colunas,
                             Peca peca1, Peca peca2,
                             RegraPosicionamento posicionamento,
                             CondicaoVitoria condicaoVitoria) {
            this.nome = nome;
            this.linhas = linhas;
            this.colunas = colunas;
            this.peca1 = peca1;
            this.peca2 = peca2;
            this.posicionamento = posicionamento;
            this.condicaoVitoria = condicaoVitoria;
        }
    }

    public Configuracao carregar(Path arquivo) throws IOException {
        JsonObject raiz = GSON.fromJson(Files.readString(arquivo), JsonObject.class);
        if (raiz == null) {
            throw new IllegalArgumentException("O arquivo deve conter um objeto JSON.");
        }

        String nome = texto(raiz.get("game"), "game");

        JsonObject tabuleiro = objeto(raiz, "board");
        int linhas = inteiro(tabuleiro.get("rows"), "board.rows");
        int colunas = inteiro(tabuleiro.get("columns"), "board.columns");
        if (linhas < 1 || linhas > 99 || colunas < 1 || colunas > 99) {
            throw new IllegalArgumentException(
                    "As dimensões do tabuleiro devem estar entre 1 e 99.");
        }

        JsonObject jogadores = objeto(raiz, "players");
        if (inteiro(jogadores.get("count"), "players.count") != 2) {
            throw new IllegalArgumentException("O jogo deve ter dois jogadores.");
        }

        JsonElement simbolos = jogadores.get("symbols");
        if (simbolos == null || !simbolos.isJsonArray()) {
            throw new IllegalArgumentException("players.symbols deve ser uma lista.");
        }

        JsonArray lista = simbolos.getAsJsonArray();
        if (lista.size() != 2) {
            throw new IllegalArgumentException("Informe um símbolo para cada jogador.");
        }

        Peca peca1 = peca(lista.get(0));
        Peca peca2 = peca(lista.get(1));
        if (peca1 == peca2) {
            throw new IllegalArgumentException("Os símbolos devem ser diferentes.");
        }

        JsonObject regras = objeto(raiz, "rules");
        String tipoPosicao = texto(regras.get("placement"), "rules.placement");
        Supplier<RegraPosicionamento> criarRegra = POSICIONAMENTOS.get(tipoPosicao);
        if (criarRegra == null) {
            throw new IllegalArgumentException(
                    "Regra de posicionamento desconhecida: " + tipoPosicao);
        }

        JsonObject vitoria = objeto(regras, "winCondition");
        String tipoVitoria = texto(vitoria.get("type"), "winCondition.type");
        if (!tipoVitoria.equals("ALIGNMENT")) {
            throw new IllegalArgumentException(
                    "Condição de vitória desconhecida: " + tipoVitoria);
        }

        int quantidade = inteiro(vitoria.get("quantity"), "winCondition.quantity");
        if (quantidade < 1 || quantidade > Math.max(linhas, colunas)) {
            throw new IllegalArgumentException(
                    "A quantidade para vencer deve caber no tabuleiro.");
        }

        return new Configuracao(nome, linhas, colunas, peca1, peca2,
                criarRegra.get(), new Alinhamento(quantidade));
    }

    private JsonObject objeto(JsonObject pai, String campo) {
        JsonElement valor = pai.get(campo);
        if (valor == null || !valor.isJsonObject()) {
            throw new IllegalArgumentException(campo + " deve ser um objeto JSON.");
        }
        return valor.getAsJsonObject();
    }

    private String texto(JsonElement valor, String campo) {
        if (valor == null || !valor.isJsonPrimitive()
                || !valor.getAsJsonPrimitive().isString()
                || valor.getAsString().isBlank()) {
            throw new IllegalArgumentException(campo + " deve ser um texto preenchido.");
        }
        return valor.getAsString();
    }

    private int inteiro(JsonElement valor, String campo) {
        if (valor != null && valor.isJsonPrimitive()
                && valor.getAsJsonPrimitive().isNumber()) {
            try {
                return valor.getAsBigDecimal().intValueExact();
            } catch (ArithmeticException | NumberFormatException e) {
                throw new IllegalArgumentException(campo + " deve ser um inteiro.", e);
            }
        }
        throw new IllegalArgumentException(campo + " deve ser um inteiro.");
    }

    private Peca peca(JsonElement valor) {
        String simbolo = texto(valor, "players.symbols");
        if (simbolo.equals("X")) {
            return Peca.X;
        }
        if (simbolo.equals("O")) {
            return Peca.O;
        }
        throw new IllegalArgumentException("Os símbolos disponíveis são X e O.");
    }
}