package banco.dao;

/**
 * Versao sem banco de dados.
 * A classe foi mantida apenas para preservar a estrutura original do projeto.
 */
public final class ConexaoDB {
    private static final ConexaoDB INSTANCIA = new ConexaoDB();

    private ConexaoDB() {}

    public static ConexaoDB getInstancia() {
        return INSTANCIA;
    }

    public String getPropriedade(String chave, String valorPadrao) {
        return valorPadrao;
    }
}
