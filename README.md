# Compilador Front-End MiniJS

Implementacao academica de um compilador front-end para a linguagem MiniJS.

## Estrutura do Projeto

```
MiniJSCompiler/
├── pom.xml                          # Configuracao Maven
├── Program.mjs                      # Programa exemplo MiniJS
├── README.md                        # Esta documentacao
└── src/
    └── main/
        ├── java/
        │   └── minijs/
        │       ├── sym.java         # Constantes dos tokens
        │       ├── Token.java       # Classe Token
        │       ├── Lexer.java       # (gerado pelo JFlex)
        │       ├── Parser.java      # Parser LL(1) puro
        │       └── Main.java        # Classe principal
        └── jflex/
            └── Lexer.flex           # Especificacao JFlex
```

## Requisitos

- Java 11+
- Maven 3.6+

## Como Compilar

```bash
# Gera o Lexer (JFlex) e compila o projeto
mvn clean compile
```

## Como Executar

```bash
# Executa o compilador
mvn exec:java -Dexec.args="Program.mjs"

# Com opcoes
mvn exec:java -Dexec.args="Program.mjs -v"        # Modo verbose
mvn exec:java -Dexec.args="Program.mjs -a"        # Mostra tudo
mvn exec:java -Dexec.args="Program.mjs -l"        # Apenas lexer
mvn exec:java -Dexec.args="Program.mjs -g -f -w"  # Gramatica, FIRST, FOLLOW
```

## Opcoes de Linha de Comando

| Opcao | Descricao |
|-------|-----------|
| `-v, --verbose` | Modo detalhado (mostra cada passo do parsing) |
| `-g, --grammar` | Exibe a gramatica |
| `-f, --first` | Exibe conjuntos FIRST |
| `-w, --follow` | Exibe conjuntos FOLLOW |
| `-t, --table` | Exibe tabela LL(1) |
| `-l, --lexer` | Executa apenas analise lexica |
| `-a, --all` | Exibe todas as informacoes |

## Linguagem MiniJS

### Gramatica LL(1)

```
Program      -> main { StmtList }
StmtList     -> Stmt StmtList | epsilon
Stmt         -> VarDecl | IfStmt | Assignment
VarDecl      -> Type ID = Expr ;
Type         -> int | float
IfStmt       -> if ( Condition ) { StmtList } ElsePart
ElsePart     -> else { StmtList } | epsilon
Assignment   -> ID = Expr ;
Condition    -> Expr RelOp Expr
RelOp        -> == | != | < | > | <= | >=
Expr         -> Term ExprTail
ExprTail     -> + Term ExprTail | - Term ExprTail | epsilon
Term         -> Factor TermTail
TermTail     -> * Factor TermTail | / Factor TermTail | epsilon
Factor       -> ( Expr ) | NUM_INT | NUM_FLOAT | ID
```

### Tokens

- **Palavras reservadas:** `main`, `if`, `else`, `int`, `float`
- **Literais:** numeros inteiros e float
- **Identificadores:** [a-zA-Z_][a-zA-Z0-9_]*
- **Operadores:** `+`, `-`, `*`, `/`, `=`, `==`, `!=`, `<`, `>`, `<=`, `>=`
- **Delimitadores:** `{`, `}`, `(`, `)`, `;`
- **Comentarios:** `//` (linha) e `/* */` (bloco)

### Exemplo de Programa

```javascript
main {
    int x = 10;
    float y = 3.14;
    
    if (x > 5) {
        x = x + 1;
    } else {
        x = x - 1;
    }
    
    y = y * 2.0;
}
```

## Componentes

### Analise Lexica (JFlex)
- Arquivo: `src/main/jflex/Lexer.flex`
- Gera: `src/main/java/minijs/Lexer.java`

### Analise Sintatica (LL(1) Puro)
- Arquivo: `src/main/java/minijs/Parser.java`
- Implementacao manual sem geradores
- Inclui calculo de FIRST/FOLLOW
- Tabela de analise sintatica
- Algoritmo com pilha

---

## Passo a Passo: Trajetoria do Compilador

Esta secao explica detalhadamente como o compilador processa o codigo fonte, desde a leitura do arquivo ate a validacao sintatica final.

