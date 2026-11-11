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
//#line 20 "Parser.java"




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
public final static short PREC_VACIO=285;
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    0,    0,    0,    2,    2,    2,    3,    3,    1,
    1,    5,    5,    5,    5,    5,    5,    6,   10,   10,
   10,   11,   11,   11,   14,   15,    7,   16,   17,    7,
   18,   19,    7,   13,   13,   12,   12,   20,   20,    8,
   21,   21,   22,   22,   22,   22,   22,   23,   23,   24,
   28,   29,   25,   30,   31,   25,   26,   27,   27,    9,
    9,   32,   32,   33,   33,   33,    4,    4,   34,   34,
   34,   34,   34,   34,   34,   34,   34,   34,   35,   36,
   45,   45,   44,   44,   38,   38,   38,   38,   48,   48,
   47,   47,   39,   39,   39,   39,   49,   49,   40,   40,
   40,   41,   41,   42,   37,   37,   46,   52,   52,   52,
   52,   52,   52,   43,   43,   43,   43,   43,   43,   43,
   55,   55,   55,   55,   55,   55,   55,   53,   53,   53,
   53,   53,   53,   53,   50,   50,   51,   51,   59,   59,
   60,   58,   58,   61,   61,   61,   56,   56,   57,   54,
   54,
};
final static short yylen[] = {                            2,
    4,    3,    3,    4,    3,    2,    2,    0,    1,    0,
    2,    1,    1,    1,    1,    1,    2,    3,    1,    1,
    1,    1,    3,    2,    0,    0,   13,    0,    0,   12,
    0,    0,   12,    0,    2,    1,    3,    2,    1,    6,
    0,    2,    2,    2,    1,    1,    2,    0,    1,    3,
    0,    0,   12,    0,    0,   11,    3,    3,    2,    7,
    6,    1,    3,    1,    1,    2,    0,    2,    1,    1,
    1,    1,    1,    1,    1,    1,    1,    2,    4,    4,
    1,    1,    3,    5,    8,    7,    7,    7,    0,    2,
    1,    4,    6,    5,    4,    4,    4,    1,    5,    5,
    4,    5,    4,    2,    7,    9,    3,    1,    1,    1,
    1,    1,    1,    3,    3,    3,    3,    2,    1,    1,
    3,    3,    3,    3,    2,    1,    5,    1,    1,    1,
    1,    1,    1,    1,    4,    7,    0,    1,    1,    3,
    1,    1,    3,    1,    1,    2,    6,    8,    4,    5,
    5,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,   67,    0,    0,    0,    0,    0,
   21,    0,    0,   19,   20,    0,    0,   11,   12,   13,
   14,   15,    0,    0,    9,    3,    0,    0,    0,    6,
    0,    0,    0,   77,   68,   69,   70,   71,   72,   73,
   74,   75,   76,    0,    0,    0,    0,   17,    0,    0,
    0,    2,   22,    0,    0,    5,   78,    0,    0,    0,
    0,  129,  130,    0,    0,    0,    0,  131,    0,  132,
  119,  120,  133,  134,    0,    0,    0,    0,   82,   81,
    0,  104,    4,    1,   41,    0,    0,    0,    0,   24,
   18,    0,    0,    0,    0,    0,  139,    0,    0,    0,
    0,    0,  118,    0,    0,  112,  113,  110,  111,    0,
    0,    0,    0,  108,  109,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,   36,    0,
    0,    0,   23,   79,    0,    0,    0,    0,    0,    0,
    0,    0,   67,   91,    0,    0,    0,    0,  116,  117,
    0,    0,    0,  101,    0,  103,    0,   67,    0,   98,
   95,   96,   80,    0,    0,   49,    0,    0,   42,    0,
   45,   46,   38,    0,   31,   64,   65,    0,    0,    0,
   62,    0,   28,    0,  140,    0,    0,    0,    0,  126,
    0,    0,    0,    0,  149,    0,    0,    0,    0,    0,
   99,  100,  102,    0,    0,   94,   47,   40,    0,   59,
    0,    0,    0,   43,   44,   37,   34,   66,   61,    0,
    0,   25,   34,  144,  145,    0,    0,  142,    0,    0,
    0,  125,    0,    0,    0,    0,  151,  150,    0,    0,
    0,   90,    0,    0,    0,    0,   93,   57,   58,    0,
    0,    0,    0,   63,   60,   34,    0,  146,    0,  136,
  105,    0,    0,    0,    0,  123,  124,  147,    0,   92,
   87,    0,   88,   86,   97,    0,    0,   50,   67,   35,
    0,   67,  143,    0,    0,    0,   85,   54,    0,    0,
   67,    0,  106,  127,  148,   34,   51,   32,    0,   29,
    0,   34,    0,   26,    0,   67,    0,   33,    0,   30,
    0,   67,   27,   55,    0,    0,   52,   56,    0,   53,
};
final static short yydgoto[] = {                          3,
    4,    6,   26,    7,  280,   19,   20,   21,   22,   23,
   55,  128,  253,  256,  309,  223,  305,  217,  303,  129,
  126,  169,  170,  214,  215,  171,  172,  302,  319,  296,
  316,  180,  181,   35,   36,   37,   38,   39,   40,   41,
   42,   43,   94,   68,   81,   69,  145,  198,  161,   70,
   95,  116,   71,   72,  191,   73,   74,  227,   96,   97,
  228,
};
final static short yysindex[] = {                      -158,
 -244, -218,    0,  268,    0,   18,   88, -244,  268,   26,
    0, -208, -125,    0,    0, -123,   18,    0,    0,    0,
    0,    0, -193,  147,    0,    0,   79,  -18,  -39,    0,
  100,  108,  -36,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  -54,  102,   18,   18,    0, -104,  133,
  121,    0,    0,  -11,   -3,    0,    0,  -24,  -24,  -53,
  -10,    0,    0,  177,  -24,  -43,   12,    0,  198,    0,
    0,    0,    0,    0,  -33,  -27,  -24,  200,    0,    0,
  -24,    0,    0,    0,    0, -174,  154,  215, -174,    0,
    0,    4,  136,  125,  227,  245,    0,  -13,  258,  276,
   53,  -24,    0,  194,  281,    0,    0,    0,    0,  -24,
  -24,  -24,  -24,    0,    0,  -24,  194,  282,  271,  348,
  283,  387,  169,  279,  270, -190,   78,   34,    0,   22,
 -174,   70,    0,    0,  252,  -24,  -24,   94,  -21,  -21,
   48,  438,    0,    0,   85,  194,  107,  107,    0,    0,
  125,   85,  303,    0,  304,    0,  310,    0,  262,    0,
    0,    0,    0,  315,   18,    0,  118,  -49,    0, -139,
    0,    0,    0, -174,    0,    0,    0,  117,  338,  -28,
    0,  150,    0,   42,    0,  347,  362,  -14,  -21,    0,
  516,  531,  -24,  153,    0,  298,  194,  148,   85,  159,
    0,    0,    0,  342,  279,    0,    0,    0,  352,    0,
   14,  381,  165,    0,    0,    0,    0,    0,    0,   44,
  378,    0,    0,    0,    0,  180,  -25,    0,  384,  -24,
  404,    0,  -21,  -21,  -21,  -21,    0,    0,  406,  409,
   18,    0,  393,  -20,  394,  395,    0,    0,    0, -174,
  419,   25,  528,    0,    0,    0,  542,    0,   42,    0,
    0,  414,  -21,  129,  129,    0,    0,    0,  -24,    0,
    0,  402,    0,    0,    0,  155, -174,    0,    0,    0,
  553,    0,    0,  403,  686,  427,    0,    0,  168,  364,
    0,  372,    0,    0,    0,    0,    0,    0,  389,    0,
  567,    0,   18,    0,   18,    0,  578,    0,   18,    0,
  397,    0,    0,    0,  415,  405,    0,    0,  410,    0,
};
final static short yyrindex[] = {                       235,
  423,  220,    0,  250,    0,  475,    0,  423,  250,  446,
    0,    0,    0,    0,    0,    0,  475,    0,    0,    0,
    0,    0,    0,  476,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  475,  475,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  443,    0,
    1,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  329,    0,  447,    0,  -50,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0, -112,  392,    0,    0,    0,
    0,    0,    0,    0,   62,    0,  443,    0,    0,    0,
   84,    0,    0,    0,  247,    0,  143,  323,    0,    0,
  201,  247,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  493,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   -9,  694,    0,    0,
    0,    0,  443,    0,    0,    0,    0,    0,  -19,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  246,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  443,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  115,
   38,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   27,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  353,  457,    0,    0,    0,  443,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  493,    0,  493,    0,    0,    0,  493,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
  511,  328,  -12,    8,  176,    0,    0,    0,    0,  356,
 -137,   19, -161,    0,    0,    0,    0,    0,    0,  343,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  309,  584,    0,    0,    0,    0,    0,    0,
    0,    0,  680,   -7,    0,   46,  -64, -129, -109,   -4,
 -100,    0,  442,    0,  463,    0,    0,    0,    0,  396,
  264,
};
final static int YYTABLESIZE=857;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         44,
   66,   65,   45,   77,   52,   65,   80,  119,   65,  210,
   83,   65,   24,  121,  162,  220,   44,   65,  259,   45,
   65,   59,  200,  189,    5,   59,  137,   60,   89,   59,
  211,  101,  138,   83,   84,  101,  186,    8,  273,   89,
   92,  128,  128,  128,  128,  128,  231,  128,   49,  206,
  100,   84,  152,  112,  110,   91,  111,   92,  113,  128,
  128,  257,  128,   53,  221,  164,  178,  260,   92,  244,
   22,  114,  249,  115,  175,  252,   25,  174,   78,  165,
   54,  199,   11,  278,   48,   22,  226,  193,  178,  166,
  167,  168,  239,  194,  281,  247,   44,    1,    2,   45,
   14,   15,  135,  135,  135,  135,  135,  132,  135,   44,
  183,  105,   45,  174,  179,   44,   44,  212,   45,   45,
  135,  135,  123,  135,   83,   83,   83,   83,   83,  262,
   83,   50,  242,   51,  301,   14,   15,   57,   44,   75,
  307,   45,   83,   83,   48,   83,   34,   76,  112,  182,
  196,   44,  208,  113,   45,   84,   84,   84,   84,   84,
   82,   84,   48,   48,   85,  204,  112,  110,  286,  111,
  235,  113,   86,   84,   84,  236,   84,  112,  110,   18,
  111,   87,  113,  114,   18,  114,  114,  114,   44,   44,
  222,   45,   45,  174,  134,  288,   44,   44,  174,   45,
   45,  114,  114,   98,  114,   34,   79,   53,  297,  159,
   83,  174,  104,   61,   62,   63,  102,   61,   62,   63,
   61,   62,   63,   61,   62,   63,  118,   34,  270,   61,
   62,   63,   61,   62,   63,  188,   62,   63,  117,   64,
  124,  107,   58,   64,  130,   88,   64,  272,   89,   64,
   99,   84,   34,   90,  131,   64,  128,  128,   64,  107,
  133,   64,  128,  128,  128,  128,  128,  135,  276,  128,
   90,  128,  128,  106,  107,  108,  109,  128,   10,  176,
  177,   90,   44,   22,   44,   45,  290,   45,  136,  292,
  308,   44,  310,   10,   45,  289,  313,  139,  299,  224,
  225,  176,  177,   44,    8,    8,   45,   44,   67,  141,
   45,  112,  110,  311,  111,  140,  113,  135,  135,  315,
   34,  146,  153,  135,  135,  135,  135,  135,  163,  154,
  135,   17,  135,  135,  173,   46,   47,   34,  135,   83,
   83,  156,  184,   27,   28,   83,   83,   83,   83,   83,
  187,  197,   83,   29,   83,   83,   34,   30,   31,   32,
   83,  201,  202,  115,   33,  115,  115,  115,  203,  141,
   84,   84,  141,  207,  209,  218,   84,   84,   84,   84,
   84,  115,  115,   84,  115,   84,   84,  229,  155,  112,
  110,   84,  111,  121,  113,  121,  219,  121,  114,  114,
   34,  230,   27,   28,  114,  114,  114,  114,  114,  240,
  248,  114,   29,  114,  114,  243,   56,   31,   32,  114,
  250,  251,   34,   33,   27,   28,  245,  157,  112,  110,
   34,  111,   39,  113,   29,   39,  255,  158,  258,   31,
   32,  127,  261,  263,  127,   33,  268,   34,  269,   27,
   28,  271,  274,  275,  284,   34,  107,  107,  277,   29,
  287,  293,  143,  318,   31,   32,  107,  295,  320,  107,
   33,  107,  107,   34,    8,    7,   10,  107,  195,  112,
  110,   67,  111,  137,  113,   10,  127,  138,   10,   10,
   10,   10,   10,   10,   10,   10,   10,  122,   10,  122,
   10,  122,   21,   10,   10,   10,   10,   10,   10,   10,
   10,   10,    9,   10,   89,   67,  216,   27,   28,   67,
   67,   67,  283,   10,   11,  213,   67,   29,  254,  127,
  158,  185,   31,   32,   27,   28,    5,    0,   33,  205,
   12,   13,   14,   15,   29,    0,   16,  158,    0,   31,
   32,    0,    0,   27,   28,   33,  237,  235,  233,    0,
  234,    0,  236,   29,    0,    0,    0,  241,   31,   32,
    0,  238,  235,  233,   33,  234,    0,  236,  115,  115,
  190,  190,    0,    0,  115,  115,  115,  115,  115,    0,
    0,  115,    0,  115,  115,    0,    0,   27,   28,  115,
    0,    0,  192,    0,    0,  127,    0,   29,    0,    0,
    0,  246,   31,   32,    0,    0,    0,    0,   33,   27,
   28,    0,    0,    0,    0,    0,    0,   27,   28,   29,
  190,    0,  127,  298,   31,   32,    0,   29,    0,    0,
   33,  300,   31,   32,   27,   28,    0,    0,   33,    0,
    0,  232,   27,   28,   29,    0,    0,    0,  304,   31,
   32,    0,   29,    0,    0,   33,  314,   31,   32,    0,
   27,   28,    0,   33,  190,  190,  190,  190,   67,   67,
   29,    0,    0,    0,  317,   31,   32,  144,   67,    0,
    0,   33,   67,   67,   67,  264,  265,  266,  267,   67,
  144,   16,   16,    0,  190,    0,  160,  160,   67,    0,
    0,   16,   67,    0,   16,   16,   16,   16,   16,   16,
   16,   16,   16,    0,   16,  285,  294,  235,  233,  144,
  234,    0,  236,    0,  128,  128,  128,   93,  128,    0,
  128,    0,  160,    0,  103,   67,    0,    0,    8,    8,
    0,    0,    0,    0,  120,  122,   67,    0,    8,    0,
  125,    8,    8,    8,    8,    8,    8,    8,    8,    8,
    0,    8,    0,    0,    0,    0,    0,    0,    0,    0,
  144,  142,    0,   10,   11,    0,    0,    0,  160,  147,
  148,  149,  150,    0,    0,  151,  279,   10,   11,    0,
   12,   13,   14,   15,    0,    0,   16,    0,   10,   11,
  282,    0,    0,    0,   12,   13,   14,   15,    0,    0,
   16,  291,   10,   11,    0,   12,   13,   14,   15,    0,
    0,   16,    0,   10,   11,  306,    0,    0,    0,   12,
   13,   14,   15,    0,    0,   16,  312,    0,    0,    0,
   12,   13,   14,   15,    0,    0,   16,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          7,
   40,   45,    7,   40,   17,   45,   61,   41,   45,   59,
   61,   45,    5,   41,  124,   44,   24,   45,   44,   24,
   45,   40,  152,   45,  269,   40,   40,   46,   40,   40,
  168,   46,   46,   46,   47,   46,  137,  256,   59,   59,
   44,   41,   42,   43,   44,   45,   61,   47,  257,  159,
   61,   61,  117,   42,   43,   59,   45,   44,   47,   59,
   60,  223,   62,  257,   93,  256,   45,   93,   44,  199,
   44,   60,   59,   62,   41,  213,   59,   44,   33,  270,
  274,  146,  257,   59,   59,   59,   45,   40,   45,  280,
  281,  282,  193,   46,  256,  205,  104,  256,  257,  104,
  275,  276,   41,   42,   43,   44,   45,   89,   47,  117,
   41,   66,  117,   44,   93,  123,  124,  257,  123,  124,
   59,   60,   77,   62,   41,   42,   43,   44,   45,  230,
   47,  257,  197,  257,  296,  275,  276,   59,  146,   40,
  302,  146,   59,   60,  257,   62,   59,   40,   42,  131,
  143,  159,  165,   47,  159,   41,   42,   43,   44,   45,
   59,   47,  275,  276,  269,  158,   42,   43,  269,   45,
   42,   47,   40,   59,   60,   47,   62,   42,   43,    4,
   45,   61,   47,   41,    9,   43,   44,   45,  196,  197,
   41,  196,  197,   44,   59,   41,  204,  205,   44,  204,
  205,   59,   60,  257,   62,   59,  261,  257,   41,   41,
  261,   44,  256,  257,  258,  259,   40,  257,  258,  259,
  257,  258,  259,  257,  258,  259,  260,   59,  241,  257,
  258,  259,  257,  258,  259,  257,  258,  259,   41,  283,
   41,   41,  261,  283,   91,  257,  283,  268,  268,  283,
  261,  261,   59,  257,   40,  283,  256,  257,  283,   59,
  257,  283,  262,  263,  264,  265,  266,   41,  250,  269,
  257,  271,  272,  262,  263,  264,  265,  277,   59,  258,
  259,  257,  290,  257,  292,  290,  279,  292,   44,  282,
  303,  299,  305,   59,  299,  277,  309,   40,  291,  258,
  259,  258,  259,  311,  267,  268,  311,  315,   59,  257,
  315,   42,   43,  306,   45,   40,   47,  256,  257,  312,
   59,   41,   41,  262,  263,  264,  265,  266,   59,   59,
  269,    4,  271,  272,  257,    8,    9,   59,  277,  256,
  257,   59,   91,  256,  257,  262,  263,  264,  265,  266,
  257,  267,  269,  266,  271,  272,   59,  270,  271,  272,
  277,   59,   59,   41,  277,   43,   44,   45,   59,   41,
  256,  257,   44,   59,  257,  259,  262,  263,  264,  265,
  266,   59,   60,  269,   62,  271,  272,   41,   41,   42,
   43,  277,   45,   41,   47,   43,   59,   45,  256,  257,
   59,   40,  256,  257,  262,  263,  264,  265,  266,  257,
   59,  269,  266,  271,  272,  268,  270,  271,  272,  277,
   40,  257,   59,  277,  256,  257,  268,   41,   42,   43,
   59,   45,   41,   47,  266,   44,   59,  269,  259,  271,
  272,   86,   59,   40,   89,  277,   41,   59,   40,  256,
  257,   59,   59,   59,   41,   59,  256,  257,   40,  266,
   59,   59,  269,   59,  271,  272,  266,   41,   59,  269,
  277,  271,  272,   59,    0,    0,  257,  277,   41,   42,
   43,   59,   45,   41,   47,  266,  131,   41,  269,  270,
  271,  272,  273,  274,  275,  276,  277,   41,  279,   43,
  266,   45,  257,  269,  270,  271,  272,  273,  274,  275,
  276,  277,    2,  279,  268,  266,  174,  256,  257,  270,
  271,  272,  259,  256,  257,  170,  277,  266,  220,  174,
  269,  136,  271,  272,  256,  257,  269,   -1,  277,  278,
  273,  274,  275,  276,  266,   -1,  279,  269,   -1,  271,
  272,   -1,   -1,  256,  257,  277,   41,   42,   43,   -1,
   45,   -1,   47,  266,   -1,   -1,   -1,  270,  271,  272,
   -1,   41,   42,   43,  277,   45,   -1,   47,  256,  257,
  139,  140,   -1,   -1,  262,  263,  264,  265,  266,   -1,
   -1,  269,   -1,  271,  272,   -1,   -1,  256,  257,  277,
   -1,   -1,  140,   -1,   -1,  250,   -1,  266,   -1,   -1,
   -1,  270,  271,  272,   -1,   -1,   -1,   -1,  277,  256,
  257,   -1,   -1,   -1,   -1,   -1,   -1,  256,  257,  266,
  189,   -1,  277,  270,  271,  272,   -1,  266,   -1,   -1,
  277,  270,  271,  272,  256,  257,   -1,   -1,  277,   -1,
   -1,  189,  256,  257,  266,   -1,   -1,   -1,  270,  271,
  272,   -1,  266,   -1,   -1,  277,  270,  271,  272,   -1,
  256,  257,   -1,  277,  233,  234,  235,  236,  256,  257,
  266,   -1,   -1,   -1,  270,  271,  272,  104,  266,   -1,
   -1,  277,  270,  271,  272,  233,  234,  235,  236,  277,
  117,  256,  257,   -1,  263,   -1,  123,  124,   29,   -1,
   -1,  266,   33,   -1,  269,  270,  271,  272,  273,  274,
  275,  276,  277,   -1,  279,  263,   41,   42,   43,  146,
   45,   -1,   47,   -1,   41,   42,   43,   58,   45,   -1,
   47,   -1,  159,   -1,   65,   66,   -1,   -1,  256,  257,
   -1,   -1,   -1,   -1,   75,   76,   77,   -1,  266,   -1,
   81,  269,  270,  271,  272,  273,  274,  275,  276,  277,
   -1,  279,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  197,  102,   -1,  256,  257,   -1,   -1,   -1,  205,  110,
  111,  112,  113,   -1,   -1,  116,  269,  256,  257,   -1,
  273,  274,  275,  276,   -1,   -1,  279,   -1,  256,  257,
  269,   -1,   -1,   -1,  273,  274,  275,  276,   -1,   -1,
  279,  269,  256,  257,   -1,  273,  274,  275,  276,   -1,
   -1,  279,   -1,  256,  257,  269,   -1,   -1,   -1,  273,
  274,  275,  276,   -1,   -1,  279,  269,   -1,   -1,   -1,
  273,  274,  275,  276,   -1,   -1,  279,
};
}
final static short YYFINAL=3;
final static short YYMAXTOKEN=285;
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
"PREC_VACIO",
};
final static String yyrule[] = {
"$accept : programa",
"programa : ID sentencias_declarativas bloque_principal opt_punto_coma",
"programa : sentencias_declarativas bloque_principal opt_punto_coma",
"programa : error bloque_principal opt_punto_coma",
"programa : ID error bloque_principal opt_punto_coma",
"bloque_principal : BEGIN sentencias_ejecutables END",
"bloque_principal : sentencias_ejecutables END",
"bloque_principal : BEGIN sentencias_ejecutables",
"opt_punto_coma :",
"opt_punto_coma : ';'",
"sentencias_declarativas :",
"sentencias_declarativas : sentencias_declarativas sentencia_declarativa",
"sentencia_declarativa : declaracion_variables",
"sentencia_declarativa : declaracion_funcion",
"sentencia_declarativa : declaracion_clase",
"sentencia_declarativa : declaracion_typedef",
"sentencia_declarativa : error",
"sentencia_declarativa : error ';'",
"declaracion_variables : tipo lista_identificadores ';'",
"tipo : ULONGINT",
"tipo : DOUBLEF",
"tipo : ID",
"lista_identificadores : ID",
"lista_identificadores : lista_identificadores ',' ID",
"lista_identificadores : lista_identificadores ID",
"$$1 :",
"$$2 :",
"declaracion_funcion : tipo FUNCTION ID '(' parametros_formales ')' $$1 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$2 opt_punto_coma",
"$$3 :",
"$$4 :",
"declaracion_funcion : tipo FUNCTION '(' parametros_formales ')' $$3 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$4 opt_punto_coma",
"$$5 :",
"$$6 :",
"declaracion_funcion : FUNCTION ID '(' parametros_formales ')' $$5 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$6 opt_punto_coma",
"sentencias_declarativas_locales :",
"sentencias_declarativas_locales : sentencias_declarativas_locales sentencia_declarativa",
"parametros_formales : parametro_formal",
"parametros_formales : parametros_formales ',' parametro_formal",
"parametro_formal : tipo ID",
"parametro_formal : tipo",
"declaracion_clase : CLASS ID BEGIN cuerpo_clase END opt_punto_coma",
"cuerpo_clase :",
"cuerpo_clase : cuerpo_clase elemento_clase",
"elemento_clase : opt_private declaracion_atributo",
"elemento_clase : opt_private declaracion_metodo",
"elemento_clase : clausula_friend",
"elemento_clase : clausula_extends",
"elemento_clase : error ';'",
"opt_private :",
"opt_private : PRIVATE",
"declaracion_atributo : tipo lista_identificadores ';'",
"$$7 :",
"$$8 :",
"declaracion_metodo : tipo ID '(' parametros_formales ')' $$7 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$8 ';'",
"$$9 :",
"$$10 :",
"declaracion_metodo : ID '(' parametros_formales ')' $$9 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$10 ';'",
"clausula_friend : FRIEND ID ';'",
"clausula_extends : EXTENDS lista_identificadores ';'",
"clausula_extends : EXTENDS ';'",
"declaracion_typedef : TYPEDEF ID '=' '[' lista_valores_enumeracion ']' ';'",
"declaracion_typedef : TYPEDEF ID '=' '[' ']' ';'",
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
"sentencia_if : IF condicion ')' bloque_ejecutable parte_else END_IF ';'",
"sentencia_if : IF '(' error bloque_ejecutable parte_else END_IF ';'",
"sentencia_if : IF '(' condicion ')' bloque_ejecutable parte_else ';'",
"parte_else :",
"parte_else : ELSE bloque_ejecutable",
"bloque_ejecutable : sentencia_ejecutable",
"bloque_ejecutable : BEGIN sentencias_ejecutables END opt_punto_coma",
"sentencia_while : WHILE '(' condicion ')' REPEAT bloque_while",
"sentencia_while : WHILE '(' condicion ')' bloque_while",
"sentencia_while : WHILE '(' condicion bloque_while",
"sentencia_while : WHILE condicion ')' bloque_while",
"bloque_while : BEGIN sentencias_ejecutables END ';'",
"bloque_while : sentencia_ejecutable",
"sentencia_pout : POUT '(' CADENA ')' ';'",
"sentencia_pout : POUT '(' expresion ')' ';'",
"sentencia_pout : POUT '(' ')' ';'",
"sentencia_ret : RET '(' expresion ')' ';'",
"sentencia_ret : RET '(' ')' ';'",
"sentencia_invocacion : invocacion_funcion ';'",
"sentencia_llamada_metodo : ID '.' ID '(' lista_argumentos ')' ';'",
"sentencia_llamada_metodo : ID '.' ID '.' ID '(' lista_argumentos ')' ';'",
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
"expresion : termino_sin_asig",
"expresion : asignacion_en_expresion",
"expresion_sin_asig : expresion_sin_asig '+' expresion_sin_asig",
"expresion_sin_asig : expresion_sin_asig '-' expresion_sin_asig",
"expresion_sin_asig : expresion_sin_asig '*' expresion_sin_asig",
"expresion_sin_asig : expresion_sin_asig '/' expresion_sin_asig",
"expresion_sin_asig : '-' expresion_sin_asig",
"expresion_sin_asig : termino_sin_asig",
"expresion_sin_asig : ID '=' '(' expresion_sin_asig ')'",
"termino_sin_asig : ID",
"termino_sin_asig : CTE_ULONGINT",
"termino_sin_asig : CTE_DOUBLEF",
"termino_sin_asig : referencia_atributo",
"termino_sin_asig : invocacion_funcion",
"termino_sin_asig : llamada_metodo_expr",
"termino_sin_asig : conversion_todf",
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
"llamada_metodo_expr : ID '.' ID '.' ID '(' lista_argumentos ')'",
"conversion_todf : TODF '(' expresion ')'",
"asignacion_en_expresion : ID '=' '(' expresion_sin_asig ')'",
"asignacion_en_expresion : ID ASIG '(' expresion_sin_asig ')'",
};

