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






//#line 2 "gramaticacorr.y"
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
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    0,    2,    2,    2,    3,    3,    1,    1,    5,
    5,    5,    5,    5,    6,   10,   10,   10,   11,   11,
   11,    7,    7,   13,   13,   12,   12,   14,   14,   14,
    8,   15,   15,   16,   16,   16,   16,   17,   17,   18,
   19,   20,   21,   21,    9,    9,   22,   22,   23,   23,
   23,    4,    4,   24,   24,   24,   24,   24,   24,   24,
   24,   24,   25,   26,   35,   35,   34,   34,   28,   28,
   28,   28,   38,   38,   37,   37,   29,   29,   29,   29,
   39,   39,   39,   30,   30,   30,   31,   31,   32,   27,
   36,   42,   42,   42,   42,   42,   42,   33,   33,   33,
   33,   33,   33,   33,   33,   33,   33,   33,   43,   43,
   43,   43,   43,   43,   43,   43,   40,   40,   41,   41,
   48,   48,   49,   47,   47,   50,   50,   50,   44,   45,
   46,   46,
};
final static short yylen[] = {                            2,
    4,    3,    3,    2,    2,    0,    1,    0,    2,    1,
    1,    1,    1,    2,    3,    1,    1,    1,    1,    3,
    2,   11,   10,    0,    2,    1,    3,    2,    1,    1,
    6,    0,    2,    2,    2,    1,    1,    0,    1,    3,
   10,    3,    3,    2,    7,    6,    1,    3,    1,    1,
    2,    0,    2,    1,    1,    1,    1,    1,    1,    1,
    1,    2,    4,    4,    1,    1,    3,    5,    8,    7,
    7,    7,    0,    2,    1,    4,    6,    5,    4,    4,
    4,    1,    1,    5,    5,    4,    5,    4,    2,    7,
    3,    1,    1,    1,    1,    1,    1,    3,    3,    3,
    3,    2,    3,    3,    3,    3,    2,    1,    1,    1,
    1,    1,    1,    1,    1,    1,    4,    7,    0,    1,
    1,    3,    1,    1,    3,    1,    1,    2,    6,    4,
    5,    5,
};
final static short yydefred[] = {                         0,
    8,    0,    0,    0,    0,   18,   52,    0,   16,   17,
    0,    0,    0,    9,   10,   11,   12,   13,    0,    0,
   14,    0,    0,    0,    7,    2,    0,    0,    0,    4,
    0,    0,    0,   53,   54,   55,   56,   57,   58,   59,
   60,   61,    0,    0,   19,    0,    0,    1,    3,   32,
    0,   62,    0,    0,    0,    0,  110,  111,    0,    0,
    0,    0,  112,    0,  113,  108,  114,  115,  116,    0,
    0,    0,    0,   66,   65,    0,   89,    0,    0,   21,
   15,    0,    0,    0,    0,    0,    0,    0,  121,    0,
    0,    0,    0,    0,    0,    0,    0,   96,   97,   94,
   95,    0,    0,    0,    0,   92,   93,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,   18,
    0,    0,   26,   20,    0,   39,    0,    0,   33,    0,
   36,   37,   49,   50,    0,    0,    0,   47,   63,    0,
    0,    0,    0,    0,    0,    0,    0,   52,   75,    0,
    0,  103,    0,  104,    0,  105,    0,  106,    0,    0,
    0,    0,   86,    0,   88,    0,   52,   83,    0,   82,
   79,   80,   64,    0,   28,    0,   24,   31,    0,   44,
    0,    0,   34,   35,   51,   46,    0,    0,    0,  122,
    0,   68,    0,    0,    0,  130,    0,    0,    0,    0,
    0,   84,   85,   87,    0,    0,   78,   24,   27,    0,
   42,   43,    0,    0,   48,   45,  126,  127,    0,    0,
  124,    0,  132,  131,    0,    0,   74,    0,    0,    0,
    0,   77,    0,   52,   25,    0,   40,  128,    0,  118,
   90,  129,   76,   71,    0,   72,   70,   81,   52,    0,
    0,  125,   69,    0,    0,   24,    0,   23,    0,   22,
   52,    0,    0,   41,
};
final static short yydgoto[] = {                          2,
    3,   12,   26,   13,  235,   15,   16,   17,   18,   19,
   47,  122,  210,  123,   83,  129,  130,  183,  184,  131,
  132,  137,  138,   34,   35,   36,   37,   38,   39,   40,
   41,   42,  108,   63,   76,   64,  150,  199,  171,   65,
   87,  109,   66,   67,   68,   69,  220,   88,   89,  221,
};
final static short yysindex[] = {                      -244,
    0,    0,  176,  176,   20,    0,    0, -220,    0,    0,
 -165,   79,  241,    0,    0,    0,    0,    0, -224,   79,
    0,  379, -148,   67,    0,    0,   85,  -16,  -37,    0,
  108,  122,  -28,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  -23,  116,    0,  -25,   -8,    0,    0,    0,
   78,    0,   69,   69,  -80,  -14,    0,    0,  157,   69,
   97,  104,    0,  160,    0,    0,    0,    0,    0,   17,
   92,   69,  187,    0,    0,   69,    0,  194, -200,    0,
    0,  -68,  210,   33,  125,  138,  227,  235,    0,   62,
  245,  258,   42,   69,  -50,  275,  261,    0,    0,    0,
    0,  120,  143,  148,  153,    0,    0,  138,   69,  275,
  265,  249,  -22,  254,   46,  279,  -54,  131, -200,    0,
   57,   12,    0,    0,   79,    0,   64,  -53,    0,  171,
    0,    0,    0,    0,   72,  264,  -34,    0,    0,  244,
   69,   69,   80,   69,   69,   63,   75,    0,    0,   76,
  275,    0,  -33,    0,  -50,    0,  -50,    0,  -50,  138,
   76,  285,    0,  286,    0,  298,    0,    0,  305,    0,
    0,    0,    0,   29,    0, -200,    0,    0,  300,    0,
   -5,  117,    0,    0,    0,    0,  112,  322,  134,    0,
  344,    0,   82,   89,   69,    0,  401,  275,  118,   76,
  123,    0,    0,    0,  423,  -54,    0,    0,    0,  220,
    0,    0,  354,   -4,    0,    0,    0,    0,  139,    8,
    0,  356,    0,    0,  382,   79,    0,  366,  -58,  368,
  370,    0,  489,    0,    0, -200,    0,    0,  134,    0,
    0,    0,    0,    0,  371,    0,    0,    0,    0,  535,
  170,    0,    0,  547,   79,    0,   79,    0,  514,    0,
    0,  564,  384,    0,
};
final static short yyrindex[] = {                       335,
    0,    0, -116, -116,    0,    0,    0,    0,    0,    0,
    0,  448,    0,    0,    0,    0,    0,    0,    0,  448,
    0,   22,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  413,    0,    1,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  193,    0,    0,  175,    0,  417,    0,  -20,
    0,    0,    0,    0,  375,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  478,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  253,    0,    0,    0,  323,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,   24,
    0,  413,    0,    0,    0,   53,    0,    0,    0,  197,
    0,    0,  461,    0,  397,    0,  419,    0,  441,  301,
  197,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  413,    0,    0,    0,    0,  -55,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    5,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  -62,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,  323,    0,  323,    0,    0,    0,
    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
  470,  468,   14,   -7,  149,    0,    0,    0,    0,  294,
 -100, -101, -179,  299,    0,    0,    0,    0,    0,    0,
    0,    0,  307,  357,    0,    0,    0,    0,    0,    0,
    0,    0,  706,  -11,    0,  110,  -79, -126,  -10,   -6,
 -115,    0,    0,    0,    0,    0,    0,    0,  346,  270,
};
final static int YYTABLESIZE=901;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         22,
  246,   43,   61,   73,  168,  180,   44,   60,  104,  187,
   43,   72,    1,  105,   79,   44,   60,  174,  164,  104,
  102,    5,  103,   54,  105,   54,  191,  181,  233,   55,
  161,   93,   45,   48,  201,   82,   23,   75,   82,   82,
   67,  109,  109,  109,  109,  109,   92,  109,   19,   46,
   81,  239,  177,  212,  237,  176,  120,  112,  188,  109,
  109,   60,  109,   19,  117,  117,  117,  117,  117,  208,
  117,  200,  176,  229,    9,   10,  259,  135,   21,  225,
    5,  214,  117,  117,   43,  117,  166,  104,  102,   44,
  103,   24,  105,   67,   67,   67,   67,   67,   43,   67,
  240,  142,  195,   44,   43,   43,  172,  143,  143,   44,
   44,   67,   67,   60,   67,  196,  104,  102,  227,  103,
   50,  105,  223,  104,  102,  136,  103,   51,  105,  224,
  104,  102,  114,  103,  251,  105,   60,   25,  178,   43,
  197,   60,   73,   52,   44,  104,  102,   70,  103,   52,
  105,   14,   14,   52,   52,   52,  135,   43,  207,  205,
   52,   71,   44,  106,   60,  107,  104,  102,   84,  103,
   97,  105,  104,  102,   77,  103,   90,  105,  219,  104,
  102,  116,  103,  139,  105,   43,   43,   60,  124,  173,
   44,   44,   60,   43,   43,  232,   94,   60,   44,   44,
  110,   27,   28,   45,    6,    6,   56,   57,   58,  245,
  256,   29,   73,  176,  167,  123,   31,   32,  123,   56,
   57,   58,   33,   56,   57,   58,  250,  117,   56,   57,
   58,   78,   59,  119,   56,   57,   58,   74,   43,  243,
   67,  254,   43,   44,   53,   59,   91,   44,   80,   59,
   43,   80,   80,  262,   59,   44,  109,  109,  109,  109,
   59,   19,  109,  109,  109,  109,  109,  140,  258,  109,
  260,  109,  109,   56,   57,   58,  111,  109,  141,  117,
  117,  117,  117,  109,  144,  117,  117,  117,  117,  117,
  133,  134,  117,   29,  117,  117,   29,  145,  146,   59,
  117,  151,   56,   57,   58,  162,  117,  163,   67,   67,
   67,   67,  165,  175,   67,   67,   67,   67,   67,  169,
  179,   67,  186,   67,   67,   56,   57,   58,   59,   67,
  185,   56,   57,   58,  189,   67,  192,  168,   56,   57,
   58,   91,  198,  202,  203,   56,   57,   58,   56,   57,
   58,   59,   96,   56,   57,   58,  204,   59,  211,   91,
   56,   57,   58,  168,   59,   98,   99,  100,  101,  133,
  134,   59,  121,  213,   59,  152,   56,   57,   58,   59,
  216,   56,   57,   58,  222,  228,   59,   56,   57,   58,
  230,  217,  218,  236,   56,   57,   58,  238,  154,   56,
   57,   58,   59,  156,   56,   57,   58,   59,  158,   56,
   57,   58,  121,   59,  241,  102,  102,  102,  102,  102,
   59,  102,  242,  182,  244,   59,  247,    6,  248,  253,
   59,    5,    6,  102,  102,   59,  102,   99,  102,   99,
   99,   99,  264,  102,    7,    9,   10,    6,    8,   38,
    9,   10,  149,  119,   11,   99,   99,  120,   99,  100,
  100,  100,  100,  100,   73,  100,  149,   38,   38,  121,
    4,   20,  170,  170,  209,    5,    6,  100,  100,  125,
  100,  101,  101,  101,  101,  101,  190,  101,  234,  126,
  127,  128,    8,  215,    9,   10,   27,   28,   11,  101,
  101,   98,  101,   98,   98,   98,   29,  149,  252,    0,
   30,   31,   32,    0,    0,    0,    0,   33,  107,   98,
   98,  107,   98,    0,    0,  170,    0,    0,    0,  121,
   27,   28,    0,    0,   27,   28,  107,  107,    0,  107,
   29,    0,    0,  148,   29,   31,   32,  167,    0,   31,
   32,   33,    0,    0,  149,   33,   91,    0,    0,    0,
   27,   28,  170,    0,    0,    0,   91,    0,    0,   91,
   29,   91,   91,  167,    0,   31,   32,   91,    6,    6,
    0,   33,  206,    0,    0,    0,    0,    0,    6,    0,
    8,    6,    6,    6,    6,    6,    0,    6,    6,    6,
    8,    6,    0,    8,    8,    8,    8,    8,    0,    8,
    8,    8,    0,    8,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  102,    0,    0,    0,   27,   28,  102,  102,  102,  102,
  102,    0,    0,  102,   29,  102,  102,    0,   49,   31,
   32,  102,   99,    0,    0,   33,   27,   28,   99,   99,
   99,   99,   99,    0,    0,   99,   29,   99,   99,    0,
  226,   31,   32,   99,  100,    0,    0,   33,   27,   28,
  100,  100,  100,  100,  100,    0,    0,  100,   29,  100,
  100,    0,  231,   31,   32,  100,  101,    0,    0,   33,
    0,    0,  101,  101,  101,  101,  101,    0,    0,  101,
    0,  101,  101,    0,    0,    0,   98,  101,    0,    0,
    0,    0,   98,   98,   98,   98,   98,    0,    0,   98,
    0,   98,   98,  107,   62,    0,    0,   98,   62,  107,
  107,  107,  107,  107,    5,    6,  107,    0,  107,  107,
    0,    0,    0,    0,  107,    0,    0,  249,   85,   86,
    0,    8,    0,    9,   10,   95,   62,   11,    0,    5,
    6,    0,    0,    0,    0,  113,  115,   62,    0,    0,
    0,  118,  261,    0,    0,    0,    8,    0,    9,   10,
   27,   28,   11,    0,    0,    0,    0,    0,    0,  147,
   29,    0,   27,   28,  255,   31,   32,  153,  155,  157,
  159,   33,   29,    0,  160,    0,  257,   31,   32,   27,
   28,    0,    0,   33,    0,    0,    0,    0,    0,   29,
    0,    0,    0,  263,   31,   32,    0,    0,    0,    0,
   33,    0,    0,    0,    0,    0,   86,   86,    0,  193,
  194,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   86,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          7,
   59,   13,   40,   59,   59,   59,   13,   45,   42,   44,
   22,   40,  257,   47,   40,   22,   45,  119,   41,   42,
   43,    0,   45,   40,   47,   40,  142,  128,  208,   46,
  110,   46,  257,   20,  161,   44,  257,   61,   44,   44,
   61,   41,   42,   43,   44,   45,   61,   47,   44,  274,
   59,   44,   41,   59,   59,   44,  257,   41,   93,   59,
   60,   45,   62,   59,   41,   42,   43,   44,   45,   41,
   47,  151,   44,  200,  275,  276,  256,   45,   59,  195,
   59,  182,   59,   60,   96,   62,   41,   42,   43,   96,
   45,  257,   47,   41,   42,   43,   44,   45,  110,   47,
   93,   40,   40,  110,  116,  117,  117,   46,   46,  116,
  117,   59,   60,   45,   62,   41,   42,   43,  198,   45,
  269,   47,   41,   42,   43,   93,   45,   61,   47,   41,
   42,   43,   41,   45,  236,   47,   45,   59,  125,  151,
  148,   45,   33,   59,  151,   42,   43,   40,   45,  266,
   47,    3,    4,  270,  271,  272,   45,  169,  169,  167,
  277,   40,  169,   60,   45,   62,   42,   43,   91,   45,
   61,   47,   42,   43,   59,   45,  257,   47,   45,   42,
   43,   72,   45,   59,   47,  197,  198,   45,  257,   59,
  197,  198,   45,  205,  206,  206,   40,   45,  205,  206,
   41,  256,  257,  257,  267,  268,  257,  258,  259,  268,
   41,  266,  268,   44,  269,   41,  271,  272,   44,  257,
  258,  259,  277,  257,  258,  259,  234,   41,  257,  258,
  259,  257,  283,   40,  257,  258,  259,  261,  250,  226,
  261,  249,  254,  250,  261,  283,  261,  254,  257,  283,
  262,  257,  257,  261,  283,  262,  256,  257,  258,  259,
  283,  257,  262,  263,  264,  265,  266,   41,  255,  269,
  257,  271,  272,  257,  258,  259,  260,  277,   44,  256,
  257,  258,  259,  283,   40,  262,  263,  264,  265,  266,
  258,  259,  269,   41,  271,  272,   44,   40,  257,  283,
  277,   41,  257,  258,  259,   41,  283,   59,  256,  257,
  258,  259,   59,  257,  262,  263,  264,  265,  266,   41,
  257,  269,   59,  271,  272,  257,  258,  259,  283,  277,
  259,  257,  258,  259,   91,  283,  257,   59,  257,  258,
  259,   41,  267,   59,   59,  257,  258,  259,  257,  258,
  259,  283,  256,  257,  258,  259,   59,  283,   59,   59,
  257,  258,  259,   59,  283,  262,  263,  264,  265,  258,
  259,  283,   79,  257,  283,  256,  257,  258,  259,  283,
   59,  257,  258,  259,   41,  268,  283,  257,  258,  259,
  268,  258,  259,   40,  257,  258,  259,  259,  256,  257,
  258,  259,  283,  256,  257,  258,  259,  283,  256,  257,
  258,  259,  119,  283,   59,   41,   42,   43,   44,   45,
  283,   47,   41,  130,   59,  283,   59,  257,   59,   59,
  283,  256,  257,   59,   60,  283,   62,   41,   42,   43,
   44,   45,   59,   47,  269,  275,  276,    0,  273,  257,
  275,  276,   96,   41,  279,   59,   60,   41,   62,   41,
   42,   43,   44,   45,  268,   47,  110,  275,  276,  176,
    1,    4,  116,  117,  176,  256,  257,   59,   60,  270,
   62,   41,   42,   43,   44,   45,  141,   47,  269,  280,
  281,  282,  273,  187,  275,  276,  256,  257,  279,   59,
   60,   41,   62,   43,   44,   45,  266,  151,  239,   -1,
  270,  271,  272,   -1,   -1,   -1,   -1,  277,   41,   59,
   60,   44,   62,   -1,   -1,  169,   -1,   -1,   -1,  236,
  256,  257,   -1,   -1,  256,  257,   59,   60,   -1,   62,
  266,   -1,   -1,  269,  266,  271,  272,  269,   -1,  271,
  272,  277,   -1,   -1,  198,  277,  256,   -1,   -1,   -1,
  256,  257,  206,   -1,   -1,   -1,  266,   -1,   -1,  269,
  266,  271,  272,  269,   -1,  271,  272,  277,  256,  257,
   -1,  277,  278,   -1,   -1,   -1,   -1,   -1,  266,   -1,
  256,  269,  270,  271,  272,  273,   -1,  275,  276,  277,
  266,  279,   -1,  269,  270,  271,  272,  273,   -1,  275,
  276,  277,   -1,  279,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  256,   -1,   -1,   -1,  256,  257,  262,  263,  264,  265,
  266,   -1,   -1,  269,  266,  271,  272,   -1,  270,  271,
  272,  277,  256,   -1,   -1,  277,  256,  257,  262,  263,
  264,  265,  266,   -1,   -1,  269,  266,  271,  272,   -1,
  270,  271,  272,  277,  256,   -1,   -1,  277,  256,  257,
  262,  263,  264,  265,  266,   -1,   -1,  269,  266,  271,
  272,   -1,  270,  271,  272,  277,  256,   -1,   -1,  277,
   -1,   -1,  262,  263,  264,  265,  266,   -1,   -1,  269,
   -1,  271,  272,   -1,   -1,   -1,  256,  277,   -1,   -1,
   -1,   -1,  262,  263,  264,  265,  266,   -1,   -1,  269,
   -1,  271,  272,  256,   29,   -1,   -1,  277,   33,  262,
  263,  264,  265,  266,  256,  257,  269,   -1,  271,  272,
   -1,   -1,   -1,   -1,  277,   -1,   -1,  269,   53,   54,
   -1,  273,   -1,  275,  276,   60,   61,  279,   -1,  256,
  257,   -1,   -1,   -1,   -1,   70,   71,   72,   -1,   -1,
   -1,   76,  269,   -1,   -1,   -1,  273,   -1,  275,  276,
  256,  257,  279,   -1,   -1,   -1,   -1,   -1,   -1,   94,
  266,   -1,  256,  257,  270,  271,  272,  102,  103,  104,
  105,  277,  266,   -1,  109,   -1,  270,  271,  272,  256,
  257,   -1,   -1,  277,   -1,   -1,   -1,   -1,   -1,  266,
   -1,   -1,   -1,  270,  271,  272,   -1,   -1,   -1,   -1,
  277,   -1,   -1,   -1,   -1,   -1,  141,  142,   -1,  144,
  145,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,   -1,
  195,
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
"programa : sentencias_declarativas bloque_principal opt_punto_coma",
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
"sentencia_declarativa : error ';'",
"declaracion_variables : tipo lista_identificadores ';'",
"tipo : ULONGINT",
"tipo : DOUBLEF",
"tipo : ID",
"lista_identificadores : ID",
"lista_identificadores : lista_identificadores ',' ID",
"lista_identificadores : lista_identificadores ID",
"declaracion_funcion : tipo FUNCTION ID '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables END opt_punto_coma",
"declaracion_funcion : tipo FUNCTION '(' parametros_formales ')' sentencias_declarativas_locales BEGIN sentencias_ejecutables END opt_punto_coma",
"sentencias_declarativas_locales :",
"sentencias_declarativas_locales : sentencias_declarativas_locales sentencia_declarativa",
"parametros_formales : parametro_formal",
"parametros_formales : parametros_formales ',' parametro_formal",
"parametro_formal : tipo ID",
"parametro_formal : tipo",
"parametro_formal : ID",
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
"bloque_while : ';'",
"sentencia_pout : POUT '(' CADENA ')' ';'",
"sentencia_pout : POUT '(' expresion ')' ';'",
"sentencia_pout : POUT '(' ')' ';'",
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
"expresion : expresion '+' error",
"expresion : expresion '-' error",
"expresion : expresion '*' error",
"expresion : expresion '/' error",
"expresion : expresion expresion",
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
"asignacion_en_expresion : ID ASIG '(' expresion ')'",
};

