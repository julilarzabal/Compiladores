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

/* Tipos de los valores semánticos (campos de ParserVal) */
%type <sval> tipo comparador
%type <obj> expresion expresion_sin_asig termino_sin_asig referencia_atributo
%type <obj> invocacion_funcion llamada_metodo_expr conversion_todf asignacion_en_expresion

/* Precedencia y Asociatividad de Operadores */
%left '+' '-'      // %left significa que es asociativa a izquierda
%left '*' '/'
%left UMINUS       //como esta abajo mayor precedencia
/* EL UMINUS es el de mayor precedencia, entonces este el signo menos operando sobre un solo elemento, se ignora la regla de prioridad normal de la resta y aplica la de IMINUS */


%nonassoc PREC_VACIO
%left ID
%left error
%left ';'
/* IF sin END_IF: ante ELSE o END_IF se prefiere seguir el IF (shift); evita el conflicto shift/reduce */
%nonassoc IF_SIN_END_IF
%nonassoc ELSE END_IF

/* REGLAS GRAMATICALES */
/* no terminal : definicion {acción} */
/* definición: Tokens en mayúscula, no terminales en minúscula */
/* La barra | permite definiciones alternativas dentro de una regla */

%%

/* 1. Estructura Principal del Programa       */                 


programa: ID sentencias_declarativas bloque_principal opt_punto_coma
            {
                Semantica.confirmarNombrePrograma();
                assert $1.equals(Semantica.getNombrePrograma())
                        : "El nombre del programa confirmado ('" + $1 + "') no coincide con el registrado ('"
                                + Semantica.getNombrePrograma() + "')";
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

tipo: ULONGINT      { $$ = Semantica.tipoBasico("ULONGINT"); }
    | DOUBLEF       { $$ = Semantica.tipoBasico("DOUBLEF"); }
    | ID            { $$ = Semantica.tipoDefinido($1); }
    ;

lista_identificadores: ID
            {
                Semantica.declararVariable($1);
            }
        | lista_identificadores ',' ID
            {
                Semantica.declararVariable($3);
            }
        | lista_identificadores ID
            {
                yyerror("Error: Falta de ',' en declaracion de variables");
                Semantica.declararVariable($2);
            }
        ;

/* Declaración de funciones: el ámbito de la función se abre al reconocer su nombre */

declaracion_funcion: tipo FUNCTION ID { Semantica.abrirFuncion($3); } '(' parametros_formales ')' { nivelFuncion++; } sentencias_declarativas_locales BEGIN sentencias_ejecutables END { nivelFuncion--; Semantica.cerrarFuncion(); } opt_punto_coma
            {
                imprimirEstructura("Declaración de función: " + $3, AnalizadorLexico.lineaActual);
            }
        | tipo FUNCTION { Semantica.abrirFuncion(null); } '(' parametros_formales ')' { nivelFuncion++; } sentencias_declarativas_locales BEGIN sentencias_ejecutables END { nivelFuncion--; Semantica.cerrarFuncion(); } opt_punto_coma
            {
                yyerror("Error: Falta de nombre en funcion");
            }
        | FUNCTION ID { Semantica.limpiarTipo(); Semantica.abrirFuncion($2); } '(' parametros_formales ')' { nivelFuncion++; } sentencias_declarativas_locales BEGIN sentencias_ejecutables END { nivelFuncion--; Semantica.cerrarFuncion(); } opt_punto_coma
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
            {
                Semantica.declararParametro($2);
            }
        | tipo
            {
                yyerror("Error: Parámetro formal incompleto (falta el nombre; o, si el identificador anterior se pretendía usar como nombre, falta el tipo).");
            }
        ;

/* Declaración de Clases (Tema 27 y Tema 31): el ámbito de la clase se abre al reconocer su nombre */

declaracion_clase: CLASS ID { Semantica.abrirClase($2); } BEGIN cuerpo_clase END { Semantica.cerrarClase(); } opt_punto_coma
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

opt_private: /* vacio */    { Semantica.setPrivado(false); }
           | PRIVATE        { Semantica.setPrivado(true); }
           ;

declaracion_atributo: tipo lista_identificadores ';'
            {
                imprimirEstructura("Declaración de atributo de clase", AnalizadorLexico.lineaActual);
            }
        ;

declaracion_metodo: tipo ID { Semantica.abrirMetodo($2); } '(' parametros_formales ')' { nivelFuncion++; } sentencias_declarativas_locales BEGIN sentencias_ejecutables END { nivelFuncion--; Semantica.cerrarFuncion(); } ';'
            {
                imprimirEstructura("Declaración de método de clase: " + $2, AnalizadorLexico.lineaActual);
            }
        | ID { Semantica.limpiarTipo(); Semantica.abrirMetodo($1); } '(' parametros_formales ')' { nivelFuncion++; } sentencias_declarativas_locales BEGIN sentencias_ejecutables END { nivelFuncion--; Semantica.cerrarFuncion(); } ';'
            {
                yyerror("Error: Falta el tipo de retorno en la declaración del método " + $1);
            }
        ;

clausula_friend: FRIEND ID ';'
            {
                Semantica.agregarAmigo($2);
                imprimirEstructura("Cláusula friend (Tema 27): " + $2, AnalizadorLexico.lineaActual);
            }
        ;

clausula_extends: EXTENDS lista_clases ';'
            {
                imprimirEstructura("Cláusula herencia múltiple extends (Tema 31)", AnalizadorLexico.lineaActual);
            }
        | EXTENDS ';'
            {
                yyerror("Error: Ausencia de nombre o lista de clases después de extends.");
            }
        ;

lista_clases: ID
            {
                Semantica.agregarPadre($1);
            }
        | lista_clases ',' ID
            {
                Semantica.agregarPadre($3);
            }
        | lista_clases ID
            {
                yyerror("Error: Falta de ',' en la lista de clases de extends");
                Semantica.agregarPadre($2);
            }
        ;

/* Declaración de Typedef Enumeraciones (Tema 23) */

declaracion_typedef: TYPEDEF ID '=' '[' { Semantica.iniciarEnum(); } lista_valores_enumeracion ']' ';'
            {
                Semantica.declararEnumeracion($2);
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
                     {
                         Semantica.agregarValorEnum(TablaSimbolos.buscar($1, TablaSimbolos.TOKEN_CTE));
                     }
                 | CTE_DOUBLEF
                     {
                         Semantica.agregarValorEnum(TablaSimbolos.buscar($1, TablaSimbolos.TOKEN_CTE));
                     }
                 | '-' CTE_DOUBLEF
                     {
                         Semantica.agregarValorEnum(procesarConstanteNegativaDouble($2));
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

/* Asignación simple: ID := expresion ;   Polaca: expresion ID := */

sentencia_asignacion: ID ASIG expresion ';'
            {
                Semantica.asignar(Semantica.destinoAsignacion($1), $3);
                imprimirEstructura("Sentencia de asignación (:=)", AnalizadorLexico.lineaActual);
            }
        ;

/* Asignación a atributos (Tema 28 y Tema 31) */

sentencia_asignacion_atributo: referencia_atributo operador_asignacion_atr expresion ';'
            {
                Semantica.asignar($1, $3);
                imprimirEstructura("Asignación a atributo de objeto (Tema 28/31)", AnalizadorLexico.lineaActual);
            }
        ;

operador_asignacion_atr: '='
                       | ASIG
                       ;

/* La referencia solo resuelve y verifica el atributo; quien la usa decide si lo emite como operando o como destino */

referencia_atributo: ID '.' ID
            {
                $$ = Semantica.resolverAtributo($1, null, $3);
            }
                   | ID '.' ID '.' ID
            {
                $$ = Semantica.resolverAtributo($1, $3, $5);
            }
                   ;

/* Sentencia IF - ELSE: accion_bf genera el salto por falso (BF) al terminar la condición */

sentencia_if : IF '(' condicion ')' accion_bf bloque_ejecutable parte_else END_IF ';'
                {
                    imprimirEstructura("Sentencia IF", AnalizadorLexico.lineaActual);
                }
             /* Error 1: Falta paréntesis de apertura '(' */
             | IF condicion ')' accion_bf bloque_ejecutable parte_else END_IF ';'
                {
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia IF.");
                    yyerrok();
                }
             /* Error 2: Falta paréntesis de cierre ')' o error dentro de la condición */
             | IF '(' error accion_bf bloque_ejecutable parte_else END_IF ';'
                {
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' o condición inválida en la sentencia IF.");
                    yyerrok();
                }
             /* Error 3: Falta la palabra clave 'END_IF' */
             | IF '(' condicion ')' accion_bf bloque_ejecutable parte_else %prec IF_SIN_END_IF
                {
                    yyerror("Error sintáctico: Falta la palabra clave 'END_IF' al final del IF.");
                    yyerrok();
                }
             ;

accion_bf: /* vacio */
            {
                Semantica.generarBF();
            }
         ;

parte_else: /* vacio */ %prec PREC_VACIO
                {
                    Semantica.finIfSinElse();
                }
          | ELSE
                {
                    Semantica.inicioElse();
                }
            bloque_ejecutable
                {
                    Semantica.finElse();
                }
          ;

bloque_ejecutable: sentencia_ejecutable
                 | BEGIN sentencias_ejecutables END opt_punto_coma
                 ;

/* Sentencia WHILE - REPEAT (Tema 11): inicio_while apila el inicio de la condición; al final se genera BI */

sentencia_while : WHILE inicio_while '(' condicion ')' accion_bf REPEAT bloque_while
                {
                    Semantica.finWhile();
                    imprimirEstructura("Sentencia WHILE-REPEAT (Tema 11)", AnalizadorLexico.lineaActual);
                }
            /* Error (Tema 11): falta la palabra clave REPEAT */
            | WHILE inicio_while '(' condicion ')' accion_bf bloque_while
                {
                    Semantica.finWhile();
                    yyerror("Error (Tema 11): Falta palabra clave 'REPEAT' en la sentencia WHILE.");
                }

            | WHILE inicio_while '(' condicion accion_bf bloque_while
                {
                    Semantica.finWhile();
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' en la condición de la sentencia WHILE.");
                }
            | WHILE inicio_while condicion ')' accion_bf bloque_while
                {
                    Semantica.finWhile();
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia WHILE.");
                }
            ;

inicio_while: /* vacio */
                {
                    Semantica.inicioWhile();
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

/* Sentencia POUT:  cadena POUT  |  expresion POUT */

sentencia_pout : POUT '(' CADENA ')' ';'
                {
                    Semantica.emitirSimbolo(TablaSimbolos.buscar($3, TablaSimbolos.TOKEN_CADENA));
                    Semantica.emitirOperador("POUT");
                    imprimirEstructura("Sentencia POUT con cadena (Tema 9)", AnalizadorLexico.lineaActual);
                }
            | POUT '(' expresion ')' ';'
                {
                    Semantica.emitirOperador("POUT");
                    imprimirEstructura("Sentencia POUT con expresión", AnalizadorLexico.lineaActual);
                }
            | POUT '(' ')' ';'
                {
                    yyerror("Error: Falta argumento dentro de la sentencia POUT.");
                }
            ;

/* Sentencia RET:  expresion RET */

sentencia_ret: RET '(' expresion ')' ';'
            {
                if (nivelFuncion == 0) {
                    yyerror("Error: RET solo está permitido dentro de una función o método.");
                } else {
                    Semantica.emitirOperador("RET");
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

sentencia_llamada_metodo: ID '.' ID '(' inicio_args lista_argumentos ')' opt_orden ';'
            {
                Semantica.invocarMetodo($1, null, $3);
                imprimirEstructura("Llamada a método como sentencia", AnalizadorLexico.lineaActual);
            }
        | ID '.' ID '.' ID '(' inicio_args lista_argumentos ')' opt_orden ';'
            {
                Semantica.invocarMetodo($1, $3, $5);
                imprimirEstructura("Llamada a método con prefijo de clase como sentencia", AnalizadorLexico.lineaActual);
            }
        ;

/* Condición en IF y WHILE:  expresion expresion comparador */

condicion: expresion comparador expresion
            {
                Semantica.emitirOperador($2);
            }
         ;

comparador: '<'             { $$ = "<"; }
          | '>'             { $$ = ">"; }
          | MENOR_IGUAL     { $$ = "<="; }
          | MAYOR_IGUAL     { $$ = ">="; }
          | IGUAL_IGUAL     { $$ = "=="; }
          | DISTINTO        { $$ = "!="; }
          ;

/* 4. Expresiones y Operandos (polaca inversa: operandos, luego el operador) */


expresion: expresion '+' expresion      { Semantica.emitirOperador("+"); $$ = null; }
        | expresion '-' expresion       { Semantica.emitirOperador("-"); $$ = null; }
        | expresion '*' expresion       { Semantica.emitirOperador("*"); $$ = null; }
        | expresion '/' expresion       { Semantica.emitirOperador("/"); $$ = null; }
        | '-' expresion %prec UMINUS    { $$ = Semantica.negar($2); }
        | termino_sin_asig
        | asignacion_en_expresion
         ;

/* Expresión sin asignación: se usa dentro de los paréntesis de una
   asignación-en-expresión. Impide el anidamiento de asignaciones. */

expresion_sin_asig: expresion_sin_asig '+' expresion_sin_asig   { Semantica.emitirOperador("+"); $$ = null; }
        | expresion_sin_asig '-' expresion_sin_asig             { Semantica.emitirOperador("-"); $$ = null; }
        | expresion_sin_asig '*' expresion_sin_asig             { Semantica.emitirOperador("*"); $$ = null; }
        | expresion_sin_asig '/' expresion_sin_asig             { Semantica.emitirOperador("/"); $$ = null; }
        | '-' expresion_sin_asig %prec UMINUS                   { $$ = Semantica.negar($2); }
        | termino_sin_asig
        | ID '=' '(' expresion_sin_asig ')'
            {
                yyerror("Error: no se permite el anidamiento de asignaciones dentro de una expresión.");
                $$ = null;
            }
         ;

termino_sin_asig: ID
            {
                $$ = Semantica.operandoVariable($1);
            }
       | CTE_ULONGINT
            {
                $$ = Semantica.operandoConstante($1);
            }
       | CTE_DOUBLEF
            {
                $$ = Semantica.operandoConstante($1);
            }
       | referencia_atributo
            {
                $$ = Semantica.operandoAtributo($1);
            }
       | invocacion_funcion
       | llamada_metodo_expr
       | conversion_todf
       ;

/* Invocación a funciones con orden de evaluación obligatorio (Tema 19). inicio_args marca dónde empieza el
   código de los parámetros reales; al cerrar la invocación se reordena y se generan las copias real -> formal. */

invocacion_funcion: ID '(' inicio_args lista_argumentos ')' opt_orden
            {
                $$ = Semantica.invocarFuncion($1);
                imprimirEstructura("Invocación de función " + $1 + " (Tema 19)", AnalizadorLexico.lineaActual);
            }
        ;

inicio_args: /* vacio */
            {
                Semantica.iniciarArgumentos();
            }
           ;

opt_orden: /* vacio */
         | '[' lista_constantes ']'
         ;

lista_argumentos: /* vacio */
                | lista_argumentos_no_vacia
                ;

lista_argumentos_no_vacia: argumento
                         | lista_argumentos_no_vacia ',' argumento
                         ;

argumento: expresion
            {
                Semantica.finArgumento();
            }
         ;

lista_constantes: constante
                | lista_constantes ',' constante
                ;

constante: CTE_ULONGINT
            {
                Semantica.agregarOrden(TablaSimbolos.buscar($1, TablaSimbolos.TOKEN_CTE));
            }
         | CTE_DOUBLEF
            {
                Semantica.agregarOrden(TablaSimbolos.buscar($1, TablaSimbolos.TOKEN_CTE));
            }
         | '-' CTE_DOUBLEF
            {
                Semantica.agregarOrden(procesarConstanteNegativaDouble($2));
            }
         ;

llamada_metodo_expr: ID '.' ID '(' inicio_args lista_argumentos ')' opt_orden
            {
                $$ = Semantica.invocarMetodo($1, null, $3);
            }
                   | ID '.' ID '.' ID '(' inicio_args lista_argumentos ')' opt_orden
            {
                $$ = Semantica.invocarMetodo($1, $3, $5);
            }
                   ;

/* Conversión explícita todf (Tema 33):  expresion TODF */

conversion_todf: TODF '(' expresion ')'
            {
                Semantica.emitirOperador("TODF");
                $$ = null;
                imprimirEstructura("Conversión explícita todf (Tema 33)", AnalizadorLexico.lineaActual);
            }
        ;

/* Asignación en expresiones aritméticas con '=' (Tema 17):  expresion ID := ID */


asignacion_en_expresion: ID '=' '(' expresion_sin_asig ')'
            {
                $$ = Semantica.asignarEnExpresion($1, $4);
                imprimirEstructura("Asignación de expresión en expresión con '=' (Tema 17)", AnalizadorLexico.lineaActual);
            }
        | ID ASIG '(' expresion_sin_asig ')'
            {
                yyerror("Error: Uso del símbolo de asignación normal (':=') donde debe usarse '=' (Tema 17/18).");
                $$ = null;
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

private boolean primerToken = true;

int yylex() {
    if (lexico == null) return 0;
    int token = lexico.yylex();
    this.yylval = lexico.yylval;
    // Si el programa empieza con un identificador, ese es su nombre y también el ámbito global (name mangling)
    if (primerToken) {
        primerToken = false;
        if (token == ID && yylval.sval != null) {
            Semantica.setNombrePrograma(yylval.sval);
        }
    }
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
        err = s + ultimoContextoGenerico;
        errores.set(errores.size() - 1, err);
        Errores.reemplazarUltimo(Errores.SINTACTICO, linea, err);
        ultimoErrorGenerico = false;
        return;
    }

    err = s + tokenCtx;
    errores.add(err);
    Errores.agregar(Errores.SINTACTICO, linea, err);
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
}

void imprimirEstructura(String nombre, int linea) {
    ultimoErrorGenerico = false;
    String registro = "Línea " + linea + ": Estructura reconocida: " + nombre;
    estructurasDetectadas.add(registro);
}

public List<String> getErrores() {
    return errores;
}

public List<String> getEstructurasDetectadas() {
    return estructurasDetectadas;
}

Simbolo procesarConstanteNegativaDouble(String lexema) {
    if (lexema == null) return null;
    try {
        String limpio = lexema.replace('d', 'e').replace('D', 'e');
        double val = Double.parseDouble(limpio);
        double valNeg = -val;
        double absVal = Math.abs(valNeg);

        // Rango doublef (Tema 8): 2.2250738585072014E-308 a 1.7976931348623157E+308 o 0.0
        if (absVal != 0.0 && (absVal < 2.2250738585072014E-308 || absVal > 1.7976931348623157E+308)) {
            yyerror("Constante doublef negativa fuera de rango: -" + lexema);
            return null;
        }

        String lexemaNegativo = "-" + lexema;
        Simbolo s = TablaSimbolos.alta(lexemaNegativo, TablaSimbolos.TOKEN_CTE);
        s.setAtributo("tipo", "DOUBLEF");
        s.setAtributo("valor", valNeg);
        imprimirEstructura("Constante doublef negativa detectada: " + lexemaNegativo, AnalizadorLexico.lineaActual);
        return s;
    } catch (NumberFormatException e) {
        yyerror("Formato numérico inválido en constante doublef: -" + lexema);
        return null;
    }
}