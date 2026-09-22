%{
import java.io.*;
import java.util.*;
%}

/* DECLARACIONES */

/* Declaración de Tokens */
%token <sval> ID
%token <sval> CTE_ULONGINT
%token <sval> CTE_DOUBLEF
%token <sval> CADENA

/* Operadores y Asignación */
%token ASIG             /* := */
%token IGUAL_IGUAL      /* == */
%token DISTINTO         /* != */
%token MENOR_IGUAL      /* <= */
%token MAYOR_IGUAL      /* >= */
/* NOTA (FIX): se eliminó cualquier intento de declarar/usar ':=' como literal
   de comillas simples. Un literal yacc entre comillas simples debe ser UN
   SOLO carácter; ':=' de dos caracteres no es válido como token literal.
   El token correcto para ':=' ya existe y es ASIG; se usa ASIG en todo el
   archivo. */

/* Palabras Reservadas */
%token IF
%token ELSE
%token END_IF
%token BEGIN
%token END
%token POUT
%token RET
%token CLASS
%token FUNCTION
%token ULONGINT
%token DOUBLEF
%token WHILE
%token REPEAT
%token TYPEDEF
%token PRIVATE
%token FRIEND
%token EXTENDS
%token TODF

/* Precedencia y Asociatividad de Operadores */
%left '+' '-'
%left '*' '/'
%left UMINUS
/* UMINUS es un símbolo o token ficticio inventado en las declaraciones para representar el menos unario */
/* Tiene mayor precedencia el último declarado, y menor el primero */

/* REGLAS GRAMATICALES */
/* no terminal : definicion {acción} */
/* definición: Tokens en mayúscula, no terminales en minúscula */
/* La barra | permite definiciones alternativas dentro de una regla */

%%

/* 1. Estructura Principal del Programa                          */

/* ============================================================================
   NOTA IMPORTANTE (limitación estructural, no corregible sólo en el .y):
   La segunda alternativa de "programa" (nombre de programa ausente) y la
   regla "tipo: ID" (tipos definidos por el usuario, Tema 23) comparten el
   mismo prefijo: un ID suelto al comienzo de la entrada. Un parser LALR(1)
   NO puede decidir, con un solo token de lookahead, si ese primer ID es el
   nombre del programa o el nombre de un tipo definido por typedef (cuando
   además falta el nombre del programa). Esto es el mismo problema clásico
   de "typedef vs. identificador" que tienen los compiladores de C, y su
   solución estándar es a nivel LÉXICO (el "lexer hack"): el Analizador
   Léxico debe consultar la Tabla de Símbolos y devolver un token distinto
   (p.ej. TYPE_ID) cuando el identificador leído ya fue registrado como
   nombre de tipo por un TYPEDEF anterior, en lugar de devolver siempre ID.
   Mientras el léxico no distinga ambos casos, esta ambigüedad puntual
   (nombre de programa faltante + primera declaración con un tipo de
   usuario) puede seguir generando conflicto. Para el caso general (tipos
   básicos, que son palabras reservadas distintas de ID) NO hay conflicto.
   Se mantiene esta estructura (necesaria funcionalmente) documentando la
   limitación en vez de "parchearla" con el token 'error', porque usar
   'error' aquí haría que se descarte el primer token de una declaración
   real, rompiendo el reconocimiento de esa declaración.
   ============================================================================ */

programa: ID sentencias_declarativas bloque_principal opt_punto_coma
            {
                imprimirEstructura("Programa: " + $1, AnalizadorLexico.lineaActual);
            }
        | sentencias_declarativas bloque_principal opt_punto_coma
            {
                yyerror("Error: Falta nombre del programa");
                yyerrok();
            }
        ;

bloque_principal: BEGIN sentencias_ejecutables END
        | sentencias_ejecutables END
            {
                yyerror("Error: Falta de delimitador en sentencias ejecutables, BEGIN.");
                yyerrok();
            }
        | BEGIN sentencias_ejecutables
            {
                yyerror("Error: Falta de delimitador en sentencias ejecutables, END.");
                yyerrok();
            }
        ;

opt_punto_coma: /* vacio */
            {
                yyerror("Error: Falta de ';' al final de las sentencias");
                yyerrok();
            }
        | ';'
        ;

