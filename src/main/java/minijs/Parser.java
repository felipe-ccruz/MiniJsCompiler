package minijs;

import java.util.*;

/**
 * ============================================================================
 * ANALISADOR SINTATICO PREDITIVO LL(1) - IMPLEMENTACAO PURA
 * ============================================================================
 * 
 * Este parser implementa manualmente o algoritmo de analise sintatica preditiva
 * top-down LL(1) sem uso de geradores (ANTLR, CUP, YACC, etc.).
 * 
 * Componentes implementados:
 *   1. Gramatica Livre de Contexto (GLC) no formato LL(1)
 *   2. Calculo dos conjuntos FIRST e FOLLOW
 *   3. Tabela de Analise Sintatica LL(1)
 *   4. Algoritmo de Parsing com Pilha
 * 
 * ============================================================================
 * GRAMATICA LIVRE DE CONTEXTO (GLC) - FORMATO LL(1)
 * ============================================================================
 * 
 * PRODUCOES:
 * ----------
 * (1)  Program      -> main { StmtList }
 * (2)  StmtList     -> Stmt StmtList | epsilon
 * (3)  Stmt         -> VarDecl | IfStmt | Assignment
 * (4)  VarDecl      -> Type ID = Expr ;
 * (5)  Type         -> int | float
 * (6)  IfStmt       -> if ( Condition ) { StmtList } ElsePart
 * (7)  ElsePart     -> else { StmtList } | epsilon
 * (8)  Assignment   -> ID = Expr ;
 * (9)  Condition    -> Expr RelOp Expr
 * (10) RelOp        -> == | != | < | > | <= | >=
 * (11) Expr         -> Term ExprTail
 * (12) ExprTail     -> + Term ExprTail | - Term ExprTail | epsilon
 * (13) Term         -> Factor TermTail
 * (14) TermTail     -> * Factor TermTail | / Factor TermTail | epsilon
 * (15) Factor       -> ( Expr ) | NUM_INT | NUM_FLOAT | ID
 * 
 * @author Compiladores - CESUPA
 * @version 1.0
 */
public class Parser {
    
    // ========================================================================
    // DEFINICAO DOS SIMBOLOS DA GRAMATICA
    // ========================================================================
    
    public enum Symbol {
        // Nao-terminais
        PROGRAM("Program"),
        STMT_LIST("StmtList"),
        STMT("Stmt"),
        VAR_DECL("VarDecl"),
        TYPE("Type"),
        IF_STMT("IfStmt"),
        ELSE_PART("ElsePart"),
        ASSIGNMENT("Assignment"),
        CONDITION("Condition"),
        REL_OP("RelOp"),
        EXPR("Expr"),
        EXPR_TAIL("ExprTail"),
        TERM("Term"),
        TERM_TAIL("TermTail"),
        FACTOR("Factor"),
        
        // Terminais (mapeados de sym.java)
        T_MAIN("main"),
        T_IF("if"),
        T_ELSE("else"),
        T_INT("int"),
        T_FLOAT("float"),
        T_NUM_INT("NUM_INT"),
        T_NUM_FLOAT("NUM_FLOAT"),
        T_ID("ID"),
        T_PLUS("+"),
        T_MINUS("-"),
        T_TIMES("*"),
        T_DIVIDE("/"),
        T_EQ("=="),
        T_NEQ("!="),
        T_LT("<"),
        T_GT(">"),
        T_LE("<="),
        T_GE(">="),
        T_ASSIGN("="),
        T_LBRACE("{"),
        T_RBRACE("}"),
        T_LPAREN("("),
        T_RPAREN(")"),
        T_SEMI(";"),
        T_EOF("$"),
        
        // Simbolo especial: epsilon (producao vazia)
        EPSILON("e");
        
        private final String name;
        
        Symbol(String name) {
            this.name = name;
        }
        
        @Override
        public String toString() {
            return name;
        }
        
        public boolean isTerminal() {
            return this.name().startsWith("T_") || this == EPSILON;
        }
        
        public boolean isNonTerminal() {
            return !isTerminal();
        }
    }
    
