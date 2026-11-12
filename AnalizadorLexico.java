import java.util.Arrays;
import java.util.ArrayDeque;
import java.util.Deque;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;


public class AnalizadorLexico {

    public static int lineaActual = 1; // Contador de líneas para reportes de errores y warnings

    // Parte hecha con el prompt 1 (algunas cosas fueron modificadas)

    // CONSTANTES DE COLUMNAS PARA LAS MATRICES (Transición y Acciones)
    public static final int COL_ESPACIO    = 0; // Espacio (' ') o Tabulación ('\t')
    public static final int COL_SALTO_LINEA= 1; // '\n' o '\r'
    public static final int COL_PESO       = 2;  // '$' (Sufijos de constantes)
    public static final int COL_PUNTO      = 3;  // '.' (Punto decimal)
    public static final int COL_LLAVE_IZQ  = 4;  // '{' (Cadenas y Comentarios)
    public static final int COL_LLAVE_DER  = 5;  // '}' (Cadenas y Comentarios)
    public static final int COL_DOS_PUNTOS = 6;  // ':'
    public static final int COL_IGUAL      = 7; // '='
    public static final int COL_MAYOR      = 8; // '>'
    public static final int COL_MENOR      = 9; // '<'
    public static final int COL_ADMIRACION = 10; // '!'
    public static final int COL_MAS        = 11; // '+'
    public static final int COL_MENOS      = 12; // '-' (Resta u operador/guion)
    public static final int COL_POR        = 13; // '*'
    public static final int COL_BARRA      = 14; // '/'
    public static final int COL_GUION_BAJO = 15; // '_'
    public static final int COL_PAR_IZQ    = 16; // '('
    public static final int COL_PAR_DER    = 17; // ')'
    public static final int COL_COMA       = 18; // ','
    public static final int COL_PUNTO_COMA   = 19; // ';'
    public static final int COL_CORCHETE_IZQ = 20; // '['
    public static final int COL_CORCHETE_DER = 21; // ']'

    public static final int COL_LETRA_D    = 22;  // 'd', 'D' (Exponente DOUBLEF)
    public static final int COL_LETRA_U    = 23;  // 'u', 'U' (Sufijo $ul)
    public static final int COL_LETRA_L    = 24;  // 'l', 'L' (Sufijo $ul)
    public static final int COL_LETRA      = 25;  // Otras letras (a-z, A-Z)
    public static final int COL_DIGITO     = 26;  // '0' al '9'

    public static final int COL_EOF        = 27; // Fin de archivo (EOF / '\0')
    public static final int COL_OTRO       = 28; // Carácter no reconocido / error

    // Cantidad total de columnas en las matrices
    public static final int CANT_COLUMNAS  = 29;
    public static final int CANT_ESTADOS   = 22; // Estados 0..21 (21 = ESTADO_FINAL)
    public static final int ESTADO_FINAL   = 21; // Estado final de aceptación
    public static final int ESTADO_ERROR   = -1;  // Estado de error

