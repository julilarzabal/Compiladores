public class AccionSemantica {
    public static final int AS_Iniciar = 1;   //Limpia el buffer temporal y agrega el primer carácter.
    public static final int AS_Acumular = 2;  // agrega el carácter leído al buffer temporal.
    public static final int AS_Entregar = 3;  // reconoce el token consumiendo el carácter actual (ej. operadores de 2 caracteres como := o ==).
    public static final int AS_Entregar_Recircular = 4;   // reconoce el token y devuelve el carácter delimitador no consumido al flujo de entrada (ej. identificadores, números).
    public static final int AS_Procesar_ID = 5;     // al finalizar un identificador, valida longitud (aplica Warning si > 22), busca en TPR, valida minúsculas y gestiona el alta en la Tabla de Símbolos. Devuelve el caracter no consumido al flujo de entrada.
    public static final int AS_Procesar_Constante = 6;  // al finalizar un número, valida que el valor no exceda los rangos del Tema 6 o Tema 8. Si se excede, reporta el Error Léxico. Devuelve el caracter no consumido al flujo de entrada.
    public static final int AS_Error = 7;    // registra el error léxico con número de línea y descarta el buffer.
    public static final int AS_Procesar_Comentario = 8;  // al finalizar un comentario, descarta el buffer y continúa con el análisis léxico.
    public static final int AS_Procesar_Cadena = 9;  //al finalizar una cadena, gestiona el alta en la Tabla de Símbolos y devuelve el token
    public static final int AS_Descartar = 10;    //descarta los caracteres de espacio y salto de línea en el estado inicial (0) sin generar tokens ni errores.
    public static final int AS_Punto = 11;   // resuelve el punto: token '.' si es prefijo; error si cierra una constante real mal formada.


    // Rangos válidos - Tema 6: ULONGINT (entero largo sin signo, 32 bits)
    private static final long TEMA6_MIN = 0L;
    private static final long TEMA6_MAX = 4294967295L; // 2^32 - 1

    // Rangos válidos - Tema 8: DOUBLEF (punto flotante 64 bits)
    private static final double TEMA8_MIN_ABS = 2.2250738585072014e-308;
    private static final double TEMA8_MAX_ABS = 1.7976931348623157e+308;

    private static final int LONGITUD_MAXIMA_ID = 22;


    // Resultado global del análisis léxico: errores y advertencias acumulados
    private static final java.util.List<String> erroresLexicos = new java.util.ArrayList<>();
    private static final java.util.List<String> advertenciasLexicas = new java.util.ArrayList<>();

    public static java.util.List<String> getErroresLexicos() { return erroresLexicos; }
    public static java.util.List<String> getAdvertenciasLexicas() { return advertenciasLexicas; }

    public static void reiniciarReportes() {
        erroresLexicos.clear();
        advertenciasLexicas.clear();
        lineasConErrorLexico.clear();
    }

    private static final java.util.Set<Integer> lineasConErrorLexico = new java.util.HashSet<>();

    public static boolean hayErrorLexicoEnLinea(int linea) {
        return lineasConErrorLexico.contains(linea);
    }

    private static void errorLexico(int linea, String mensaje) {
        lineasConErrorLexico.add(linea);
        erroresLexicos.add("Línea " + linea + ": Error léxico - " + mensaje);
        Errores.agregar(Errores.LEXICO, linea, mensaje);
    }

    private static void advertenciaLexica(int linea, String mensaje) {
        advertenciasLexicas.add("Advertencia línea " + linea + ": " + mensaje);
        Errores.agregar(Errores.ADVERTENCIA, linea, mensaje);
    }

    // Letra, dígito, '_' o '$' (ASCII): caracteres que pueden formar parte de un lexema mal formado
    public static boolean esCaracterPalabra(char c) {
        return (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z') || (c >= '0' && c <= '9') || c == '_' || c == '$';
    }

    private static String recortar(String s) {
        return s.length() > 30 ? s.substring(0, 30) + "..." : s;
    }

    public static class Resultado {
        public final Token token;
         // true  -> el carácter leído en este paso forma parte del token / fue consumido.
         // false -> el carácter leído NO pertenece al token actual; getToken() debe devolverlo al flujo de entrada (recircular) para que se vuelva a leer n la próxima invocación.
        
        public final boolean consumido;

        // true -> el lexema es inválido y getToken() debe descartar lo que le sigue pegado (hasta un delimitador válido)
        public final boolean descartarResto;

        public Resultado(Token token, boolean consumido) {
            this(token, consumido, false);
        }

        public Resultado(Token token, boolean consumido, boolean descartarResto) {
            this.token = token;
            this.consumido = consumido;
            this.descartarResto = descartarResto;
        }
    }

    /**
     * Ejecuta la acción semántica indicada.
     *
     * @param accion      una de las constantes AS_*
     * @param caracter    el carácter leído en este paso del autómata
     * @param lineaActual número de línea actual (para reportes de error/warning)
     * @param buffer      buffer temporal que acumula el lexema en construcción
     */
    public static Resultado ejecutar(int accion, char caracter, int lineaActual, StringBuilder buffer) {
        switch (accion) {

            case AS_Descartar:
                return new Resultado(null, true);

            case AS_Iniciar:
                buffer.setLength(0);
                buffer.append(caracter);
                return new Resultado(null, true);

            case AS_Acumular:
                buffer.append(caracter);
                return new Resultado(null, true);

            case AS_Entregar: {
                // El carácter actual SÍ forma parte del token (ej. el '=' de ':=' o '==')
                buffer.append(caracter);
                String lexema = buffer.toString();
                buffer.setLength(0);
                Token token = new Token(nombreOperador(lexema), lexema, lineaActual);
                return new Resultado(token, true);
            }

            case AS_Entregar_Recircular: {
                // El carácter actual NO forma parte del token: es el delimitador del
                // próximo. Se entrega el token con lo acumulado hasta ahora y se marca
                // el carácter como no consumido para que getToken() lo recircule.
                String lexema = buffer.toString();
                buffer.setLength(0);
                Token token = new Token(nombreOperador(lexema), lexema, lineaActual);
                return new Resultado(token, false);
            }

            case AS_Procesar_ID:
                return procesarID(buffer, lineaActual, caracter);

            case AS_Procesar_Constante:
                return procesarConstante(buffer, lineaActual);

            case AS_Error: {
                boolean eof = caracter == '\0' || caracter == (char) -1;
                boolean salto = caracter == '\n' || caracter == '\r';
                String secuencia = buffer.length() > 0 ? buffer.toString() : String.valueOf(caracter);
                String motivo;
                if (buffer.length() > 1 && buffer.charAt(0) == '{' && buffer.charAt(1) == '{' && eof) {
                    motivo = "comentario multilínea sin cerrar (falta '}}'): '" + recortar(secuencia) + "'";
                } else if (buffer.length() > 0 && buffer.charAt(0) == '{' && eof) {
                    motivo = "cadena sin cerrar (falta '}'): '" + recortar(secuencia) + "'";
                } else if (buffer.length() > 0 && buffer.charAt(0) == '{' && salto) {
                    motivo = "las cadenas no pueden ocupar más de una línea: '" + recortar(secuencia) + "'";
                } else {
                    motivo = "secuencia inválida '" + recortar(secuencia) + "'";
                }
                errorLexico(lineaActual, motivo);

                // Solo se consume el carácter que rompe el lexema si es parte de un lexema mal formado
                // (letra/dígito/'$'/'_'); los delimitadores, saltos de línea y EOF se devuelven al flujo.
                // Con el buffer vacío (carácter desconocido en el estado inicial) siempre se consume.
                boolean consumido = buffer.length() == 0
                        || (esCaracterPalabra(caracter) && (esCaracterPalabra(buffer.charAt(0)) || buffer.charAt(0) == '.'));
                buffer.setLength(0);
                return new Resultado(null, consumido);
            }

            case AS_Procesar_Comentario:
                // El '}' final de un comentario de una línea, o el segundo '}' de un
                // comentario multilínea, SÍ se consume (es el delimitador de cierre),
                // pero el contenido se descarta y no se entrega ningún token.
                buffer.setLength(0);
                return new Resultado(null, true);

            case AS_Procesar_Cadena:
                return procesarCadena(buffer, lineaActual);

            case AS_Punto:
                return procesarPunto(buffer, lineaActual);

            default:
                throw new IllegalArgumentException("Acción semántica desconocida: " + accion);
        }
    }

    // ------------------------------------------------------------------
    // AS_Procesar_ID
    // ------------------------------------------------------------------
    private static Resultado procesarID(StringBuilder buffer, int lineaActual, char caracter) {
        String idStr = buffer.toString();
        buffer.setLength(0);

        // 1. ¿Es palabra reservada? (TablaSimbolos hace la búsqueda case-insensitive)
        if (TablaSimbolos.esPalabraReservada(idStr)) {
            Token token = new Token("PALABRA_RESERVADA", idStr, lineaActual);
            return new Resultado(token, false);
        }

        // 2. Si no es una palabra reservada, validar que esté en minúsculas (según consigna)
        if (!idStr.equals(idStr.toLowerCase())) {
            errorLexico(lineaActual, "el identificador '" + idStr + "' contiene mayúsculas; no está permitido.");
            // El carácter delimitador que disparó esta acción no se consume.
            return new Resultado(null, false);
        }

        // 3. Longitud máxima: truncar a 22 y emitir Warning si corresponde
        if (idStr.length() > LONGITUD_MAXIMA_ID) {
            advertenciaLexica(lineaActual, "identificador '" + idStr
                    + "' excede " + LONGITUD_MAXIMA_ID + " caracteres, se truncará a '"
                    + idStr.substring(0, LONGITUD_MAXIMA_ID) + "'.");
            idStr = idStr.substring(0, LONGITUD_MAXIMA_ID);
        }

        // 4. Validar que el carácter delimitador sea válido (no alfanumérico ni '_'), no se guarda la parte "correcta" como id.
        if (!esDelimitadorValido(caracter)) {
        errorLexico(lineaActual, "identificador inválido '" + idStr + caracter + "'");
        
        buffer.setLength(0);
        // Se descarta también lo que sigue pegado (ej. "def" en "abc@def") para que no sea otro identificador
        return new Resultado(null, true, true);
    }

        // 5. Alta (o recuperación) en la Tabla de Símbolos
        TablaSimbolos.alta(idStr, TablaSimbolos.TOKEN_ID);
        Token token = new Token("IDENTIFICADOR", idStr, lineaActual);
        return new Resultado(token, false);
    }

    // ------------------------------------------------------------------
    // AS_Procesar_Constante  (Tema 6: ulongint $ul  /  Tema 8: doublef con 'd')
    // ------------------------------------------------------------------
    private static Resultado procesarConstante(StringBuilder buffer, int lineaActual) {
        String cteStr = buffer.toString();
        buffer.setLength(0);

        boolean esEnteroTema6 = cteStr.indexOf('$') >= 0;

        if (esEnteroTema6) {
            return procesarConstanteEnteraTema6(cteStr, lineaActual);
        } else {
            return procesarConstanteFlotanteTema8(cteStr, lineaActual);
        }
    }

    private static Resultado procesarConstanteEnteraTema6(String cteStr, int lineaActual) {
        // Formato garantizado por el autómata: <dígitos> + "$" + "ul" (may/min)
        String parteNumerica = cteStr.substring(0, cteStr.indexOf('$'));
        try {
            long valor = Long.parseLong(parteNumerica);
            if (valor < TEMA6_MIN || valor > TEMA6_MAX) {
                errorLexico(lineaActual, "constante entera '" + cteStr
                        + "' fuera del rango permitido [" + TEMA6_MIN + ", " + TEMA6_MAX + "] (Tema 6, ULONGINT).");
                return new Resultado(null, false);
            }
            Simbolo simbolo = TablaSimbolos.alta(cteStr, TablaSimbolos.TOKEN_CTE);
            simbolo.setAtributo("valor", valor);
            simbolo.setAtributo("tipo", "ULONGINT");
            Token token = new Token("CONSTANTE_ULONGINT", cteStr, lineaActual);
            return new Resultado(token, false);
        } catch (NumberFormatException e) {
            errorLexico(lineaActual, "constante entera '" + cteStr
                    + "' fuera del rango representable (Tema 6, ULONGINT).");
            return new Resultado(null, false);
        }
    }

    private static Resultado procesarConstanteFlotanteTema8(String cteStr, int lineaActual) {
        // Formato garantizado por el autómata: [dígitos].dígitos[d[+|-]dígitos]
        // El autómata usa 'd'/'D' como letra de exponente; Double.parseDouble
        // de Java espera 'e'/'E', así que se normaliza antes de parsear.
        String normalizado = cteStr.replace('d', 'e').replace('D', 'E');
        try {
            double valor = Double.parseDouble(normalizado);
            double absoluto = Math.abs(valor);

            boolean dentroDeRango = (valor == 0.0)
                    || (absoluto >= TEMA8_MIN_ABS && absoluto <= TEMA8_MAX_ABS);

            if (!dentroDeRango) {
                errorLexico(lineaActual, "constante real '" + cteStr
                        + "' fuera del rango permitido para DOUBLEF (Tema 8).");
                return new Resultado(null, false);
            }

            Simbolo simbolo = TablaSimbolos.alta(cteStr, TablaSimbolos.TOKEN_CTE);
            simbolo.setAtributo("valor", valor);
            simbolo.setAtributo("tipo", "DOUBLEF");
            Token token = new Token("CONSTANTE_DOUBLEF", cteStr, lineaActual);
            return new Resultado(token, false);
        } catch (NumberFormatException e) {
            errorLexico(lineaActual, "constante real '" + cteStr
                    + "' mal formada o fuera de rango representable (Tema 8).");
            return new Resultado(null, false);
        }
    }

    // ------------------------------------------------------------------
    // AS_Procesar_Cadena (Tema 9: cadenas de una línea delimitadas por { })
    // ------------------------------------------------------------------
    private static Resultado procesarCadena(StringBuilder buffer, int lineaActual) {
        // El '{' de apertura fue agregado al buffer por AS_Iniciar; el '}' de
        // cierre nunca se acumula (se consume directamente en esta acción).
        // Por lo tanto buffer = "{" + contenido.
        String bruto = buffer.toString();
        buffer.setLength(0);
        String contenido = bruto.length() > 0 ? bruto.substring(1) : bruto;

        Simbolo simbolo = TablaSimbolos.alta(contenido, TablaSimbolos.TOKEN_CADENA);
        simbolo.setAtributo("tipo", "CADENA");
        Token token = new Token("CADENA", contenido, lineaActual);
        // El '}' de cierre SÍ se consume (forma parte del delimitador de la cadena).
        return new Resultado(token, true);
    }

    // ------------------------------------------------------------------
    // AS_Punto: decide si el punto es prefijo (token '.') o cierra una
    // constante real mal formada (por ejemplo "1.").
    // ------------------------------------------------------------------
    private static Resultado procesarPunto(StringBuilder buffer, int lineaActual) {
        String lexema = buffer.toString();
        buffer.setLength(0);

        if (lexema.equals(".")) {
            return new Resultado(new Token("PUNTO", ".", lineaActual), false);
        }

        errorLexico(lineaActual, "constante real mal formada '" + lexema + "'");
        return new Resultado(null, false);
    }

    public static boolean esDelimitadorValido(char c) {
    return c == ' ' || c == '\t' || c == '\n' || c == '\r' || c == '\0' || c == (char)-1
        || c == '+' || c == '-' || c == '*' || c == '/' 
        || c == '(' || c == ')' || c == ',' || c == ';' || c == '.'
        || c == ':' || c == '=' || c == '<' || c == '>' || c == '!'
        || c == '{' || c == '}' || c == '[' || c == ']';
    }


    // ------------------------------------------------------------------
    // Nombres de tokens para operadores / símbolos de un solo paso
    // ------------------------------------------------------------------
    private static String nombreOperador(String lexema) {
        switch (lexema) {
            case "+": return "OP_SUMA";
            case "-": return "OP_RESTA";
            case "*": return "OP_MULT";
            case "/": return "OP_DIV";
            case "(": return "PAR_IZQ";
            case ")": return "PAR_DER";
            case "[": return "CORCHETE_IZQ";
            case "]": return "CORCHETE_DER";
            case ",": return "COMA";
            case ";": return "PUNTO_COMA";
            case ".": return "PUNTO";
            case ":=": return "OP_ASIGNACION";
            case "=": return "OP_IGUAL";
            case "==": return "OP_COMPARACION_IGUAL";
            case "!=": return "OP_COMPARACION_DISTINTO";
            case "<": return "OP_MENOR";
            case "<=": return "OP_MENOR_IGUAL";
            case ">": return "OP_MAYOR";
            case ">=": return "OP_MAYOR_IGUAL";
            default: return "SIMBOLO";
        }
    }
}
