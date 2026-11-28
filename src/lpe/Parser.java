package lpe;

import java.util.ArrayList;
import java.util.List;
import lpe.Ast.Atribuicao;
import lpe.Ast.Binaria;
import lpe.Ast.Declaracao;
import lpe.Ast.Enquanto;
import lpe.Ast.Escreva;
import lpe.Ast.Expr;
import lpe.Ast.Inteiro;
import lpe.Ast.Leia;
import lpe.Ast.Logico;
import lpe.Ast.Nao;
import lpe.Ast.Negativo;
import lpe.Ast.Programa;
import lpe.Ast.Real;
import lpe.Ast.Se;
import lpe.Ast.Stmt;
import lpe.Ast.Texto;
import lpe.Ast.Variavel;

/**
 * Analisador sintatico da LPE (descendente recursivo).
 * Verifica a estrutura do programa e constroi a AST.
 */
public class Parser {

    private final List<Token> tokens;
    private int atual = 0;

    public Parser(List<Token> tokens) {
        this.tokens = tokens;
    }

    /** programa := INICIO listaComandos FIM */
    public Programa parse() {
        consumir(TokenType.INICIO, "Esperado INICIO no inicio do programa.");
        List<Stmt> comandos = listaComandos(TokenType.FIM);
        consumir(TokenType.FIM, "Esperado FIM para encerrar o programa.");
        if (!verificar(TokenType.FIM_ARQUIVO)) {
            throw new LpeError(LpeError.SINTATICO, verAtual().linha,
                    "Conteudo inesperado apos FIM (o programa deve ter um unico bloco principal).");
        }
        return new Programa(comandos);
    }

    // ----------------------------- Comandos -----------------------------

    private List<Stmt> listaComandos(TokenType... paradas) {
        List<Stmt> lista = new ArrayList<>();
        while (!verificar(TokenType.FIM_ARQUIVO) && !contem(paradas, verAtual().tipo)) {
            lista.add(comando());
        }
        return lista;
    }

    private Stmt comando() {
        Token t = verAtual();
        switch (t.tipo) {
            case VAR:
                return declaracao();
            case ESCREVA:
                return escreva();
            case LEIA:
                return leia();
            case SE:
                return se();
            case ENQUANTO:
                return enquanto();
            case IDENTIFICADOR:
                if (verProximo().tipo == TokenType.ATRIBUICAO) {
                    return atribuicao();
                }
                throw new LpeError(LpeError.SINTATICO, t.linha,
                        "Comando invalido comecando com '" + t.lexema + "'.");
            default:
                throw new LpeError(LpeError.SINTATICO, t.linha,
                        "Comando invalido: " + descrever(t) + ".");
        }
    }

    /** declaracao := VAR [tipo] identificador = expressao */
    private Stmt declaracao() {
        Token var = avancar(); // VAR
        String tipo = null;
        String nome;

        if (ehTipo(verAtual().tipo) && verProximo().tipo == TokenType.IDENTIFICADOR) {
            tipo = nomeDoTipo(avancar());
            nome = avancar().lexema;
        } else if (verAtual().tipo == TokenType.IDENTIFICADOR || ehTipo(verAtual().tipo)) {
            nome = avancar().lexema;
        } else {
            throw new LpeError(LpeError.SINTATICO, verAtual().linha,
                    "Esperado identificador na declaracao apos VAR (encontrado: "
                            + descrever(verAtual()) + ").");
        }

        consumir(TokenType.IGUAL_DECLARACAO, "Esperado '=' na declaracao da variavel '" + nome + "'.");
        Expr valor = expressao();
        return new Declaracao(tipo, nome, valor, var.linha);
    }

    /** atribuicao := identificador <- expressao */
    private Stmt atribuicao() {
        Token nome = avancar(); // identificador
        avancar();              // <-
        Expr valor = expressao();
        return new Atribuicao(nome.lexema, valor, nome.linha);
    }

    /** escreva := ESCREVA expressao */
    private Stmt escreva() {
        Token t = avancar();
        Expr valor = expressao();
        return new Escreva(valor, t.linha);
    }

    /** leia := LEIA identificador */
    private Stmt leia() {
        Token t = avancar();
        Token nome = consumir(TokenType.IDENTIFICADOR, "Esperado identificador apos LEIA.");
        return new Leia(nome.lexema, t.linha);
    }

    /** se := SE expressao ENTAO listaComandos SENAO listaComandos FIMSE */
    private Stmt se() {
        Token t = avancar(); // SE
        Expr condicao = expressao();
        consumir(TokenType.ENTAO, "Esperado ENTAO apos a condicao do SE.");
        List<Stmt> entao = listaComandos(TokenType.SENAO, TokenType.FIMSE);
        consumir(TokenType.SENAO, "O bloco SENAO e obrigatorio em toda estrutura SE.");
        List<Stmt> senao = listaComandos(TokenType.FIMSE);
        consumir(TokenType.FIMSE, "Esperado FIMSE para encerrar a estrutura SE.");
        return new Se(condicao, entao, senao, t.linha);
    }

