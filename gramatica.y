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
%left '+' '-'      // %left significa que es asociativa a izquierda
%left '*' '/'
%left UMINUS       //como esta abajo mayor precedencia
/* EL UMINUS es el de mayor precedencia, entonces este el signo menos operando sobre un solo elemento, se ignora la regla de prioridad normal de la resta y aplica la de IMINUS */


%nonassoc PREC_VACIO
%left ID
%left error
%left ';'

/* REGLAS GRAMATICALES */
/* no terminal : definicion {acción} */
/* definición: Tokens en mayúscula, no terminales en minúscula */
/* La barra | permite definiciones alternativas dentro de una regla */

%%

/* 1. Estructura Principal del Programa       */                 


programa: ID sentencias_declarativas bloque_principal opt_punto_coma
            {
                imprimirEstructura("Programa: " + $1, AnalizadorLexico.lineaActual);
                nivelFuncion = 0;
            }
        | sentencias_declarativas bloque_principal opt_punto_coma
            {
                yyerror("Error: Falta nombre del programa");
                yyerrok();
            }
        | error bloque_principal opt_punto_coma
            {
                yyerror("Error: estructura del programa inválida (nombre o declaraciones). Se recupera en BEGIN.");
                yyerrok();
            }
        | ID error bloque_principal opt_punto_coma
            {
                yyerror("Error: declaraciones del programa inválidas. Se recupera en BEGIN.");
                yyerrok();
            }
        ;

bloque_principal: BEGIN sentencias_ejecutables END
        | sentencias_ejecutables END
            {
                yyerror("Error: Falta de delimitador en sentencias ejecutables, BEGIN.");
            }
        | BEGIN sentencias_ejecutables %prec PREC_VACIO
            {
                yyerror("Error: Falta de delimitador en sentencias ejecutables, END.");
            }
        ;


opt_punto_coma: /* vacio */ %prec PREC_VACIO
            {
                yyerror("Error: Falta de ';' al final de las sentencias");
            }
        | ';'
        ;

/* 2. Sentencias Declarativas */

sentencias_declarativas: /* vacio */ %prec PREC_VACIO
                       | sentencias_declarativas sentencia_declarativa
                       ;

sentencia_declarativa: declaracion_variables
                     | declaracion_funcion
                     | declaracion_clase
                     | declaracion_typedef
                     | error
                        {
                            yyerror("Error: declaración inválida en el programa.");
                            yyerrok();
                        }
                     | error ';'
                        {
                            yyerror("Error: declaración inválida; se recupera en ';'.");
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia declarativa", AnalizadorLexico.lineaActual);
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
            }
        ;

/* Declaración de funciones */

declaracion_funcion: tipo FUNCTION ID '(' parametros_formales ')' { nivelFuncion++; } sentencias_declarativas_locales BEGIN sentencias_ejecutables END { nivelFuncion--; } opt_punto_coma
            {
                imprimirEstructura("Declaración de función: " + $3, AnalizadorLexico.lineaActual);
            }
        | tipo FUNCTION '(' parametros_formales ')' { nivelFuncion++; } sentencias_declarativas_locales BEGIN sentencias_ejecutables END { nivelFuncion--; } opt_punto_coma
            {
                yyerror("Error: Falta de nombre en funcion");
            }
        | FUNCTION ID '(' parametros_formales ')' { nivelFuncion++; } sentencias_declarativas_locales BEGIN sentencias_ejecutables END { nivelFuncion--; } opt_punto_coma
            {
                yyerror("Error: Falta el tipo de retorno en la declaración de la función " + $2);
            }
        ;

sentencias_declarativas_locales: /* vacio */
                               | sentencias_declarativas_locales sentencia_declarativa
                               ;

parametros_formales: parametro_formal
                   | parametros_formales ',' parametro_formal
                   ;