    // ========================================================================
    // ESTRUTURA DE UMA PRODUCAO
    // ========================================================================
    
    public static class Production {
        private final Symbol leftSide;
        private final List<Symbol> rightSide;
        private final int number;
        
        public Production(int number, Symbol leftSide, Symbol... rightSide) {
            this.number = number;
            this.leftSide = leftSide;
            this.rightSide = Arrays.asList(rightSide);
        }
        
        public Symbol getLeftSide() { return leftSide; }
        public List<Symbol> getRightSide() { return rightSide; }
        public int getNumber() { return number; }
        
        @Override
        public String toString() {
            StringBuilder sb = new StringBuilder();
            sb.append("(").append(number).append(") ");
            sb.append(leftSide).append(" -> ");
            if (rightSide.isEmpty() || (rightSide.size() == 1 && rightSide.get(0) == Symbol.EPSILON)) {
                sb.append("e");
            } else {
                for (int i = 0; i < rightSide.size(); i++) {
                    if (i > 0) sb.append(" ");
                    sb.append(rightSide.get(i));
                }
            }
            return sb.toString();
        }
    }
    
    // ========================================================================
    // ATRIBUTOS DO PARSER
    // ========================================================================
    
    private final Lexer lexer;
    private Token currentToken;
    private final List<Production> productions;
    private final Map<Symbol, Set<Symbol>> firstSets;
    private final Map<Symbol, Set<Symbol>> followSets;
    private final Map<Symbol, Map<Symbol, Production>> parsingTable;
    private final Stack<Symbol> parseStack;
    private boolean verbose = false;
    
    // ========================================================================
    // CONSTRUTOR
    // ========================================================================
    
    public Parser(Lexer lexer) {
        this.lexer = lexer;
        this.productions = new ArrayList<>();
        this.firstSets = new HashMap<>();
        this.followSets = new HashMap<>();
        this.parsingTable = new HashMap<>();
        this.parseStack = new Stack<>();
        
        initializeGrammar();
        computeFirstSets();
        computeFollowSets();
        buildParsingTable();
    }
    
    // ========================================================================
    // INICIALIZACAO DA GRAMATICA
    // ========================================================================
    
