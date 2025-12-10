package minijs;

// ============================================================================
// ESPECIFICACAO LEXICA JFLEX PARA MINIJS
// ============================================================================
// Este arquivo define as regras de analise lexica para a linguagem MiniJS.
// O JFlex gerara automaticamente a classe Lexer.java a partir desta especificacao.
// ============================================================================

%%

// SECAO DE OPCOES E DECLARACOES

%class Lexer
%public
%unicode
%line
%column
%type Token

%{
    // Cria um Token com o tipo especificado e o texto atual
    private Token token(int type) {
        return new Token(type, yytext(), yyline + 1, yycolumn + 1);
    }

    // Cria um Token com tipo e lexema customizado
    private Token token(int type, String lexeme) {
        return new Token(type, lexeme, yyline + 1, yycolumn + 1);
    }
%}

// MACROS (DEFINICOES AUXILIARES)

WhiteSpace     = [ \t\r\n]+
LineComment    = "//" [^\r\n]*
BlockComment   = "/*" ~"*/"
Digit          = [0-9]
Letter         = [a-zA-Z_]
IntLiteral     = {Digit}+
FloatLiteral   = {Digit}+ "." {Digit}+
Identifier     = {Letter} ({Letter} | {Digit})*

%%

// SECAO DE REGRAS LEXICAS

// Ignorar: espacos em branco e comentarios
{WhiteSpace}    { }
{LineComment}   { }
{BlockComment}  { }

// PALAVRAS RESERVADAS (devem vir ANTES de Identifier)
"main"          { return token(sym.MAIN); }
"if"            { return token(sym.IF); }
"else"          { return token(sym.ELSE); }
"int"           { return token(sym.INT); }
"float"         { return token(sym.FLOAT); }

// LITERAIS NUMERICOS
{FloatLiteral}  { return token(sym.NUM_FLOAT); }
{IntLiteral}    { return token(sym.NUM_INT); }

// IDENTIFICADORES
{Identifier}    { return token(sym.ID); }

// OPERADORES RELACIONAIS (operadores de 2 caracteres primeiro)
"=="            { return token(sym.EQ); }
"!="            { return token(sym.NEQ); }
"<="            { return token(sym.LE); }
">="            { return token(sym.GE); }
"<"             { return token(sym.LT); }
">"             { return token(sym.GT); }

// OPERADOR DE ATRIBUICAO
"="             { return token(sym.ASSIGN); }

// OPERADORES ARITMETICOS
"+"             { return token(sym.PLUS); }
"-"             { return token(sym.MINUS); }
"*"             { return token(sym.TIMES); }
"/"             { return token(sym.DIVIDE); }

// DELIMITADORES
"{"             { return token(sym.LBRACE); }
"}"             { return token(sym.RBRACE); }
"("             { return token(sym.LPAREN); }
")"             { return token(sym.RPAREN); }
";"             { return token(sym.SEMI); }

// FIM DE ARQUIVO
<<EOF>>         { return token(sym.EOF, "EOF"); }

// ERRO: qualquer caractere nao reconhecido
[^]             {
                    System.err.println("Erro lexico na linha " + (yyline + 1) +
                                       ", coluna " + (yycolumn + 1) +
                                       ": caractere invalido '" + yytext() + "'");
                    return token(sym.ERROR);
                }
