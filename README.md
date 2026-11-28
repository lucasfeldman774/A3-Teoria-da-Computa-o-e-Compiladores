# Interpretador da LPE (Linguagem de Programacao Educacional)

Trabalho pratico: interpretador completo da LPE em **Java**, cobrindo as etapas de
**analise lexica**, **analise sintatica**, **analise semantica** e **execucao**.

O interpretador interrompe o processamento no **primeiro erro** encontrado e
informa a **linha** onde ele ocorreu.

## 1. Requisitos

- Java JDK 17 ou superior (o projeto inclui uma copia local em `oracleJdk-27/`).
- Nenhuma biblioteca externa e necessaria.

## 2. Estrutura do projeto

```
src/lpe/
  TokenType.java         Tipos de token (palavras reservadas, operadores, literais)
  Token.java             Um token (tipo, lexema, valor e linha)
  Lexer.java             1) Analise lexica
  Ast.java               Arvore Sintatica Abstrata (AST)
  Parser.java            2) Analise sintatica (descendente recursivo)
  Tipo.java              Tipos de dados da LPE
  SemanticAnalyzer.java  3) Analise semantica
  Valor.java             Valor em tempo de execucao
  Interpreter.java       4) Execucao
  LpeError.java          Erro da linguagem (lexico/sintatico/semantico/execucao)
  Main.java              Ponto de entrada (executa as 4 etapas)
programas/               Programas de exemplo validos
programas/erros/         Programas com erros para demonstracao
```

## 3. Como compilar

Na raiz do projeto, execute:

```powershell
.\oracleJdk-27\bin\javac.exe -encoding UTF-8 -d bin src\lpe\*.java
```

Se voce ja tem o JDK no PATH, basta:

```powershell
javac -encoding UTF-8 -d bin src\lpe\*.java
```

## 4. Como executar

Passe o caminho do arquivo LPE como argumento:

```powershell
.\oracleJdk-27\bin\java.exe -cp bin lpe.Main programas\02_media.lpe
```

Se nenhum arquivo for informado, o programa solicita o caminho:

```powershell
.\oracleJdk-27\bin\java.exe -cp bin lpe.Main
```

Durante a execucao, os comandos `LEIA` leem os valores digitados pelo usuario
(um valor por linha).

### Demonstracao automatica (forma mais rapida)

Para mostrar o interpretador funcionando sem digitar nada, use o modo `--demo`.
Ele executa, em sequencia, programas validos e programas com cada tipo de erro,
com as entradas ja preenchidas:

```powershell
.\oracleJdk-27\bin\java.exe -cp bin lpe.Main --demo
```

## 5. Programas de exemplo

| Arquivo                        | O que demonstra                                      |
| ------------------------------ | ---------------------------------------------------- |
| `programas/01_ola.lpe`         | Programa minimo (`ESCREVA` de um texto)              |
| `programas/02_media.lpe`       | `LEIA`, calculo de expressao, `ESCREVA` e `SE/SENAO` |
| `programas/03_contador.lpe`    | Repeticao `ENQUANTO` e atribuicao `<-`               |
| `programas/04_condicional.lpe` | Operadores logicos/relacionais e `SE` aninhado       |

Exemplo de execucao com entrada:

```powershell
"Maria","8","6" | .\oracleJdk-27\bin\java.exe -cp bin lpe.Main programas\02_media.lpe
```

Saida esperada:

```
Nome do aluno:
Primeira nota:
Segunda nota:
Aluno:
Maria
Media:
7.0
Aprovado
```

## 6. Programas com erros (demonstracao)

| Arquivo                              | Erro demonstrado                      | Saida esperada                  |
| ------------------------------------ | ------------------------------------- | ------------------------------- |
| `programas/erros/erro_lexico.lpe`    | Texto sem aspas de fechamento         | `Erro LEXICO (linha 3): ...`    |
| `programas/erros/erro_sintatico.lpe` | `SE` sem `SENAO`                      | `Erro SINTATICO (linha 6): ...` |
| `programas/erros/erro_semantico.lpe` | Variavel usada antes de ser declarada | `Erro SEMANTICO (linha 4): ...` |
| `programas/erros/erro_execucao.lpe`  | Divisao por zero                      | `Erro EXECUCAO (linha 5): ...`  |

## 7. Resumo da linguagem LPE

Um programa comeca com `INICIO` e termina com `FIM`, contendo os comandos na
ordem de execucao. Palavras reservadas e identificadores **nao diferenciam**
maiusculas de minusculas.

- **Tipos:** `inteiro`, `real`, `texto`, `logico`.
- **Declaracao:** `VAR [tipo] nome = expressao` (o tipo pode ser inferido do valor).
- **Atribuicao:** `nome <- expressao`.
- **Saida/Entrada:** `ESCREVA expressao` / `LEIA nome`.
- **Condicional:** `SE cond ENTAO ... SENAO ... FIMSE` (o `SENAO` e obrigatorio).
- **Repeticao:** `ENQUANTO cond FACA ... FIMENQUANTO`.
- **Operadores:** `+ - * /`, `== != > < >= <=`, `E`, `OU`, `NAO`.
- **Comentarios:** `//` ate o fim da linha.

Regras principais verificadas:

- variavel declarada antes do uso e sem declaracao duplicada;
- operacoes apenas entre tipos compativeis;
- toda divisao produz valor `real`; divisao por zero e erro de execucao;
- entrada de `LEIA` precisa ser compativel com o tipo da variavel;
- variaveis tem escopo global, mas so possuem valor apos sua declaracao ser executada.

\*Comando demo: .\oracleJdk-27\bin\java.exe -cp .\A3TCC\bin lpe.Main --demo
