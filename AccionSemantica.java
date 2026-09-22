/**
 * AccionSemantica
 * ----------------
 * Implementa las 9 acciones semánticas del Analizador Léxico.
 *
 * NOTA SOBRE EL PROBLEMA DE "CARÁCTER NO CONSUMIDO":
 * Cada vez que getToken() lee un carácter del archivo fuente, ese carácter puede:
 *   a) formar parte del token que se está construyendo (se "consume"), o
 *   b) ser en realidad el primer carácter del PRÓXIMO token (un delimitador),
 *      en cuyo caso NO debe consumirse: hay que devolverlo al flujo de entrada
 *      para que la próxima llamada a getToken() lo vuelva a leer.
 *
 * Para resolver esto sin usar variables estáticas globales (que además el
 * código original usaba sin declarar: `accion`, `buffer`, `lineaActual` no
 * existían como atributos), ejecutar() ahora es una función pura: recibe todo
 * lo que necesita como parámetro y devuelve un objeto Resultado que le dice a
 * AnalizadorLexico.getToken() dos cosas:
 *   - el Token generado (si en este paso corresponde entregar uno; si no, null)
 *   - si el carácter leído en este paso fue consumido o debe recircularse
 *
 * AnalizadorLexico.getToken() es quien realmente "devuelve" el carácter al
 * flujo de entrada, llamando a un método de pushback (devolverCaracter) sobre
 * el propio lector de archivo. Ver AnalizadorLexico.java.
 *
 * // Generado con asistencia de IA (Claude, Anthropic) a partir del código
 * // parcial de AccionSemantica.java provisto por el usuario y la consigna
 * // del TP01. Prompt: "generar la función ejecutar completa, resolviendo el
 * // problema de caracteres consumidos vs. recirculados". Repasar y explicar
 * // en la defensa según lo pide el enunciado.
 */
public class AccionSemantica {
    public static final int AS_Iniciar = 1;
    public static final int AS_Acumular = 2;
    public static final int AS_Entregar = 3;
    public static final int AS_Entregar_Recircular = 4;
    public static final int AS_Procesar_ID = 5;
    public static final int AS_Procesar_Constante = 6;
    public static final int AS_Error = 7;
    public static final int AS_Procesar_Comentario = 8;
    public static final int AS_Procesar_Cadena = 9;
    public static final int AS_Descartar = 10; 

    /*
    1 AS_Iniciar: Limpia el buffer temporal y agrega el primer carácter.
    2 AS_Acumular: Agrega el carácter leído al buffer temporal.
    3 AS_Entregar: Reconoce el token consumiendo el carácter actual (ej. operadores de 2 caracteres como := o ==).
    4 AS_Entregar_Recircular: Reconoce el token y devuelve el carácter delimitador no consumido al flujo de entrada (ej. identificadores, números).
    5 AS_Procesar_ID: Al finalizar un identificador, valida longitud (aplica Warning si > 22), busca en TPR, valida minúsculas y gestiona el alta en la Tabla de Símbolos. Devuelve el caracter no consumido al flujo de entrada.
    6 AS_Procesar_Constante: Al finalizar un número, valida que el valor no exceda los rangos del Tema 6 o Tema 8. Si se excede, reporta el Error Léxico. Devuelve el caracter no consumido al flujo de entrada.
    7 AS_Error: Registra el error léxico con número de línea y descarta el buffer.
    8 AS_Procesar_Comentario: Al finalizar un comentario, descarta el buffer y continúa con el análisis léxico.
    9 AS_Procesar_Cadena: Al finalizar una cadena, gestiona el alta en la Tabla de Símbolos y devuelve el token
    10 AS_Descartar: Descarta los caracteres de espacio y salto de línea en el estado inicial (0) sin generar tokens ni errores. 
    */

    // Rangos válidos - Tema 6: ULONGINT (entero largo sin signo, 32 bits)
    private static final long TEMA6_MIN = 0L;
    private static final long TEMA6_MAX = 4294967295L; // 2^32 - 1

    // Rangos válidos - Tema 8: DOUBLEF (punto flotante 64 bits)
    private static final double TEMA8_MIN_ABS = 2.2250738585072014e-308;
    private static final double TEMA8_MAX_ABS = 1.7976931348623157e+308;

    private static final int LONGITUD_MAXIMA_ID = 22;