/* 2. Sentencias Declarativas */

sentencias_declarativas: /* vacio */
                       | sentencias_declarativas sentencia_declarativa
                       ;

sentencia_declarativa: declaracion_variables
                     | declaracion_funcion
                     | declaracion_clase
                     | declaracion_typedef
                     | error ';'
                        {
                            imprimirEstructura("Recuperación de error en sentencia declarativa", AnalizadorLexico.lineaActual);
                            yyerrok();
                        }
                     ;

/* Declaración de variables básicas o de tipos definidos (objetos/typedef) */

declaracion_variables: tipo lista_identificadores ';'
            {
                imprimirEstructura("Declaración de variables", AnalizadorLexico.lineaActual);
            }
        ;

tipo: ULONGINT
    | DOUBLEF
    | ID
    ;

lista_identificadores: ID
        | lista_identificadores ',' ID
        | lista_identificadores ID
            {
                yyerror("Error: Falta de ',' en declaracion de variables");
                yyerrok();
            }
        ;

/* Declaración de funciones */

declaracion_funcion: tipo FUNCTION ID '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables END opt_punto_coma
            {
                imprimirEstructura("Declaración de función: " + $3, AnalizadorLexico.lineaActual);
            }
        | tipo FUNCTION '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables END opt_punto_coma
            {
                yyerror("Error: Falta de nombre en funcion");
                yyerrok();
            }
        ;

sentencias_declarativas_locales: /* vacio */
                               | sentencias_declarativas_locales sentencia_declarativa
                               ;

parametros_formales: parametro_formal
                   | parametros_formales ',' parametro_formal
                   ;

/* NOTA: cuando el parámetro es un único ID suelto (sin palabra reservada de
   tipo delante), es sintácticamente imposible distinguir "falta el tipo"
   (ID es el nombre) de "falta el nombre" (ID sería un tipo de usuario, Tema
   23) sin la misma información léxica mencionada arriba. Para tipos básicos
   (ULONGINT/DOUBLEF, que son palabras reservadas) no hay ambigüedad alguna,
   por lo que ambas alternativas de error siguen siendo válidas y útiles en
   el caso general. */
parametro_formal: tipo ID
        | tipo
            {
                yyerror("Error: Falta de nombre en declaracion de funcion");
                yyerrok();
            }
        | ID
            {
                yyerror("Error: Falta de tipo en declaracion de funcion");
                yyerrok();
            }
        ;

/* Declaración de Clases (Tema 27 y Tema 31) */

declaracion_clase: CLASS ID BEGIN cuerpo_clase END opt_punto_coma
            {
                imprimirEstructura("Declaración de clase: " + $2, AnalizadorLexico.lineaActual);
            }
        ;

cuerpo_clase: /* vacio */
            | cuerpo_clase elemento_clase
            ;

elemento_clase: opt_private declaracion_atributo
              | opt_private declaracion_metodo
              | clausula_friend
              | clausula_extends
              ;

opt_private: /* vacio */
           | PRIVATE
           ;

declaracion_atributo: tipo lista_identificadores ';'
            {
                imprimirEstructura("Declaración de atributo de clase", AnalizadorLexico.lineaActual);
            }
        ;

declaracion_metodo: tipo ID '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables END ';'
            {
                imprimirEstructura("Declaración de método de clase: " + $2, AnalizadorLexico.lineaActual);
            }
        ;

clausula_friend: FRIEND ID ';'
            {
                imprimirEstructura("Cláusula friend (Tema 27): " + $2, AnalizadorLexico.lineaActual);
            }
        ;

clausula_extends: EXTENDS lista_identificadores ';'
            {
                imprimirEstructura("Cláusula herencia múltiple extends (Tema 31)", AnalizadorLexico.lineaActual);
            }
        | EXTENDS ';'
            {
                yyerror("Error: Ausencia de nombre o lista de clases después de extends.");
                yyerrok();
            }
        ;

/* Declaración de Typedef Enumeraciones (Tema 23) */

declaracion_typedef: TYPEDEF ID '=' '[' lista_valores_enumeracion ']' ';'
            {
                imprimirEstructura("Declaración typedef enumeración (Tema 23): " + $2, AnalizadorLexico.lineaActual);
            }
        | TYPEDEF ID '=' '[' ']' ';'
            {
                yyerror("Error: Ausencia de valores para la enumeracion");
                yyerrok();
            }
        ;