    private void initializeGrammar() {
        // (1) Program -> main { StmtList }
        productions.add(new Production(1, Symbol.PROGRAM, 
            Symbol.T_MAIN, Symbol.T_LBRACE, Symbol.STMT_LIST, Symbol.T_RBRACE));
        
        // (2a) StmtList -> Stmt StmtList
        productions.add(new Production(2, Symbol.STMT_LIST, 
            Symbol.STMT, Symbol.STMT_LIST));
        
        // (2b) StmtList -> epsilon
        productions.add(new Production(3, Symbol.STMT_LIST, 
            Symbol.EPSILON));
        
        // (3a) Stmt -> VarDecl
        productions.add(new Production(4, Symbol.STMT, 
            Symbol.VAR_DECL));
        
        // (3b) Stmt -> IfStmt
        productions.add(new Production(5, Symbol.STMT, 
            Symbol.IF_STMT));
        
        // (3c) Stmt -> Assignment
        productions.add(new Production(6, Symbol.STMT, 
            Symbol.ASSIGNMENT));
        
        // (4) VarDecl -> Type ID = Expr ;
        productions.add(new Production(7, Symbol.VAR_DECL, 
            Symbol.TYPE, Symbol.T_ID, Symbol.T_ASSIGN, Symbol.EXPR, Symbol.T_SEMI));
        
        // (5a) Type -> int
        productions.add(new Production(8, Symbol.TYPE, 
            Symbol.T_INT));
        
        // (5b) Type -> float
        productions.add(new Production(9, Symbol.TYPE, 
            Symbol.T_FLOAT));
        
        // (6) IfStmt -> if ( Condition ) { StmtList } ElsePart
        productions.add(new Production(10, Symbol.IF_STMT, 
            Symbol.T_IF, Symbol.T_LPAREN, Symbol.CONDITION, Symbol.T_RPAREN, 
            Symbol.T_LBRACE, Symbol.STMT_LIST, Symbol.T_RBRACE, Symbol.ELSE_PART));
        
        // (7a) ElsePart -> else { StmtList }
        productions.add(new Production(11, Symbol.ELSE_PART, 
            Symbol.T_ELSE, Symbol.T_LBRACE, Symbol.STMT_LIST, Symbol.T_RBRACE));
        
        // (7b) ElsePart -> epsilon
        productions.add(new Production(12, Symbol.ELSE_PART, 
            Symbol.EPSILON));
        
        // (8) Assignment -> ID = Expr ;
        productions.add(new Production(13, Symbol.ASSIGNMENT, 
            Symbol.T_ID, Symbol.T_ASSIGN, Symbol.EXPR, Symbol.T_SEMI));
        
        // (9) Condition -> Expr RelOp Expr
        productions.add(new Production(14, Symbol.CONDITION, 
            Symbol.EXPR, Symbol.REL_OP, Symbol.EXPR));
        
        // (10a-f) RelOp -> == | != | < | > | <= | >=
        productions.add(new Production(15, Symbol.REL_OP, Symbol.T_EQ));
        productions.add(new Production(16, Symbol.REL_OP, Symbol.T_NEQ));
        productions.add(new Production(17, Symbol.REL_OP, Symbol.T_LT));
        productions.add(new Production(18, Symbol.REL_OP, Symbol.T_GT));
        productions.add(new Production(19, Symbol.REL_OP, Symbol.T_LE));
        productions.add(new Production(20, Symbol.REL_OP, Symbol.T_GE));
        
        // (11) Expr -> Term ExprTail
        productions.add(new Production(21, Symbol.EXPR, 
            Symbol.TERM, Symbol.EXPR_TAIL));
        
        // (12a) ExprTail -> + Term ExprTail
        productions.add(new Production(22, Symbol.EXPR_TAIL, 
            Symbol.T_PLUS, Symbol.TERM, Symbol.EXPR_TAIL));
        
        // (12b) ExprTail -> - Term ExprTail
        productions.add(new Production(23, Symbol.EXPR_TAIL, 
            Symbol.T_MINUS, Symbol.TERM, Symbol.EXPR_TAIL));
        
        // (12c) ExprTail -> epsilon
        productions.add(new Production(24, Symbol.EXPR_TAIL, 
            Symbol.EPSILON));
        
        // (13) Term -> Factor TermTail
        productions.add(new Production(25, Symbol.TERM, 
            Symbol.FACTOR, Symbol.TERM_TAIL));
        
        // (14a) TermTail -> * Factor TermTail
        productions.add(new Production(26, Symbol.TERM_TAIL, 
            Symbol.T_TIMES, Symbol.FACTOR, Symbol.TERM_TAIL));
        
        // (14b) TermTail -> / Factor TermTail
        productions.add(new Production(27, Symbol.TERM_TAIL, 
            Symbol.T_DIVIDE, Symbol.FACTOR, Symbol.TERM_TAIL));
        
        // (14c) TermTail -> epsilon
        productions.add(new Production(28, Symbol.TERM_TAIL, 
            Symbol.EPSILON));
        
        // (15a) Factor -> ( Expr )
        productions.add(new Production(29, Symbol.FACTOR, 
            Symbol.T_LPAREN, Symbol.EXPR, Symbol.T_RPAREN));
        
        // (15b) Factor -> NUM_INT
        productions.add(new Production(30, Symbol.FACTOR, 
            Symbol.T_NUM_INT));
        
        // (15c) Factor -> NUM_FLOAT
        productions.add(new Production(31, Symbol.FACTOR, 
            Symbol.T_NUM_FLOAT));
        
        // (15d) Factor -> ID
        productions.add(new Production(32, Symbol.FACTOR, 
            Symbol.T_ID));
    }
    
    // ========================================================================
    // CALCULO DOS CONJUNTOS FIRST
    // ========================================================================
    
