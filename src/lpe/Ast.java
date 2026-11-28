package lpe;

import java.util.List;

/**
 * Arvore Sintatica Abstrata (AST) da LPE.
 * Cada classe interna representa um elemento da linguagem.
 */
public final class Ast {

    private Ast() {
    }

    /** Elemento que conhece a linha onde aparece no codigo-fonte. */
    public interface No {
        int linha();
    }

    /** Um comando (instrucao) da linguagem. */
    public interface Stmt extends No {
    }

    /** Uma expressao da linguagem. */
    public interface Expr extends No {
    }

    /** Programa completo: lista de comandos entre INICIO e FIM. */
    public static final class Programa {
        public final List<Stmt> comandos;

        public Programa(List<Stmt> comandos) {
            this.comandos = comandos;
        }
    }

    /** Declaracao de variavel: VAR [tipo] nome = expressao. */
    public static final class Declaracao implements Stmt {
        public final String tipo;   // null quando o tipo e inferido do valor
        public final String nome;
        public final Expr valor;
        private final int linha;

        public Declaracao(String tipo, String nome, Expr valor, int linha) {
            this.tipo = tipo;
            this.nome = nome;
            this.valor = valor;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    /** Atribuicao: nome <- expressao. */
    public static final class Atribuicao implements Stmt {
        public final String nome;
        public final Expr valor;
        private final int linha;

        public Atribuicao(String nome, Expr valor, int linha) {
            this.nome = nome;
            this.valor = valor;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    /** Saida: ESCREVA expressao. */
    public static final class Escreva implements Stmt {
        public final Expr valor;
        private final int linha;

        public Escreva(Expr valor, int linha) {
            this.valor = valor;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    /** Entrada: LEIA nome. */
    public static final class Leia implements Stmt {
        public final String nome;
        private final int linha;

        public Leia(String nome, int linha) {
            this.nome = nome;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    /** Condicional: SE ... ENTAO ... SENAO ... FIMSE. */
    public static final class Se implements Stmt {
        public final Expr condicao;
        public final List<Stmt> entao;
        public final List<Stmt> senao;
        private final int linha;

        public Se(Expr condicao, List<Stmt> entao, List<Stmt> senao, int linha) {
            this.condicao = condicao;
            this.entao = entao;
            this.senao = senao;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    /** Repeticao: ENQUANTO ... FACA ... FIMENQUANTO. */
    public static final class Enquanto implements Stmt {
        public final Expr condicao;
        public final List<Stmt> corpo;
        private final int linha;

        public Enquanto(Expr condicao, List<Stmt> corpo, int linha) {
            this.condicao = condicao;
            this.corpo = corpo;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    // ----------------------------- Expressoes -----------------------------

    public static final class Inteiro implements Expr {
        public final long valor;
        private final int linha;

        public Inteiro(long valor, int linha) {
            this.valor = valor;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    public static final class Real implements Expr {
        public final double valor;
        private final int linha;

        public Real(double valor, int linha) {
            this.valor = valor;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    public static final class Texto implements Expr {
        public final String valor;
        private final int linha;

        public Texto(String valor, int linha) {
            this.valor = valor;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    public static final class Logico implements Expr {
        public final boolean valor;
        private final int linha;

        public Logico(boolean valor, int linha) {
            this.valor = valor;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    public static final class Variavel implements Expr {
        public final String nome;
        private final int linha;

        public Variavel(String nome, int linha) {
            this.nome = nome;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    /** Negacao aritmetica unaria: -expressao. */
    public static final class Negativo implements Expr {
        public final Expr operando;
        private final int linha;

        public Negativo(Expr operando, int linha) {
            this.operando = operando;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    /** Negacao logica: NAO expressao. */
    public static final class Nao implements Expr {
        public final Expr operando;
        private final int linha;

        public Nao(Expr operando, int linha) {
            this.operando = operando;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }

    /** Operacao binaria: esq operador dir. */
    public static final class Binaria implements Expr {
        public final TokenType op;
        public final Expr esq;
        public final Expr dir;
        private final int linha;

        public Binaria(TokenType op, Expr esq, Expr dir, int linha) {
            this.op = op;
            this.esq = esq;
            this.dir = dir;
            this.linha = linha;
        }

        public int linha() { return linha; }
    }
}
