public class ExcecaoEngine extends RuntimeException {
    public ExcecaoEngine(String mensagem){
        super(mensagem);
    }
    public ExcecaoEngine(String mensagem, Throwable causa) {
        super(mensagem, causa);
    }

}
