package minijs;

import java.io.*;

/**
 * CLASSE PRINCIPAL - COMPILADOR FRONT-END MINIJS
 * Uso: java minijs.Main <arquivo.mjs> [opcoes]
 * 
 * @author Compiladores - CESUPA
 */
public class Main {
    
    private static boolean verbose = false;
    private static boolean showGrammar = false;
    private static boolean showFirst = false;
    private static boolean showFollow = false;
    private static boolean showTable = false;
    private static boolean lexerOnly = false;
    private static String inputFile = null;
    
    public static void main(String[] args) {
        printBanner();
        
        if (!parseArguments(args)) {
            printUsage();
            System.exit(1);
        }
        
        if (inputFile == null) {
            System.err.println("Erro: Nenhum arquivo de entrada especificado.");
            printUsage();
            System.exit(1);
        }
        
        try {
            System.out.println("Arquivo de entrada: " + inputFile);
            FileReader fileReader = new FileReader(inputFile);
            
            if (lexerOnly) {
                runLexerOnly(fileReader);
            } else {
                runFullCompiler(fileReader);
            }
            
        } catch (FileNotFoundException e) {
            System.err.println("Erro: Arquivo nao encontrado: " + inputFile);
            System.exit(1);
        } catch (IOException e) {
            System.err.println("Erro de I/O: " + e.getMessage());
            System.exit(1);
        }
    }
    
    private static void runLexerOnly(Reader input) throws IOException {
        System.out.println("\n======================================================================");
        System.out.println("ANALISE LEXICA (Scanner)");
        System.out.println("======================================================================");
        
        Lexer lexer = new Lexer(input);
        Token token;
        int count = 0;
        
        System.out.println("\nTokens encontrados:");
        System.out.println("-------------------");
        
        do {
            token = lexer.yylex();
            count++;
            System.out.printf("%3d. %s%n", count, token);
        } while (!token.isEOF());
        
        System.out.println("-------------------");
        System.out.println("Total: " + count + " tokens");
        System.out.println("======================================================================");
    }
    
    private static void runFullCompiler(Reader input) throws IOException {
        Lexer lexer = new Lexer(input);
        Parser parser = new Parser(lexer);
        parser.setVerbose(verbose);
        
        if (showGrammar) parser.printGrammar();
        if (showFirst) parser.printFirstSets();
        if (showFollow) parser.printFollowSets();
        if (showTable) parser.printParsingTable();
        
        System.out.println("\nIniciando analise sintatica...");
        boolean success = parser.parse();
        
        System.out.println();
        if (success) {
            System.out.println("Compilacao bem-sucedida!");
            System.exit(0);
        } else {
            System.out.println("Compilacao falhou devido a erros sintaticos.");
            System.exit(1);
        }
    }
    
    private static boolean parseArguments(String[] args) {
        for (String arg : args) {
            if (arg.startsWith("-")) {
                switch (arg) {
                    case "-v": case "--verbose": verbose = true; break;
                    case "-g": case "--grammar": showGrammar = true; break;
                    case "-f": case "--first": showFirst = true; break;
                    case "-w": case "--follow": showFollow = true; break;
                    case "-t": case "--table": showTable = true; break;
                    case "-l": case "--lexer": lexerOnly = true; break;
                    case "-a": case "--all":
                        showGrammar = showFirst = showFollow = showTable = verbose = true;
                        break;
                    case "-h": case "--help": return false;
                    default:
                        System.err.println("Opcao desconhecida: " + arg);
                        return false;
                }
            } else {
                inputFile = arg;
            }
        }
        return true;
    }
    
    private static void printBanner() {
        System.out.println();
        System.out.println("======================================================================");
        System.out.println("         COMPILADOR FRONT-END MINIJS");
        System.out.println("         Analise Lexica (JFlex) + Sintatica (LL(1) Puro)");
        System.out.println("         Compiladores - CESUPA");
        System.out.println("======================================================================");
    }
    
    private static void printUsage() {
        System.out.println("\nUso: java minijs.Main <arquivo.mjs> [opcoes]");
        System.out.println("\nOpcoes:");
        System.out.println("  -v, --verbose    Modo detalhado");
        System.out.println("  -g, --grammar    Exibe a gramatica");
        System.out.println("  -f, --first      Exibe conjuntos FIRST");
        System.out.println("  -w, --follow     Exibe conjuntos FOLLOW");
        System.out.println("  -t, --table      Exibe tabela LL(1)");
        System.out.println("  -l, --lexer      Apenas analise lexica");
        System.out.println("  -a, --all        Exibe tudo");
        System.out.println("  -h, --help       Exibe ajuda");
    }
}