//#line 586 "gramatica.y"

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
//#line 764 "Parser.java"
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
//#line 64 "gramatica.y"
{
                imprimirEstructura("Programa: " + val_peek(3).sval, AnalizadorLexico.lineaActual);
                nivelFuncion = 0;
            }
break;
case 2:
//#line 69 "gramatica.y"
{
                yyerror("Error: Falta nombre del programa");
                yyerrok();
            }
break;
case 3:
//#line 74 "gramatica.y"
{
                yyerror("Error: estructura del programa inválida (nombre o declaraciones). Se recupera en BEGIN.");
                yyerrok();
            }
break;
case 4:
//#line 79 "gramatica.y"
{
                yyerror("Error: declaraciones del programa inválidas. Se recupera en BEGIN.");
                yyerrok();
            }
break;
case 6:
//#line 87 "gramatica.y"
{
                yyerror("Error: Falta de delimitador en sentencias ejecutables, BEGIN.");
            }
break;
case 7:
//#line 91 "gramatica.y"
{
                yyerror("Error: Falta de delimitador en sentencias ejecutables, END.");
            }
break;
case 8:
//#line 98 "gramatica.y"
{
                yyerror("Error: Falta de ';' al final de las sentencias");
            }
break;
case 16:
//#line 115 "gramatica.y"
{
                            yyerror("Error: declaración inválida en el programa.");
                            yyerrok();
                        }
