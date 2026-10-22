%{
import java.io.*;
import java.util.*;
%}

/* DECLARACIONES DE TOKENS */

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
%left '+' '-'
%left '*' '/'
%left UMINUS

%nonassoc PREC_VACIO
%left ID
%left error
%left ';'

/* REGLAS GRAMATICALES */
/* no terminal : definicion {acción} */
/* definición: Tokens en mayúscula, no terminales en minúscula */
/* La barra | permite definiciones alternativas dentro de una regla */

%%

/* 1. Estructura Principal del Programa */                 

programa: ID sentencias_declarativas bloque_principal opt_punto_coma
            {
                imprimirEstructura("Programa: " + $1, AnalizadorLexico.lineaActual);
            }
        | sentencias_declarativas bloque_principal opt_punto_coma
            {
                yyerror("Error: Falta nombre del programa");
                yyerrok();
            }
        | error
            {
                yyerror("Error sintáctico global en la estructura del programa");
            }
        ;

bloque_principal: BEGIN sentencias_ejecutables END
        | sentencias_ejecutables END
            {
                yyerror("Error: Falta de delimitador en sentencias ejecutables, BEGIN.");
            }
        | BEGIN sentencias_ejecutables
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
                     | error ';'
                        {
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia declarativa", AnalizadorLexico.lineaActual);
                        }
                     ;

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

/* Declaración de Funciones */