    private void computeFirstSets() {
        // Inicializa conjuntos FIRST vazios para todos os nao-terminais
        for (Symbol s : Symbol.values()) {
            if (s.isNonTerminal()) {
                firstSets.put(s, new HashSet<>());
            }
        }
        
        // Itera ate nao haver mais mudancas (ponto fixo)
        boolean changed = true;
        while (changed) {
            changed = false;
            
            for (Production prod : productions) {
                Symbol A = prod.getLeftSide();
                List<Symbol> alpha = prod.getRightSide();
                
                Set<Symbol> firstOfAlpha = computeFirstOfSequence(alpha);
                
                int sizeBefore = firstSets.get(A).size();
                firstSets.get(A).addAll(firstOfAlpha);
                if (firstSets.get(A).size() > sizeBefore) {
                    changed = true;
                }
            }
        }
    }
    
    private Set<Symbol> computeFirstOfSequence(List<Symbol> sequence) {
        Set<Symbol> result = new HashSet<>();
        
        if (sequence.isEmpty() || (sequence.size() == 1 && sequence.get(0) == Symbol.EPSILON)) {
            result.add(Symbol.EPSILON);
            return result;
        }
        
        boolean allHaveEpsilon = true;
        
        for (Symbol symbol : sequence) {
            if (symbol == Symbol.EPSILON) {
                continue;
            }
            
            Set<Symbol> firstOfSymbol = getFirst(symbol);
            
            for (Symbol s : firstOfSymbol) {
                if (s != Symbol.EPSILON) {
                    result.add(s);
                }
            }
            
            if (!firstOfSymbol.contains(Symbol.EPSILON)) {
                allHaveEpsilon = false;
                break;
            }
        }
        
        if (allHaveEpsilon) {
            result.add(Symbol.EPSILON);
        }
        
        return result;
    }
    
    private Set<Symbol> getFirst(Symbol symbol) {
        if (symbol.isTerminal()) {
            Set<Symbol> result = new HashSet<>();
            result.add(symbol);
            return result;
        } else {
            return firstSets.getOrDefault(symbol, new HashSet<>());
        }
    }
    
    // ========================================================================
    // CALCULO DOS CONJUNTOS FOLLOW
    // ========================================================================
    
    private void computeFollowSets() {
        for (Symbol s : Symbol.values()) {
            if (s.isNonTerminal()) {
                followSets.put(s, new HashSet<>());
            }
        }
        
        // Regra 1: $ pertence a FOLLOW(Program)
        followSets.get(Symbol.PROGRAM).add(Symbol.T_EOF);
        
        boolean changed = true;
        while (changed) {
            changed = false;
            
            for (Production prod : productions) {
                Symbol A = prod.getLeftSide();
                List<Symbol> alpha = prod.getRightSide();
                
                for (int i = 0; i < alpha.size(); i++) {
                    Symbol B = alpha.get(i);
                    
                    if (!B.isNonTerminal()) continue;
                    
                    List<Symbol> beta = alpha.subList(i + 1, alpha.size());
                    
                    Set<Symbol> firstOfBeta = computeFirstOfSequence(beta);
                    int sizeBefore = followSets.get(B).size();
                    
                    for (Symbol s : firstOfBeta) {
                        if (s != Symbol.EPSILON) {
                            followSets.get(B).add(s);
                        }
                    }
                    
                    if (beta.isEmpty() || firstOfBeta.contains(Symbol.EPSILON)) {
                        followSets.get(B).addAll(followSets.get(A));
                    }
                    
                    if (followSets.get(B).size() > sizeBefore) {
                        changed = true;
                    }
                }
            }
        }
    }
    
    // ========================================================================
    // CONSTRUCAO DA TABELA DE ANALISE LL(1)
    // ========================================================================
    