break;
case 17:
//#line 120 "gramatica.y"
{
                            yyerror("Error: declaración inválida; se recupera en ';'.");
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia declarativa", AnalizadorLexico.lineaActual);
                        }
break;
case 18:
//#line 130 "gramatica.y"
{
                imprimirEstructura("Declaración de variables", AnalizadorLexico.lineaActual);
            }
break;
case 24:
//#line 143 "gramatica.y"
{
                yyerror("Error: Falta de ',' en declaracion de variables");
            }
break;
case 25:
//#line 150 "gramatica.y"
{ nivelFuncion++; }
break;
case 26:
//#line 150 "gramatica.y"
{ nivelFuncion--; }
break;
case 27:
//#line 151 "gramatica.y"
{
                imprimirEstructura("Declaración de función: " + val_peek(10).sval, AnalizadorLexico.lineaActual);
            }
break;
case 28:
//#line 154 "gramatica.y"
{ nivelFuncion++; }
break;
case 29:
//#line 154 "gramatica.y"
{ nivelFuncion--; }
break;
case 30:
//#line 155 "gramatica.y"
{
                yyerror("Error: Falta de nombre en funcion");
            }
break;
case 31:
//#line 158 "gramatica.y"
{ nivelFuncion++; }
break;
case 32:
//#line 158 "gramatica.y"
{ nivelFuncion--; }
break;
case 33:
//#line 159 "gramatica.y"
{
                yyerror("Error: Falta el tipo de retorno en la declaración de la función " + val_peek(10).sval);
            }