### Visao Geral do Fluxo

```
+----------------+     +----------------+     +----------------+     +----------------+
|   Arquivo      | --> |    Lexer       | --> |    Parser      | --> |   Resultado    |
|   (.mjs)       |     | (Lexer.java)   |     | (Parser.java)  |     |  (Sucesso/Erro)|
+----------------+     +----------------+     +----------------+     +----------------+
        |                      |                      |
        v                      v                      v
  Codigo Fonte           Tokens                Validacao
  (texto puro)         (cadeia)               Sintatica
```

### Etapa 1: Inicializacao (Main.java)

O processo comeca quando o usuario executa o compilador passando um arquivo `.mjs`:

```bash
mvn exec:java -Dexec.args="Program.mjs"
```

**O que acontece em `Main.java`:**

1. **Processa argumentos** - Verifica opcoes como `-v` (verbose), `-l` (lexer only), etc.
2. **Abre o arquivo** - Cria um `FileReader` para ler o codigo fonte
3. **Instancia o Lexer** - Passa o `FileReader` para o construtor do `Lexer`
4. **Instancia o Parser** - Passa o `Lexer` para o construtor do `Parser`
5. **Executa o parsing** - Chama `parser.parse()` e retorna sucesso ou erro

```java
// Main.java - Fluxo principal (linhas 77-98)
FileReader fileReader = new FileReader(inputFile);
Lexer lexer = new Lexer(fileReader);
Parser parser = new Parser(lexer);
boolean success = parser.parse();
```

### Etapa 2: Definicao de Tokens (sym.java)

Antes da analise lexica, o arquivo `sym.java` define **todos os tipos de tokens** que a linguagem reconhece. Cada token possui um codigo numerico unico:

**Categorias de tokens:**
- **Especiais:** `EOF` (0), `ERROR` (1)
- **Palavras reservadas:** `MAIN` (10), `IF` (11), `ELSE` (12), `INT` (13), `FLOAT` (14)
- **Literais:** `NUM_INT` (20), `NUM_FLOAT` (21), `ID` (22)
- **Operadores aritmeticos:** `PLUS` (30), `MINUS` (31), `TIMES` (32), `DIVIDE` (33)
- **Operadores relacionais:** `EQ` (40), `NEQ` (41), `LT` (42), `GT` (43), `LE` (44), `GE` (45)
- **Atribuicao:** `ASSIGN` (50)
- **Delimitadores:** `LBRACE` (60), `RBRACE` (61), `LPAREN` (62), `RPAREN` (63), `SEMI` (64)

### Etapa 3: Analise Lexica (Lexer.java / Lexer.flex)

O **Lexer** le o codigo fonte caractere por caractere e agrupa em **tokens**.

**Arquivo fonte:** `Lexer.flex` (especificacao JFlex)
**Arquivo gerado:** `Lexer.java` (codigo Java automatico)

**Como funciona:**

1. O Lexer recebe o `Reader` com o codigo fonte
2. O metodo `yylex()` e chamado repetidamente
3. Para cada chamada, o Lexer:
   - Le caracteres do arquivo
   - Tenta casar com as regras definidas em `Lexer.flex`
   - Retorna um objeto `Token` com tipo, lexema, linha e coluna

**Regras de reconhecimento (em ordem de prioridade):**

```
1. Espacos/Comentarios  -> Ignora (nao gera token)
2. "main", "if", etc.   -> Token de palavra reservada
3. [0-9]+.[0-9]+        -> NUM_FLOAT
4. [0-9]+               -> NUM_INT
5. [a-zA-Z_][a-zA-Z0-9_]* -> ID (identificador)
6. "==", "!=", etc.     -> Operador relacional
7. "="                  -> ASSIGN
8. "+", "-", "*", "/"   -> Operador aritmetico
9. "{", "}", "(", ")", ";" -> Delimitador
10. Qualquer outro      -> ERROR (caractere invalido)
```

**Exemplo de tokenizacao:**

```
Entrada: "int x = 10;"

Tokens gerados:
  Token[INT, "int", 1:1]
  Token[ID, "x", 1:5]
  Token[ASSIGN, "=", 1:7]
  Token[NUM_INT, "10", 1:9]
  Token[SEMI, ";", 1:11]
```

