import java.io.IOException;
import java.util.List;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Uso: java Main <archivo-fuente>");
            System.exit(2);
        }

        int resultadoParser = -1;
        Parser parser = null;
        String fallo = null;

        try {
            // 1. Inicializar el Analizador Léxico
            AnalizadorLexico lexico = new AnalizadorLexico(args[0]);

            // 2. Inicializar el Parser (Analizador Sintáctico) generado por YACC
            parser = new Parser(lexico);

            System.out.println("==========================================");
            System.out.println("        INICIANDO COMPILACIÓN             ");
            System.out.println("==========================================");

            // 3. Ejecutar el análisis sintáctico (internamente llama a lexico.yylex())
            resultadoParser = parser.yyparse();
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
            System.exit(2);
        } catch (RuntimeException | StackOverflowError e) {
            // Una falla interna no debe ocultar lo que ya se detectó: se informa y se muestra el resumen
            fallo = "El análisis se interrumpió por una falla interna (" + e + ")";
        }

        // 4. Estructuras sintácticas detectadas
        if (parser != null) {
            System.out.println("\n--- Estructuras Sintácticas Detectadas ---");
            if (parser.getEstructurasDetectadas().isEmpty()) {
                System.out.println("No se detectaron estructuras (o hubo error temprano).");
            } else {
                for (String est : parser.getEstructurasDetectadas()) {
                    System.out.println(est);
                }
            }
        }

        // 5. Reporte global de advertencias y errores (léxicos y sintácticos)
        List<String> advertencias = AccionSemantica.getAdvertenciasLexicas();
        List<String> erroresLex = AccionSemantica.getErroresLexicos();
        List<String> erroresSint = parser != null ? parser.getErrores() : List.of();

        System.out.println("\n--- Advertencias ---");
        if (advertencias.isEmpty()) System.out.println("No hay advertencias.");
        for (String a : advertencias) System.out.println(a);

        System.out.println("\n--- Reporte de Errores Léxicos ---");
        if (erroresLex.isEmpty()) System.out.println("No se encontraron errores léxicos.");
        for (String e : erroresLex) System.out.println(e);

        System.out.println("\n--- Reporte de Errores Sintácticos ---");
        if (erroresSint.isEmpty()) System.out.println("No se encontraron errores sintácticos.");
        for (String e : erroresSint) System.out.println(e);

        // 6. Tabla de símbolos
        TablaSimbolos.imprimirTabla();

        // 7. Resultado final
        int total = erroresLex.size() + erroresSint.size();
        System.out.println("==========================================");
        if (fallo != null) {
            System.out.println(fallo);
        }
        if (fallo == null && resultadoParser == 0 && total == 0) {
            System.out.println("COMPILACIÓN EXITOSA: sin errores léxicos ni sintácticos.");
        } else {
            System.out.println("COMPILACIÓN CON ERRORES: " + erroresLex.size() + " léxico(s), "
                    + erroresSint.size() + " sintáctico(s)"
                    + (resultadoParser != 0 ? "; el análisis sintáctico no pudo completarse." : "."));
        }
        System.out.println("==========================================");
        System.exit(fallo == null && resultadoParser == 0 && total == 0 ? 0 : 1);
    }
}
