package lpe;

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
 * Analisador semantico da LPE.
 * Percorre a AST na ordem do programa verificando:
 *  - declaracao duplicada de variavel;
 *  - uso de variavel antes da declaracao;
 *  - compatibilidade de tipos nas operacoes e atribuicoes.
 * As variaveis tem escopo global.
 */
public class SemanticAnalyzer {

    private final Map<String, Tipo> simbolos = new HashMap<>();

    public void analisar(Programa programa) {
        for (Stmt s : programa.comandos) {
            analisarComando(s);
        }
    }

    private void analisarComando(Stmt s) {
        if (s instanceof Declaracao) {
            analisarDeclaracao((Declaracao) s);

        } else if (s instanceof Atribuicao) {
            Atribuicao a = (Atribuicao) s;
            Tipo destino = exigirDeclarada(a.nome, a.linha());
            Tipo origem = tipoDe(a.valor);
            verificarAtribuicao(destino, origem, a.linha(), "atribuicao a variavel '" + a.nome + "'");

        } else if (s instanceof Escreva) {
            tipoDe(((Escreva) s).valor);

        } else if (s instanceof Leia) {
            Leia l = (Leia) s;
            exigirDeclarada(l.nome, l.linha());

        } else if (s instanceof Se) {
            Se se = (Se) s;
            exigirLogico(se.condicao, "condicao do SE");
            for (Stmt b : se.entao) {
                analisarComando(b);
            }
            for (Stmt b : se.senao) {
                analisarComando(b);
            }

        } else if (s instanceof Enquanto) {
            Enquanto en = (Enquanto) s;
            exigirLogico(en.condicao, "condicao do ENQUANTO");
            for (Stmt b : en.corpo) {
                analisarComando(b);
            }
        }
    }

    private void analisarDeclaracao(Declaracao d) {
        String chave = d.nome.toUpperCase();
        if (simbolos.containsKey(chave)) {
            throw new LpeError(LpeError.SEMANTICO, d.linha(),
                    "A variavel '" + d.nome + "' ja foi declarada.");
        }
        Tipo tipoValor = tipoDe(d.valor);
        Tipo tipo;
        if (d.tipo != null) {
            tipo = tipoDoNome(d.tipo);
            verificarAtribuicao(tipo, tipoValor, d.linha(),
                    "inicializacao da variavel '" + d.nome + "'");
        } else {
            // sem tipo explicito: o tipo e inferido do valor inicial
            tipo = tipoValor;
        }
        simbolos.put(chave, tipo);
    }

    private Tipo exigirDeclarada(String nome, int linha) {
        Tipo t = simbolos.get(nome.toUpperCase());
        if (t == null) {
            throw new LpeError(LpeError.SEMANTICO, linha,
                    "A variavel '" + nome + "' foi usada antes de ser declarada.");
        }
        return t;
    }

    private void exigirLogico(Expr e, String contexto) {
        if (tipoDe(e) != Tipo.LOGICO) {
            throw new LpeError(LpeError.SEMANTICO, e.linha(),
                    "A " + contexto + " deve ser um valor logico (VERDADEIRO/FALSO).");
        }
    }

    // ------------------------ tipo das expressoes ------------------------

    private Tipo tipoDe(Expr e) {
        if (e instanceof Ast.Inteiro) {
            return Tipo.INTEIRO;
        }
        if (e instanceof Ast.Real) {
            return Tipo.REAL;
        }
        if (e instanceof Ast.Texto) {
            return Tipo.TEXTO;
        }
        if (e instanceof Ast.Logico) {
            return Tipo.LOGICO;
        }
        if (e instanceof Variavel) {
            Variavel v = (Variavel) e;
            return exigirDeclarada(v.nome, v.linha());
        }
        if (e instanceof Negativo) {
            Negativo n = (Negativo) e;
            Tipo t = tipoDe(n.operando);
            if (!numerico(t)) {
                throw new LpeError(LpeError.SEMANTICO, n.linha(),
                        "O operador '-' (unario) exige um valor numerico.");
            }
            return t;
        }
        if (e instanceof Nao) {
            Nao n = (Nao) e;
            if (tipoDe(n.operando) != Tipo.LOGICO) {
                throw new LpeError(LpeError.SEMANTICO, n.linha(),
                        "O operador NAO exige um valor logico.");
            }
            return Tipo.LOGICO;
        }
        if (e instanceof Binaria) {
            return tipoBinaria((Binaria) e);
        }
        throw new IllegalStateException("Expressao desconhecida: " + e);
    }