lista_valores_enumeracion: valor_enumeracion
                         | lista_valores_enumeracion ',' valor_enumeracion
                         ;

/* FIX: faltaba la acción semántica para la constante negativa; la regla
   "constante" (más abajo) sí la tenía. Se agrega para mantener la
   consistencia exigida por la consideración (c) del enunciado: toda
   constante negativa debe re-chequearse en rango y registrarse en la
   Tabla de Símbolos con su signo real. */
valor_enumeracion: CTE_ULONGINT
                 | CTE_DOUBLEF
                 | '-' CTE_DOUBLEF
                     {
                         procesarConstanteNegativaDouble($2);
                     }
                 ;

/* 3. Sentencias Ejecutables */

sentencias_ejecutables: /* vacio */
                            {
                                yyval = new ParserVal();
                                yyval.ival = 0;
                            }
                      | sentencias_ejecutables sentencia_ejecutable
                            {
                                yyval = new ParserVal();
                                yyval.ival = val_peek(1).ival + 1;
                            }
                      ;
/* FIX: se le agregó un valor sintetizado (cantidad de sentencias) a
   "sentencias_ejecutables". Esto NO afecta a ningún otro uso de esta regla
   (bloque_principal, bloque_ejecutable, funciones y métodos la usan de
   forma puramente estructural, sin leer su valor), y permite detectar de
   forma puramente semántica —sin introducir ningún conflicto nuevo— el
   error "Falta de cuerpo en iteraciones" en bloque_while (ver más abajo). */

sentencia_ejecutable: sentencia_asignacion
                    | sentencia_asignacion_atributo
                    | sentencia_llamada_metodo
                    | sentencia_if
                    | sentencia_while
                    | sentencia_pout
                    | sentencia_ret
                    | sentencia_invocacion
                    | error ';'
                        {
                            imprimirEstructura("Recuperación de error en sentencia ejecutable", AnalizadorLexico.lineaActual);
                            yyerrok();
                        }
                    ;
/* FIX (limpieza): se eliminó la alternativa "| ';'" (sentencia vacía).
   No la exige la consigna, generaba "partes innecesarias", y además era
   la causa de que un cuerpo de iteración vacío (ej. "while(a<b) repeat ;")
   se aceptara en silencio sin poder detectarse como error (ver Tema 11 /
   "Falta de cuerpo en iteraciones" más abajo). */

/* Asignación simple: ID := expresion ; */

sentencia_asignacion: ID ASIG expresion ';'
            {
                imprimirEstructura("Sentencia de asignación (:=)", AnalizadorLexico.lineaActual);
            }
        ;

/* Asignación a atributos (Tema 28 y Tema 31) */

sentencia_asignacion_atributo: referencia_atributo operador_asignacion_atr expresion ';'
            {
                imprimirEstructura("Asignación a atributo de objeto (Tema 28/31)", AnalizadorLexico.lineaActual);
            }
        ;

operador_asignacion_atr: '='
                       | ASIG
                       ;

referencia_atributo: ID '.' ID
                   | ID '.' ID '.' ID
                   ;

/* Sentencia IF - ELSE */

sentencia_if : IF '(' condicion ')' bloque_ejecutable parte_else END_IF ';'
                {
                    imprimirEstructura("Sentencia IF", AnalizadorLexico.lineaActual);
                }
             /* Error 1: Falta paréntesis de apertura '(' */
             | IF condicion ')' bloque_ejecutable parte_else END_IF ';'
                {
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia IF.");
                    yyerrok();
                }
             /* Error 2: Falta paréntesis de cierre ')' o error dentro de la condición */
             | IF '(' error bloque_ejecutable parte_else END_IF ';'
                {
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' o condición inválida en la sentencia IF.");
                    yyerrok();
                }
             /* Error 3: Falta la palabra clave 'END_IF' */
             | IF '(' condicion ')' bloque_ejecutable parte_else ';'
                {
                    yyerror("Error sintáctico: Falta la palabra clave 'END_IF' al final del IF.");
                    yyerrok();
                }
             ;