    private void buildParsingTable() {
        for (Symbol nt : Symbol.values()) {
            if (nt.isNonTerminal()) {
                parsingTable.put(nt, new HashMap<>());
            }
        }
        
        for (Production prod : productions) {
            Symbol A = prod.getLeftSide();
            List<Symbol> alpha = prod.getRightSide();
            
            Set<Symbol> firstOfAlpha = computeFirstOfSequence(alpha);
            
            for (Symbol a : firstOfAlpha) {
                if (a != Symbol.EPSILON && a.isTerminal()) {
                    addToTable(A, a, prod);
                }
            }
            
            if (firstOfAlpha.contains(Symbol.EPSILON)) {
                for (Symbol b : followSets.get(A)) {
                    addToTable(A, b, prod);
                }
            }
        }
    }
    
    private void addToTable(Symbol nonTerminal, Symbol terminal, Production prod) {
        Map<Symbol, Production> row = parsingTable.get(nonTerminal);
        
        if (row.containsKey(terminal)) {
            System.err.println("AVISO: Conflito na tabela LL(1)!");
            System.err.println("  M[" + nonTerminal + ", " + terminal + "] ja contem: " + row.get(terminal));
            System.err.println("  Tentando adicionar: " + prod);
        } else {
            row.put(terminal, prod);
        }
    }
    
    // ========================================================================
    // CONVERSAO TOKEN -> SYMBOL
    // ========================================================================
    
    private Symbol tokenToSymbol(int tokenType) {
        switch (tokenType) {
            case sym.MAIN:      return Symbol.T_MAIN;
            case sym.IF:        return Symbol.T_IF;
            case sym.ELSE:      return Symbol.T_ELSE;
            case sym.INT:       return Symbol.T_INT;
            case sym.FLOAT:     return Symbol.T_FLOAT;
            case sym.NUM_INT:   return Symbol.T_NUM_INT;
            case sym.NUM_FLOAT: return Symbol.T_NUM_FLOAT;
            case sym.ID:        return Symbol.T_ID;
            case sym.PLUS:      return Symbol.T_PLUS;
            case sym.MINUS:     return Symbol.T_MINUS;
            case sym.TIMES:     return Symbol.T_TIMES;
            case sym.DIVIDE:    return Symbol.T_DIVIDE;
            case sym.EQ:        return Symbol.T_EQ;
            case sym.NEQ:       return Symbol.T_NEQ;
            case sym.LT:        return Symbol.T_LT;
            case sym.GT:        return Symbol.T_GT;
            case sym.LE:        return Symbol.T_LE;
            case sym.GE:        return Symbol.T_GE;
            case sym.ASSIGN:    return Symbol.T_ASSIGN;
            case sym.LBRACE:    return Symbol.T_LBRACE;
            case sym.RBRACE:    return Symbol.T_RBRACE;
            case sym.LPAREN:    return Symbol.T_LPAREN;
            case sym.RPAREN:    return Symbol.T_RPAREN;
            case sym.SEMI:      return Symbol.T_SEMI;
            case sym.EOF:       return Symbol.T_EOF;
            default:            return null;
        }
    }
    
    // ========================================================================
    // ALGORITMO DE PARSING LL(1) COM PILHA
    // ========================================================================
    
