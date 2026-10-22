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
   13,   13,   12,   12,   18,   18,    8,   19,   19,   20,
   20,   20,   20,   20,   21,   21,   22,   26,   27,   23,
   24,   25,   25,    9,    9,   28,   28,   29,   29,   29,
    4,    4,   30,   30,   30,   30,   30,   30,   30,   30,
   30,   30,   31,   32,   41,   41,   40,   40,   34,   34,
   34,   34,   44,   44,   43,   43,   35,   35,   35,   35,
   45,   45,   36,   36,   36,   37,   37,   38,   33,   33,
   42,   48,   48,   48,   48,   48,   48,   39,   39,   39,
   39,   39,   39,   39,   51,   51,   51,   51,   51,   51,
   51,   49,   49,   49,   49,   49,   49,   49,   46,   46,
   47,   47,   55,   55,   56,   54,   54,   57,   57,   57,
   52,   52,   53,   50,   50,
};
final static short yylen[] = {                            2,
    4,    3,    3,    4,    3,    2,    2,    0,    1,    0,
    2,    1,    1,    1,    1,    1,    2,    3,    1,    1,
    1,    1,    3,    2,    0,    0,   13,    0,    0,   12,
    0,    2,    1,    3,    2,    1,    6,    0,    2,    2,
    2,    1,    1,    2,    0,    1,    3,    0,    0,   12,
    3,    3,    2,    7,    6,    1,    3,    1,    1,    2,
    0,    2,    1,    1,    1,    1,    1,    1,    1,    1,
    1,    2,    4,    4,    1,    1,    3,    5,    8,    7,
    7,    7,    0,    2,    1,    4,    6,    5,    4,    4,
    4,    1,    5,    5,    4,    5,    4,    2,    7,    9,
    3,    1,    1,    1,    1,    1,    1,    3,    3,    3,
    3,    2,    1,    1,    3,    3,    3,    3,    2,    1,
    5,    1,    1,    1,    1,    1,    1,    1,    4,    7,
    0,    1,    1,    3,    1,    1,    3,    1,    1,    2,
    6,    8,    4,    5,    5,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,   61,    0,    0,    0,    0,    0,
   21,    0,   19,   20,    0,    0,   11,   12,   13,   14,
   15,    0,    0,    9,    3,    0,    0,    0,    6,    0,
    0,    0,   71,   62,   63,   64,   65,   66,   67,   68,
   69,   70,    0,    0,    0,    0,   17,    0,    0,    2,
   22,    0,    0,    5,   72,    0,    0,    0,    0,  123,
  124,    0,    0,    0,    0,  125,    0,  126,  113,  114,
  127,  128,    0,    0,    0,    0,   76,   75,    0,   98,
    4,    1,   38,    0,    0,    0,   24,   18,    0,    0,
    0,    0,    0,  133,    0,    0,    0,    0,    0,  112,
    0,    0,  106,  107,  104,  105,    0,    0,    0,    0,
  102,  103,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,   33,   23,   73,
    0,    0,    0,    0,    0,    0,    0,    0,   61,   85,
    0,    0,    0,    0,  110,  111,    0,    0,    0,   95,
    0,   97,    0,   61,    0,   92,   89,   90,   74,    0,
    0,   46,    0,    0,   39,    0,   42,   43,   58,   59,
    0,    0,    0,   56,    0,   35,    0,   28,    0,  134,
    0,    0,    0,    0,  120,    0,    0,    0,    0,  143,
    0,    0,    0,    0,    0,   93,   94,   96,    0,    0,
   88,   44,   37,    0,   53,    0,    0,   40,   41,   60,
   55,    0,    0,   25,   34,   31,  138,  139,    0,    0,
  136,    0,    0,    0,  119,    0,    0,    0,    0,  145,
  144,    0,    0,    0,   84,    0,    0,    0,    0,   87,
   51,   52,    0,    0,   57,   54,   31,    0,  140,    0,
  130,   99,    0,    0,    0,    0,  117,  118,  141,    0,
   86,   81,    0,   82,   80,   91,    0,   47,    0,   61,
   32,  137,    0,    0,    0,   79,    0,   61,    0,  100,
  121,  142,   48,    0,   29,   31,   26,    0,    0,    0,
   30,   61,   27,    0,   49,    0,   50,
};
final static short yydgoto[] = {                          3,
    4,    6,   25,    7,  271,   18,   19,   20,   21,   22,
   53,  127,  248,  247,  290,  216,  288,  128,  123,  165,
  166,  208,  209,  167,  168,  286,  296,  173,  174,   34,
   35,   36,   37,   38,   39,   40,   41,   42,   91,   66,
   79,   67,  141,  193,  157,   68,   92,  113,   69,   70,
  186,   71,   72,  220,   93,   94,  221,
};
final static short yysindex[] = {                      -110,
 -219, -215,    0,  447,    0,   24,  115, -219,  447,   34,
    0, -189,    0,    0, -145,   24,    0,    0,    0,    0,
    0, -228,  208,    0,    0,   62,  -15,  -39,    0,  119,
  139,  -33,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  -56,   92,   24,   24,    0,  -86,  151,    0,
    0,  -17,   -6,    0,    0,  -21,  -21,  -59,  -18,    0,
    0,  192,  -21,  -42,  266,    0,  201,    0,    0,    0,
    0,    0,  -30,  -24,  -21,  211,    0,    0,  -21,    0,
    0,    0,    0,  180,  242, -218,    0,    0,   26,  520,
  593,  247,  254,    0,    9,  261,  263,   47,  -21,    0,
  277,  265,    0,    0,    0,    0,  -21,  -21,  -21,  -21,
    0,    0,  -21,  277,  269,  248,  121,  259,  159,  162,
  281,  631,  241,   -1, -218,   68,    7,    0,    0,    0,
  240,  -21,  -21,   75,   -3,   -3,   36,  701,    0,    0,
   52,  277,   12,   12,    0,    0,  593,   52,  274,    0,
  275,    0,  280,    0,   85,    0,    0,    0,    0,  289,
   24,    0,   98,  -50,    0, -218,    0,    0,    0,    0,
   90,  301,   -9,    0,   67,    0, -218,    0,    2,    0,
  320,  325,   99,   -3,    0,  715,  722,  -21,  109,    0,
  300,  277,  102,   52,  116,    0,    0,    0,  319,  281,
    0,    0,    0,  310,    0,    8,  122,    0,    0,    0,
    0,   11,  330,    0,    0,    0,    0,    0,  132,   -8,
    0,  336,  -21,  358,    0,   -3,   -3,   -3,   -3,    0,
    0,  363,  365,   24,    0,  337,  -45,  351,  352,    0,
    0,    0,  377,   18,    0,    0,    0,  452,    0,    2,
    0,    0,  372,   -3,   32,   32,    0,    0,    0,  -21,
    0,    0,  364,    0,    0,    0, -218,    0,  461,    0,
    0,    0,  366,  729,  383,    0,  131,    0,  331,    0,
    0,    0,    0,  348,    0,    0,    0,   24,  476,   24,
    0,    0,    0,  356,    0,  367,    0,
};
final static short yyrindex[] = {                       237,
  373,  172,    0,  150,    0,  430,    0,  373,  150,  390,
    0,    0,    0,    0,    0,  430,    0,    0,    0,    0,
    0,    0,  435,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  430,  430,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  247,    0,   28,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  147,    0,  396,    0,  -51,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0, -212,    0,    0,  167,    0,    0,    0,    0,
   58,    0,  247,    0,    0,    0,   81,    0,    0,    0,
  178,    0,  137,  204,    0,    0,  227,  178,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  423,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -48,  736,    0,    0,    0,    0,  247,    0,    0,
    0,    0,    0,  -29,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  247,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  111,  -78,    0,    0,    0,    0,    0,    0,
    0,    0,   45,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,   86,   93,    0,    0,    0,  247,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  423,    0,  423,
    0,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
  438,  308,  -12,    3,   77,    0,    0,    0,    0,  311,
 -127, -106, -221,    0,    0,    0,    0,  273,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  246,  -23,
    0,    0,    0,    0,    0,    0,    0,    0,  578,   -7,
    0,  101,  -82, -128,  -94,   -5,  -93,    0,  355,    0,
  228,    0,    0,    0,    0,  321,  202,
};
final static int YYTABLESIZE=783;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         43,
   64,   44,   63,   50,   78,   63,   75,   23,  205,   77,
  116,   63,   78,  264,   63,   43,  118,   44,  175,  195,
   63,   57,   86,   63,   57,  269,  158,   98,   51,   83,
   58,  148,   81,   82,  212,  250,  206,   89,   11,  181,
    8,  184,   97,  171,   45,   52,  219,  178,  133,    5,
  177,   89,   88,  109,  134,  171,   13,   14,  110,  194,
  201,   89,   45,   45,  289,  237,  242,   48,  122,  122,
  122,  122,  122,  228,  122,  188,  268,  140,  229,  244,
   17,  189,   24,  213,  251,   17,  122,  122,   22,  122,
  140,  172,   47,   43,  232,   44,  156,  156,  129,  129,
  129,  129,  129,   22,  129,  240,   43,  214,   44,  235,
  177,   49,   43,   43,   44,   44,  129,  129,  140,  129,
   55,   77,   77,   77,   77,   77,  115,   77,  115,  253,
  115,  156,   76,  116,   43,  116,   44,  116,   57,   77,
   77,  191,   77,   33,   98,    1,    2,   43,  203,   44,
   80,   78,   78,   78,   78,   78,  199,   78,   73,  224,
  277,  151,  109,  107,  102,  108,  275,  110,  140,   78,
   78,  283,   78,   33,  177,  120,  156,  108,   74,  108,
  108,  108,   83,   43,   43,   44,   44,  135,    8,    8,
  135,   43,   43,   44,   44,  108,  108,   95,  108,  153,
  109,  107,  155,  108,   77,  110,   51,   36,   61,   77,
   36,   84,   78,  101,   59,   60,   61,   59,   60,   61,
   33,  261,  263,   59,   60,   61,   59,   60,   61,  115,
   10,   99,   59,   60,   61,   59,   60,   61,   83,   85,
   62,  114,   96,   62,  109,   56,  109,  109,  109,   62,
   87,  121,   62,  183,   60,   61,  169,  170,   62,  217,
  218,   62,  109,  109,   87,  109,   33,  101,  169,  170,
  124,   43,  279,   44,   87,  291,   43,  293,   44,   62,
  284,  125,  129,  122,  122,  101,   43,  131,   44,  122,
  122,  122,  122,  122,  294,   10,  122,  132,  122,  122,
  135,   22,  136,  137,  122,  142,  150,  109,  107,  149,
  108,   16,  110,  129,  129,   45,   46,  152,  192,  129,
  129,  129,  129,  129,  176,  111,  129,  112,  129,  129,
  179,  182,  196,  197,  129,   33,   77,   77,  198,   33,
   26,   27,   77,   77,   77,   77,   77,  202,  210,   77,
   28,   77,   77,  154,  204,   30,   31,   77,   33,  211,
  222,   32,  200,  187,  223,  233,   78,   78,  241,  236,
   26,   27,   78,   78,   78,   78,   78,   33,  243,   78,
   28,   78,   78,  238,   29,   30,   31,   78,  246,   33,
  249,   32,  108,  108,  252,  262,  126,  254,  108,  108,
  108,  108,  108,  259,  260,  108,   33,  108,  108,  265,
  266,  225,  273,  108,   33,   61,  267,   26,   27,   61,
   61,   61,  276,  282,  280,  297,   61,   28,   10,    8,
  154,   61,   30,   31,    7,  126,  132,   10,   32,    9,
   10,   10,   10,   10,   10,   83,   10,   10,   10,  215,
   10,  272,  180,  255,  256,  257,  258,  245,    0,  109,
  109,    0,    0,   26,   27,  109,  109,  109,  109,  109,
    0,    0,  109,   28,  109,  109,  207,   54,   30,   31,
  109,  274,  101,  101,   32,    0,    0,  126,    0,  185,
  185,    0,  101,    0,    0,  101,  160,  101,  101,    0,
    0,    0,   10,  101,    0,   10,   10,   10,   10,   10,
  161,   10,   10,   10,    0,   10,    0,    0,    0,    0,
  162,  163,  164,    0,    0,    0,    0,  103,  104,  105,
  106,    0,   26,   27,    0,    0,   26,   27,  185,    0,
    0,    0,   28,    0,    0,  139,   28,   30,   31,  154,
    0,   30,   31,   32,    0,   26,   27,   32,    0,    0,
    0,  109,  107,    0,  108,   28,  110,    0,    0,  234,
   30,   31,    0,    0,   26,   27,   32,  126,  130,    0,
  185,  185,  185,  185,   28,    0,   26,   27,  239,   30,
   31,    0,    0,    0,    0,   32,   28,    0,    0,    0,
  285,   30,   31,   26,   27,   65,    0,   32,  185,   65,
    0,   26,   27,   28,    0,    0,    0,  287,   30,   31,
    0,   28,    0,    0,   32,  295,   30,   31,   61,   61,
    0,    0,   32,   90,  109,  107,    0,  108,   61,  110,
  100,   65,   61,   61,   61,   16,   16,    0,    0,   61,
  117,  119,   65,    0,    0,   16,  122,    0,   16,   16,
   16,   16,   16,    0,   16,   16,   16,    0,   16,    0,
    0,    0,  109,  107,    0,  108,  138,  110,    8,    8,
    0,    0,    0,    0,  143,  144,  145,  146,    8,  159,
  147,    8,    8,    8,    8,    8,    0,    8,    8,    8,
    0,    8,   10,   11,    0,    0,    0,   10,   11,    0,
    0,    0,    0,    0,    0,    5,   10,   11,    0,   12,
  270,   13,   14,    0,   12,   15,   13,   14,    0,  278,
   15,   10,   11,   12,    0,   13,   14,    0,    0,   15,
    0,  190,  109,  107,  292,  108,    0,  110,   12,    0,
   13,   14,    0,    0,   15,  230,  228,  226,    0,  227,
    0,  229,  231,  228,  226,    0,  227,    0,  229,  281,
  228,  226,    0,  227,    0,  229,  122,  122,  122,    0,
  122,    0,  122,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          7,
   40,    7,   45,   16,   61,   45,   40,    5,   59,   61,
   41,   45,   61,   59,   45,   23,   41,   23,  125,  148,
   45,   40,   40,   45,   40,  247,  121,   46,  257,   59,
   46,  114,   45,   46,   44,   44,  164,   44,  257,  133,
  256,   45,   61,   45,  257,  274,   45,   41,   40,  269,
   44,   44,   59,   42,   46,   45,  275,  276,   47,  142,
  155,   44,  275,  276,  286,  194,   59,  257,   41,   42,
   43,   44,   45,   42,   47,   40,   59,  101,   47,  207,
    4,   46,   59,   93,   93,    9,   59,   60,   44,   62,
  114,   93,   59,  101,  188,  101,  120,  121,   41,   42,
   43,   44,   45,   59,   47,  200,  114,   41,  114,  192,
   44,  257,  120,  121,  120,  121,   59,   60,  142,   62,
   59,   41,   42,   43,   44,   45,   41,   47,   43,  223,
   45,  155,   32,   41,  142,   43,  142,   45,   40,   59,
   60,  139,   62,   59,   46,  256,  257,  155,  161,  155,
   59,   41,   42,   43,   44,   45,  154,   47,   40,   61,
  267,   41,   42,   43,   64,   45,  260,   47,  192,   59,
   60,   41,   62,   59,   44,   75,  200,   41,   40,   43,
   44,   45,  269,  191,  192,  191,  192,   41,  267,  268,
   44,  199,  200,  199,  200,   59,   60,  257,   62,   41,
   42,   43,   41,   45,  261,   47,  257,   41,   59,  261,
   44,   61,  261,  256,  257,  258,  259,  257,  258,  259,
   59,  234,  268,  257,  258,  259,  257,  258,  259,  260,
   59,   40,  257,  258,  259,  257,  258,  259,  268,  257,
  283,   41,  261,  283,   41,  261,   43,   44,   45,  283,
  257,   41,  283,  257,  258,  259,  258,  259,  283,  258,
  259,  283,   59,   60,  257,   62,   59,   41,  258,  259,
   91,  279,  270,  279,  257,  288,  284,  290,  284,  283,
  278,   40,  257,  256,  257,   59,  294,   41,  294,  262,
  263,  264,  265,  266,  292,   59,  269,   44,  271,  272,
   40,  257,   40,  257,  277,   41,   59,   42,   43,   41,
   45,    4,   47,  256,  257,    8,    9,   59,  267,  262,
  263,  264,  265,  266,  257,   60,  269,   62,  271,  272,
   91,  257,   59,   59,  277,   59,  256,  257,   59,   59,
  256,  257,  262,  263,  264,  265,  266,   59,  259,  269,
  266,  271,  272,  269,  257,  271,  272,  277,   59,   59,
   41,  277,  278,  136,   40,  257,  256,  257,   59,  268,
  256,  257,  262,  263,  264,  265,  266,   59,  257,  269,
  266,  271,  272,  268,  270,  271,  272,  277,   59,   59,
  259,  277,  256,  257,   59,   59,   86,   40,  262,  263,
  264,  265,  266,   41,   40,  269,   59,  271,  272,   59,
   59,  184,   41,  277,   59,  266,   40,  256,  257,  270,
  271,  272,   59,   41,   59,   59,  277,  266,  257,    0,
  269,   59,  271,  272,    0,  125,   41,  266,  277,    2,
  269,  270,  271,  272,  273,  268,  275,  276,  277,  177,
  279,  250,  132,  226,  227,  228,  229,  212,   -1,  256,
  257,   -1,   -1,  256,  257,  262,  263,  264,  265,  266,
   -1,   -1,  269,  266,  271,  272,  166,  270,  271,  272,
  277,  254,  256,  257,  277,   -1,   -1,  177,   -1,  135,
  136,   -1,  266,   -1,   -1,  269,  256,  271,  272,   -1,
   -1,   -1,  266,  277,   -1,  269,  270,  271,  272,  273,
  270,  275,  276,  277,   -1,  279,   -1,   -1,   -1,   -1,
  280,  281,  282,   -1,   -1,   -1,   -1,  262,  263,  264,
  265,   -1,  256,  257,   -1,   -1,  256,  257,  184,   -1,
   -1,   -1,  266,   -1,   -1,  269,  266,  271,  272,  269,
   -1,  271,  272,  277,   -1,  256,  257,  277,   -1,   -1,
   -1,   42,   43,   -1,   45,  266,   47,   -1,   -1,  270,
  271,  272,   -1,   -1,  256,  257,  277,  267,   59,   -1,
  226,  227,  228,  229,  266,   -1,  256,  257,  270,  271,
  272,   -1,   -1,   -1,   -1,  277,  266,   -1,   -1,   -1,
  270,  271,  272,  256,  257,   28,   -1,  277,  254,   32,
   -1,  256,  257,  266,   -1,   -1,   -1,  270,  271,  272,
   -1,  266,   -1,   -1,  277,  270,  271,  272,  256,  257,
   -1,   -1,  277,   56,   42,   43,   -1,   45,  266,   47,
   63,   64,  270,  271,  272,  256,  257,   -1,   -1,  277,
   73,   74,   75,   -1,   -1,  266,   79,   -1,  269,  270,
  271,  272,  273,   -1,  275,  276,  277,   -1,  279,   -1,
   -1,   -1,   42,   43,   -1,   45,   99,   47,  256,  257,
   -1,   -1,   -1,   -1,  107,  108,  109,  110,  266,   59,
  113,  269,  270,  271,  272,  273,   -1,  275,  276,  277,
   -1,  279,  256,  257,   -1,   -1,   -1,  256,  257,   -1,
   -1,   -1,   -1,   -1,   -1,  269,  256,  257,   -1,  273,
  269,  275,  276,   -1,  273,  279,  275,  276,   -1,  269,
  279,  256,  257,  273,   -1,  275,  276,   -1,   -1,  279,
   -1,   41,   42,   43,  269,   45,   -1,   47,  273,   -1,
  275,  276,   -1,   -1,  279,   41,   42,   43,   -1,   45,
   -1,   47,   41,   42,   43,   -1,   45,   -1,   47,   41,
   42,   43,   -1,   45,   -1,   47,   41,   42,   43,   -1,
   45,   -1,   47,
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
"$$5 :",
"$$6 :",
"declaracion_metodo : tipo ID '(' parametros_formales ')' $$5 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$6 ';'",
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

