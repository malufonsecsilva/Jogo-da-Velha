public class ExcecaoConfiguracaoInvalida extends ExcecaoEngine {
    public ExcecaoConfiguracaoInvalida(String mensagem) {
        super(mensagem);

    }
    public ExcecaoConfiguracaoInvalida(String mensagem, Throwable causa){
        super(mensagem, causa);
    }
}