//#line 645 "gramaticacorr.y"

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
//#line 694 "Parser.java"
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
//#line 86 "gramaticacorr.y"
{
                imprimirEstructura("Programa: " + val_peek(3).sval, AnalizadorLexico.lineaActual);
            }
break;
case 2:
//#line 90 "gramaticacorr.y"
{
                yyerror("Error: Falta nombre del programa");
                yyerrok();
            }
break;
case 4:
//#line 98 "gramaticacorr.y"
{
                yyerror("Error: Falta de delimitador en sentencias ejecutables, BEGIN.");
                yyerrok();
            }
break;
case 5:
//#line 103 "gramaticacorr.y"
{
                yyerror("Error: Falta de delimitador en sentencias ejecutables, END.");
                yyerrok();
            }
break;
case 6:
//#line 110 "gramaticacorr.y"
{
                yyerror("Error: Falta de ';' al final de las sentencias");
                yyerrok();
            }
break;
case 14:
//#line 128 "gramaticacorr.y"
{
                            imprimirEstructura("Recuperación de error en sentencia declarativa", AnalizadorLexico.lineaActual);
                            yyerrok();
                        }
break;
case 15:
//#line 137 "gramaticacorr.y"
{
                imprimirEstructura("Declaración de variables", AnalizadorLexico.lineaActual);
            }
