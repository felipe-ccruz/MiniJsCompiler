// ============================================================================
// PROGRAMA DE EXEMPLO - MINIJS
// ============================================================================
// Este arquivo demonstra as funcionalidades da linguagem MiniJS:
//   - Declaração de variáveis (int e float)
//   - Expressões aritméticas
//   - Blocos condicionais (if/else)
//   - Bloco principal main
// ============================================================================

main {
    // Declaracao de variaveis inteiras
    int x = 10;
    int y = 20;
    int resultado = 0;
    
    // Declaracao de variaveis float
    float pi = 3.14;
    float raio = 5.0;
    float area = 0.0;
    
    // Expressoes aritmeticas
    resultado = x + y * 2;
    area = pi * raio * raio;
    
    // Expressao com parenteses
    int z = (x + y) * 2;
    
    // Bloco condicional simples
    if (x < y) {
        resultado = x + y;
    }
    
    // Bloco condicional com else
    if (resultado >= 30) {
        int temp = resultado / 2;
        resultado = temp + 5;
    } else {
        resultado = resultado * 2;
    }
    
    // Comparacoes diversas
    if (x == 10) {
        y = y + 1;
    }
    
    if (y != 20) {
        x = x - 1;
    }
    
    // Expressao complexa
    float valor = (pi + 1.0) * (raio - 2.5) / 2.0;
    
    // Atribuicao final
    resultado = x + y + z;
}