**Emissao de erros lexicos:**

Quando o Lexer encontra um caractere invalido (ex: `@`, `#`, `$`), ele:
1. Imprime mensagem de erro com linha e coluna
2. Retorna um token do tipo `ERROR`

```java
// Lexer.flex - Regra de erro (linhas 95-100)
[^]  {
    System.err.println("Erro lexico na linha " + (yyline + 1) +
                       ", coluna " + (yycolumn + 1) +
                       ": caractere invalido '" + yytext() + "'");
    return token(sym.ERROR);
}
```

### Etapa 4: Estrutura do Token (Token.java)

Cada token e um objeto imutavel que encapsula:

| Atributo | Descricao | Exemplo |
|----------|-----------|---------|
| `type` | Codigo numerico do tipo | `13` (INT) |
| `lexeme` | Texto original | `"int"` |
| `line` | Numero da linha | `1` |
| `column` | Numero da coluna | `1` |

**Metodos uteis:**
- `getTypeName()` - Retorna nome legivel ("INT", "ID", etc.)
- `isEOF()` - Verifica se e fim de arquivo
- `isError()` - Verifica se e token de erro

### Etapa 5: Inicializacao do Parser (Parser.java)

Quando o `Parser` e instanciado, ele executa automaticamente:

```java
// Parser.java - Construtor (linhas 171-183)
public Parser(Lexer lexer) {
    this.lexer = lexer;
    initializeGrammar();    // 1. Carrega as producoes
    computeFirstSets();     // 2. Calcula conjuntos FIRST
    computeFollowSets();    // 3. Calcula conjuntos FOLLOW
    buildParsingTable();    // 4. Constroi tabela LL(1)
}
```

**5.1. Inicializacao da Gramatica (`initializeGrammar`)**

Cria a lista de producoes da gramatica. Exemplo:

```
Producao 1:  Program -> main { StmtList }
Producao 7:  VarDecl -> Type ID = Expr ;
Producao 21: Expr -> Term ExprTail
```

**5.2. Calculo dos Conjuntos FIRST (`computeFirstSets`)**

O conjunto FIRST(X) contem os terminais que podem iniciar uma derivacao de X.

```
FIRST(Program)  = {main}
FIRST(Type)     = {int, float}
FIRST(Factor)   = {(, NUM_INT, NUM_FLOAT, ID}
FIRST(ExprTail) = {+, -, epsilon}
```

**5.3. Calculo dos Conjuntos FOLLOW (`computeFollowSets`)**

O conjunto FOLLOW(X) contem os terminais que podem aparecer apos X.

```
FOLLOW(Program)  = {$}
FOLLOW(StmtList) = {}}
FOLLOW(Expr)     = {;, ), ==, !=, <, >, <=, >=}
```

**5.4. Construcao da Tabela LL(1) (`buildParsingTable`)**

Cria uma tabela M[Nao-Terminal, Terminal] -> Producao:

```
M[Program, main]     = Program -> main { StmtList }
M[Type, int]         = Type -> int
M[Type, float]       = Type -> float
M[ExprTail, +]       = ExprTail -> + Term ExprTail
M[ExprTail, ;]       = ExprTail -> epsilon
```

### Etapa 6: Analise Sintatica (Algoritmo LL(1))

O metodo `parse()` implementa o algoritmo de parsing com pilha:

**Algoritmo:**

```
1. Inicializa pilha com [$ Program]
2. Le primeiro token
3. Enquanto pilha nao vazia:
   a. X = topo da pilha
   b. a = token atual

   Se X e terminal:
      Se X == a: desempilha X, avanca token (MATCH)
      Senao: ERRO SINTATICO

   Se X e nao-terminal:
      Consulta M[X, a]
      Se existe producao: desempilha X, empilha producao (invertida)
      Senao: ERRO SINTATICO
```

**Exemplo de execucao para `int x = 10;`:**