break;
case 39:
//#line 175 "gramatica.y"
{
                yyerror("Error: Parámetro formal incompleto (falta el nombre; o, si el identificador anterior se pretendía usar como nombre, falta el tipo).");
            }
break;
case 40:
//#line 183 "gramatica.y"
{
                imprimirEstructura("Declaración de clase: " + val_peek(4).sval, AnalizadorLexico.lineaActual);
            }
break;
case 47:
//#line 197 "gramatica.y"
{
                      yyerror("Error: declaración inválida dentro de la clase; se recupera en ';'.");
                      yyerrok();
                  }
break;
case 50:
//#line 208 "gramatica.y"
{
                imprimirEstructura("Declaración de atributo de clase", AnalizadorLexico.lineaActual);
            }
break;
case 51:
//#line 213 "gramatica.y"
{ nivelFuncion++; }
break;
case 52:
//#line 213 "gramatica.y"
{ nivelFuncion--; }
break;
case 53:
//#line 214 "gramatica.y"
{
                imprimirEstructura("Declaración de método de clase: " + val_peek(10).sval, AnalizadorLexico.lineaActual);
            }
break;
case 54:
//#line 217 "gramatica.y"
{ nivelFuncion++; }
break;
case 55:
//#line 217 "gramatica.y"
{ nivelFuncion--; }
break;
case 56:
//#line 218 "gramatica.y"
{
                yyerror("Error: Falta el tipo de retorno en la declaración del método " + val_peek(10).sval);
            }
