package lpe;

/**
 * Excecao usada para reportar erros de qualquer etapa do interpretador
 * (lexica, sintatica, semantica ou de execucao). O processamento e
 * interrompido no primeiro erro encontrado.
 */
public class LpeError extends RuntimeException {

    public static final String LEXICO = "LEXICO";
    public static final String SINTATICO = "SINTATICO";
    public static final String SEMANTICO = "SEMANTICO";
    public static final String EXECUCAO = "EXECUCAO";

    public final String categoria;
    public final int linha;

    public LpeError(String categoria, int linha, String mensagem) {
        super(mensagem);
        this.categoria = categoria;
        this.linha = linha;
    }

    /** Mensagem final exibida ao usuario. */
    public String formatada() {
        if (linha > 0) {
            return "Erro " + categoria + " (linha " + linha + "): " + getMessage();
        }
        return "Erro " + categoria + ": " + getMessage();
    }
}