break;
case 21:
//#line 150 "gramaticacorr.y"
{
                yyerror("Error: Falta de ',' en declaracion de variables");
                yyerrok();
            }
break;
case 22:
//#line 159 "gramaticacorr.y"
{
                imprimirEstructura("Declaración de función: " + val_peek(8).sval, AnalizadorLexico.lineaActual);
            }
break;
case 23:
//#line 163 "gramaticacorr.y"
{
                yyerror("Error: Falta de nombre en funcion");
                yyerrok();
            }
break;
case 29:
//#line 186 "gramaticacorr.y"
{
                yyerror("Error: Falta de nombre en declaracion de funcion");
                yyerrok();
            }
break;
case 30:
//#line 191 "gramaticacorr.y"
{
                yyerror("Error: Falta de tipo en declaracion de funcion");
                yyerrok();
            }
break;
case 31:
//#line 200 "gramaticacorr.y"
{
                imprimirEstructura("Declaración de clase: " + val_peek(4).sval, AnalizadorLexico.lineaActual);
            }
break;
case 40:
//#line 220 "gramaticacorr.y"
{
                imprimirEstructura("Declaración de atributo de clase", AnalizadorLexico.lineaActual);
            }
break;
case 41:
//#line 226 "gramaticacorr.y"
{
                imprimirEstructura("Declaración de método de clase: " + val_peek(8).sval, AnalizadorLexico.lineaActual);
            }
