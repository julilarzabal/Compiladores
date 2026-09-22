import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Uso: java Main <archivo-fuente>");
            return;
        }

        try {
            // 1. Inicializar el Analizador Léxico
            AnalizadorLexico lexico = new AnalizadorLexico(args[0]);
            
            // 2. Inicializar el Parser (Analizador Sintáctico) generado por YACC
            Parser parser = new Parser(lexico);

            System.out.println("==========================================");
            System.out.println("        INICIANDO COMPILACIÓN             ");
            System.out.println("==========================================");

            // 3. Ejecutar el análisis sintáctico (internamente llama a lexico.yylex())
            parser.yyparse(); 

            // 4. Imprimir las Estructuras Sintácticas detectadas
            System.out.println("\n--- Estructuras Sintácticas Detectadas ---");
            if (parser.getEstructurasDetectadas().isEmpty()) {
                System.out.println("No se detectaron estructuras (o hubo error temprano).");
            } else {
                for (String est : parser.getEstructurasDetectadas()) {
                    System.out.println(est);
                }
            }

            // 5. Imprimir los Errores (Léxicos salen por consola al instante, los sintácticos se acumulan)
            System.out.println("\n--- Reporte de Errores Sintácticos ---");
            if (parser.getErrores().isEmpty()) {
                System.out.println("No se encontraron errores sintácticos.");
            } else {
                for (String err : parser.getErrores()) {
                    System.out.println(err);
                }
            }

            // 6. Imprimir la Tabla de Símbolos
            TablaSimbolos.imprimirTabla();

        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
        }
    }
}