    /** enquanto := ENQUANTO expressao FACA listaComandos FIMENQUANTO */
    private Stmt enquanto() {
        Token t = avancar(); // ENQUANTO
        Expr condicao = expressao();
        consumir(TokenType.FACA, "Esperado FACA apos a condicao do ENQUANTO.");
        List<Stmt> corpo = listaComandos(TokenType.FIMENQUANTO);
        consumir(TokenType.FIMENQUANTO, "Esperado FIMENQUANTO para encerrar a estrutura ENQUANTO.");
        return new Enquanto(condicao, corpo, t.linha);
    }

    // ----------------------------- Expressoes -----------------------------

    private Expr expressao() {
        return ou();
    }

    private Expr ou() {
        Expr e = eLogico();
        while (verificar(TokenType.OU)) {
            Token op = avancar();
            Expr d = eLogico();
            e = new Binaria(TokenType.OU, e, d, op.linha);
        }
        return e;
    }

    private Expr eLogico() {
        Expr e = relacional();
        while (verificar(TokenType.E)) {
            Token op = avancar();
            Expr d = relacional();
            e = new Binaria(TokenType.E, e, d, op.linha);
        }
        return e;
    }

    private Expr relacional() {
        Expr e = aditivo();
        if (ehRelacional(verAtual().tipo)) {
            Token op = avancar();
            Expr d = aditivo();
            return new Binaria(op.tipo, e, d, op.linha);
        }
        return e;
    }

    private Expr aditivo() {
        Expr e = multiplicativo();
        while (verificar(TokenType.MAIS) || verificar(TokenType.MENOS)) {
            Token op = avancar();
            Expr d = multiplicativo();
            e = new Binaria(op.tipo, e, d, op.linha);
        }
        return e;
    }

    private Expr multiplicativo() {
        Expr e = unario();
        while (verificar(TokenType.MULTIPLICACAO) || verificar(TokenType.DIVISAO)) {
            Token op = avancar();
            Expr d = unario();
            e = new Binaria(op.tipo, e, d, op.linha);
        }
        return e;
    }

    private Expr unario() {
        if (verificar(TokenType.NAO)) {
            Token op = avancar();
            return new Nao(unario(), op.linha);
        }
        if (verificar(TokenType.MENOS)) {
            Token op = avancar();
            return new Negativo(unario(), op.linha);
        }
        return primario();
    }

    private Expr primario() {
        Token t = verAtual();
        switch (t.tipo) {
            case NUMERO_INTEIRO:
                avancar();
                return new Inteiro((Long) t.valor, t.linha);
            case NUMERO_REAL:
                avancar();
                return new Real((Double) t.valor, t.linha);
            case TEXTO_LITERAL:
                avancar();
                return new Texto((String) t.valor, t.linha);
            case VERDADEIRO:
                avancar();
                return new Logico(true, t.linha);
            case FALSO:
                avancar();
                return new Logico(false, t.linha);
            case IDENTIFICADOR:
                avancar();
                return new Variavel(t.lexema, t.linha);
            case ABRE_PARENTESE:
                avancar();
                Expr e = expressao();
                consumir(TokenType.FECHA_PARENTESE, "Esperado ')' para fechar a expressao.");
                return e;
            default:
                throw new LpeError(LpeError.SINTATICO, t.linha,
                        "Esperado uma expressao (encontrado: " + descrever(t) + ").");
        }
    }

    // ----------------------------- Auxiliares -----------------------------

    private boolean ehRelacional(TokenType t) {
        return t == TokenType.IGUAL || t == TokenType.DIFERENTE
                || t == TokenType.MAIOR || t == TokenType.MENOR
                || t == TokenType.MAIOR_IGUAL || t == TokenType.MENOR_IGUAL;
    }

    private boolean ehTipo(TokenType t) {
        return t == TokenType.INTEIRO || t == TokenType.REAL
                || t == TokenType.TEXTO || t == TokenType.LOGICO;
    }

    private String nomeDoTipo(Token t) {
        switch (t.tipo) {
            case INTEIRO: return "inteiro";
            case REAL:   return "real";
            case TEXTO:  return "texto";
            case LOGICO: return "logico";
            default:     return null;
        }
    }

    private boolean contem(TokenType[] arr, TokenType t) {
        for (TokenType x : arr) {
            if (x == t) {
                return true;
            }
        }
        return false;
    }

    private Token verAtual() {
        return tokens.get(atual);
    }

    private Token verProximo() {
        int i = atual + 1;
        return (i < tokens.size()) ? tokens.get(i) : tokens.get(tokens.size() - 1);
    }

    private boolean verificar(TokenType t) {
        return verAtual().tipo == t;
    }

    private Token avancar() {
        Token t = verAtual();
        if (!verificar(TokenType.FIM_ARQUIVO)) {
            atual++;
        }
        return t;
    }

    private Token consumir(TokenType t, String mensagem) {
        if (verificar(t)) {
            return avancar();
        }
        throw new LpeError(LpeError.SINTATICO, verAtual().linha,
                mensagem + " (encontrado: " + descrever(verAtual()) + ")");
    }

    private String descrever(Token t) {
        if (t.tipo == TokenType.FIM_ARQUIVO) {
            return "fim do arquivo";
        }
        if (t.tipo == TokenType.IDENTIFICADOR) {
            return "identificador '" + t.lexema + "'";
        }
        return "'" + t.lexema + "'";
    }
}