//#line 578 "gramatica.y"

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

void yyerror(String s) {
    int linea = (lexico != null) ? AnalizadorLexico.lineaActual : 1;
    String tokenCtx = "";
    if (yychar > 0 && yychar <= YYMAXTOKEN) {
        String nombre = yyname[yychar];
        if (nombre != null && !nombre.isEmpty()) {
            tokenCtx = " (token inesperado: " + nombre + ")";
        }
    }
    if (yychar > 0 && yylval != null && yylval.sval != null && !yylval.sval.isEmpty()) {
        tokenCtx += " cerca de '" + yylval.sval + "'";
    }
    String err = "Línea " + linea + ": Error sintáctico: " + s + tokenCtx;
    errores.add(err);
    System.err.println(err);
}

/* Resetea el flag de error del parser */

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
//#line 701 "Parser.java"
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
case 36:
//#line 171 "gramatica.y"
{
                yyerror("Error: Parámetro formal incompleto (falta el nombre; o, si el identificador anterior se pretendía usar como nombre, falta el tipo).");
            }
break;
case 37:
//#line 179 "gramatica.y"
{
                imprimirEstructura("Declaración de clase: " + val_peek(4).sval, AnalizadorLexico.lineaActual);
            }
break;
case 44:
//#line 193 "gramatica.y"
{
                      yyerror("Error: declaración inválida dentro de la clase; se recupera en ';'.");
                      yyerrok();
                  }