break;
case 57:
//#line 224 "gramatica.y"
{
                imprimirEstructura("Cláusula friend (Tema 27): " + val_peek(1).sval, AnalizadorLexico.lineaActual);
            }
break;
case 58:
//#line 230 "gramatica.y"
{
                imprimirEstructura("Cláusula herencia múltiple extends (Tema 31)", AnalizadorLexico.lineaActual);
            }
break;
case 59:
//#line 234 "gramatica.y"
{
                yyerror("Error: Ausencia de nombre o lista de clases después de extends.");
            }
break;
case 60:
//#line 242 "gramatica.y"
{
                imprimirEstructura("Declaración typedef enumeración (Tema 23): " + val_peek(5).sval, AnalizadorLexico.lineaActual);
            }
break;
case 61:
//#line 246 "gramatica.y"
{
                yyerror("Error: Ausencia de valores para la enumeracion");
            }
break;
case 66:
//#line 258 "gramatica.y"
{
                         procesarConstanteNegativaDouble(val_peek(0).sval);
                     }
break;
case 67:
//#line 266 "gramatica.y"
{
                                yyval = new ParserVal();
                                yyval.ival = 0;
                            }
break;
case 68:
//#line 271 "gramatica.y"
{
                                yyval = new ParserVal();
                                yyval.ival = val_peek(1).ival + 1;
                            }
