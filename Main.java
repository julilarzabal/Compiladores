import java.io.IOException;

public class Main {
    public static void main(String[] args) {
        if (args.length < 1) {
            System.err.println("Uso: java Main <archivo-fuente>");
            System.exit(2);
        }

        // Los archivos de WebAssembly se escriben junto al codigo fuente, con el mismo nombre y sin su extensión
        String salida = args[0];
        int punto = salida.lastIndexOf('.');
        if (punto > Math.max(salida.lastIndexOf('/'), salida.lastIndexOf('\\'))) {
            salida = salida.substring(0, punto);
        }

        int resultadoParser = -1;
        String fallo = null;

        try {
            // 1. Analizador Léxico + 2. Parser (YACC), que invoca al léxico y genera el código intermedio
            AnalizadorLexico lexico = new AnalizadorLexico(args[0]);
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

        // 3b. Código WebAssembly (TP 4): traduce la polaca, chequea tipos y agrega los controles de ejecución.
        //     Solo se genera si el programa no tiene errores de ninguna etapa.
        GeneradorWasm.Modulo modulo = null;
        if (fallo == null && resultadoParser == 0 && Errores.cantidadErrores() == 0) {
            try {
                modulo = GeneradorWasm.generar(Semantica.getPolacas());
            } catch (RuntimeException e) {
                fallo = "La generación de WebAssembly se interrumpió por una falla interna (" + e + ")";
            }
        }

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

        // 6b. Archivos con el código WebAssembly: texto (.wat), binario (.wasm) y página para ejecutarlo (.html)
        if (modulo != null && Errores.cantidadErrores() == 0) {
            try {
                java.nio.file.Files.writeString(java.nio.file.Path.of(salida + ".wat"), modulo.wat,
                        java.nio.charset.StandardCharsets.UTF_8);
                java.nio.file.Files.write(java.nio.file.Path.of(salida + ".wasm"), modulo.wasm);
                java.nio.file.Files.writeString(java.nio.file.Path.of(salida + ".html"), modulo.html,
                        java.nio.charset.StandardCharsets.UTF_8);
                System.out.println("CÓDIGO WEBASSEMBLY generado en: " + salida + ".wat / .wasm / .html");
            } catch (IOException e) {
                System.err.println("No se pudieron escribir los archivos WebAssembly: " + e.getMessage());
            }
        }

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
            System.out.println("No se genera código WebAssembly porque el programa tiene errores.");
        }
        System.out.println("==========================================");
        System.exit(fallo == null && resultadoParser == 0 && total == 0 ? 0 : 1);
    }
}