break;
case 47:
//#line 204 "gramatica.y"
{
                imprimirEstructura("Declaración de atributo de clase", AnalizadorLexico.lineaActual);
            }
break;
case 48:
//#line 209 "gramatica.y"
{ nivelFuncion++; }
break;
case 49:
//#line 209 "gramatica.y"
{ nivelFuncion--; }
break;
case 50:
//#line 210 "gramatica.y"
{
                imprimirEstructura("Declaración de método de clase: " + val_peek(10).sval, AnalizadorLexico.lineaActual);
            }
break;
case 51:
//#line 216 "gramatica.y"
{
                imprimirEstructura("Cláusula friend (Tema 27): " + val_peek(1).sval, AnalizadorLexico.lineaActual);
            }
break;
case 52:
//#line 222 "gramatica.y"
{
                imprimirEstructura("Cláusula herencia múltiple extends (Tema 31)", AnalizadorLexico.lineaActual);
            }
break;
case 53:
//#line 226 "gramatica.y"
{
                yyerror("Error: Ausencia de nombre o lista de clases después de extends.");
            }
break;
case 54:
//#line 234 "gramatica.y"
{
                imprimirEstructura("Declaración typedef enumeración (Tema 23): " + val_peek(5).sval, AnalizadorLexico.lineaActual);
            }