parte_else: /* vacio */
          | ELSE bloque_ejecutable
          ;

bloque_ejecutable: sentencia_ejecutable
                 | BEGIN sentencias_ejecutables END opt_punto_coma
                 ;

/* Sentencia WHILE - REPEAT (Tema 11) */

sentencia_while : WHILE '(' condicion ')' REPEAT bloque_while
                {
                    imprimirEstructura("Sentencia WHILE-REPEAT (Tema 11)", AnalizadorLexico.lineaActual);
                }
            /* Error (Tema 11): falta la palabra clave REPEAT */
            | WHILE '(' condicion ')' bloque_while
                {
                    yyerror("Error (Tema 11): Falta palabra clave 'REPEAT' en la sentencia WHILE.");
                    yyerrok();
                }
            /* Error: falta el paréntesis de CIERRE ')' de la condición.
               FIX: el mensaje original decía "falta paréntesis de apertura",
               lo cual era incorrecto: en esta alternativa el '(' SÍ está
               presente; lo que falta es el ')'. También faltaba el ';' al
               final del bloque de código Java (error de compilación). */
            | WHILE '(' condicion bloque_while
                {
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' en la condición de la sentencia WHILE.");
                    yyerrok();
                }
            /* Error: falta el paréntesis de APERTURA '(' de la condición.
               FIX: el mensaje original decía "falta paréntesis de cierre",
               invertido respecto de lo que realmente falta en esta
               alternativa (aquí falta el '(', no el ')'). También le
               faltaba el ';' final del bloque de acción. */
            | WHILE condicion ')' bloque_while
                {
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia WHILE.");
                    yyerrok();
                }
            ;
/* PRECAUCIÓN para verificación con la herramienta YACC/BYACC real:
   en las dos últimas alternativas de error (falta un paréntesis), la
   "condicion" (expresion comparador expresion) y "bloque_while" comparten
   parcialmente los mismos tokens de inicio (ambos pueden empezar con ID).
   Esto puede generar avisos de conflicto shift/reduce según el generador
   utilizado. Se recomienda compilar con byacc/bison y revisar el reporte
   de conflictos (no se contó con la herramienta disponible para verificarlo
   en este entorno de revisión). */

bloque_while: BEGIN sentencias_ejecutables END ';'
                {
                    if (val_peek(2) != null && val_peek(2).ival == 0) {
                        yyerror("Error (Tema 11): Falta de cuerpo en la sentencia WHILE-REPEAT.");
                        yyerrok();
                    } else {
                        imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (bloque)", AnalizadorLexico.lineaActual);
                    }
                }
            | sentencia_ejecutable
                {
                    imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (sentencia única)", AnalizadorLexico.lineaActual);
                }
            /* FIX: nueva alternativa que detecta explícitamente el caso de
               cuerpo totalmente ausente, escrito como un ';' suelto
               (ej. "while (a<b) repeat ;"). Antes esto lo "tapaba" en
               silencio la alternativa "sentencia_ejecutable: ';'" que se
               quitó más arriba; ahora se reporta como el error requerido
               "Falta de cuerpo en iteraciones". */
            | ';'
                {
                    yyerror("Error (Tema 11): Falta de cuerpo en la sentencia WHILE-REPEAT.");
                    yyerrok();
                }
            ;

/* Sentencia POUT */

sentencia_pout : POUT '(' CADENA ')' ';'
                {
                    imprimirEstructura("Sentencia POUT con cadena (Tema 9)", AnalizadorLexico.lineaActual);
                }
            | POUT '(' expresion ')' ';'
                {
                    imprimirEstructura("Sentencia POUT con expresión", AnalizadorLexico.lineaActual);
                }
            | POUT '(' ')' ';'
                {
                    yyerror("Error: Falta argumento dentro de la sentencia POUT.");
                    yyerrok();
                }
            ;

/* Sentencia RET */

sentencia_ret: RET '(' expresion ')' ';'
            {
                imprimirEstructura("Sentencia RET con retorno", AnalizadorLexico.lineaActual);
            }
             | RET '(' ')' ';'
            {
                imprimirEstructura("Sentencia RET sin expresión", AnalizadorLexico.lineaActual);
            }
        ;

