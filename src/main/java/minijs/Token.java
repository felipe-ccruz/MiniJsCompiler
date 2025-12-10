package minijs;

/**
 * ============================================================================
 * CLASSE TOKEN - REPRESENTA UM TOKEN LÉXICO
 * ============================================================================
 * 
 * Esta classe encapsula as informações de um token reconhecido pelo Scanner:
 *   - Tipo do token (código numérico definido em sym.java)
 *   - Lexema (texto original do código fonte)
 *   - Linha onde o token foi encontrado
 *   - Coluna onde o token começa
 * 
 * Imutável: uma vez criado, um Token não pode ser modificado.
 * 
 * @author Compiladores - CESUPA
 * @version 1.0
 */
public class Token {
    
    /** Código do tipo do token (definido em sym.java) */
    private final int type;
    
    /** Lexema: texto original reconhecido no código fonte */
    private final String lexeme;
    
    /** Número da linha (começando em 1) */
    private final int line;
    
    /** Número da coluna (começando em 1) */
    private final int column;
    
    // ========================================================================
    // CONSTRUTOR
    // ========================================================================
    
    /**
     * Cria um novo Token com todas as informações.
     * 
     * @param type   Código do tipo do token (de sym.java)
     * @param lexeme Texto original do código fonte
     * @param line   Número da linha (1-based)
     * @param column Número da coluna (1-based)
     */
    public Token(int type, String lexeme, int line, int column) {
        this.type = type;
        this.lexeme = lexeme;
        this.line = line;
        this.column = column;
    }
    
    /**
     * Construtor simplificado (sem informação de posição).
     * Útil para tokens sintéticos ou de teste.
     * 
     * @param type   Código do tipo do token
     * @param lexeme Texto do token
     */
    public Token(int type, String lexeme) {
        this(type, lexeme, 0, 0);
    }
    
    // ========================================================================
    // GETTERS
    // ========================================================================
    
    /**
     * @return O código do tipo do token
     */
    public int getType() {
        return type;
    }
    
    /**
     * @return O lexema (texto original)
     */
    public String getLexeme() {
        return lexeme;
    }
    
    /**
     * @return O número da linha
     */
    public int getLine() {
        return line;
    }
    
    /**
     * @return O número da coluna
     */
    public int getColumn() {
        return column;
    }
    
    /**
     * @return O nome textual do tipo do token
     */
    public String getTypeName() {
        return sym.tokenName(type);
    }
    
    // ========================================================================
    // MÉTODOS UTILITÁRIOS
    // ========================================================================
    
    /**
     * Verifica se este token é do tipo especificado.
     * 
     * @param tokenType O tipo a verificar
     * @return true se o token é do tipo especificado
     */
    public boolean is(int tokenType) {
        return this.type == tokenType;
    }
    
    /**
     * Verifica se este token é um dos tipos especificados.
     * 
     * @param types Tipos a verificar
     * @return true se o token é um dos tipos
     */
    public boolean isOneOf(int... types) {
        for (int t : types) {
            if (this.type == t) return true;
        }
        return false;
    }
    
    /**
     * @return true se este token representa fim de arquivo
     */
    public boolean isEOF() {
        return type == sym.EOF;
    }
    
    /**
     * @return true se este token representa um erro léxico
     */
    public boolean isError() {
        return type == sym.ERROR;
    }
    
    // ========================================================================
    // REPRESENTAÇÃO TEXTUAL
    // ========================================================================
    
    /**
     * Representação textual do token para depuração.
     * Formato: Token[TIPO, "lexema", linha:coluna]
     */
    @Override
    public String toString() {
        return String.format("Token[%s, \"%s\", %d:%d]",
                getTypeName(), lexeme, line, column);
    }
    
    /**
     * Representação compacta para logs.
     * Formato: <TIPO:"lexema">
     */
    public String toCompactString() {
        return String.format("<%s:\"%s\">", getTypeName(), lexeme);
    }
}