break;
case 77:
//#line 287 "gramatica.y"
{
                            yyerror("Error: sentencia vacía o ';' sobrante en el bloque de sentencias ejecutables.");
                        }
break;
case 78:
//#line 291 "gramatica.y"
{
                            yyerror("Error: sentencia ejecutable inválida; se recupera en ';'.");
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia ejecutable", AnalizadorLexico.lineaActual);
                        }
break;
case 79:
//#line 301 "gramatica.y"
{
                imprimirEstructura("Sentencia de asignación (:=)", AnalizadorLexico.lineaActual);
            }
break;
case 80:
//#line 309 "gramatica.y"
{
                imprimirEstructura("Asignación a atributo de objeto (Tema 28/31)", AnalizadorLexico.lineaActual);
            }
break;
case 85:
//#line 325 "gramatica.y"
{
                    imprimirEstructura("Sentencia IF", AnalizadorLexico.lineaActual);
                }
break;
case 86:
//#line 330 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia IF.");
                    yyerrok();
                }
break;
case 87:
//#line 336 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' o condición inválida en la sentencia IF.");
                    yyerrok();
                }
break;
case 88:
//#line 342 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta la palabra clave 'END_IF' al final del IF.");
                    yyerrok();
                }
break;
case 93:
//#line 359 "gramatica.y"
{
                    imprimirEstructura("Sentencia WHILE-REPEAT (Tema 11)", AnalizadorLexico.lineaActual);
                }