parametro_formal: tipo ID
        | tipo
            {
                yyerror("Error: Parámetro formal incompleto (falta el nombre; o, si el identificador anterior se pretendía usar como nombre, falta el tipo).");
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
              | error ';'
                  {
                      yyerror("Error: declaración inválida dentro de la clase; se recupera en ';'.");
                      yyerrok();
                  }
              ;

opt_private: /* vacio */
           | PRIVATE
           ;

declaracion_atributo: tipo lista_identificadores ';'
            {
                imprimirEstructura("Declaración de atributo de clase", AnalizadorLexico.lineaActual);
            }
        ;

declaracion_metodo: tipo ID '(' parametros_formales ')' { nivelFuncion++; } sentencias_declarativas_locales BEGIN sentencias_ejecutables END { nivelFuncion--; } ';'
            {
                imprimirEstructura("Declaración de método de clase: " + $2, AnalizadorLexico.lineaActual);
            }
        | ID '(' parametros_formales ')' { nivelFuncion++; } sentencias_declarativas_locales BEGIN sentencias_ejecutables END { nivelFuncion--; } ';'
            {
                yyerror("Error: Falta el tipo de retorno en la declaración del método " + $1);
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
            }
        ;

lista_valores_enumeracion: valor_enumeracion
                         | lista_valores_enumeracion ',' valor_enumeracion
                         ;

valor_enumeracion: CTE_ULONGINT
                 | CTE_DOUBLEF
                 | '-' CTE_DOUBLEF
                     {
                         procesarConstanteNegativaDouble($2);
                     }
                 ;

/* 3. Sentencias Ejecutables */

sentencias_ejecutables: /* vacio */ %prec PREC_VACIO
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


sentencia_ejecutable: sentencia_asignacion
                    | sentencia_asignacion_atributo
                    | sentencia_llamada_metodo
                    | sentencia_if
                    | sentencia_while
                    | sentencia_pout
                    | sentencia_ret
                    | sentencia_invocacion
                    | ';'
                        {
                            yyerror("Error: sentencia vacía o ';' sobrante en el bloque de sentencias ejecutables.");
                        }
                    | error ';'
                        {
                            yyerror("Error: sentencia ejecutable inválida; se recupera en ';'.");
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia ejecutable", AnalizadorLexico.lineaActual);
                        }
                    ;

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
                }

            | WHILE '(' condicion bloque_while
                {
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' en la condición de la sentencia WHILE.");
                }
            | WHILE condicion ')' bloque_while
                {
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia WHILE.");
                }
            ;

bloque_while: BEGIN sentencias_ejecutables END ';'
                {
                    if (val_peek(2) != null && val_peek(2).ival == 0) {
                        yyerror("Error (Tema 11): Falta de cuerpo en la sentencia WHILE-REPEAT.");
                    } else {
                        imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (bloque)", AnalizadorLexico.lineaActual);
                    }
                }
            | sentencia_ejecutable
                {
                    imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (sentencia única)", AnalizadorLexico.lineaActual);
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
                }
            ;

/* Sentencia RET */