break;
case 42:
//#line 232 "gramaticacorr.y"
{
                imprimirEstructura("Cláusula friend (Tema 27): " + val_peek(1).sval, AnalizadorLexico.lineaActual);
            }
break;
case 43:
//#line 238 "gramaticacorr.y"
{
                imprimirEstructura("Cláusula herencia múltiple extends (Tema 31)", AnalizadorLexico.lineaActual);
            }
break;
case 44:
//#line 242 "gramaticacorr.y"
{
                yyerror("Error: Ausencia de nombre o lista de clases después de extends.");
                yyerrok();
            }
break;
case 45:
//#line 251 "gramaticacorr.y"
{
                imprimirEstructura("Declaración typedef enumeración (Tema 23): " + val_peek(5).sval, AnalizadorLexico.lineaActual);
            }
break;
case 46:
//#line 255 "gramaticacorr.y"
{
                yyerror("Error: Ausencia de valores para la enumeracion");
                yyerrok();
            }
break;
case 51:
//#line 273 "gramaticacorr.y"
{
                         procesarConstanteNegativaDouble(val_peek(0).sval);
                     }
break;
case 52:
//#line 281 "gramaticacorr.y"
{
                                yyval = new ParserVal();
                                yyval.ival = 0;
                            }
break;
case 53:
//#line 286 "gramaticacorr.y"
{
                                yyval = new ParserVal();
                                yyval.ival = val_peek(1).ival + 1;
                            }
