package lpe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Analisador lexico da LPE.
 * Percorre o codigo-fonte e produz a lista de tokens, ignorando espacos,
 * tabulacoes, quebras de linha e comentarios (// ...).
 */
public class Lexer {

    /** Palavras reservadas e nomes de tipos (sempre em maiusculas). */
    private static final Map<String, TokenType> PALAVRAS = new HashMap<>();

    static {
        PALAVRAS.put("INICIO", TokenType.INICIO);
        PALAVRAS.put("FIM", TokenType.FIM);
        PALAVRAS.put("VAR", TokenType.VAR);
        PALAVRAS.put("ESCREVA", TokenType.ESCREVA);
        PALAVRAS.put("LEIA", TokenType.LEIA);
        PALAVRAS.put("SE", TokenType.SE);
        PALAVRAS.put("ENTAO", TokenType.ENTAO);
        PALAVRAS.put("SENAO", TokenType.SENAO);
        PALAVRAS.put("FIMSE", TokenType.FIMSE);
        PALAVRAS.put("ENQUANTO", TokenType.ENQUANTO);
        PALAVRAS.put("FACA", TokenType.FACA);
        PALAVRAS.put("FIMENQUANTO", TokenType.FIMENQUANTO);
        PALAVRAS.put("VERDADEIRO", TokenType.VERDADEIRO);
        PALAVRAS.put("FALSO", TokenType.FALSO);
        PALAVRAS.put("E", TokenType.E);
        PALAVRAS.put("OU", TokenType.OU);
        PALAVRAS.put("NAO", TokenType.NAO);
        PALAVRAS.put("INTEIRO", TokenType.INTEIRO);
        PALAVRAS.put("REAL", TokenType.REAL);
        PALAVRAS.put("TEXTO", TokenType.TEXTO);
        PALAVRAS.put("LOGICO", TokenType.LOGICO);
    }

    private final String fonte;
    private int pos = 0;
    private int linha = 1;

    public Lexer(String fonte) {
        this.fonte = fonte;
    }

    /** Produz todos os tokens do programa, incluindo o token de fim de arquivo. */
    public List<Token> tokenizar() {
        List<Token> tokens = new ArrayList<>();
        Token t;
        do {
            t = proximoToken();
            tokens.add(t);
        } while (t.tipo != TokenType.FIM_ARQUIVO);
        return tokens;
    }

    private Token proximoToken() {
        pularEspacosEComentarios();

        if (acabou()) {
            return new Token(TokenType.FIM_ARQUIVO, "<fim>", null, linha);
        }

        char c = atual();

        if (Character.isLetter(c)) {
            return lerIdentificadorOuPalavra();
        }
        if (Character.isDigit(c)) {
            return lerNumero();
        }
        if (c == '"') {
            return lerTexto();
        }

        return lerOperador();
    }

    private void pularEspacosEComentarios() {
        while (!acabou()) {
            char c = atual();
            if (c == ' ' || c == '\t' || c == '\r') {
                pos++;
            } else if (c == '\n') {
                pos++;
                linha++;
            } else if (c == '/' && espiar(1) == '/') {
                // comentario de uma linha: ignora ate o fim da linha
                while (!acabou() && atual() != '\n') {
                    pos++;
                }
            } else {
                break;
            }
        }
    }

    private Token lerIdentificadorOuPalavra() {
        int inicio = pos;
        while (!acabou() && (Character.isLetterOrDigit(atual()) || atual() == '_')) {
            pos++;
        }
        String lexema = fonte.substring(inicio, pos);
        TokenType palavra = PALAVRAS.get(lexema.toUpperCase());
        if (palavra != null) {
            Object valor = null;
            if (palavra == TokenType.VERDADEIRO) valor = Boolean.TRUE;
            if (palavra == TokenType.FALSO) valor = Boolean.FALSE;
            return new Token(palavra, lexema, valor, linha);
        }
        return new Token(TokenType.IDENTIFICADOR, lexema, null, linha);
    }

    private Token lerNumero() {
        int inicio = pos;
        while (!acabou() && Character.isDigit(atual())) {
            pos++;
        }
        boolean ehReal = false;
        if (!acabou() && atual() == '.') {
            ehReal = true;
            pos++; // consome o ponto
            if (acabou() || !Character.isDigit(atual())) {
                throw new LpeError(LpeError.LEXICO, linha,
                        "Numero real invalido: deve haver digitos apos o ponto decimal.");
            }
            while (!acabou() && Character.isDigit(atual())) {
                pos++;
            }
        }
        String lexema = fonte.substring(inicio, pos);
        if (ehReal) {
            return new Token(TokenType.NUMERO_REAL, lexema, Double.parseDouble(lexema), linha);
        }
        return new Token(TokenType.NUMERO_INTEIRO, lexema, Long.parseLong(lexema), linha);
    }

    private Token lerTexto() {
        int linhaInicial = linha;
        pos++; // consome a aspa de abertura
        StringBuilder sb = new StringBuilder();
        while (true) {
            if (acabou()) {
                throw new LpeError(LpeError.LEXICO, linhaInicial,
                        "Texto sem aspas de fechamento.");
            }
            char c = atual();
            if (c == '\n') {
                throw new LpeError(LpeError.LEXICO, linhaInicial,
                        "Texto nao pode conter quebra de linha (aspas de fechamento ausentes).");
            }
            if (c == '"') {
                pos++; // consome a aspa de fechamento
                break;
            }
            sb.append(c);
            pos++;
        }
        return new Token(TokenType.TEXTO_LITERAL, sb.toString(), sb.toString(), linhaInicial);
    }

    private Token lerOperador() {
        char c = atual();
        pos++;
        switch (c) {
            case '+':
                return new Token(TokenType.MAIS, "+", null, linha);
            case '-':
                return new Token(TokenType.MENOS, "-", null, linha);
            case '*':
                return new Token(TokenType.MULTIPLICACAO, "*", null, linha);
            case '/':
                return new Token(TokenType.DIVISAO, "/", null, linha);
            case '(':
                return new Token(TokenType.ABRE_PARENTESE, "(", null, linha);
            case ')':
                return new Token(TokenType.FECHA_PARENTESE, ")", null, linha);
            case '=':
                if (atual() == '=') {
                    pos++;
                    return new Token(TokenType.IGUAL, "==", null, linha);
                }
                return new Token(TokenType.IGUAL_DECLARACAO, "=", null, linha);
            case '!':
                if (atual() == '=') {
                    pos++;
                    return new Token(TokenType.DIFERENTE, "!=", null, linha);
                }
                throw new LpeError(LpeError.LEXICO, linha,
                        "Caractere invalido '!' (use '!=' para comparacao de diferenca).");
            case '<':
                if (atual() == '-') {
                    pos++;
                    return new Token(TokenType.ATRIBUICAO, "<-", null, linha);
                }
                if (atual() == '=') {
                    pos++;
                    return new Token(TokenType.MENOR_IGUAL, "<=", null, linha);
                }
                return new Token(TokenType.MENOR, "<", null, linha);
            case '>':
                if (atual() == '=') {
                    pos++;
                    return new Token(TokenType.MAIOR_IGUAL, ">=", null, linha);
                }
                return new Token(TokenType.MAIOR, ">", null, linha);
            default:
                throw new LpeError(LpeError.LEXICO, linha,
                        "Caractere invalido '" + c + "'.");
        }
    }

    // ---------- utilitarios de navegacao ----------

    private boolean acabou() {
        return pos >= fonte.length();
    }

    private char atual() {
        return acabou() ? '\0' : fonte.charAt(pos);
    }

    private char espiar(int deslocamento) {
        int i = pos + deslocamento;
        return i < fonte.length() ? fonte.charAt(i) : '\0';
    }
}