sentencia_ret: RET '(' expresion ')' ';'
            {
                if (nivelFuncion == 0) {
                    yyerror("Error: RET solo está permitido dentro de una función o método.");
                } else {
                    imprimirEstructura("Sentencia RET con retorno", AnalizadorLexico.lineaActual);
                }
            }
             | RET '(' ')' ';'
            {
                yyerror("Error: RET requiere una expresión de retorno; 'ret()' no es válido.");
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
        | ID '.' ID '.' ID '(' lista_argumentos ')' ';'
            {
                imprimirEstructura("Llamada a método con prefijo de clase como sentencia", AnalizadorLexico.lineaActual);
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
        | termino_sin_asig
        | asignacion_en_expresion
         ;

/* Expresión sin asignación: se usa dentro de los paréntesis de una
   asignación-en-expresión. Impide el anidamiento de asignaciones. */

expresion_sin_asig: expresion_sin_asig '+' expresion_sin_asig
        | expresion_sin_asig '-' expresion_sin_asig
        | expresion_sin_asig '*' expresion_sin_asig
        | expresion_sin_asig '/' expresion_sin_asig
        | '-' expresion_sin_asig %prec UMINUS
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
        | termino_sin_asig
        | ID '=' '(' expresion_sin_asig ')'
            {
                yyerror("Error: no se permite el anidamiento de asignaciones dentro de una expresión.");
            }
         ;

termino_sin_asig: ID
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
                   | ID '.' ID '.' ID '(' lista_argumentos ')'
                   ;

/* Conversión explícita todf (Tema 33) */

conversion_todf: TODF '(' expresion ')'
            {
                imprimirEstructura("Conversión explícita todf (Tema 33)", AnalizadorLexico.lineaActual);
            }
        ;

/* Asignación en expresiones aritméticas con '=' (Tema 17) */


asignacion_en_expresion: ID '=' '(' expresion_sin_asig ')'
            {
                imprimirEstructura("Asignación de expresión en expresión con '=' (Tema 17)", AnalizadorLexico.lineaActual);
            }
        | ID ASIG '(' expresion_sin_asig ')'
            {
                yyerror("Error: Uso del símbolo de asignación normal (':=') donde debe usarse '=' (Tema 17/18).");
            }
        ;

%%

/* CÓDIGO */

private AnalizadorLexico lexico;
private List<String> errores = new ArrayList<>();
private List<String> estructurasDetectadas = new ArrayList<>();
private int nivelFuncion = 0;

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

private boolean ultimoErrorGenerico = false;
private String ultimoContextoGenerico = "";

void yyerror(String s) {
    int linea = (lexico != null) ? AnalizadorLexico.lineaActual : 1;

    // Contexto del token en el que se detectó el error (solo se muestra el lexema si el token lo tiene)
    String tokenCtx = "";
    if (yychar > 0 && yychar <= YYMAXTOKEN) {
        String nombre = yyname[yychar];
        if (nombre != null && !nombre.isEmpty()) {
            tokenCtx = " (token inesperado: " + nombre + ")";
        }
        boolean conLexema = yychar == ID || yychar == CTE_ULONGINT || yychar == CTE_DOUBLEF || yychar == CADENA;
        if (conLexema && yylval != null && yylval.sval != null && !yylval.sval.isEmpty()) {
            tokenCtx += " cerca de '" + yylval.sval + "'";
        }
    } else if (yychar == 0) {
        tokenCtx = " (se llegó al fin del archivo)";
    }

    boolean generico = s.equals("syntax error");
    if (generico) {
        s = "construcción inválida; no corresponde a ninguna sentencia del lenguaje en este punto";
    } else if (s.startsWith("Error: ")) {
        s = s.substring("Error: ".length());
    }

    // Un error léxico en la misma línea ya fue informado: no se repite como error sintáctico en cascada
    if (AccionSemantica.hayErrorLexicoEnLinea(linea)) {
        return;
    }

    String err;
    if (!generico && ultimoErrorGenerico && !errores.isEmpty()) {
        // Un mensaje específico reemplaza al genérico que acaba de informarse para el mismo error
        err = "Línea " + linea + ": Error sintáctico: " + s + ultimoContextoGenerico;
        errores.set(errores.size() - 1, err);
        ultimoErrorGenerico = false;
        return;
    }

    err = "Línea " + linea + ": Error sintáctico: " + s + tokenCtx;
    errores.add(err);
    ultimoErrorGenerico = generico;
    ultimoContextoGenerico = tokenCtx;
}

/* Resetea el flag de error del parser */

void yyerrok() {
    yyerrflag = 0;
}

void imprimirEstructura(String nombre, Object info) {
    ultimoErrorGenerico = false;
    String registro = "Línea " + AnalizadorLexico.lineaActual + ": Estructura reconocida: " + nombre + " (" + info + ")";
    estructurasDetectadas.add(registro);
    System.out.println(registro);
}

void imprimirEstructura(String nombre, int linea) {
    ultimoErrorGenerico = false;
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
        Simbolo s = TablaSimbolos.alta(lexemaNegativo, TablaSimbolos.TOKEN_CTE);
        s.setAtributo("tipo", "DOUBLEF");
        s.setAtributo("valor", valNeg);
        imprimirEstructura("Constante doublef negativa detectada: " + lexemaNegativo, AnalizadorLexico.lineaActual);
    } catch (NumberFormatException e) {
        yyerror("Formato numérico inválido en constante doublef: -" + lexema);
    }
}