break;
case 62:
//#line 307 "gramaticacorr.y"
{
                            imprimirEstructura("Recuperación de error en sentencia ejecutable", AnalizadorLexico.lineaActual);
                            yyerrok();
                        }
break;
case 63:
//#line 321 "gramaticacorr.y"
{
                imprimirEstructura("Sentencia de asignación (:=)", AnalizadorLexico.lineaActual);
            }
break;
case 64:
//#line 329 "gramaticacorr.y"
{
                imprimirEstructura("Asignación a atributo de objeto (Tema 28/31)", AnalizadorLexico.lineaActual);
            }
break;
case 69:
//#line 345 "gramaticacorr.y"
{
                    imprimirEstructura("Sentencia IF", AnalizadorLexico.lineaActual);
                }
break;
case 70:
//#line 350 "gramaticacorr.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia IF.");
                    yyerrok();
                }
break;
case 71:
//#line 356 "gramaticacorr.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' o condición inválida en la sentencia IF.");
                    yyerrok();
                }
break;
case 72:
//#line 362 "gramaticacorr.y"
{
                    yyerror("Error sintáctico: Falta la palabra clave 'END_IF' al final del IF.");
                    yyerrok();
                }
break;
case 77:
//#line 379 "gramaticacorr.y"
{
                    imprimirEstructura("Sentencia WHILE-REPEAT (Tema 11)", AnalizadorLexico.lineaActual);
                }