    private Tipo tipoBinaria(Binaria b) {
        Tipo te = tipoDe(b.esq);
        Tipo td = tipoDe(b.dir);

        switch (b.op) {
            case MAIS:
            case MENOS:
            case MULTIPLICACAO: {
                exigirNumerico(te, td, b);
                return (te == Tipo.REAL || td == Tipo.REAL) ? Tipo.REAL : Tipo.INTEIRO;
            }
            case DIVISAO: {
                exigirNumerico(te, td, b);
                return Tipo.REAL; // toda divisao produz valor real
            }
            case MAIOR:
            case MENOR:
            case MAIOR_IGUAL:
            case MENOR_IGUAL: {
                if (!numerico(te) || !numerico(td)) {
                    throw new LpeError(LpeError.SEMANTICO, b.linha(),
                            "Os operadores relacionais de ordem (<, >, <=, >=) so podem comparar valores numericos.");
                }
                return Tipo.LOGICO;
            }
            case IGUAL:
            case DIFERENTE: {
                boolean ambosNumericos = numerico(te) && numerico(td);
                if (!ambosNumericos && te != td) {
                    throw new LpeError(LpeError.SEMANTICO, b.linha(),
                            "Nao e possivel comparar valores de tipos diferentes ("
                                    + nomeDoTipo(te) + " e " + nomeDoTipo(td) + ").");
                }
                return Tipo.LOGICO;
            }
            case E:
            case OU: {
                if (te != Tipo.LOGICO || td != Tipo.LOGICO) {
                    throw new LpeError(LpeError.SEMANTICO, b.linha(),
                            "Os operadores E e OU so podem operar sobre valores logicos.");
                }
                return Tipo.LOGICO;
            }
            default:
                throw new IllegalStateException("Operador inesperado: " + b.op);
        }
    }

    private void exigirNumerico(Tipo te, Tipo td, Binaria b) {
        if (!numerico(te) || !numerico(td)) {
            throw new LpeError(LpeError.SEMANTICO, b.linha(),
                    "A operacao '" + simbolo(b.op) + "' exige valores numericos.");
        }
    }

    private String simbolo(TokenType op) {
        switch (op) {
            case MAIS: return "+";
            case MENOS: return "-";
            case MULTIPLICACAO: return "*";
            case DIVISAO: return "/";
            default: return op.toString();
        }
    }

    private void verificarAtribuicao(Tipo destino, Tipo origem, int linha, String contexto) {
        boolean compativel;
        if (destino == Tipo.INTEIRO || destino == Tipo.REAL) {
            compativel = numerico(origem);
        } else {
            compativel = (destino == origem);
        }
        if (!compativel) {
            throw new LpeError(LpeError.SEMANTICO, linha,
                    "Tipos incompativeis em " + contexto + ": esperado "
                            + nomeDoTipo(destino) + ", obtido " + nomeDoTipo(origem) + ".");
        }
    }

    private boolean numerico(Tipo t) {
        return t == Tipo.INTEIRO || t == Tipo.REAL;
    }

    private Tipo tipoDoNome(String nome) {
        switch (nome.toLowerCase()) {
            case "inteiro": return Tipo.INTEIRO;
            case "real":    return Tipo.REAL;
            case "texto":   return Tipo.TEXTO;
            case "logico":  return Tipo.LOGICO;
            default:
                throw new IllegalStateException("Tipo desconhecido: " + nome);
        }
    }

    private String nomeDoTipo(Tipo t) {
        switch (t) {
            case INTEIRO: return "inteiro";
            case REAL:    return "real";
            case TEXTO:   return "texto";
            case LOGICO:  return "logico";
            default:      return "desconhecido";
        }
    }
}
