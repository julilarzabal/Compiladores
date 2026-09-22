//### This file created by BYACC 1.8(/Java extension  1.15)
//### Java capabilities added 7 Jan 97, Bob Jamison
//### Updated : 27 Nov 97  -- Bob Jamison, Joe Nieten
//###           01 Jan 98  -- Bob Jamison -- fixed generic semantic constructor
//###           01 Jun 99  -- Bob Jamison -- added Runnable support
//###           06 Aug 00  -- Bob Jamison -- made state variables class-global
//###           03 Jan 01  -- Bob Jamison -- improved flags, tracing
//###           16 May 01  -- Bob Jamison -- added custom stack sizing
//###           04 Mar 02  -- Yuval Oren  -- improved java performance, added options
//###           14 Mar 02  -- Tomas Hurka -- -d support, static initializer workaround
//### Please send bug reports to tom@hukatronic.cz
//### static char yysccsid[] = "@(#)yaccpar	1.8 (Berkeley) 01/20/90";






//#line 2 "gramatica.y"
import java.io.*;
import java.util.*;

/*
 * Parser sintáctico generado mediante BYacc/J para el compilador del TP2.
 * Cumple estrictamente con la especificación y los 12 temas asignados.
 */
//#line 25 "Parser.java"




public class Parser
{

boolean yydebug;        //do I want debug output?
int yynerrs;            //number of errors so far
int yyerrflag;          //was there an error?
int yychar;             //the current working character

//########## MESSAGES ##########
//###############################################################
// method: debug
//###############################################################
void debug(String msg)
{
  if (yydebug)
    System.out.println(msg);
}

//########## STATE STACK ##########
final static int YYSTACKSIZE = 500;  //maximum stack size
int statestk[] = new int[YYSTACKSIZE]; //state stack
int stateptr;
int stateptrmax;                     //highest index of stackptr
int statemax;                        //state when highest index reached
//###############################################################
// methods: state stack push,pop,drop,peek
//###############################################################
final void state_push(int state)
{
  try {
		stateptr++;
		statestk[stateptr]=state;
	 }
	 catch (ArrayIndexOutOfBoundsException e) {
     int oldsize = statestk.length;
     int newsize = oldsize * 2;
     int[] newstack = new int[newsize];
     System.arraycopy(statestk,0,newstack,0,oldsize);
     statestk = newstack;
     statestk[stateptr]=state;
  }
}
final int state_pop()
{
  return statestk[stateptr--];
}
final void state_drop(int cnt)
{
  stateptr -= cnt; 
}
final int state_peek(int relative)
{
  return statestk[stateptr-relative];
}
//###############################################################
// method: init_stacks : allocate and prepare stacks
//###############################################################
final boolean init_stacks()
{
  stateptr = -1;
  val_init();
  return true;
}
//###############################################################
// method: dump_stacks : show n levels of the stacks
//###############################################################
void dump_stacks(int count)
{
int i;
  System.out.println("=index==state====value=     s:"+stateptr+"  v:"+valptr);
  for (i=0;i<count;i++)
    System.out.println(" "+i+"    "+statestk[i]+"      "+valstk[i]);
  System.out.println("======================");
}


//########## SEMANTIC VALUES ##########
//public class ParserVal is defined in ParserVal.java


String   yytext;//user variable to return contextual strings
ParserVal yyval; //used to return semantic vals from action routines
ParserVal yylval;//the 'lval' (result) I got from yylex()
ParserVal valstk[];
int valptr;
//###############################################################
// methods: value stack push,pop,drop,peek.
//###############################################################
void val_init()
{
  valstk=new ParserVal[YYSTACKSIZE];
  yyval=new ParserVal();
  yylval=new ParserVal();
  valptr=-1;
}
void val_push(ParserVal val)
{
  if (valptr>=YYSTACKSIZE)
    return;
  valstk[++valptr]=val;
}
ParserVal val_pop()
{
  if (valptr<0)
    return new ParserVal();
  return valstk[valptr--];
}
void val_drop(int cnt)
{
int ptr;
  ptr=valptr-cnt;
  if (ptr<0)
    return;
  valptr = ptr;
}
ParserVal val_peek(int relative)
{
int ptr;
  ptr=valptr-relative;
  if (ptr<0)
    return new ParserVal();
  return valstk[ptr];
}
final ParserVal dup_yyval(ParserVal val)
{
  ParserVal dup = new ParserVal();
  dup.ival = val.ival;
  dup.dval = val.dval;
  dup.sval = val.sval;
  dup.obj = val.obj;
  return dup;
}
//#### end semantic value section ####
public final static short ID=257;
public final static short CTE_ULONGINT=258;
public final static short CTE_DOUBLEF=259;
public final static short CADENA=260;
public final static short ASIG=261;
public final static short IGUAL_IGUAL=262;
public final static short DISTINTO=263;
public final static short MENOR_IGUAL=264;
public final static short MAYOR_IGUAL=265;
public final static short IF=266;
public final static short ELSE=267;
public final static short END_IF=268;
public final static short BEGIN=269;
public final static short END=270;
public final static short POUT=271;
public final static short RET=272;
public final static short CLASS=273;
public final static short FUNCTION=274;
public final static short ULONGINT=275;
public final static short DOUBLEF=276;
public final static short WHILE=277;
public final static short REPEAT=278;
public final static short TYPEDEF=279;
public final static short PRIVATE=280;
public final static short FRIEND=281;
public final static short EXTENDS=282;
public final static short TODF=283;
public final static short UMINUS=284;
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    2,    3,    3,    1,    1,    5,    5,    5,    5,
    5,    6,   10,   10,   10,   11,   11,    7,   13,   13,
   12,   12,   14,    8,   15,   15,   16,   16,   16,   16,
   17,   17,   18,   19,   20,   21,    9,   22,   22,   23,
   23,   23,    4,    4,   24,   24,   24,   24,   24,   24,
   24,   24,   24,   24,   25,   26,   35,   35,   34,   34,
   28,   38,   38,   37,   37,   29,   39,   39,   30,   30,
   31,   31,   32,   27,   36,   42,   42,   42,   42,   42,
   42,   33,   33,   33,   33,   33,   33,   43,   43,   43,
   43,   43,   43,   43,   43,   40,   40,   41,   41,   48,
   48,   49,   47,   47,   50,   50,   50,   44,   45,   46,
};
final static short yylen[] = {                            2,
    4,    3,    0,    1,    0,    2,    1,    1,    1,    1,
    2,    3,    1,    1,    1,    1,    3,   11,    0,    2,
    1,    3,    2,    6,    0,    2,    2,    2,    1,    1,
    0,    1,    3,   10,    3,    3,    7,    1,    3,    1,
    1,    2,    0,    2,    1,    1,    1,    1,    1,    1,
    1,    1,    1,    2,    4,    4,    1,    1,    3,    5,
    8,    0,    2,    1,    4,    6,    4,    1,    5,    5,
    5,    4,    2,    7,    3,    1,    1,    1,    1,    1,
    1,    3,    3,    3,    3,    2,    1,    1,    1,    1,
    1,    1,    1,    1,    1,    4,    7,    0,    1,    1,
    3,    1,    1,    3,    1,    1,    2,    6,    4,    5,
};
final static short yydefred[] = {                         0,
    5,    0,    0,    0,   15,   43,    0,   13,   14,    0,
    0,    6,    7,    8,    9,   10,    0,   11,    0,    0,
    0,    4,    1,   16,    0,    0,    0,    0,    0,    2,
    0,    0,    0,   53,   44,   45,   46,   47,   48,   49,
   50,   51,   52,    0,    0,   25,    0,    0,   12,    0,
   54,    0,    0,    0,    0,    0,    0,    0,   58,   57,
    0,   73,    0,    0,    0,   17,    0,   89,   90,    0,
    0,    0,   91,   92,   87,   93,   94,   95,    0,    0,
    0,  100,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,   32,    0,    0,   26,    0,   29,   30,   40,
   41,    0,    0,   38,    0,    0,   21,    0,    0,    0,
   86,    0,    0,    0,    0,   55,    0,    0,    0,    0,
   80,   81,   78,   79,   76,   77,    0,    0,    0,    0,
   72,    0,    0,   56,   24,    0,    0,    0,   27,   28,
   42,    0,    0,   23,    0,   19,    0,    0,    0,    0,
    0,   84,   85,    0,  101,    0,   60,    0,   43,   64,
    0,   69,   70,   71,    0,   35,   36,    0,    0,   39,
   37,   22,    0,    0,    0,  109,  105,  106,    0,    0,
  103,    0,    0,    0,    0,   43,   68,   66,    0,   33,
   43,   20,  110,    0,  107,    0,   97,   74,    0,   63,
    0,    0,    0,    0,  108,  104,   65,   61,    0,   19,
    0,   67,    0,   18,   43,    0,    0,   34,
};
final static short yydgoto[] = {                          2,
    3,   11,   23,   19,  192,   13,   14,   15,   16,   17,
   26,  106,  173,  107,   63,   96,   97,  139,  140,   98,
   99,  103,  104,   35,   36,   37,   38,   39,   40,   41,
   42,   43,   79,   73,   61,   85,  161,  185,  188,   74,
   80,  127,   75,   76,   77,   78,  180,   81,   82,  181,
};
final static short yysindex[] = {                      -183,
    0,    0, -159,   23,    0,    0, -158,    0,    0, -150,
   56,    0,    0,    0,    0,    0, -191,    0,   11, -142,
   74,    0,    0,    0, -121,   32,   88,  -27,  105,    0,
  117,  119,  139,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  -59,  124,    0,   96,  149,    0,  -67,
    0,  -44,  -44,  -66,  -44,  -38,  -41,  -44,    0,    0,
  -44,    0,  -96,  -22, -125,    0,   41,    0,    0,  152,
  -44,  122,    0,    0,    0,    0,    0,    0,  233,  155,
  153,    0,   40,   30,  157,  158,  163,  134,  317,  159,
  135,   56,    0,  -48,  -46,    0, -125,    0,    0,    0,
    0,  -52,  -28,    0,  -45,  -24,    0,  183,  -30,  -44,
    0,  -44,  -44,  -44,  -44,    0,  133,  -44,  -44,  -29,
    0,    0,    0,    0,    0,    0,  -44,  -31,  174,  184,
    0,  185,  -23,    0,    0,  188,   35,   -7,    0,    0,
    0,  -22,  197,    0, -125,    0,  -44,   85,  327,   86,
   86,    0,    0,  -10,    0,  216,    0,  233,    0,    0,
   -5,    0,    0,    0,   34,    0,    0,  229,   52,    0,
    0,    0, -135,  334,  -44,    0,    0,    0,   20,  -26,
    0,  211,   42,  -31,   16,    0,    0,    0, -125,    0,
    0,    0,    0,  244,    0,  -10,    0,    0,   56,    0,
  227,   59,   44,   67,    0,    0,    0,    0,  228,    0,
   56,    0, -127,    0,    0,   84,  230,    0,
};
final static short yyrindex[] = {                         0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  296,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  260,    0,    0,    0,    0,    0,    0,    0,
    0,    0, -120,    0,    0,    0,  -33,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  127,    0,
  261,    0,  -58,    0,    0,    0,    0,    0,    0,    0,
    0, -103,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  -11,    0,  260,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,   -4,    0,    1,
    9,    0,    0,    0,    0,    0,    0,  263,    0,    0,
   39,    0,    0,    0,    0,    0,    0,   64,    0,    0,
    0,    0,    0,    0,  260,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0, -243,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
 -103,    0,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
    0,    0,  -87, -102,  306,    0,    0,    0,    0,  -50,
  -74,  128,  108,  175,    0,    0,    0,    0,    0,    0,
    0,    0,  179, -106,    0,    0,    0,    0,    0,    0,
    0,    0,   48,  169,    0,  264,  142,    0,    0,  182,
 -113,    0,    0,    0,    0,    0,    0,    0,  209,  132,
};
final static int YYTABLESIZE=398;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         88,
   71,   60,   59,   71,  135,  156,   71,   88,   88,   88,
   88,   88,   53,   88,  105,  142,  146,  196,   54,  145,
  137,  160,  102,    3,    3,   88,   88,   34,   88,   96,
   96,   96,   96,   96,  179,   96,   59,   59,   59,   59,
   59,   82,   59,   82,   82,   82,  138,   96,   96,   83,
   96,   83,   83,   83,   59,   59,  183,   59,  187,   82,
   82,  194,   82,  169,  143,   24,  197,   83,   83,   34,
   83,  114,  112,    1,  113,   50,  115,  160,   50,  119,
   53,   18,   25,  202,  210,  120,  109,  145,  204,  125,
   49,  126,   34,  167,  105,   50,    4,    5,   20,   72,
   34,  108,   84,   87,   89,   84,   21,   16,   91,    6,
  190,  207,  216,    7,   22,    8,    9,   34,  111,   10,
    4,    5,   16,  214,  175,   34,   46,  114,    4,    5,
  120,    5,  115,  191,   47,   48,   31,    7,  105,    8,
    9,  215,   34,   10,   55,    7,   51,    8,    9,    8,
    9,   10,    3,    3,   31,   31,   56,  149,   57,  150,
  151,  152,  153,  114,  112,    3,  113,  102,  115,    3,
  102,    3,    3,   92,  158,    3,  114,  112,   58,  113,
  116,  115,   62,   93,   94,   95,   64,   44,   65,   66,
   83,  110,  131,  134,  174,  117,  118,  128,  129,  133,
   45,   59,   59,  130,  114,  112,  141,  113,  136,  115,
   24,  144,   67,   68,   69,   67,   68,   69,   67,   68,
   69,   86,  147,  154,   27,   28,  148,  157,   88,   88,
   88,   88,  162,   52,   29,  100,  101,  159,   70,   31,
   32,   70,  163,  164,   70,   33,  166,  177,  178,  168,
   96,   96,   96,   96,  165,  171,  182,   59,   59,   59,
   59,  184,   82,   82,   82,   82,   27,   28,  189,  198,
   83,   83,   83,   83,  114,  112,   29,  113,  195,  115,
   30,   31,   32,  201,  205,  208,  212,   33,  218,   27,
   28,  121,  122,  123,  124,    3,   44,   27,   28,   29,
   98,   99,  186,   75,   31,   32,   62,   29,   12,   45,
   33,  199,   31,   32,   27,   28,  203,  213,   33,  172,
  170,   90,   27,   28,   29,  200,  155,  206,  209,   31,
   32,    0,   29,   44,    0,   33,  211,   31,   32,   27,
   28,    0,    0,   33,    0,    0,   45,    0,    0,   29,
    0,   44,   44,  217,   31,   32,    0,  132,  114,  112,
   33,  113,    0,  115,   45,   45,    0,  176,  114,  112,
   44,  113,   44,  115,  193,  114,  112,    0,  113,    0,
  115,    0,    0,   45,   44,   45,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,   45,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                         41,
   45,   61,   61,   45,   92,  119,   45,   41,   42,   43,
   44,   45,   40,   47,   65,   44,   41,   44,   46,   44,
   95,  128,   45,  267,  268,   59,   60,   59,   62,   41,
   42,   43,   44,   45,   45,   47,   41,   42,   43,   44,
   45,   41,   47,   43,   44,   45,   97,   59,   60,   41,
   62,   43,   44,   45,   59,   60,  159,   62,  165,   59,
   60,  175,   62,  138,   93,  257,   93,   59,   60,   59,
   62,   42,   43,  257,   45,   44,   47,  184,   44,   40,
   40,   59,  274,  186,   41,   46,   46,   44,  191,   60,
   59,   62,   59,   59,  145,   44,  256,  257,  257,   52,
   59,   61,   55,   56,   57,   58,  257,   44,   61,  269,
   59,  199,  215,  273,   59,  275,  276,   59,   71,  279,
  256,  257,   59,  211,   40,   59,  269,   42,  256,  257,
   46,  257,   47,  269,   61,  257,  257,  273,  189,  275,
  276,  269,   59,  279,   40,  273,   59,  275,  276,  275,
  276,  279,  256,  257,  275,  276,   40,  110,   40,  112,
  113,  114,  115,   42,   43,  269,   45,   41,   47,  273,
   44,  275,  276,  270,  127,  279,   42,   43,   40,   45,
   59,   47,   59,  280,  281,  282,   91,   19,   40,  257,
  257,   40,   59,   59,  147,   41,   44,   41,   41,   41,
   19,  261,  261,   41,   42,   43,  259,   45,  257,   47,
  257,  257,  257,  258,  259,  257,  258,  259,  257,  258,
  259,  260,   40,   91,  256,  257,  257,  257,  262,  263,
  264,  265,   59,  261,  266,  258,  259,  269,  283,  271,
  272,  283,   59,   59,  283,  277,   59,  258,  259,  257,
  262,  263,  264,  265,  278,   59,   41,  262,  263,  264,
  265,  267,  262,  263,  264,  265,  256,  257,   40,   59,
  262,  263,  264,  265,   42,   43,  266,   45,  259,   47,
  270,  271,  272,  268,   41,   59,   59,  277,   59,  256,
  257,  262,  263,  264,  265,    0,  128,  256,  257,  266,
   41,   41,  269,   41,  271,  272,  268,  266,    3,  128,
  277,  270,  271,  272,  256,  257,  189,  210,  277,  145,
  142,   58,  256,  257,  266,  184,  118,  196,  270,  271,
  272,   -1,  266,  165,   -1,  277,  270,  271,  272,  256,
  257,   -1,   -1,  277,   -1,   -1,  165,   -1,   -1,  266,
   -1,  183,  184,  270,  271,  272,   -1,   41,   42,   43,
  277,   45,   -1,   47,  183,  184,   -1,   41,   42,   43,
  202,   45,  204,   47,   41,   42,   43,   -1,   45,   -1,
   47,   -1,   -1,  202,  216,  204,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,  216,
};
}
final static short YYFINAL=2;
final static short YYMAXTOKEN=284;
final static String yyname[] = {
"end-of-file",null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,"'('","')'","'*'","'+'","','",
"'-'","'.'","'/'",null,null,null,null,null,null,null,null,null,null,null,"';'",
"'<'","'='","'>'",null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
"'['",null,"']'",null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,null,
null,null,null,null,null,null,null,"ID","CTE_ULONGINT","CTE_DOUBLEF","CADENA",
"ASIG","IGUAL_IGUAL","DISTINTO","MENOR_IGUAL","MAYOR_IGUAL","IF","ELSE",
"END_IF","BEGIN","END","POUT","RET","CLASS","FUNCTION","ULONGINT","DOUBLEF",
"WHILE","REPEAT","TYPEDEF","PRIVATE","FRIEND","EXTENDS","TODF","UMINUS",
};
final static String yyrule[] = {
"$accept : programa",
"programa : ID sentencias_declarativas bloque_principal opt_punto_coma",
"bloque_principal : BEGIN sentencias_ejecutables END",
"opt_punto_coma :",
"opt_punto_coma : ';'",
"sentencias_declarativas :",
"sentencias_declarativas : sentencias_declarativas sentencia_declarativa",
"sentencia_declarativa : declaracion_variables",
"sentencia_declarativa : declaracion_funcion",
"sentencia_declarativa : declaracion_clase",
"sentencia_declarativa : declaracion_typedef",
"sentencia_declarativa : error ';'",
"declaracion_variables : tipo lista_identificadores ';'",
"tipo : ULONGINT",
"tipo : DOUBLEF",
"tipo : ID",
"lista_identificadores : ID",
"lista_identificadores : lista_identificadores ',' ID",
"declaracion_funcion : tipo FUNCTION ID '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables END opt_punto_coma",
"sentencias_declarativas_locales :",
"sentencias_declarativas_locales : sentencias_declarativas_locales sentencia_declarativa",
"parametros_formales : parametro_formal",
"parametros_formales : parametros_formales ',' parametro_formal",
"parametro_formal : tipo ID",
"declaracion_clase : CLASS ID BEGIN cuerpo_clase END opt_punto_coma",
"cuerpo_clase :",
"cuerpo_clase : cuerpo_clase elemento_clase",
"elemento_clase : opt_private declaracion_atributo",
"elemento_clase : opt_private declaracion_metodo",
"elemento_clase : clausula_friend",
"elemento_clase : clausula_extends",
"opt_private :",
"opt_private : PRIVATE",
"declaracion_atributo : tipo lista_identificadores ';'",
"declaracion_metodo : tipo ID '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables END ';'",
"clausula_friend : FRIEND ID ';'",
"clausula_extends : EXTENDS lista_identificadores ';'",
"declaracion_typedef : TYPEDEF ID '=' '[' lista_valores_enumeracion ']' ';'",
"lista_valores_enumeracion : valor_enumeracion",
"lista_valores_enumeracion : lista_valores_enumeracion ',' valor_enumeracion",
"valor_enumeracion : CTE_ULONGINT",
"valor_enumeracion : CTE_DOUBLEF",
"valor_enumeracion : '-' CTE_DOUBLEF",
"sentencias_ejecutables :",
"sentencias_ejecutables : sentencias_ejecutables sentencia_ejecutable",
"sentencia_ejecutable : sentencia_asignacion",
"sentencia_ejecutable : sentencia_asignacion_atributo",
"sentencia_ejecutable : sentencia_llamada_metodo",
"sentencia_ejecutable : sentencia_if",
"sentencia_ejecutable : sentencia_while",
"sentencia_ejecutable : sentencia_pout",
"sentencia_ejecutable : sentencia_ret",
"sentencia_ejecutable : sentencia_invocacion",
"sentencia_ejecutable : ';'",
"sentencia_ejecutable : error ';'",
"sentencia_asignacion : ID ASIG expresion ';'",
"sentencia_asignacion_atributo : referencia_atributo operador_asignacion_atr expresion ';'",
"operador_asignacion_atr : '='",
"operador_asignacion_atr : ASIG",
"referencia_atributo : ID '.' ID",
"referencia_atributo : ID '.' ID '.' ID",
"sentencia_if : IF '(' condicion ')' bloque_ejecutable parte_else END_IF ';'",
"parte_else :",
"parte_else : ELSE bloque_ejecutable",
"bloque_ejecutable : sentencia_ejecutable",
"bloque_ejecutable : BEGIN sentencias_ejecutables END opt_punto_coma",
"sentencia_while : WHILE '(' condicion ')' REPEAT bloque_while",
"bloque_while : BEGIN sentencias_ejecutables END ';'",
"bloque_while : sentencia_ejecutable",
"sentencia_pout : POUT '(' CADENA ')' ';'",
"sentencia_pout : POUT '(' expresion ')' ';'",
"sentencia_ret : RET '(' expresion ')' ';'",
"sentencia_ret : RET '(' ')' ';'",
"sentencia_invocacion : invocacion_funcion ';'",
"sentencia_llamada_metodo : ID '.' ID '(' lista_argumentos ')' ';'",
"condicion : expresion comparador expresion",
"comparador : '<'",
"comparador : '>'",
"comparador : MENOR_IGUAL",
"comparador : MAYOR_IGUAL",
"comparador : IGUAL_IGUAL",
"comparador : DISTINTO",
"expresion : expresion '+' expresion",
"expresion : expresion '-' expresion",
"expresion : expresion '*' expresion",
"expresion : expresion '/' expresion",
"expresion : '-' expresion",
"expresion : termino",
"termino : ID",
"termino : CTE_ULONGINT",
"termino : CTE_DOUBLEF",
"termino : referencia_atributo",
"termino : invocacion_funcion",
"termino : llamada_metodo_expr",
"termino : conversion_todf",
"termino : asignacion_en_expresion",
"invocacion_funcion : ID '(' lista_argumentos ')'",
"invocacion_funcion : ID '(' lista_argumentos ')' '[' lista_constantes ']'",
"lista_argumentos :",
"lista_argumentos : lista_argumentos_no_vacia",
"lista_argumentos_no_vacia : argumento",
"lista_argumentos_no_vacia : lista_argumentos_no_vacia ',' argumento",
"argumento : expresion",
"lista_constantes : constante",
"lista_constantes : lista_constantes ',' constante",
"constante : CTE_ULONGINT",
"constante : CTE_DOUBLEF",
"constante : '-' CTE_DOUBLEF",
"llamada_metodo_expr : ID '.' ID '(' lista_argumentos ')'",
"conversion_todf : TODF '(' expresion ')'",
"asignacion_en_expresion : ID '=' '(' expresion ')'",
};

