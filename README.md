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

## Autor

Disciplina de Compiladores - CESUPA
