package lpe;

/**
 * Valor em tempo de execucao. Guarda o tipo e o dado correspondente:
 * Long (inteiro), Double (real), String (texto) ou Boolean (logico).
 */
public class Valor {

    public final Tipo tipo;
    public final Object dado;

    public Valor(Tipo tipo, Object dado) {
        this.tipo = tipo;
        this.dado = dado;
    }

    public static Valor inteiro(long v) { return new Valor(Tipo.INTEIRO, v); }
    public static Valor real(double v) { return new Valor(Tipo.REAL, v); }
    public static Valor texto(String v) { return new Valor(Tipo.TEXTO, v); }
    public static Valor logico(boolean v) { return new Valor(Tipo.LOGICO, v); }

    public boolean numerico() {
        return tipo == Tipo.INTEIRO || tipo == Tipo.REAL;
    }

    public long comoInteiro() {
        return ((Long) dado);
    }

    public double comoReal() {
        return tipo == Tipo.INTEIRO ? ((Long) dado).doubleValue() : ((Double) dado);
    }

    /** Formata o valor para ser apresentado pelo comando ESCREVA. */
    public String formatar() {
        switch (tipo) {
            case INTEIRO:
                return String.valueOf(comoInteiro());
            case REAL:
                return String.valueOf(comoReal());
            case TEXTO:
                return (String) dado;
            case LOGICO:
                return ((Boolean) dado) ? "VERDADEIRO" : "FALSO";
            default:
                return "";
        }
    }
}
