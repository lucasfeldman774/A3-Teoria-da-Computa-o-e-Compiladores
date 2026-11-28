package lpe;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import lpe.Ast.Atribuicao;
import lpe.Ast.Binaria;
import lpe.Ast.Declaracao;
import lpe.Ast.Enquanto;
import lpe.Ast.Escreva;
import lpe.Ast.Expr;
import lpe.Ast.Leia;
import lpe.Ast.Nao;
import lpe.Ast.Negativo;
import lpe.Ast.Programa;
import lpe.Ast.Se;
import lpe.Ast.Stmt;
import lpe.Ast.Variavel;

/**
 * Executor (interpretador) da LPE.
 * Percorre a AST executando os comandos na ordem em que aparecem.
 * Interrompe no primeiro erro de execucao encontrado.
 */
public class Interpreter {

    private final Map<String, Valor> memoria = new HashMap<>();
    private final BufferedReader entrada;

    public Interpreter(BufferedReader entrada) {
        this.entrada = entrada;
    }

    public void executar(Programa programa) {
        for (Stmt s : programa.comandos) {
            executarComando(s);
        }
    }

    private void executarComando(Stmt s) {
        if (s instanceof Declaracao) {
            Declaracao d = (Declaracao) s;
            memoria.put(d.nome.toUpperCase(), avaliar(d.valor));

        } else if (s instanceof Atribuicao) {
            Atribuicao a = (Atribuicao) s;
            memoria.put(a.nome.toUpperCase(), avaliar(a.valor));

        } else if (s instanceof Escreva) {
            System.out.println(avaliar(((Escreva) s).valor).formatar());

        } else if (s instanceof Leia) {
            executarLeia((Leia) s);

        } else if (s instanceof Se) {
            Se se = (Se) s;
            boolean condicao = (Boolean) avaliar(se.condicao).dado;
            Iterable<Stmt> bloco = condicao ? se.entao : se.senao;
            for (Stmt b : bloco) {
                executarComando(b);
            }

        } else if (s instanceof Enquanto) {
            Enquanto en = (Enquanto) s;
            while ((Boolean) avaliar(en.condicao).dado) {
                for (Stmt b : en.corpo) {
                    executarComando(b);
                }
            }
        }
    }

    private void executarLeia(Leia l) {
        String chave = l.nome.toUpperCase();
        Valor atual = memoria.get(chave);
        if (atual == null) {
            throw new LpeError(LpeError.EXECUCAO, l.linha(),
                    "A variavel '" + l.nome + "' nao possui valor antes do LEIA.");
        }

        String texto = null;
        try {
            texto = entrada.readLine();
        } catch (IOException e) {
            throw new LpeError(LpeError.EXECUCAO, l.linha(),
                    "Falha ao ler a entrada do usuario.");
        }
        if (texto == null) {
            throw new LpeError(LpeError.EXECUCAO, l.linha(),
                    "Nenhuma entrada foi informada para a variavel '" + l.nome + "'.");
        }
        texto = texto.trim();

        Valor novo;
        if (atual.numerico()) {
            novo = converterNumero(texto, l);
        } else if (atual.tipo == Tipo.TEXTO) {
            novo = Valor.texto(texto);
        } else {
            if (texto.equalsIgnoreCase("VERDADEIRO")) {
                novo = Valor.logico(true);
            } else if (texto.equalsIgnoreCase("FALSO")) {
                novo = Valor.logico(false);
            } else {
                throw new LpeError(LpeError.EXECUCAO, l.linha(),
                        "Entrada '" + texto + "' incompativel com a variavel logica '" + l.nome + "'.");
            }
        }
        memoria.put(chave, novo);
    }

    private Valor converterNumero(String texto, Leia l) {
        try {
            return Valor.inteiro(Long.parseLong(texto));
        } catch (NumberFormatException e1) {
            try {
                return Valor.real(Double.parseDouble(texto));
            } catch (NumberFormatException e2) {
                throw new LpeError(LpeError.EXECUCAO, l.linha(),
                        "Entrada '" + texto + "' incompativel com a variavel numerica '" + l.nome + "'.");
            }
        }
    }

    // ------------------------ avaliacao de expressoes ------------------------

    private Valor avaliar(Expr e) {
        if (e instanceof Ast.Inteiro) {
            return Valor.inteiro(((Ast.Inteiro) e).valor);
        }
        if (e instanceof Ast.Real) {
            return Valor.real(((Ast.Real) e).valor);
        }
        if (e instanceof Ast.Texto) {
            return Valor.texto(((Ast.Texto) e).valor);
        }
        if (e instanceof Ast.Logico) {
            return Valor.logico(((Ast.Logico) e).valor);
        }
        if (e instanceof Variavel) {
            Variavel v = (Variavel) e;
            Valor valor = memoria.get(v.nome.toUpperCase());
            if (valor == null) {
                throw new LpeError(LpeError.EXECUCAO, v.linha(),
                        "A variavel '" + v.nome + "' foi usada sem ter recebido valor.");
            }
            return valor;
        }
        if (e instanceof Negativo) {
            Valor o = avaliar(((Negativo) e).operando);
            return o.tipo == Tipo.INTEIRO
                    ? Valor.inteiro(-o.comoInteiro())
                    : Valor.real(-o.comoReal());
        }
        if (e instanceof Nao) {
            return Valor.logico(!(Boolean) avaliar(((Nao) e).operando).dado);
        }
        return avaliarBinaria((Binaria) e);
    }

    private Valor avaliarBinaria(Binaria b) {
        Valor l = avaliar(b.esq);
        Valor r = avaliar(b.dir);

        switch (b.op) {
            case MAIS:
                return somar(l, r, true);
            case MENOS:
                return somar(l, r, false);
            case MULTIPLICACAO:
                if (l.tipo == Tipo.REAL || r.tipo == Tipo.REAL) {
                    return Valor.real(l.comoReal() * r.comoReal());
                }
                return Valor.inteiro(l.comoInteiro() * r.comoInteiro());
            case DIVISAO: {
                double divisor = r.comoReal();
                if (divisor == 0.0) {
                    throw new LpeError(LpeError.EXECUCAO, b.linha(), "Divisao por zero.");
                }
                return Valor.real(l.comoReal() / divisor);
            }
            case MAIOR:
                return Valor.logico(l.comoReal() > r.comoReal());
            case MENOR:
                return Valor.logico(l.comoReal() < r.comoReal());
            case MAIOR_IGUAL:
                return Valor.logico(l.comoReal() >= r.comoReal());
            case MENOR_IGUAL:
                return Valor.logico(l.comoReal() <= r.comoReal());
            case IGUAL:
                return Valor.logico(iguais(l, r));
            case DIFERENTE:
                return Valor.logico(!iguais(l, r));
            case E:
                return Valor.logico((Boolean) l.dado && (Boolean) r.dado);
            case OU:
                return Valor.logico((Boolean) l.dado || (Boolean) r.dado);
            default:
                throw new IllegalStateException("Operador inesperado: " + b.op);
        }
    }

    private Valor somar(Valor l, Valor r, boolean adicao) {
        if (l.tipo == Tipo.REAL || r.tipo == Tipo.REAL) {
            return Valor.real(adicao ? l.comoReal() + r.comoReal() : l.comoReal() - r.comoReal());
        }
        return Valor.inteiro(adicao ? l.comoInteiro() + r.comoInteiro() : l.comoInteiro() - r.comoInteiro());
    }

    private boolean iguais(Valor l, Valor r) {
        if (l.numerico() && r.numerico()) {
            return l.comoReal() == r.comoReal();
        }
        return l.dado.equals(r.dado);
    }
}