break;
case 94:
//#line 364 "gramatica.y"
{
                    yyerror("Error (Tema 11): Falta palabra clave 'REPEAT' en la sentencia WHILE.");
                }
break;
case 95:
//#line 369 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' en la condición de la sentencia WHILE.");
                }
break;
case 96:
//#line 373 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia WHILE.");
                }
break;
case 97:
//#line 379 "gramatica.y"
{
                    if (val_peek(2) != null && val_peek(2).ival == 0) {
                        yyerror("Error (Tema 11): Falta de cuerpo en la sentencia WHILE-REPEAT.");
                    } else {
                        imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (bloque)", AnalizadorLexico.lineaActual);
                    }
                }
break;
case 98:
//#line 387 "gramatica.y"
{
                    imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (sentencia única)", AnalizadorLexico.lineaActual);
                }
break;
case 99:
//#line 395 "gramatica.y"
{
                    imprimirEstructura("Sentencia POUT con cadena (Tema 9)", AnalizadorLexico.lineaActual);
                }
break;
case 100:
//#line 399 "gramatica.y"
{
                    imprimirEstructura("Sentencia POUT con expresión", AnalizadorLexico.lineaActual);
                }
break;
case 101:
//#line 403 "gramatica.y"
{
                    yyerror("Error: Falta argumento dentro de la sentencia POUT.");
                }