break;
case 78:
//#line 384 "gramaticacorr.y"
{
                    yyerror("Error (Tema 11): Falta palabra clave 'REPEAT' en la sentencia WHILE.");
                    yyerrok();
                }
break;
case 79:
//#line 394 "gramaticacorr.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' en la condición de la sentencia WHILE.");
                    yyerrok();
                }
break;
case 80:
//#line 404 "gramaticacorr.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia WHILE.");
                    yyerrok();
                }
break;
case 81:
//#line 419 "gramaticacorr.y"
{
                    if (val_peek(2) != null && val_peek(2).ival == 0) {
                        yyerror("Error (Tema 11): Falta de cuerpo en la sentencia WHILE-REPEAT.");
                        yyerrok();
                    } else {
                        imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (bloque)", AnalizadorLexico.lineaActual);
                    }
                }
break;
case 82:
//#line 428 "gramaticacorr.y"
{
                    imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (sentencia única)", AnalizadorLexico.lineaActual);
                }
break;
case 83:
//#line 438 "gramaticacorr.y"
{
                    yyerror("Error (Tema 11): Falta de cuerpo en la sentencia WHILE-REPEAT.");
                    yyerrok();
                }
break;
case 84:
//#line 447 "gramaticacorr.y"
{
                    imprimirEstructura("Sentencia POUT con cadena (Tema 9)", AnalizadorLexico.lineaActual);
                }
