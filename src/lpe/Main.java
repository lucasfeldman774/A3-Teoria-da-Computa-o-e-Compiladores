package lpe;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.List;

/**
 * Ponto de entrada do interpretador da LPE.
 *
 * Etapas de processamento:
 *   1. Analise lexica    -> Lexer
 *   2. Analise sintatica -> Parser
 *   3. Analise semantica -> SemanticAnalyzer
 *   4. Execucao          -> Interpreter
 *
 * O processamento e interrompido no primeiro erro encontrado.
 *
 * Uso:
 *   java -cp bin lpe.Main arquivo.lpe   -> executa um programa LPE
 *   java -cp bin lpe.Main --demo        -> demonstracao completa automatica
 */
public class Main {

    public static void main(String[] args) {
        // Modo demonstracao: executa todos os exemplos automaticamente.
        if (args.length > 0 && args[0].equalsIgnoreCase("--demo")) {
            Demo.executar();
            return;
        }

        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8));

        String caminho = (args.length > 0) ? args[0] : pedirCaminho(teclado);
        if (caminho == null || caminho.trim().isEmpty()) {
            System.out.println("Nenhum arquivo informado. Encerrando.");
            return;
        }

        String fonte;
        try {
            fonte = new String(Files.readAllBytes(Paths.get(caminho.trim())), StandardCharsets.UTF_8);
        } catch (IOException e) {
            System.out.println("Nao foi possivel ler o arquivo: " + caminho);
            return;
        }

        executar(fonte, teclado);
    }

    /**
     * Executa um programa LPE passando pelas quatro etapas de processamento.
     * Interrompe no primeiro erro encontrado.
     */
    public static void executar(String fonte, BufferedReader entrada) {
        try {
            // 1) Analise lexica
            List<Token> tokens = new Lexer(fonte).tokenizar();

            // 2) Analise sintatica
            Ast.Programa programa = new Parser(tokens).parse();

            // 3) Analise semantica
            new SemanticAnalyzer().analisar(programa);

            // 4) Execucao
            new Interpreter(entrada).executar(programa);

        } catch (LpeError e) {
            System.out.println(e.formatada());
        }
    }

    private static String pedirCaminho(BufferedReader teclado) {
        System.out.print("Informe o caminho do arquivo LPE: ");
        try {
            return teclado.readLine();
        } catch (IOException e) {
            return null;
        }
    }
}
