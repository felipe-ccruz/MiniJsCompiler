package minijs;

/**
 * ============================================================================
 * SÍMBOLOS (TOKENS) DA LINGUAGEM MINIJS
 * ============================================================================
 * 
 * Esta interface define as constantes numéricas para cada token reconhecido
 * pelo Analisador Léxico (Scanner/Lexer).
 * 
 * Organização:
 *   - Tokens especiais (EOF, ERROR)
 *   - Palavras reservadas (MAIN, IF, ELSE, INT, FLOAT)
 *   - Literais (NUM_INT, NUM_FLOAT, ID)
 *   - Operadores aritméticos (+, -, *, /)
 *   - Operadores relacionais (==, !=, <, >, <=, >=)
 *   - Operadores de atribuição (=)
 *   - Delimitadores ({, }, (, ), ;)
 * 
 * @author Compiladores - CESUPA
 * @version 1.0
 */
public interface sym {
    
    // ========================================================================
    // TOKENS ESPECIAIS
    // ========================================================================
    
    /** Fim de arquivo (End Of File) */
    int EOF         = 0;
    
    /** Token de erro léxico */
    int ERROR       = 1;
    
    // ========================================================================
    // PALAVRAS RESERVADAS
    // ========================================================================
    
    /** Palavra reservada: main */
    int MAIN        = 10;
    
    /** Palavra reservada: if */
    int IF          = 11;
    
    /** Palavra reservada: else */
    int ELSE        = 12;
    
    /** Palavra reservada: int (tipo inteiro) */
    int INT         = 13;
    
    /** Palavra reservada: float (tipo ponto flutuante) */
    int FLOAT       = 14;
    
    // ========================================================================
    // LITERAIS E IDENTIFICADORES
    // ========================================================================
    
    /** Literal numérico inteiro (ex: 42, 0, 123) */
    int NUM_INT     = 20;
    
    /** Literal numérico float (ex: 3.14, 0.5, 2.0) */
    int NUM_FLOAT   = 21;
    
    /** Identificador (nomes de variáveis) */
    int ID          = 22;
    
    // ========================================================================
    // OPERADORES ARITMÉTICOS
    // ========================================================================
    
    /** Operador de adição: + */
    int PLUS        = 30;
    
    /** Operador de subtração: - */
    int MINUS       = 31;
    
    /** Operador de multiplicação: * */
    int TIMES       = 32;
    
    /** Operador de divisão: / */
    int DIVIDE      = 33;
    
    // ========================================================================
    // OPERADORES RELACIONAIS
    // ========================================================================
    
    /** Operador de igualdade: == */
    int EQ          = 40;
    
    /** Operador de diferença: != */
    int NEQ         = 41;
    
    /** Operador menor que: < */
    int LT          = 42;
    
    /** Operador maior que: > */
    int GT          = 43;
    
    /** Operador menor ou igual: <= */
    int LE          = 44;
    
    /** Operador maior ou igual: >= */
    int GE          = 45;
    
    // ========================================================================
    // OPERADOR DE ATRIBUIÇÃO
    // ========================================================================
    
    /** Operador de atribuição: = */
    int ASSIGN      = 50;
    
    // ========================================================================
    // DELIMITADORES
    // ========================================================================
    
    /** Abre chaves: { */
    int LBRACE      = 60;
    
    /** Fecha chaves: } */
    int RBRACE      = 61;
    
    /** Abre parênteses: ( */
    int LPAREN      = 62;
    
    /** Fecha parênteses: ) */
    int RPAREN      = 63;
    
    /** Ponto e vírgula: ; */
    int SEMI        = 64;
    
    // ========================================================================
    // MÉTODO UTILITÁRIO: Converte código do token para nome legível
    // ========================================================================
    
    /**
     * Retorna o nome textual de um token dado seu código numérico.
     * Útil para mensagens de erro e depuração.
     * 
     * @param tokenCode O código numérico do token
     * @return O nome do token como String
     */
    static String tokenName(int tokenCode) {
        switch (tokenCode) {
            case EOF:       return "EOF";
            case ERROR:     return "ERROR";
            case MAIN:      return "MAIN";
            case IF:        return "IF";
            case ELSE:      return "ELSE";
            case INT:       return "INT";
            case FLOAT:     return "FLOAT";
            case NUM_INT:   return "NUM_INT";
            case NUM_FLOAT: return "NUM_FLOAT";
            case ID:        return "ID";
            case PLUS:      return "PLUS";
            case MINUS:     return "MINUS";
            case TIMES:     return "TIMES";
            case DIVIDE:    return "DIVIDE";
            case EQ:        return "EQ";
            case NEQ:       return "NEQ";
            case LT:        return "LT";
            case GT:        return "GT";
            case LE:        return "LE";
            case GE:        return "GE";
            case ASSIGN:    return "ASSIGN";
            case LBRACE:    return "LBRACE";
            case RBRACE:    return "RBRACE";
            case LPAREN:    return "LPAREN";
            case RPAREN:    return "RPAREN";
            case SEMI:      return "SEMI";
            default:        return "UNKNOWN(" + tokenCode + ")";
        }
    }
}