/* Invocación a función como sentencia */

sentencia_invocacion: invocacion_funcion ';'
            {
                imprimirEstructura("Invocación a función como sentencia", AnalizadorLexico.lineaActual);
            }
        ;

/* Llamada a método como sentencia */

sentencia_llamada_metodo: ID '.' ID '(' lista_argumentos ')' ';'
            {
                imprimirEstructura("Llamada a método como sentencia", AnalizadorLexico.lineaActual);
            }
        ;

/* Condición en IF y WHILE */

condicion: expresion comparador expresion
         ;

comparador: '<'
          | '>'
          | MENOR_IGUAL
          | MAYOR_IGUAL
          | IGUAL_IGUAL
          | DISTINTO
          ;

/* 4. Expresiones y Operandos */

expresion: expresion '+' expresion
        | expresion '-' expresion
        | expresion '*' expresion
        | expresion '/' expresion
        | '-' expresion %prec UMINUS
            {
                if (val_peek(0) != null && val_peek(0).ival == CTE_DOUBLEF) {
                    procesarConstanteNegativaDouble(val_peek(0).sval);
                }
                yyval = new ParserVal();
                if (val_peek(0) != null) {
                    yyval.ival = val_peek(0).ival;
                    yyval.sval = "-" + val_peek(0).sval;
                }
            }
        /* FIX: se agrega la detección del error requerido "Falta de
           operando en expresión" (estaba completamente ausente; sólo
           existía la detección de "falta de operador"). Se agrega una
           alternativa de error por cada operador binario, usando el
           token especial 'error' para capturar el caso en que, tras un
           operador, no hay una expresión válida (por ejemplo "a + ;" o
           "a + )"). Se fija la precedencia de cada alternativa de error
           igual a la de su propio operador (%prec) para no alterar la
           resolución de precedencia/asociatividad ya definida arriba. */
        | expresion '+' error %prec '+'
            {
                yyerror("Error: Falta de operando en expresión (después de '+').");
                yyerrok();
            }
        | expresion '-' error %prec '-'
            {
                yyerror("Error: Falta de operando en expresión (después de '-').");
                yyerrok();
            }
        | expresion '*' error %prec '*'
            {
                yyerror("Error: Falta de operando en expresión (después de '*').");
                yyerrok();
            }
        | expresion '/' error %prec '/'
            {
                yyerror("Error: Falta de operando en expresión (después de '/').");
                yyerrok();
            }
        | expresion expresion
            {
                yyerror("Error: Falta de operador en expresion");
                yyerrok();
            }
        | termino
         ;

termino: ID
            {
                yyval = new ParserVal();
                yyval.ival = ID;
                yyval.sval = $1;
            }
       | CTE_ULONGINT
            {
                yyval = new ParserVal();
                yyval.ival = CTE_ULONGINT;
                yyval.sval = $1;
            }
       | CTE_DOUBLEF
            {
                yyval = new ParserVal();
                yyval.ival = CTE_DOUBLEF;
                yyval.sval = $1;
            }
       | referencia_atributo
       | invocacion_funcion
       | llamada_metodo_expr
       | conversion_todf
       | asignacion_en_expresion
       ;

/* Invocación a funciones: estándar y con orden de evaluación obligatorio (Tema 19) */

invocacion_funcion: ID '(' lista_argumentos ')'
            | ID '(' lista_argumentos ')' '[' lista_constantes ']'
                {
                    imprimirEstructura("Invocación con orden obligatorio de evaluación (Tema 19)", AnalizadorLexico.lineaActual);
                }
        ;

lista_argumentos: /* vacio */
                | lista_argumentos_no_vacia
                ;

lista_argumentos_no_vacia: argumento
                         | lista_argumentos_no_vacia ',' argumento
                         ;

argumento: expresion
         ;

lista_constantes: constante
                | lista_constantes ',' constante
                ;

constante: CTE_ULONGINT
         | CTE_DOUBLEF
         | '-' CTE_DOUBLEF
            {
                procesarConstanteNegativaDouble($2);
            }
         ;

llamada_metodo_expr: ID '.' ID '(' lista_argumentos ')'
                   ;

/* Conversión explícita todf (Tema 33) */

