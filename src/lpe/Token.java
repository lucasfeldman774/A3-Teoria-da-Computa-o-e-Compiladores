package lpe;

/**
 * Representa um token produzido pelo analisador lexico.
 */
public class Token {

    public final TokenType tipo;
    public final String lexema;
    public final Object valor; // Long, Double, String, Boolean ou null
    public final int linha;

    public Token(TokenType tipo, String lexema, Object valor, int linha) {
        this.tipo = tipo;
        this.lexema = lexema;
        this.valor = valor;
        this.linha = linha;
    }

    @Override
    public String toString() {
        return tipo + "('" + lexema + "', linha " + linha + ")";
    }
}