```
Passo | Pilha                           | Token   | Acao
------|--------------------------------|---------|----------------------------------
1     | [$ Program]                    | main    | Aplica: Program -> main { StmtList }
2     | [$ } StmtList { main]          | main    | MATCH main
3     | [$ } StmtList {]               | {       | MATCH {
4     | [$ } StmtList]                 | int     | Aplica: StmtList -> Stmt StmtList
5     | [$ } StmtList Stmt]            | int     | Aplica: Stmt -> VarDecl
6     | [$ } StmtList VarDecl]         | int     | Aplica: VarDecl -> Type ID = Expr ;
7     | [$ } StmtList ; Expr = ID Type]| int     | Aplica: Type -> int
8     | [$ } StmtList ; Expr = ID int] | int     | MATCH int
9     | [$ } StmtList ; Expr = ID]     | x       | MATCH x (ID)
...   | ...                            | ...     | ...
```

### Etapa 7: Emissao de Erros Sintaticos

Quando o Parser encontra um erro, ele chama `syntaxError()`:

```java
// Parser.java - Funcao de erro (linhas 598-607)
private void syntaxError(String message) {
    System.err.println("ERRO SINTATICO!");
    System.err.println("  Linha:   " + currentToken.getLine());
    System.err.println("  Coluna:  " + currentToken.getColumn());
    System.err.println("  Token:   " + currentToken.getTypeName());
    System.err.println("  Erro:    " + message);
}
```

**Tipos de erro sintatico:**

1. **Token inesperado:** Esperava um terminal, encontrou outro
   - Exemplo: Esperado `;`, encontrado `}`

2. **Nao ha producao:** A tabela M[X, a] esta vazia
   - Exemplo: `M[Type, +]` nao existe (nao pode iniciar tipo com +)

---

## Tabela Resumo: Arquivos e Responsabilidades

| Arquivo | Tipo | Responsabilidade |
|---------|------|------------------|
| `Main.java` | Entrada | Processa argumentos, coordena execucao |
| `sym.java` | Definicao | Define constantes dos tipos de tokens |
| `Token.java` | Modelo | Encapsula dados de um token (tipo, lexema, posicao) |
| `Lexer.flex` | Especificacao | Define regras lexicas (entrada JFlex) |
| `Lexer.java` | Gerado | Scanner que converte texto em tokens |
| `Parser.java` | Analise | Valida sequencia de tokens contra a gramatica |

---

## Diagrama de Sequencia Simplificado

```
Usuario          Main           Lexer          Parser
   |               |              |               |
   |--executa----->|              |               |
   |               |--cria------->|               |
   |               |              |               |
   |               |--cria----------------------->|
   |               |              |               |--initializeGrammar()
   |               |              |               |--computeFirstSets()
   |               |              |               |--computeFollowSets()
   |               |              |               |--buildParsingTable()
   |               |              |               |
   |               |--parse()-------------------->|
   |               |              |<--yylex()-----|
   |               |              |---Token------>|
   |               |              |<--yylex()-----|
   |               |              |---Token------>|
   |               |              |     ...       |
   |               |<--resultado------------------|
   |<--sucesso/erro|              |               |
```

---

## Tabela: Fluxo Completo de Compilacao

| Etapa | Arquivo Principal | Entrada | Saida | Funcao Chave |
|-------|-------------------|---------|-------|--------------|
| 1. Inicializacao | `Main.java` | args[] | - | `main()` |
| 2. Leitura | `Main.java` | arquivo.mjs | FileReader | `new FileReader()` |
| 3. Tokenizacao | `Lexer.java` | caracteres | Token | `yylex()` |
| 4. Definicao Tokens | `sym.java` | - | constantes | - |
| 5. Encapsulamento | `Token.java` | dados | objeto | `new Token()` |
| 6. Gramatica | `Parser.java` | - | producoes | `initializeGrammar()` |
| 7. FIRST | `Parser.java` | producoes | conjuntos | `computeFirstSets()` |
| 8. FOLLOW | `Parser.java` | producoes | conjuntos | `computeFollowSets()` |
| 9. Tabela LL(1) | `Parser.java` | FIRST/FOLLOW | tabela M | `buildParsingTable()` |
| 10. Parsing | `Parser.java` | tokens | validacao | `parse()` |
| 11. Erro Lexico | `Lexer.java` | char invalido | mensagem | regra `[^]` |
| 12. Erro Sintatico | `Parser.java` | token invalido | mensagem | `syntaxError()` |