break;
case 102:
//#line 411 "gramatica.y"
{
                if (nivelFuncion == 0) {
                    yyerror("Error: RET solo está permitido dentro de una función o método.");
                } else {
                    imprimirEstructura("Sentencia RET con retorno", AnalizadorLexico.lineaActual);
                }
            }
break;
case 103:
//#line 419 "gramatica.y"
{
                yyerror("Error: RET requiere una expresión de retorno; 'ret()' no es válido.");
            }
break;
case 104:
//#line 427 "gramatica.y"
{
                imprimirEstructura("Invocación a función como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 105:
//#line 435 "gramatica.y"
{
                imprimirEstructura("Llamada a método como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 106:
//#line 439 "gramatica.y"
{
                imprimirEstructura("Llamada a método con prefijo de clase como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 118:
//#line 465 "gramatica.y"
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
case 125:
//#line 487 "gramatica.y"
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
case 127:
//#line 499 "gramatica.y"
{
                yyerror("Error: no se permite el anidamiento de asignaciones dentro de una expresión.");
            }
break;
case 128:
//#line 505 "gramatica.y"
{
                yyval = new ParserVal();
                yyval.ival = ID;
                yyval.sval = val_peek(0).sval;
            }
break;
case 129:
//#line 511 "gramatica.y"
{
                yyval = new ParserVal();
                yyval.ival = CTE_ULONGINT;
                yyval.sval = val_peek(0).sval;
            }
break;
case 130:
//#line 517 "gramatica.y"
{
                yyval = new ParserVal();
                yyval.ival = CTE_DOUBLEF;
                yyval.sval = val_peek(0).sval;
            }
break;
case 136:
//#line 532 "gramatica.y"
{
                    imprimirEstructura("Invocación con orden obligatorio de evaluación (Tema 19)", AnalizadorLexico.lineaActual);
                }
break;
case 146:
//#line 555 "gramatica.y"
{
                procesarConstanteNegativaDouble(val_peek(0).sval);
            }
break;
case 149:
//#line 567 "gramatica.y"
{
                imprimirEstructura("Conversión explícita todf (Tema 33)", AnalizadorLexico.lineaActual);
            }
break;
case 150:
//#line 576 "gramatica.y"
{
                imprimirEstructura("Asignación de expresión en expresión con '=' (Tema 17)", AnalizadorLexico.lineaActual);
            }
break;
case 151:
//#line 580 "gramatica.y"
{
                yyerror("Error: Uso del símbolo de asignación normal (':=') donde debe usarse '=' (Tema 17/18).");
            }
break;
//#line 1362 "Parser.java"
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