conversion_todf: TODF '(' expresion ')'
            {
                imprimirEstructura("Conversión explícita todf (Tema 33)", AnalizadorLexico.lineaActual);
            }
        ;

/* Asignación en expresiones aritméticas con '=' (Tema 17) */

/* FIX CRÍTICO: en el archivo original faltaba el '|' entre las dos
   alternativas, por lo que la regla completa exigía "ID '=' '(' expresion
   ')' ID ':=' '(' expresion ')'" en secuencia (¡ambos patrones uno detrás
   del otro!), en vez de dos alternativas independientes. Además usaba el
   literal inválido ':=' (dos caracteres entre comillas simples no es un
   token literal válido en yacc) en lugar del token ASIG ya declarado, y al
   bloque de acción de la segunda alternativa le faltaba el ';' final. */
asignacion_en_expresion: ID '=' '(' expresion ')'
            {
                imprimirEstructura("Asignación de expresión en expresión con '=' (Tema 17)", AnalizadorLexico.lineaActual);
            }
        | ID ASIG '(' expresion ')'
            {
                yyerror("Error: Uso del símbolo de asignación normal (':=') donde debe usarse '=' (Tema 17).");
                yyerrok();
            }
        ;

%%

/* CÓDIGO */

private AnalizadorLexico lexico;
private List<String> errores = new ArrayList<>();
private List<String> estructurasDetectadas = new ArrayList<>();

public Parser(AnalizadorLexico lexico) {
    this.lexico = lexico;
}

public Parser(AnalizadorLexico lexico, boolean debug) {
    this.lexico = lexico;
    this.yydebug = debug;
}

int yylex() {
    if (lexico == null) return 0;
    int token = lexico.yylex();
    this.yylval = lexico.yylval;
    return token;
}

void yyerror(String s) {
    int linea = (lexico != null) ? AnalizadorLexico.lineaActual : 1;
    String tokenCtx = "";
    if (yychar > 0 && yychar <= YYMAXTOKEN) {
        String nombre = yyname[yychar];
        if (nombre != null && !nombre.isEmpty()) {
            tokenCtx = " (token inesperado: " + nombre + ")";
        }
    }
    String err = "Línea " + linea + ": Error sintáctico: " + s + tokenCtx;
    errores.add(err);
    System.err.println(err);
}

/* Resetea el flag de error del parser para que no suprima */
/* la emisión de nuevos mensajes de error hasta que logre procesar 3 tokens válidos consecutivos */

void yyerrok() {
    yyerrflag = 0;
}

void imprimirEstructura(String nombre, Object info) {
    String registro = "Línea " + AnalizadorLexico.lineaActual + ": Estructura reconocida: " + nombre + " (" + info + ")";
    estructurasDetectadas.add(registro);
    System.out.println(registro);
}

void imprimirEstructura(String nombre, int linea) {
    String registro = "Línea " + linea + ": Estructura reconocida: " + nombre;
    estructurasDetectadas.add(registro);
    System.out.println(registro);
}

public List<String> getErrores() {
    return errores;
}

public List<String> getEstructurasDetectadas() {
    return estructurasDetectadas;
}

void procesarConstanteNegativaDouble(String lexema) {
    if (lexema == null) return;
    try {
        String limpio = lexema.replace('d', 'e').replace('D', 'e');
        double val = Double.parseDouble(limpio);
        double valNeg = -val;
        double absVal = Math.abs(valNeg);

        // Rango doublef (Tema 8): 2.2250738585072014E-308 a 1.7976931348623157E+308 o 0.0
        if (absVal != 0.0 && (absVal < 2.2250738585072014E-308 || absVal > 1.7976931348623157E+308)) {
            yyerror("Constante doublef negativa fuera de rango: -" + lexema);
            return;
        }

        String lexemaNegativo = "-" + lexema;
        Simbolo s = TablaSimbolos.alta(lexemaNegativo, CTE_DOUBLEF);
        s.setAtributo("tipo", "DOUBLEF");
        s.setAtributo("valor", valNeg);
        imprimirEstructura("Constante doublef negativa detectada: " + lexemaNegativo, AnalizadorLexico.lineaActual);
    } catch (NumberFormatException e) {
        yyerror("Formato numérico inválido en constante doublef: -" + lexema);
    }
}