break;
case 55:
//#line 238 "gramatica.y"
{
                yyerror("Error: Ausencia de valores para la enumeracion");
            }
break;
case 60:
//#line 250 "gramatica.y"
{
                         procesarConstanteNegativaDouble(val_peek(0).sval);
                     }
break;
case 61:
//#line 258 "gramatica.y"
{
                                yyval = new ParserVal();
                                yyval.ival = 0;
                            }
break;
case 62:
//#line 263 "gramatica.y"
{
                                yyval = new ParserVal();
                                yyval.ival = val_peek(1).ival + 1;
                            }
break;
case 71:
//#line 279 "gramatica.y"
{
                            yyerror("Error: sentencia vacía o ';' sobrante en el bloque de sentencias ejecutables.");
                        }
break;
case 72:
//#line 283 "gramatica.y"
{
                            yyerror("Error: sentencia ejecutable inválida; se recupera en ';'.");
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia ejecutable", AnalizadorLexico.lineaActual);
                        }
break;
case 73:
//#line 293 "gramatica.y"
{
                imprimirEstructura("Sentencia de asignación (:=)", AnalizadorLexico.lineaActual);
            }
break;
case 74:
//#line 301 "gramatica.y"
{
                imprimirEstructura("Asignación a atributo de objeto (Tema 28/31)", AnalizadorLexico.lineaActual);
            }