    public boolean parse() {
        try {
            currentToken = lexer.yylex();
            
            parseStack.clear();
            parseStack.push(Symbol.T_EOF);
            parseStack.push(Symbol.PROGRAM);
            
            if (verbose) {
                System.out.println("\n======================================================================");
                System.out.println("INICIO DA ANALISE SINTATICA LL(1)");
                System.out.println("======================================================================");
                printParsingState("Estado inicial");
            }
            
            int step = 0;
            
            while (!parseStack.isEmpty()) {
                step++;
                Symbol X = parseStack.peek();
                Symbol a = tokenToSymbol(currentToken.getType());
                
                if (verbose) {
                    System.out.println("\n--- Passo " + step + " ---");
                    System.out.println("Topo da pilha: " + X);
                    System.out.println("Token atual:   " + a + " (\"" + currentToken.getLexeme() + "\")");
                }
                
                if (X.isTerminal()) {
                    if (X == Symbol.EPSILON) {
                        parseStack.pop();
                        if (verbose) System.out.println("Acao: Desempilha epsilon");
                    } else if (X == a) {
                        parseStack.pop();
                        if (verbose) {
                            System.out.println("Acao: MATCH! Desempilha " + X + ", avanca token");
                        }
                        if (X != Symbol.T_EOF) {
                            currentToken = lexer.yylex();
                        }
                    } else {
                        syntaxError("Esperado '" + X + "', encontrado '" + a + "'");
                        return false;
                    }
                } else {
                    Production prod = parsingTable.get(X).get(a);
                    
                    if (prod == null) {
                        syntaxError("Nao ha producao para M[" + X + ", " + a + "]");
                        return false;
                    }
                    
                    if (verbose) {
                        System.out.println("Acao: Aplica producao " + prod);
                    }
                    
                    parseStack.pop();
                    
                    List<Symbol> rhs = prod.getRightSide();
                    if (!(rhs.size() == 1 && rhs.get(0) == Symbol.EPSILON)) {
                        for (int i = rhs.size() - 1; i >= 0; i--) {
                            parseStack.push(rhs.get(i));
                        }
                    }
                }
                
                if (verbose) {
                    printParsingState("Apos passo " + step);
                }
            }
            
            System.out.println("\n======================================================================");
            System.out.println("ANALISE SINTATICA CONCLUIDA COM SUCESSO!");
            System.out.println("  Total de passos: " + step);
            System.out.println("======================================================================");
            
            return true;
            
        } catch (java.io.IOException e) {
            System.err.println("Erro de I/O durante parsing: " + e.getMessage());
            return false;
        }
    }
    
    private void syntaxError(String message) {
        System.err.println("\n======================================================================");
        System.err.println("ERRO SINTATICO!");
        System.err.println("======================================================================");
        System.err.println("  Linha:   " + currentToken.getLine());
        System.err.println("  Coluna:  " + currentToken.getColumn());
        System.err.println("  Token:   " + currentToken.getTypeName() + " (\"" + currentToken.getLexeme() + "\")");
        System.err.println("  Erro:    " + message);
        System.err.println("======================================================================");
    }
    
    private void printParsingState(String label) {
        System.out.println("Pilha (" + label + "): " + parseStack);
    }
    
    // ========================================================================
    // METODOS DE CONFIGURACAO E EXIBICAO
    // ========================================================================
    
    public void setVerbose(boolean verbose) {
        this.verbose = verbose;
    }
    
    public void printGrammar() {
        System.out.println("\n======================================================================");
        System.out.println("GRAMATICA LIVRE DE CONTEXTO (GLC) - MINIJS");
        System.out.println("======================================================================");
        for (Production prod : productions) {
            System.out.println("  " + prod);
        }
        System.out.println("======================================================================");
    }
    
    public void printFirstSets() {
        System.out.println("\n======================================================================");
        System.out.println("CONJUNTOS FIRST");
        System.out.println("======================================================================");
        for (Symbol s : Symbol.values()) {
            if (s.isNonTerminal()) {
                System.out.println("  FIRST(" + s + ") = " + firstSets.get(s));
            }
        }
        System.out.println("======================================================================");
    }
    
    public void printFollowSets() {
        System.out.println("\n======================================================================");
        System.out.println("CONJUNTOS FOLLOW");
        System.out.println("======================================================================");
        for (Symbol s : Symbol.values()) {
            if (s.isNonTerminal()) {
                System.out.println("  FOLLOW(" + s + ") = " + followSets.get(s));
            }
        }
        System.out.println("======================================================================");
    }
    
    public void printParsingTable() {
        System.out.println("\n======================================================================");
        System.out.println("TABELA DE ANALISE SINTATICA LL(1)");
        System.out.println("======================================================================");
        
        for (Symbol nt : Symbol.values()) {
            if (nt.isNonTerminal() && parsingTable.containsKey(nt)) {
                Map<Symbol, Production> row = parsingTable.get(nt);
                if (!row.isEmpty()) {
                    System.out.println("\n  " + nt + ":");
                    for (Map.Entry<Symbol, Production> entry : row.entrySet()) {
                        System.out.println("    [" + entry.getKey() + "] -> " + entry.getValue());
                    }
                }
            }
        }
        System.out.println("\n======================================================================");
    }
}
