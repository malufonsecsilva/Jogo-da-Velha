import java.util.Objects;

/** qualquer peça ou casa vazia */
public final class Peca {
    public static final Peca VAZIA = new Peca(' ');

    private final char simbolo;

    private Peca(char simbolo) {
        this.simbolo = simbolo;
    }

    public static Peca of(char simbolo) {
        if (simbolo == ' ') {
            return VAZIA;
        }
        return new Peca(simbolo);
    }

    public char getSimbolo() {
        return simbolo;
    }

    public boolean isVazia() {
        return this.simbolo == ' ';
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Peca outra)) return false;
        return simbolo == outra.simbolo;
    }

    @Override
    public int hashCode() {
        return Objects.hash(simbolo);
    }

    @Override
    public String toString() {
        return String.valueOf(simbolo);
    }
}