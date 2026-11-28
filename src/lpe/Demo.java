package lpe;

import java.io.BufferedReader;
import java.io.StringReader;
import java.util.ArrayList;
import java.util.List;

/**
 * Demonstracao automatica do interpretador da LPE.
 * Executa, em sequencia, programas validos e invalidos, mostrando a saida de
 * cada um. Acionada pelo comando: java -cp bin lpe.Main --demo
 *
 * Os programas ficam embutidos no codigo, portanto a demonstracao nao depende
 * de arquivos externos e nao exige nenhuma digitacao do usuario.
 */
public class Demo {

    /** Um caso da demonstracao. */
    private static final class Caso {
        final String titulo;
        final String fonte;
        final String entradas; // valores para o LEIA, um por linha (pode ser vazio)

        Caso(String titulo, String fonte, String entradas) {
            this.titulo = titulo;
            this.fonte = fonte;
            this.entradas = entradas;
        }
    }

    public static void executar() {
        List<Caso> casos = new ArrayList<>();

        casos.add(new Caso("1) Programa minimo (somente saida)", """
                INICIO
                    ESCREVA "Ola, mundo!"
                FIM
                """, ""));

        casos.add(new Caso("2) Repeticao ENQUANTO", """
                INICIO
                    VAR inteiro contador = 1
                    ENQUANTO contador <= 5 FACA
                        ESCREVA contador
                        contador <- contador + 1
                    FIMENQUANTO
                    ESCREVA "Fim da contagem"
                FIM
                """, ""));

        casos.add(new Caso("3) Leitura + calculo + decisao (entrada: Maria, 8, 6)", """
                INICIO
                    VAR texto nome = ""
                    VAR real nota1 = 0
                    VAR real nota2 = 0
                    VAR real media = 0
                    ESCREVA "Nome do aluno:"
                    LEIA nome
                    ESCREVA "Primeira nota:"
                    LEIA nota1
                    ESCREVA "Segunda nota:"
                    LEIA nota2
                    media <- (nota1 + nota2) / 2
                    ESCREVA "Aluno:"
                    ESCREVA nome
                    ESCREVA "Media:"
                    ESCREVA media
                    SE media >= 7 ENTAO
                        ESCREVA "Aprovado"
                    SENAO
                        ESCREVA "Reprovado"
                    FIMSE
                FIM
                """, "Maria\n8\n6\n"));

        casos.add(new Caso("4) Operadores logicos e SE aninhado (entrada: 20)", """
                INICIO
                    VAR inteiro idade = 0
                    VAR logico temCarteira = FALSO
                    ESCREVA "Idade:"
                    LEIA idade
                    SE idade >= 18 ENTAO
                        ESCREVA "Maior de idade"
                        SE idade >= 18 E temCarteira != VERDADEIRO ENTAO
                            ESCREVA "Pode tirar a carteira"
                        SENAO
                            ESCREVA "Ja possui carteira"
                        FIMSE
                    SENAO
                        ESCREVA "Menor de idade"
                    FIMSE
                FIM
                """, "20\n"));

        casos.add(new Caso("5) ERRO LEXICO (texto sem aspas de fechamento)", """
                INICIO
                    ESCREVA "Ola, mundo
                FIM
                """, ""));

        casos.add(new Caso("6) ERRO SINTATICO (SE sem SENAO)", """
                INICIO
                    VAR inteiro x = 5
                    SE x > 1 ENTAO
                        ESCREVA "maior que 1"
                    FIMSE
                FIM
                """, ""));

        casos.add(new Caso("7) ERRO SEMANTICO (variavel usada antes de declarar)", """
                INICIO
                    VAR inteiro x = 10
                    ESCREVA total
                FIM
                """, ""));

        casos.add(new Caso("8) ERRO DE EXECUCAO (divisao por zero)", """
                INICIO
                    VAR inteiro x = 10
                    VAR inteiro y = 0
                    ESCREVA x / y
                FIM
                """, ""));

        String linha = "========================================================";
        System.out.println(linha);
        System.out.println(" DEMONSTRACAO DO INTERPRETADOR DA LPE");
        System.out.println(linha);
        System.out.println();

        for (Caso c : casos) {
            System.out.println(linha);
            System.out.println(" " + c.titulo);
            System.out.println(linha);
            BufferedReader entrada = new BufferedReader(new StringReader(c.entradas));
            Main.executar(c.fonte, entrada);
            System.out.println();
        }

        System.out.println("Fim da demonstracao.");
    }
}