//#line 398 "gramatica.y"

/* ------------------------------------------------------------- */
/* Código Java de soporte integrado al Parser                   */
/* ------------------------------------------------------------- */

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

/** Resetea el flag de error del parser (equivalente a yyerrok en yacc C). */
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

//#line 555 "Parser.java"
//###############################################################
// method: yylexdebug : check lexer state
//###############################################################
void yylexdebug(int state,int ch)
{
String s=null;
  if (ch < 0) ch=0;
  if (ch <= YYMAXTOKEN) //check index bounds
     s = yyname[ch];    //now get it
  if (s==null)
    s = "illegal-symbol";
  debug("state "+state+", reading "+ch+" ("+s+")");
}





//The following are now global, to aid in error reporting
int yyn;       //next next thing to do
int yym;       //
int yystate;   //current parsing state from state table
String yys;    //current token string


//###############################################################
// method: yyparse : parse input and execute indicated items
//###############################################################
int yyparse()
{
boolean doaction;
  init_stacks();
  yynerrs = 0;
  yyerrflag = 0;
  yychar = -1;          //impossible char forces a read
  yystate=0;            //initial state
  state_push(yystate);  //save it
  val_push(yylval);     //save empty value
  while (true) //until parsing is done, either correctly, or w/error
    {
    doaction=true;
    if (yydebug) debug("loop"); 
    //#### NEXT ACTION (from reduction table)
    for (yyn=yydefred[yystate];yyn==0;yyn=yydefred[yystate])
      {
      if (yydebug) debug("yyn:"+yyn+"  state:"+yystate+"  yychar:"+yychar);
      if (yychar < 0)      //we want a char?
        {
        yychar = yylex();  //get next token
        if (yydebug) debug(" next yychar:"+yychar);
        //#### ERROR CHECK ####
        if (yychar < 0)    //it it didn't work/error
          {
          yychar = 0;      //change it to default string (no -1!)
          if (yydebug)
            yylexdebug(yystate,yychar);
          }
        }//yychar<0
      yyn = yysindex[yystate];  //get amount to shift by (shift index)
      if ((yyn != 0) && (yyn += yychar) >= 0 &&
          yyn <= YYTABLESIZE && yycheck[yyn] == yychar)
        {
        if (yydebug)
          debug("state "+yystate+", shifting to state "+yytable[yyn]);
        //#### NEXT STATE ####
        yystate = yytable[yyn];//we are in a new state
        state_push(yystate);   //save it
        val_push(yylval);      //push our lval as the input for next rule
        yychar = -1;           //since we have 'eaten' a token, say we need another
        if (yyerrflag > 0)     //have we recovered an error?
           --yyerrflag;        //give ourselves credit
        doaction=false;        //but don't process yet
        break;   //quit the yyn=0 loop
        }

    yyn = yyrindex[yystate];  //reduce
    if ((yyn !=0 ) && (yyn += yychar) >= 0 &&
            yyn <= YYTABLESIZE && yycheck[yyn] == yychar)
      {   //we reduced!
      if (yydebug) debug("reduce");
      yyn = yytable[yyn];
      doaction=true; //get ready to execute
      break;         //drop down to actions
      }
    else //ERROR RECOVERY
      {
      if (yyerrflag==0)
        {
        yyerror("syntax error");
        yynerrs++;
        }
      if (yyerrflag < 3) //low error count?
        {
        yyerrflag = 3;
        while (true)   //do until break
          {
          if (stateptr<0)   //check for under & overflow here
            {
            yyerror("stack underflow. aborting...");  //note lower case 's'
            return 1;
            }
          yyn = yysindex[state_peek(0)];
          if ((yyn != 0) && (yyn += YYERRCODE) >= 0 &&
                    yyn <= YYTABLESIZE && yycheck[yyn] == YYERRCODE)
            {
            if (yydebug)
              debug("state "+state_peek(0)+", error recovery shifting to state "+yytable[yyn]+" ");
            yystate = yytable[yyn];
            state_push(yystate);
            val_push(yylval);
            doaction=false;
            break;
            }
          else
            {
            if (yydebug)
              debug("error recovery discarding state "+state_peek(0)+" ");
            if (stateptr<0)   //check for under & overflow here
              {
              yyerror("Stack underflow. aborting...");  //capital 'S'
              return 1;
              }
            state_pop();
            val_pop();
            }
          }
        }
      else            //discard this token
        {
        if (yychar == 0)
          return 1; //yyabort
        if (yydebug)
          {
          yys = null;
          if (yychar <= YYMAXTOKEN) yys = yyname[yychar];
          if (yys == null) yys = "illegal-symbol";
          debug("state "+yystate+", error recovery discards token "+yychar+" ("+yys+")");
          }
        yychar = -1;  //read another
        }
      }//end error recovery
    }//yyn=0 loop
    if (!doaction)   //any reason not to proceed?
      continue;      //skip action
    yym = yylen[yyn];          //get count of terminals on rhs
    if (yydebug)
      debug("state "+yystate+", reducing "+yym+" by rule "+yyn+" ("+yyrule[yyn]+")");
    if (yym>0)                 //if count of rhs not 'nil'
      yyval = val_peek(yym-1); //get current semantic value
    yyval = dup_yyval(yyval); //duplicate yyval if ParserVal is used as semantic value
    switch(yyn)
      {
//########## USER-SUPPLIED ACTIONS ##########
case 1:
//#line 56 "gramatica.y"
{
                imprimirEstructura("Programa: " + val_peek(3).sval, AnalizadorLexico.lineaActual);
            }
break;
case 11:
//#line 81 "gramatica.y"
{
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia declarativa", AnalizadorLexico.lineaActual);
                        }
break;
case 12:
//#line 89 "gramatica.y"
{
                imprimirEstructura("Declaración de variables", AnalizadorLexico.lineaActual);
            }
break;
case 18:
//#line 105 "gramatica.y"
{
                imprimirEstructura("Declaración de función: " + val_peek(8).sval, AnalizadorLexico.lineaActual);
            }
break;
case 24:
//#line 123 "gramatica.y"
{
                imprimirEstructura("Declaración de clase: " + val_peek(4).sval, AnalizadorLexico.lineaActual);
            }
break;
case 33:
//#line 143 "gramatica.y"
{
                imprimirEstructura("Declaración de atributo de clase", AnalizadorLexico.lineaActual);
            }
break;
case 34:
//#line 149 "gramatica.y"
{
                imprimirEstructura("Declaración de método de clase: " + val_peek(8).sval, AnalizadorLexico.lineaActual);
            }
break;
case 35:
//#line 155 "gramatica.y"
{
                imprimirEstructura("Cláusula friend (Tema 27): " + val_peek(1).sval, AnalizadorLexico.lineaActual);
            }
break;
case 36:
//#line 161 "gramatica.y"
{
                imprimirEstructura("Cláusula herencia múltiple extends (Tema 31)", AnalizadorLexico.lineaActual);
            }
break;
case 37:
//#line 168 "gramatica.y"
{
                imprimirEstructura("Declaración typedef enumeración (Tema 23): " + val_peek(5).sval, AnalizadorLexico.lineaActual);
            }
break;
case 54:
//#line 200 "gramatica.y"
{
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia ejecutable", AnalizadorLexico.lineaActual);
                        }
break;
case 55:
//#line 208 "gramatica.y"
{
                imprimirEstructura("Sentencia de asignación (:=)", AnalizadorLexico.lineaActual);
            }
break;
case 56:
//#line 215 "gramatica.y"
{
                imprimirEstructura("Asignación a atributo de objeto (Tema 28/31)", AnalizadorLexico.lineaActual);
            }
break;
case 61:
//#line 230 "gramatica.y"
{
                imprimirEstructura("Sentencia IF", AnalizadorLexico.lineaActual);
            }
break;
case 66:
//#line 245 "gramatica.y"
{
                imprimirEstructura("Sentencia WHILE-REPEAT (Tema 11)", AnalizadorLexico.lineaActual);
            }
break;
case 69:
//#line 256 "gramatica.y"
{
                imprimirEstructura("Sentencia POUT con cadena (Tema 9)", AnalizadorLexico.lineaActual);
            }
break;
case 70:
//#line 260 "gramatica.y"
{
                imprimirEstructura("Sentencia POUT con expresión", AnalizadorLexico.lineaActual);
            }
break;
case 71:
//#line 267 "gramatica.y"
{
                imprimirEstructura("Sentencia RET con retorno", AnalizadorLexico.lineaActual);
            }
break;
case 72:
//#line 271 "gramatica.y"
{
                imprimirEstructura("Sentencia RET sin expresión", AnalizadorLexico.lineaActual);
            }
break;
case 73:
//#line 278 "gramatica.y"
{
                imprimirEstructura("Invocación a función como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 74:
//#line 285 "gramatica.y"
{
                imprimirEstructura("Llamada a método como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 86:
//#line 311 "gramatica.y"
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
break;
case 88:
//#line 325 "gramatica.y"
{
                yyval = new ParserVal();
                yyval.ival = ID;
                yyval.sval = val_peek(0).sval;
            }
break;
case 89:
//#line 331 "gramatica.y"
{
                yyval = new ParserVal();
                yyval.ival = CTE_ULONGINT;
                yyval.sval = val_peek(0).sval;
            }
break;
case 90:
//#line 337 "gramatica.y"
{
                yyval = new ParserVal();
                yyval.ival = CTE_DOUBLEF;
                yyval.sval = val_peek(0).sval;
            }
break;
case 97:
//#line 352 "gramatica.y"
{
                imprimirEstructura("Invocación con orden obligatorio de evaluación (Tema 19)", AnalizadorLexico.lineaActual);
            }
break;
case 107:
//#line 375 "gramatica.y"
{
                procesarConstanteNegativaDouble(val_peek(0).sval);
            }
break;
case 109:
//#line 385 "gramatica.y"
{
                imprimirEstructura("Conversión explícita todf (Tema 33)", AnalizadorLexico.lineaActual);
            }
break;
case 110:
//#line 392 "gramatica.y"
{
                imprimirEstructura("Asignación de expresión en expresión con '=' (Tema 17)", AnalizadorLexico.lineaActual);
            }
break;
//#line 893 "Parser.java"
//########## END OF USER-SUPPLIED ACTIONS ##########
    }//switch
    //#### Now let's reduce... ####
    if (yydebug) debug("reduce");
    state_drop(yym);             //we just reduced yylen states
    yystate = state_peek(0);     //get new state
    val_drop(yym);               //corresponding value drop
    yym = yylhs[yyn];            //select next TERMINAL(on lhs)
    if (yystate == 0 && yym == 0)//done? 'rest' state and at first TERMINAL
      {
      if (yydebug) debug("After reduction, shifting from state 0 to state "+YYFINAL+"");
      yystate = YYFINAL;         //explicitly say we're done
      state_push(YYFINAL);       //and save it
      val_push(yyval);           //also save the semantic value of parsing
      if (yychar < 0)            //we want another character?
        {
        yychar = yylex();        //get next character
        if (yychar<0) yychar=0;  //clean, if necessary
        if (yydebug)
          yylexdebug(yystate,yychar);
        }
      if (yychar == 0)          //Good exit (if lex returns 0 ;-)
         break;                 //quit the loop--all DONE
      }//if yystate
    else                        //else not done yet
      {                         //get next state and push, for next yydefred[]
      yyn = yygindex[yym];      //find out where to go
      if ((yyn != 0) && (yyn += yystate) >= 0 &&
            yyn <= YYTABLESIZE && yycheck[yyn] == yystate)
        yystate = yytable[yyn]; //get new state
      else
        yystate = yydgoto[yym]; //else go to new defred
      if (yydebug) debug("after reduction, shifting from state "+state_peek(0)+" to state "+yystate+"");
      state_push(yystate);     //going again, so push state & val...
      val_push(yyval);         //for next action
      }
    }//main loop
  return 0;//yyaccept!!
}
//## end of method parse() ######################################



//## run() --- for Thread #######################################
/**
 * A default run method, used for operating this parser
 * object in the background.  It is intended for extending Thread
 * or implementing Runnable.  Turn off with -Jnorun .
 */
public void run()
{
  yyparse();
}
//## end of method run() ########################################



//## Constructors ###############################################
/**
 * Default constructor.  Turn off with -Jnoconstruct .

 */
public Parser()
{
  //nothing to do
}


/**
 * Create a parser, setting the debug to true or false.
 * @param debugMe true for debugging, false for no debug.
 */
public Parser(boolean debugMe)
{
  yydebug=debugMe;
}
//###############################################################



}
//################### END OF CLASS ##############################