break;
case 79:
//#line 317 "gramatica.y"
{
                    imprimirEstructura("Sentencia IF", AnalizadorLexico.lineaActual);
                }
break;
case 80:
//#line 322 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia IF.");
                    yyerrok();
                }
break;
case 81:
//#line 328 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' o condición inválida en la sentencia IF.");
                    yyerrok();
                }
break;
case 82:
//#line 334 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta la palabra clave 'END_IF' al final del IF.");
                    yyerrok();
                }
break;
case 87:
//#line 351 "gramatica.y"
{
                    imprimirEstructura("Sentencia WHILE-REPEAT (Tema 11)", AnalizadorLexico.lineaActual);
                }
break;
case 88:
//#line 356 "gramatica.y"
{
                    yyerror("Error (Tema 11): Falta palabra clave 'REPEAT' en la sentencia WHILE.");
                }
break;
case 89:
//#line 361 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' en la condición de la sentencia WHILE.");
                }
break;
case 90:
//#line 365 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia WHILE.");
                }
break;
case 91:
//#line 371 "gramatica.y"
{
                    if (val_peek(2) != null && val_peek(2).ival == 0) {
                        yyerror("Error (Tema 11): Falta de cuerpo en la sentencia WHILE-REPEAT.");
                    } else {
                        imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (bloque)", AnalizadorLexico.lineaActual);
                    }
                }