    // Devuelve el índice de columna correspondiente al carácter ingresado.
    public static int getColumna(char c) {
        // Símbolos, operadores y delimitadores puntuales
        switch (c) {
            case ' ':
            case '\t': return COL_ESPACIO;
            case '\n':
            case '\r': return COL_SALTO_LINEA;
            case '$': return COL_PESO;
            case '.': return COL_PUNTO;
            case '{': return COL_LLAVE_IZQ;
            case '}': return COL_LLAVE_DER;
            case '[': return COL_CORCHETE_IZQ;
            case ']': return COL_CORCHETE_DER;
            case ':': return COL_DOS_PUNTOS;
            case '=': return COL_IGUAL;
            case '>': return COL_MAYOR;
            case '<': return COL_MENOR;
            case '!': return COL_ADMIRACION;
            case '+': return COL_MAS;
            case '-': return COL_MENOS;
            case '*': return COL_POR;
            case '/': return COL_BARRA;
            case '_': return COL_GUION_BAJO;
            case '(': return COL_PAR_IZQ;
            case ')': return COL_PAR_DER;
            case ',': return COL_COMA;
            case ';': return COL_PUNTO_COMA;
            case 'd':
            case 'D': return COL_LETRA_D;
            case 'u':
            case 'U': return COL_LETRA_U;
            case 'l':
            case 'L': return COL_LETRA_L;
            default:
                // sigue abajo (no se puede resolver todavía con un simple case)
                break;
        }

        // Otras letras (Minúsculas y Mayúsculas)
        if ((c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z')) {
            return COL_LETRA;
        }

        // Dígitos numéricos (0 al 9)
        if (c >= '0' && c <= '9') {
            return COL_DIGITO;
        }

        // Control de Fin de Archivo (EOF)
        if (c == '\0' || c == (char) -1) {
            return COL_EOF;
        }

        // Cualquier otro carácter no contemplado
        return COL_OTRO;
    }

    // Fin parte hecha con el prompt 1

    // Matrices del autómata
    private static final int[][] matrizEstados = new int[CANT_ESTADOS][CANT_COLUMNAS];
    private static final int[][] matrizAcciones = new int[CANT_ESTADOS][CANT_COLUMNAS];
    private static boolean matricesCargadas = false;


    private final char[] fuente;
    private int posicion = 0;
    private final Deque<Character> pushback = new ArrayDeque<>();

    public AnalizadorLexico(String rutaArchivo) throws IOException {
        lineaActual = 1;
        AccionSemantica.reiniciarReportes();
        Errores.reiniciar();
        Semantica.reiniciar();
        this.fuente = new String(Files.readAllBytes(Paths.get(rutaArchivo))).toCharArray();
        if (!matricesCargadas) {
            cargarMatrices(matrizEstados, matrizAcciones);
            matricesCargadas = true;
        }
    }

    // Lee el siguiente carácter crudo del archivo fuente (sin pasar por el pushback)
    private char leerCaracterDeArchivo() {
        if (posicion >= fuente.length) {
            return '\0'; // marca de EOF
        }
        return fuente[posicion++];
    }


    //lee le siguiente caracter a procesar: si hay algo en buffer de pushback, se devuelve eso, si no, se lee un caracter nuevo del archivo
    private char leerSiguienteCaracter() {
        char c;
        if (!pushback.isEmpty()) {
            c = pushback.pop();
        } else {
            c = leerCaracterDeArchivo();
            if (c == '\n') {
                lineaActual++;
            }
        }
        return c;
    }

    //Devuelve un carácter al flujo de entrada para que se vuelva a leer.
    private void devolverCaracter(char c) {
        pushback.push(c);
    }

    public static void cargarMatrices(int[][] matrizEstados, int[][] matrizAcciones) {
        // Toda celda no definida explícitamente es un error léxico (así nunca queda una acción sin asignar)
        for (int e = 0; e < CANT_ESTADOS; e++) {
            Arrays.fill(matrizEstados[e], ESTADO_ERROR);
            Arrays.fill(matrizAcciones[e], AccionSemantica.AS_Error);
        }
        
        matrizEstados[0][COL_ESPACIO] = 0; // Estado inicial, permanece en 0 con espacios
        matrizEstados[0][COL_SALTO_LINEA] = 0; // Estado inicial, permanece en 0 con saltos de línea

        int[] columnas1Paso = {
            COL_MAS,
            COL_MENOS,
            COL_POR,
            COL_BARRA,
            COL_PAR_IZQ,
            COL_PAR_DER,
            COL_COMA,
            COL_PUNTO_COMA,
            COL_CORCHETE_IZQ,
            COL_CORCHETE_DER,
        };

        for (int col : columnas1Paso) {
            matrizEstados[0][col] = ESTADO_FINAL;
            matrizAcciones[0][col] = AccionSemantica.AS_Entregar;
        }

        // cuando no esta dentro de una constante, las letras d, u y l son tratadas como letras normales
        matrizEstados[0][COL_LETRA_D] = 1;
        matrizAcciones[0][COL_LETRA_D] = AccionSemantica.AS_Iniciar;
        matrizEstados[0][COL_LETRA_U] = 1;
        matrizAcciones[0][COL_LETRA_U] = AccionSemantica.AS_Iniciar;
        matrizEstados[0][COL_LETRA_L] = 1;
        matrizAcciones[0][COL_LETRA_L] = AccionSemantica.AS_Iniciar;

        matrizEstados[0][COL_LETRA] = 1;
        matrizAcciones[0][COL_LETRA] = AccionSemantica.AS_Iniciar;
        matrizEstados[0][COL_DOS_PUNTOS] = 2;
        matrizAcciones[0][COL_DOS_PUNTOS] = AccionSemantica.AS_Iniciar;
        matrizEstados[0][COL_IGUAL] = 3;
        matrizAcciones[0][COL_IGUAL] = AccionSemantica.AS_Iniciar;
        matrizEstados[0][COL_MENOR] = 4;
        matrizAcciones[0][COL_MENOR] = AccionSemantica.AS_Iniciar;
        matrizEstados[0][COL_MAYOR] = 5;
        matrizAcciones[0][COL_MAYOR] = AccionSemantica.AS_Iniciar;
        matrizEstados[0][COL_ADMIRACION] = 6;
        matrizAcciones[0][COL_ADMIRACION] = AccionSemantica.AS_Iniciar;
        matrizEstados[0][COL_DIGITO] = 7;
        matrizAcciones[0][COL_DIGITO] = AccionSemantica.AS_Iniciar;
        matrizEstados[0][COL_PUNTO] = 8;
        matrizAcciones[0][COL_PUNTO] = AccionSemantica.AS_Iniciar;
        matrizEstados[0][COL_LLAVE_IZQ] = 13;
        matrizAcciones[0][COL_LLAVE_IZQ] = AccionSemantica.AS_Iniciar;

        matrizEstados[0][COL_ESPACIO] = 0;
        matrizEstados[0][COL_SALTO_LINEA] = 0;
        matrizAcciones[0][COL_ESPACIO] = AccionSemantica.AS_Descartar;
        matrizAcciones[0][COL_SALTO_LINEA] = AccionSemantica.AS_Descartar;

        
        
        Arrays.fill(matrizEstados[1], ESTADO_FINAL);
        Arrays.fill(matrizAcciones[1], AccionSemantica.AS_Procesar_ID); 

        int[] columnasQueMantieneEnEstado1 = {
            COL_LETRA,
            COL_LETRA_D,
            COL_LETRA_U,
            COL_LETRA_L,
            COL_DIGITO,
            COL_GUION_BAJO
        };

        for (int col : columnasQueMantieneEnEstado1) {
            matrizEstados[1][col] = 1;
            matrizAcciones[1][col] = AccionSemantica.AS_Acumular;
        }

        matrizEstados[2][COL_IGUAL] = ESTADO_FINAL;
        matrizAcciones[2][COL_IGUAL] = AccionSemantica.AS_Entregar;

        for (int i = 3; i < 6; i++) {
            Arrays.fill(matrizEstados[i], ESTADO_FINAL);
            Arrays.fill(matrizAcciones[i], AccionSemantica.AS_Entregar_Recircular);
            matrizAcciones[i][COL_IGUAL] = AccionSemantica.AS_Entregar; // si c = '=' entonces AccionSemantica.AS_Entregar, sino AccionSemantica.AS_Entregar_Recircular
        }

        Arrays.fill(matrizEstados[6], ESTADO_ERROR); // da error con cualquier caracter que no sea '='
        Arrays.fill(matrizAcciones[6], AccionSemantica.AS_Error); // da error con cualquier caracter que no sea '='
        matrizEstados[6][COL_IGUAL] = ESTADO_FINAL;
        matrizAcciones[6][COL_IGUAL] = AccionSemantica.AS_Entregar;

        Arrays.fill(matrizEstados[7], ESTADO_ERROR); // da error con cualquier caracter que no sea '.', '$' o un digito
        Arrays.fill(matrizAcciones[7], AccionSemantica.AS_Error); // da error con cualquier caracter que no sea '.', '$' o un digito
        matrizEstados[7][COL_PUNTO] = 8;
        matrizEstados[7][COL_DIGITO] = 7;
        matrizEstados[7][COL_PESO] = 18;
        matrizAcciones[7][COL_PUNTO] = AccionSemantica.AS_Acumular;
        matrizAcciones[7][COL_DIGITO] = AccionSemantica.AS_Acumular;
        matrizAcciones[7][COL_PESO] = AccionSemantica.AS_Acumular;

        Arrays.fill(matrizEstados[18], ESTADO_ERROR); // da error con cualquier caracter que no sea 'u'
        Arrays.fill(matrizAcciones[18], AccionSemantica.AS_Error); // da error con cualquier caracter que no sea 'u'
        Arrays.fill(matrizEstados[19], ESTADO_ERROR); // da error con cualquier caracter que no sea 'l'
        Arrays.fill(matrizAcciones[19], AccionSemantica.AS_Error); // da error con cualquier caracter que no sea 'l'
        matrizEstados[18][COL_LETRA_U] = 19;
        matrizEstados[19][COL_LETRA_L] = 20;
        matrizAcciones[18][COL_LETRA_U] = AccionSemantica.AS_Acumular;
        matrizAcciones[19][COL_LETRA_L] = AccionSemantica.AS_Acumular;
        Arrays.fill(matrizEstados[20], ESTADO_FINAL);
        Arrays.fill(matrizAcciones[20], AccionSemantica.AS_Procesar_Constante);
        // Letra, dígito, '_' o '$' pegados al final de la constante (ej. 10$ull, 10$ul5) es un error
        int[] columnasInvalidasTrasUl = { COL_LETRA, COL_LETRA_D, COL_LETRA_U, COL_LETRA_L,
                                          COL_DIGITO, COL_GUION_BAJO, COL_PESO };
        for (int col : columnasInvalidasTrasUl) {
            matrizEstados[20][col] = ESTADO_ERROR;
            matrizAcciones[20][col] = AccionSemantica.AS_Error;
        }

        Arrays.fill(matrizEstados[8], ESTADO_FINAL); // punto decimal o prefijo de atributo/método
        Arrays.fill(matrizAcciones[8], AccionSemantica.AS_Punto);
        matrizEstados[8][COL_DIGITO] = 9;
        matrizAcciones[8][COL_DIGITO] = AccionSemantica.AS_Acumular;
        Arrays.fill(matrizEstados[9], ESTADO_FINAL);
        Arrays.fill(matrizAcciones[9], AccionSemantica.AS_Procesar_Constante);
        matrizEstados[9][COL_LETRA_D] = 10;
        matrizEstados[9][COL_DIGITO] = 9;
        matrizAcciones[9][COL_LETRA_D] = AccionSemantica.AS_Acumular;
        matrizAcciones[9][COL_DIGITO] = AccionSemantica.AS_Acumular;
        Arrays.fill(matrizEstados[10], ESTADO_ERROR); // da error con cualquier caracter que no sea un digito, un '+' o un '-'
        Arrays.fill(matrizAcciones[10], AccionSemantica.AS_Error); // da error con cualquier caracter que no sea un digito, un '+' o un '-'
        matrizEstados[10][COL_DIGITO] = 11;
        matrizEstados[10][COL_MAS] = 12;
        matrizEstados[10][COL_MENOS] = 12;
        matrizAcciones[10][COL_DIGITO] = AccionSemantica.AS_Acumular;
        matrizAcciones[10][COL_MAS] = AccionSemantica.AS_Acumular;
        matrizAcciones[10][COL_MENOS] = AccionSemantica.AS_Acumular;
        Arrays.fill(matrizEstados[11], ESTADO_FINAL);
        Arrays.fill(matrizAcciones[11], AccionSemantica.AS_Procesar_Constante);
        Arrays.fill(matrizEstados[12], ESTADO_ERROR); // da error con cualquier caracter que no sea un digito
        Arrays.fill(matrizAcciones[12], AccionSemantica.AS_Error); // da error con cualquier caracter que no sea un digito
        matrizEstados[11][COL_DIGITO] = 11;
        matrizEstados[12][COL_DIGITO] = 11;
        matrizAcciones[11][COL_DIGITO] = AccionSemantica.AS_Acumular;
        matrizAcciones[12][COL_DIGITO] = AccionSemantica.AS_Acumular;

        Arrays.fill(matrizEstados[13], 14);
        Arrays.fill(matrizAcciones[13], AccionSemantica.AS_Acumular);
        matrizEstados[13][COL_LLAVE_IZQ] = 15;
        matrizEstados[13][COL_LLAVE_DER] = ESTADO_FINAL;
        matrizAcciones[13][COL_LLAVE_DER] = AccionSemantica.AS_Procesar_Cadena;
        matrizAcciones[13][COL_LLAVE_IZQ] = AccionSemantica.AS_Acumular;
        matrizEstados[13][COL_EOF] = ESTADO_ERROR;
        matrizAcciones[13][COL_EOF] = AccionSemantica.AS_Error;
        matrizEstados[13][COL_SALTO_LINEA] = ESTADO_ERROR;
        matrizAcciones[13][COL_SALTO_LINEA] = AccionSemantica.AS_Error;
        Arrays.fill(matrizEstados[14], 14);
        Arrays.fill(matrizAcciones[14], AccionSemantica.AS_Acumular);
        matrizEstados[14][COL_LLAVE_DER] = ESTADO_FINAL;
        matrizAcciones[14][COL_LLAVE_DER] = AccionSemantica.AS_Procesar_Cadena;
        matrizEstados[14][COL_EOF] = ESTADO_ERROR;
        matrizEstados[14][COL_SALTO_LINEA] = ESTADO_ERROR;
        matrizAcciones[14][COL_EOF] = AccionSemantica.AS_Error;
        matrizAcciones[14][COL_SALTO_LINEA] = AccionSemantica.AS_Error;

        Arrays.fill(matrizEstados[15], 16);
        Arrays.fill(matrizAcciones[15], AccionSemantica.AS_Acumular);
        matrizEstados[15][COL_LLAVE_DER] = 17;
        matrizEstados[15][COL_EOF] = ESTADO_ERROR;
        matrizAcciones[15][COL_EOF] = AccionSemantica.AS_Error;
        Arrays.fill(matrizEstados[16], 16);
        Arrays.fill(matrizAcciones[16], AccionSemantica.AS_Acumular);
        matrizEstados[16][COL_LLAVE_DER] = 17;
        matrizEstados[16][COL_EOF] = ESTADO_ERROR;
        matrizAcciones[16][COL_EOF] = AccionSemantica.AS_Error;
        Arrays.fill(matrizEstados[17], 16);
        Arrays.fill(matrizAcciones[17], AccionSemantica.AS_Acumular);
        matrizEstados[17][COL_EOF] = ESTADO_ERROR;
        matrizAcciones[17][COL_EOF] = AccionSemantica.AS_Error;
        matrizEstados[17][COL_LLAVE_DER] = ESTADO_FINAL;
        matrizAcciones[17][COL_LLAVE_DER] = AccionSemantica.AS_Procesar_Comentario;
    }


    // Tras "{texto<salto de línea>", se descarta la continuación de la cadena: el resto de la
    // línea siguiente hasta el '}' de cierre (inclusive). Así no se reinterpreta como código.
    private void descartarRestoDeCadenaCortada() {
        char c = leerSiguienteCaracter();
        if (c == '\r') c = leerSiguienteCaracter();
        if (c != '\n') {
            devolverCaracter(c);
            return;
        }
        c = leerSiguienteCaracter();
        while (c != '}' && c != '\n' && c != '\0' && c != (char) -1) {
            c = leerSiguienteCaracter();
        }
        if (c != '}') {
            devolverCaracter(c);
        }
    }

    public Token getToken(StringBuilder buffer) {
        int estadoActual = 0; // Se reinicia el estado para CADA token
        buffer.setLength(0);  // Se reinicia el buffer para CADA token

        while (estadoActual != ESTADO_FINAL && estadoActual != ESTADO_ERROR) {
            char c = leerSiguienteCaracter(); // Lee del archivo fuente (o del pushback)
            int columna = getColumna(c);

            // Si llegamos a EOF en estado inicial (0), no hay más tokens
            if (columna == COL_EOF && estadoActual == 0) {
                return new Token("EOF", "EOF", lineaActual);
            }

            int accion = matrizAcciones[estadoActual][columna];
            // ¿Cadena de una línea cortada por un salto de línea? (se descarta lo que sigue del texto de la cadena)
            boolean cadenaCortada = accion == AccionSemantica.AS_Error && buffer.length() > 0
                    && buffer.charAt(0) == '{' && !(buffer.length() > 1 && buffer.charAt(1) == '{')
                    && columna == COL_SALTO_LINEA;
            AccionSemantica.Resultado resultado = AccionSemantica.ejecutar(accion, c, lineaActual, buffer);

            // Si la acción semántica indica que el carácter NO fue consumido, se devuelve al flujo de entrada para volver a leerlo después.
            if (!resultado.consumido) {
                devolverCaracter(c);
            }

            estadoActual = matrizEstados[estadoActual][columna];

            // Tras un error léxico dentro de un lexema, se descarta el resto del lexema mal formado
            // para que sus fragmentos no se reinterpreten como identificadores o constantes.
            boolean errorConsumido = accion == AccionSemantica.AS_Error && resultado.consumido
                    && !AccionSemantica.esDelimitadorValido(c);
            if (errorConsumido || resultado.descartarResto) {
                char resto = leerSiguienteCaracter();
                while (!AccionSemantica.esDelimitadorValido(resto)) {
                    resto = leerSiguienteCaracter();
                }
                devolverCaracter(resto);
            }

            // Error dentro de procesarID (carácter inválido pegado al id): descartar el resto del lexema
            if (accion == AccionSemantica.AS_Procesar_ID && resultado.token == null && resultado.consumido) {
                char resto = leerSiguienteCaracter();
                while (AccionSemantica.esCaracterPalabra(resto)) {
                    resto = leerSiguienteCaracter();
                }
                devolverCaracter(resto);
            }

            

            if (cadenaCortada) {
                descartarRestoDeCadenaCortada();
            }

            if (resultado.token != null) {
                return resultado.token;
            }
        }

        // Se llegó a ESTADO_FINAL sin token (ej. identificador inválido) o a ESTADO_ERROR: en ambos casos ya se informó por AccionSemantica y no
        // hay token que entregar. El consumidor (main) simplemente pedirá el próximo token.
        return null;
    }

    public ParserVal yylval = new ParserVal();
    private final StringBuilder bufferToken = new StringBuilder();


    public int yylex() {
        Token token = getToken(bufferToken);
        while (token == null) {
            token = getToken(bufferToken);
        }

        if (Errores.verbose) {
            System.out.println("Token detectado: " + token.getLexema() + " | Tipo: " + token.getTipo());
        }

        if ("EOF".equals(token.getTipo())) {
            return 0; // Marca estándar de fin de entrada para YACC
        }

        return mapearTokenAYacc(token);
    }

    private int mapearTokenAYacc(Token token) {
        String tipo = token.getTipo();
        String lexema = token.getLexema();

        if ("PALABRA_RESERVADA".equals(tipo)) {
            switch (lexema.toLowerCase()) {
                case "if": return Parser.IF;
                case "else": return Parser.ELSE;
                case "end_if": return Parser.END_IF;
                case "begin": return Parser.BEGIN;
                case "end": return Parser.END;
                case "pout": return Parser.POUT;
                case "ret": return Parser.RET;
                case "class": return Parser.CLASS;
                case "function": return Parser.FUNCTION;
                case "ulongint": return Parser.ULONGINT;
                case "doublef": return Parser.DOUBLEF;
                case "while": return Parser.WHILE;
                case "repeat": return Parser.REPEAT;
                case "typedef": return Parser.TYPEDEF;
                case "private": return Parser.PRIVATE;
                case "friend": return Parser.FRIEND;
                case "extends": return Parser.EXTENDS;
                case "todf": return Parser.TODF;
            }
        }

        if ("IDENTIFICADOR".equals(tipo)) {
            Simbolo s = TablaSimbolos.buscar(lexema, TablaSimbolos.TOKEN_ID);
            yylval = new ParserVal(s);
            yylval.sval = lexema;
            yylval.ival = Parser.ID;
            return Parser.ID;
        }

        if ("CONSTANTE_ULONGINT".equals(tipo)) {
            Simbolo s = TablaSimbolos.buscar(lexema, TablaSimbolos.TOKEN_CTE);
            yylval = new ParserVal(s);
            yylval.sval = lexema;
            yylval.ival = Parser.CTE_ULONGINT;
            return Parser.CTE_ULONGINT;
        }

        if ("CONSTANTE_DOUBLEF".equals(tipo)) {
            Simbolo s = TablaSimbolos.buscar(lexema, TablaSimbolos.TOKEN_CTE);
            yylval = new ParserVal(s);
            yylval.sval = lexema;
            yylval.ival = Parser.CTE_DOUBLEF;
            return Parser.CTE_DOUBLEF;
        }

        if ("CADENA".equals(tipo)) {
            Simbolo s = TablaSimbolos.buscar(lexema, TablaSimbolos.TOKEN_CADENA);
            yylval = new ParserVal(s);
            yylval.sval = lexema;
            yylval.ival = Parser.CADENA;
            return Parser.CADENA;
        }

        if ("OP_ASIGNACION".equals(tipo)) {
            return Parser.ASIG;
        }
        if ("OP_COMPARACION_IGUAL".equals(tipo)) {
            return Parser.IGUAL_IGUAL;
        }
        if ("OP_COMPARACION_DISTINTO".equals(tipo)) {
            return Parser.DISTINTO;
        }
        if ("OP_MAYOR_IGUAL".equals(tipo)) {
            return Parser.MAYOR_IGUAL;
        }
        if ("OP_MENOR_IGUAL".equals(tipo)) {
            return Parser.MENOR_IGUAL;
        }

        // Operadores de un solo carácter o símbolos: se devuelve su valor ASCII
        if (lexema.length() == 1) {
            return (int) lexema.charAt(0);
        }

        return -1;
    }
}