break;
case 85:
//#line 451 "gramaticacorr.y"
{
                    imprimirEstructura("Sentencia POUT con expresión", AnalizadorLexico.lineaActual);
                }
break;
case 86:
//#line 455 "gramaticacorr.y"
{
                    yyerror("Error: Falta argumento dentro de la sentencia POUT.");
                    yyerrok();
                }
break;
case 87:
//#line 464 "gramaticacorr.y"
{
                imprimirEstructura("Sentencia RET con retorno", AnalizadorLexico.lineaActual);
            }
break;
case 88:
//#line 468 "gramaticacorr.y"
{
                imprimirEstructura("Sentencia RET sin expresión", AnalizadorLexico.lineaActual);
            }
break;
case 89:
//#line 476 "gramaticacorr.y"
{
                imprimirEstructura("Invocación a función como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 90:
//#line 484 "gramaticacorr.y"
{
                imprimirEstructura("Llamada a método como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 102:
//#line 509 "gramaticacorr.y"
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
case 103:
//#line 529 "gramaticacorr.y"
{
                yyerror("Error: Falta de operando en expresión (después de '+').");
                yyerrok();
            }
break;
case 104:
//#line 534 "gramaticacorr.y"
{
                yyerror("Error: Falta de operando en expresión (después de '-').");
                yyerrok();
            }
break;
case 105:
//#line 539 "gramaticacorr.y"
{
                yyerror("Error: Falta de operando en expresión (después de '*').");
                yyerrok();
            }
break;
case 106:
//#line 544 "gramaticacorr.y"
{
                yyerror("Error: Falta de operando en expresión (después de '/').");
                yyerrok();
            }
break;
case 107:
//#line 549 "gramaticacorr.y"
{
                yyerror("Error: Falta de operador en expresion");
                yyerrok();
            }
break;
case 109:
//#line 557 "gramaticacorr.y"
{
                yyval = new ParserVal();
                yyval.ival = ID;
                yyval.sval = val_peek(0).sval;
            }
break;
case 110:
//#line 563 "gramaticacorr.y"
{
                yyval = new ParserVal();
                yyval.ival = CTE_ULONGINT;
                yyval.sval = val_peek(0).sval;
            }
break;
case 111:
//#line 569 "gramaticacorr.y"
{
                yyval = new ParserVal();
                yyval.ival = CTE_DOUBLEF;
                yyval.sval = val_peek(0).sval;
            }
break;
case 118:
//#line 585 "gramaticacorr.y"
{
                    imprimirEstructura("Invocación con orden obligatorio de evaluación (Tema 19)", AnalizadorLexico.lineaActual);
                }
break;
case 128:
//#line 608 "gramaticacorr.y"
{
                procesarConstanteNegativaDouble(val_peek(0).sval);
            }
break;
case 130:
//#line 619 "gramaticacorr.y"
{
                imprimirEstructura("Conversión explícita todf (Tema 33)", AnalizadorLexico.lineaActual);
            }
break;
case 131:
//#line 634 "gramaticacorr.y"
{
                imprimirEstructura("Asignación de expresión en expresión con '=' (Tema 17)", AnalizadorLexico.lineaActual);
            }
break;
case 132:
//#line 638 "gramaticacorr.y"
{
                yyerror("Error: Uso del símbolo de asignación normal (':=') donde debe usarse '=' (Tema 17).");
                yyerrok();
            }
break;
//#line 1237 "Parser.java"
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