break;
case 92:
//#line 379 "gramatica.y"
{
                    imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (sentencia única)", AnalizadorLexico.lineaActual);
                }
break;
case 93:
//#line 387 "gramatica.y"
{
                    imprimirEstructura("Sentencia POUT con cadena (Tema 9)", AnalizadorLexico.lineaActual);
                }
break;
case 94:
//#line 391 "gramatica.y"
{
                    imprimirEstructura("Sentencia POUT con expresión", AnalizadorLexico.lineaActual);
                }
break;
case 95:
//#line 395 "gramatica.y"
{
                    yyerror("Error: Falta argumento dentro de la sentencia POUT.");
                }
break;
case 96:
//#line 403 "gramatica.y"
{
                if (nivelFuncion == 0) {
                    yyerror("Error: RET solo está permitido dentro de una función o método.");
                } else {
                    imprimirEstructura("Sentencia RET con retorno", AnalizadorLexico.lineaActual);
                }
            }
break;
case 97:
//#line 411 "gramatica.y"
{
                yyerror("Error: RET requiere una expresión de retorno; 'ret()' no es válido.");
            }
break;
case 98:
//#line 419 "gramatica.y"
{
                imprimirEstructura("Invocación a función como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 99:
//#line 427 "gramatica.y"
{
                imprimirEstructura("Llamada a método como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 100:
//#line 431 "gramatica.y"
{
                imprimirEstructura("Llamada a método con prefijo de clase como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 112:
//#line 457 "gramatica.y"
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
case 119:
//#line 479 "gramatica.y"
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
case 121:
//#line 491 "gramatica.y"
{
                yyerror("Error: no se permite el anidamiento de asignaciones dentro de una expresión.");
            }
break;
case 122:
//#line 497 "gramatica.y"
{
                yyval = new ParserVal();
                yyval.ival = ID;
                yyval.sval = val_peek(0).sval;
            }
break;
case 123:
//#line 503 "gramatica.y"
{
                yyval = new ParserVal();
                yyval.ival = CTE_ULONGINT;
                yyval.sval = val_peek(0).sval;
            }
break;
case 124:
//#line 509 "gramatica.y"
{
                yyval = new ParserVal();
                yyval.ival = CTE_DOUBLEF;
                yyval.sval = val_peek(0).sval;
            }
break;
case 130:
//#line 524 "gramatica.y"
{
                    imprimirEstructura("Invocación con orden obligatorio de evaluación (Tema 19)", AnalizadorLexico.lineaActual);
                }
break;
case 140:
//#line 547 "gramatica.y"
{
                procesarConstanteNegativaDouble(val_peek(0).sval);
            }
break;
case 143:
//#line 559 "gramatica.y"
{
                imprimirEstructura("Conversión explícita todf (Tema 33)", AnalizadorLexico.lineaActual);
            }
break;
case 144:
//#line 568 "gramatica.y"
{
                imprimirEstructura("Asignación de expresión en expresión con '=' (Tema 17)", AnalizadorLexico.lineaActual);
            }
break;
case 145:
//#line 572 "gramatica.y"
{
                yyerror("Error: Uso del símbolo de asignación normal (':=') donde debe usarse '=' (Tema 17/18).");
            }
break;
//#line 1271 "Parser.java"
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