    /**
     * Resultado de ejecutar una acción semántica sobre un carácter.
     */
    public static class Resultado {
        /** Token generado en este paso, o null si todavía no corresponde entregar ninguno. */
        public final Token token;
        /**
         * true  -> el carácter leído en este paso forma parte del token / fue consumido.
         * false -> el carácter leído NO pertenece al token actual; getToken() debe
         *          devolverlo al flujo de entrada (recircular) para que se vuelva a leer
         *          en la próxima invocación.
         */
        public final boolean consumido;

        public Resultado(Token token, boolean consumido) {
            this.token = token;
            this.consumido = consumido;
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
                // si el buffer tenia algo acumulado, lo mostramos; si no, mostramos el caracter que disparó el error
                String secuenciaInvalida = buffer.length() > 0 ? buffer.toString() : String.valueOf(caracter);
                System.err.println("Línea " + lineaActual + ": Error léxico - secuencia inválida '"
                        + secuenciaInvalida + "'");

                buffer.setLength(0);

                // el consumido = true hace que se descarte el caracter y así evitamos el loop infinito de errores léxicos
                return new Resultado(null, true);
            }

            case AS_Procesar_Comentario:
                // El '}' final de un comentario de una línea, o el segundo '}' de un
                // comentario multilínea, SÍ se consume (es el delimitador de cierre),
                // pero el contenido se descarta y no se entrega ningún token.
                buffer.setLength(0);
                return new Resultado(null, true);

            case AS_Procesar_Cadena:
                return procesarCadena(buffer, lineaActual);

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

        // 1. Longitud máxima: truncar a 22 y emitir Warning si corresponde
        if (idStr.length() > LONGITUD_MAXIMA_ID) {
            System.out.println("Advertencia línea " + lineaActual + ": identificador '" + idStr
                    + "' excede " + LONGITUD_MAXIMA_ID + " caracteres, se truncará a '"
                    + idStr.substring(0, LONGITUD_MAXIMA_ID) + "'.");
            idStr = idStr.substring(0, LONGITUD_MAXIMA_ID);
        }

        // 2. ¿Es palabra reservada? (TablaSimbolos hace la búsqueda case-insensitive)
        if (TablaSimbolos.esPalabraReservada(idStr)) {
            Token token = new Token("PALABRA_RESERVADA", idStr, lineaActual);
            return new Resultado(token, false);
        }

        // 3. Si no es una palabra reservada, validar que esté en minúsculas (según consigna)
        if (!idStr.equals(idStr.toLowerCase())) {
            System.err.println("Línea " + lineaActual + ": Error léxico - el identificador '" + idStr + "' contiene mayúsculas; no está permitido.");
            // El carácter delimitador que disparó esta acción no se consume.
            return new Resultado(null, false);
        }

        // 4. Validar que el carácter delimitador sea válido (no alfanumérico ni '_'), no se guarda la parte "correcta" como id.
        if (!esDelimitadorValido(caracter)) {
        System.err.println("Línea " + lineaActual + ": Error léxico - identificador inválido '" 
                + idStr + caracter + "'");
        
        buffer.setLength(0); 
        return new Resultado(null, true); 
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
                System.err.println("Línea " + lineaActual + ": Error léxico - constante entera '" + cteStr
                        + "' fuera del rango permitido [" + TEMA6_MIN + ", " + TEMA6_MAX + "] (Tema 6, ULONGINT).");
                return new Resultado(null, false);
            }
            Simbolo simbolo = TablaSimbolos.alta(cteStr, TablaSimbolos.TOKEN_CTE);
            simbolo.setAtributo("valor", valor);
            simbolo.setAtributo("tipo", "ULONGINT");
            Token token = new Token("CONSTANTE_ULONGINT", cteStr, lineaActual);
            return new Resultado(token, false);
        } catch (NumberFormatException e) {
            System.err.println("Línea " + lineaActual + ": Error léxico - constante entera '" + cteStr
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
                System.err.println("Línea " + lineaActual + ": Error léxico - constante real '" + cteStr
                        + "' fuera del rango permitido para DOUBLEF (Tema 8).");
                return new Resultado(null, false);
            }

            Simbolo simbolo = TablaSimbolos.alta(cteStr, TablaSimbolos.TOKEN_CTE);
            simbolo.setAtributo("valor", valor);
            simbolo.setAtributo("tipo", "DOUBLEF");
            Token token = new Token("CONSTANTE_DOUBLEF", cteStr, lineaActual);
            return new Resultado(token, false);
        } catch (NumberFormatException e) {
            System.err.println("Línea " + lineaActual + ": Error léxico - constante real '" + cteStr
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

    private static boolean esDelimitadorValido(char c) {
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
