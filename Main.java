import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        String archivo = null;
        for (String a : args) {
            if (a.equals("-v")) {
                Errores.verbose = true;   // muestra también tokens y estructuras sintácticas (TP 1 y 2)
            } else {
                archivo = a;
            }
        }
        if (archivo == null) {
            System.err.println("Uso: java -jar compilador.jar [-v] <archivo-fuente>");
            System.exit(2);
        }

        int resultadoParser = -1;
        String fallo = null;

        try {
            // 1. Analizador Léxico + 2. Parser (YACC), que invoca al léxico y genera el código intermedio
            AnalizadorLexico lexico = new AnalizadorLexico(archivo);
            Parser parser = new Parser(lexico);
            resultadoParser = parser.yyparse();
        } catch (IOException e) {
            System.err.println("Error al leer el archivo: " + e.getMessage());
            System.exit(2);
        } catch (RuntimeException | StackOverflowError e) {
            // Una falla interna no debe ocultar lo que ya se detectó: se informa y se muestra el resumen
            fallo = "El análisis se interrumpió por una falla interna (" + e + ")";
        }

        // 3. Chequeos que requieren haber visto todo el programa y limpieza de la tabla de símbolos
        Semantica.finalizar();

        // 4. Código intermedio: Polaca Inversa del programa principal y de cada función / método
        System.out.println("==========================================");
        System.out.println("   CÓDIGO INTERMEDIO - POLACA INVERSA      ");
        System.out.println("==========================================");
        for (Polaca p : Semantica.getPolacas()) {
            System.out.println("\n-- Ámbito: " + p.getNombre() + " --");
            if (p.size() == 0) {
                System.out.println("   (sin sentencias ejecutables)");
            } else {
                System.out.print(p.mostrar());
            }
        }

        // 5. Errores léxicos, sintácticos y semánticos (y advertencias), todos juntos con su línea
        Errores.imprimir();

        // 6. Tabla de símbolos
        TablaSimbolos.imprimirTabla();

        // 7. Resultado final
        int total = Errores.cantidadErrores();
        System.out.println("==========================================");
        if (fallo != null) {
            System.out.println(fallo);
        }
        if (fallo == null && resultadoParser == 0 && total == 0) {
            System.out.println("COMPILACIÓN EXITOSA: sin errores léxicos, sintácticos ni semánticos.");
        } else {
            System.out.println("COMPILACIÓN CON ERRORES: " + Errores.cantidadErrores(Errores.LEXICO) + " léxico(s), "
                    + Errores.cantidadErrores(Errores.SINTACTICO) + " sintáctico(s), "
                    + Errores.cantidadErrores(Errores.SEMANTICO) + " semántico(s)"
                    + (resultadoParser != 0 ? "; el análisis sintáctico no pudo completarse." : "."));
            System.out.println("El código intermedio mostrado puede estar incompleto por los errores detectados.");
        }
        System.out.println("==========================================");
        System.exit(fallo == null && resultadoParser == 0 && total == 0 ? 0 : 1);
    }
}
