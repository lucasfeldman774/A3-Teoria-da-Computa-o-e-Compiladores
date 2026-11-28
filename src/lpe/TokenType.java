package lpe;

/**
 * Tipos de token reconhecidos pela LPE.
 */
public enum TokenType {
    // Palavras reservadas
    INICIO, FIM, VAR, ESCREVA, LEIA,
    SE, ENTAO, SENAO, FIMSE,
    ENQUANTO, FACA, FIMENQUANTO,
    VERDADEIRO, FALSO, E, OU, NAO,

    // Nomes de tipos de dados
    INTEIRO, REAL, TEXTO, LOGICO,

    // Literais e identificadores
    IDENTIFICADOR,
    NUMERO_INTEIRO,
    NUMERO_REAL,
    TEXTO_LITERAL,

    // Operadores e pontuacao
    MAIS, MENOS, MULTIPLICACAO, DIVISAO,
    IGUAL, DIFERENTE, MAIOR, MENOR, MAIOR_IGUAL, MENOR_IGUAL,
    ATRIBUICAO,        // <-
    IGUAL_DECLARACAO,  // =
    ABRE_PARENTESE,
    FECHA_PARENTESE,

    // Fim do arquivo
    FIM_ARQUIVO
}