declaracion_funcion: tipo FUNCTION ID '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables_funcion END opt_punto_coma
            {
                imprimirEstructura("Declaración de función: " + $3, AnalizadorLexico.lineaActual);
            }
        | tipo FUNCTION '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables_funcion END opt_punto_coma
            {
                yyerror("Error: Falta de nombre en funcion");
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
                yyerror("Error: Parámetro formal incompleto (falta el nombre).");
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
                      yyerrok();
                      yyerror("Error sintáctico en declaración interna de la clase.");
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

declaracion_metodo: tipo ID '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables_funcion END ';'
            {
                imprimirEstructura("Declaración de método de clase: " + $2, AnalizadorLexico.lineaActual);
            }
        | opt_private ID '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables_funcion END ';'
            {
                yyerror("Error sintáctico: Falta el tipo de retorno en la declaración del método " + $2);
                yyerrok();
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

/* Sentencias en el programa principal (Prohibido el uso de RET) */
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
                    | sentencia_ret_prohibida_principal
                    | sentencia_invocacion
                    | error ';'
                        {
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia ejecutable del programa", AnalizadorLexico.lineaActual);
                        }
                    ;

sentencia_ret_prohibida_principal: RET '(' expresion ')' ';'
                                     {
                                         yyerror("Error sintáctico: La sentencia RET no está permitida en el programa principal.");
                                         yyerrok();
                                     }
                                 | RET '(' ')' ';'
                                     {
                                         yyerror("Error sintáctico: La sentencia RET no está permitida en el programa principal.");
                                         yyerrok();
                                     }
                                 ;

/* Sentencias en Funciones y Métodos (RET permitido con expresión) */
sentencias_ejecutables_funcion: /* vacio */ %prec PREC_VACIO
                              | sentencias_ejecutables_funcion sentencia_ejecutable_funcion
                              ;

sentencia_ejecutable_funcion: sentencia_asignacion
                            | sentencia_asignacion_atributo
                            | sentencia_llamada_metodo
                            | sentencia_if
                            | sentencia_while
                            | sentencia_pout
                            | sentencia_ret
                            | sentencia_invocacion
                            | error ';'
                                {
                                    yyerrok();
                                    imprimirEstructura("Recuperación de error en sentencia ejecutable de función", AnalizadorLexico.lineaActual);
                                }
                            ;

/* Asignaciones simples y a atributos */

sentencia_asignacion: ID ASIG expresion ';'
            {
                imprimirEstructura("Sentencia de asignación (:=)", AnalizadorLexico.lineaActual);
            }
        ;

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
             | IF condicion ')' bloque_ejecutable parte_else END_IF ';'
                {
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia IF.");
                    yyerrok();
                }
             | IF '(' error bloque_ejecutable parte_else END_IF ';'
                {
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' o condición inválida en la sentencia IF.");
                    yyerrok();
                }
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

/* Sentencia WHILE - REPEAT (Tema 11 Corregido) */

sentencia_while : WHILE '(' condicion ')' REPEAT bloque_while
                {
                    imprimirEstructura("Sentencia WHILE-REPEAT (Tema 11)", AnalizadorLexico.lineaActual);
                }
            | WHILE '(' condicion ')' bloque_while
                {
                    yyerror("Error (Tema 11): Falta palabra clave 'REPEAT' en la sentencia WHILE.");
                    yyerrok();
                }
            | WHILE '(' condicion bloque_while
                {
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' en la condición de la sentencia WHILE.");
                    yyerrok();
                }
            | WHILE condicion ')' bloque_while
                {
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia WHILE.");
                    yyerrok();
                }
            ;

bloque_while: BEGIN sentencias_ejecutables END opt_punto_coma
                {
                    imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (bloque)", AnalizadorLexico.lineaActual);
                }
            | sentencia_ejecutable opt_punto_coma
                {
                    imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (sentencia única)", AnalizadorLexico.lineaActual);
                }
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
                yyerror("Error sintáctico: La sentencia RET debe incluir una expresión de retorno.");
                yyerrok();
            }
        ;

/* Invocaciones */

sentencia_invocacion: invocacion_funcion ';'
            {
                imprimirEstructura("Invocación a función como sentencia", AnalizadorLexico.lineaActual);
            }
        ;

sentencia_llamada_metodo: llamada_metodo_expr ';'
            {
                imprimirEstructura("Llamada a método como sentencia", AnalizadorLexico.lineaActual);
            }
        ;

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

/* Expresiones sin asignación para prohibir anidamientos en Tema 17 */

expresion_sin_asignacion: expresion_sin_asignacion '+' expresion_sin_asignacion
                        | expresion_sin_asignacion '-' expresion_sin_asignacion
                        | expresion_sin_asignacion '*' expresion_sin_asignacion
                        | expresion_sin_asignacion '/' expresion_sin_asignacion
                        | '-' expresion_sin_asignacion %prec UMINUS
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
                        | termino_sin_asignacion
                        ;

termino_sin_asignacion: ID
                      | CTE_ULONGINT
                      | CTE_DOUBLEF
                      | referencia_atributo
                      | invocacion_funcion
                      | llamada_metodo_expr
                      | conversion_todf
                      ;

/* Invocación a funciones (Tema 19) */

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

/* Llamada a método permitiendo prefijo de clase (Tema 31 Corregido) */

llamada_metodo_expr: ID '.' ID '(' lista_argumentos ')'
                        {
                            imprimirEstructura("Llamada a método como sentencia", AnalizadorLexico.lineaActual);
                        }
                   | ID '.' ID '.' ID '(' lista_argumentos ')'
                       {
                           imprimirEstructura("Llamada a método con prefijo de clase (Tema 31)", AnalizadorLexico.lineaActual);
                       }
                   ;

/* Conversión explícita todf (Tema 33) */

conversion_todf: TODF '(' expresion ')'
            {
                imprimirEstructura("Conversión explícita todf (Tema 33)", AnalizadorLexico.lineaActual);
            }
        ;

/* Asignación en expresiones aritméticas con '=' (Tema 17 Corregido) */

asignacion_en_expresion: ID '=' '(' expresion_sin_asignacion ')'
            {
                imprimirEstructura("Asignación de expresión en expresión con '=' (Tema 17)", AnalizadorLexico.lineaActual);
            }
        | ID ASIG '(' expresion_sin_asignacion ')'
            {
                yyerror("Error: Uso del símbolo de asignación normal (':=') donde debe usarse '=' (Tema 17/18).");
                yyerrok();
            }
        | ID '=' '(' expresion ')'
            {
                yyerror("Error (Tema 17): No se permite el anidamiento de asignaciones en expresiones.");
                yyerrok();
            }
        ;

%%

/* CÓDIGO JAVA DE SOPORTE */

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
