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
   11,    7,    7,   13,   13,   12,   12,   14,   14,    8,
   15,   15,   16,   16,   16,   16,   17,   17,   18,   19,
   20,   21,   21,    9,    9,   22,   22,   23,   23,   23,
    4,    4,   24,   24,   24,   24,   24,   24,   24,   24,
   24,   25,   26,   35,   35,   34,   34,   28,   28,   28,
   28,   38,   38,   37,   37,   29,   29,   29,   29,   39,
   39,   39,   30,   30,   30,   31,   31,   32,   27,   36,
   42,   42,   42,   42,   42,   42,   33,   33,   33,   33,
   33,   33,   43,   43,   43,   43,   43,   43,   43,   43,
   40,   40,   41,   41,   48,   48,   49,   47,   47,   50,
   50,   50,   44,   45,   46,   46,
};
final static short yylen[] = {                            2,
    4,    3,    3,    2,    2,    0,    1,    0,    2,    1,
    1,    1,    1,    2,    3,    1,    1,    1,    1,    3,
    2,   11,   10,    0,    2,    1,    3,    2,    1,    6,
    0,    2,    2,    2,    1,    1,    0,    1,    3,   10,
    3,    3,    2,    7,    6,    1,    3,    1,    1,    2,
    0,    2,    1,    1,    1,    1,    1,    1,    1,    1,
    2,    4,    4,    1,    1,    3,    5,    8,    7,    7,
    7,    0,    2,    1,    4,    6,    5,    4,    4,    4,
    1,    1,    5,    5,    4,    5,    4,    2,    7,    3,
    1,    1,    1,    1,    1,    1,    3,    3,    3,    3,
    2,    1,    1,    1,    1,    1,    1,    1,    1,    1,
    4,    7,    0,    1,    1,    3,    1,    1,    3,    1,
    1,    2,    6,    4,    5,    5,
};
final static short yydefred[] = {                         0,
    8,    0,    0,    0,    0,   18,   51,    0,   16,   17,
    0,    0,    0,    9,   10,   11,   12,   13,    0,    0,
   14,    0,    0,    0,    7,    2,    0,    0,    0,    4,
    0,    0,    0,   52,   53,   54,   55,   56,   57,   58,
   59,   60,    0,    0,   19,    0,    0,    1,    3,   31,
    0,   61,    0,    0,    0,    0,  104,  105,    0,    0,
    0,    0,  106,    0,  107,  102,  108,  109,  110,    0,
    0,    0,    0,   65,   64,    0,   88,    0,    0,   21,
   15,    0,    0,    0,    0,    0,    0,    0,  115,    0,
    0,    0,    0,    0,  101,    0,    0,   95,   96,   93,
   94,    0,    0,    0,    0,   91,   92,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
   26,   20,    0,   38,    0,    0,   32,    0,   35,   36,
   48,   49,    0,    0,    0,   46,   62,    0,    0,    0,
    0,    0,    0,    0,    0,   51,   74,    0,    0,    0,
    0,   99,  100,    0,    0,    0,   85,    0,   87,    0,
   51,   82,    0,   81,   78,   79,   63,    0,   28,    0,
   24,   30,    0,   43,    0,    0,   33,   34,   50,   45,
    0,    0,    0,  116,    0,   67,    0,    0,    0,  124,
    0,    0,    0,    0,    0,   83,   84,   86,    0,    0,
   77,   24,   27,    0,   41,   42,    0,    0,   47,   44,
  120,  121,    0,    0,  118,    0,  126,  125,    0,    0,
   73,    0,    0,    0,    0,   76,    0,   51,   25,    0,
   39,  122,    0,  112,   89,  123,   75,   70,    0,   71,
   69,   80,   51,    0,    0,  119,   68,    0,    0,   24,
    0,   23,    0,   22,   51,    0,    0,   40,
};
final static short yydgoto[] = {                          2,
    3,   12,   26,   13,  229,   15,   16,   17,   18,   19,
   47,  120,  204,  121,   83,  127,  128,  177,  178,  129,
  130,  135,  136,   34,   35,   36,   37,   38,   39,   40,
   41,   42,   62,   63,   76,   64,  148,  193,  165,   65,
   87,  108,   66,   67,   68,   69,  214,   88,   89,  215,
};
final static short yysindex[] = {                      -228,
    0,    0,  286,  286,  -24,    0,    0, -226,    0,    0,
 -216,  -14,  179,    0,    0,    0,    0,    0, -230,  -14,
    0,  326, -209,   39,    0,    0,   27,  -21,  -39,    0,
   78,   93,  -32,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  -51,   76,    0,  -28,  -29,    0,    0,    0,
   56,    0,    1,    1, -108,  -18,    0,    0,  116,    1,
  -42,  162,    0,  117,    0,    0,    0,    0,    0,   -5,
  -27,    1,  130,    0,    0,    1,    0,  136, -210,    0,
    0,  -75, -154,  -12,   77,  309,  150,  139,    0,   -8,
  159,  171,  -45,    1,    0,  343,  165,    0,    0,    0,
    0,    1,    1,    1,    1,    0,    0,    1,  343,  198,
  190,  155,  203,  274,  118,  175,  108, -210,    6,   58,
    0,    0,  -14,    0,   24,  -54,    0, -210,    0,    0,
    0,    0,   -2,  207,  -10,    0,    0,  192,    1,    1,
   29,    1,    1,   91,  303,    0,    0,   20,  343,   16,
   16,    0,    0,  309,   20,  234,    0,  240,    0,  241,
    0,    0,  142,    0,    0,    0,    0,  121,    0, -210,
    0,    0,  243,    0,   12,   48,    0,    0,    0,    0,
    9,  247,   17,    0,  266,    0,  362,  445,    1,    0,
  351,  343,   40,   20,   43,    0,    0,    0,  368,  175,
    0,    0,    0,  291,    0,    0,  278,   25,    0,    0,
    0,    0,   61,    4,    0,  263,    0,    0,  282,  -14,
    0,  265,  -55,  271,  279,    0,  300,    0,    0, -210,
    0,    0,   17,    0,    0,    0,    0,    0,  281,    0,
    0,    0,    0,  376,  134,    0,    0,  393,  -14,    0,
  -14,    0,  315,    0,    0,  401,  284,    0,
};
final static short yyrindex[] = {                       242,
    0,    0,  -98,  -98,    0,    0,    0,    0,    0,    0,
    0,  325,    0,    0,    0,    0,    0,    0,    0,  325,
    0,   21,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,  296,    0,    8,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0, -168,    0,    0,  146,    0,  308,    0,  -38,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  151,    0,
    0,    0,  206,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,   32,    0,  296,
    0,    0,    0,   70,    0,    0,    0,   85,    0,  101,
  269,    0,    0,  125,   85,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  296,    0,
    0,    0,    0,  -33,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,   34,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0, -127,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  206,    0,
  206,    0,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
  354,  355,   41,   -7,  166,    0,    0,    0,    0,  -22,
  -89, -109, -178,  191,    0,    0,    0,    0,    0,    0,
    0,    0,  181,  344,    0,    0,    0,    0,    0,    0,
    0,    0,  363,  -11,    0,   62,  -67, -135,  -99,   -6,
 -101,    0,    0,    0,    0,    0,    0,    0,  221,  135,
};
final static int YYTABLESIZE=678;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         22,
   61,   43,   60,  240,  174,   60,   44,   72,  168,   75,
   43,   79,   60,  113,   82,   44,  166,   60,   54,  195,
    5,   54,   66,  227,   55,   72,   45,   93,    1,   81,
   23,  140,  133,  181,   21,  111,  175,  141,  185,   60,
   24,  155,   92,   46,   25,   60,    6,  233,  103,  103,
  103,  103,  103,  133,  103,   82,  119,  104,  223,   50,
   48,  213,  105,  201,    9,   10,  103,  103,   82,  103,
  206,  253,  111,  111,  111,  111,  111,   19,  111,    5,
  134,  194,  182,  231,   43,   52,  208,  219,   37,   44,
  111,  111,   19,  111,   73,  119,  234,   43,  171,   51,
  226,  170,   44,   43,   43,  176,   37,   37,   44,   44,
   66,   66,   66,   66,   66,  123,   66,   70,  104,  102,
  245,  103,   97,  105,  221,  124,  125,  126,   66,   66,
  189,   66,   71,  115,   77,  137,  141,   43,  191,    6,
    6,   97,   44,   97,   97,   97,   84,  119,   90,  104,
  102,   43,  103,  199,  105,   94,   44,  109,  163,   97,
   97,  202,   97,  172,  170,   90,  167,   51,   14,   14,
  116,   51,   51,   51,  250,  118,  162,  170,   51,   43,
   43,  122,  139,   90,   44,   44,  117,   43,   43,  117,
  138,   29,   44,   44,   29,  158,  104,  102,  142,  103,
  162,  105,   45,  104,  102,  149,  103,  119,  105,   74,
  143,  144,  239,   96,   56,   57,   58,   56,   57,   58,
  244,  106,   66,  107,   56,   57,   58,   80,   78,   56,
   57,   58,   43,  162,   72,  248,   43,   44,  156,   53,
   59,   44,   91,   59,   43,  131,  132,  256,  157,   44,
   59,   56,   57,   58,  110,   59,  179,   56,   57,   58,
  237,  159,  169,  103,  103,  180,  131,  132,   80,  103,
  103,  103,  103,  103,  211,  212,  103,   59,  103,  103,
  173,   80,  183,   59,  103,  186,  192,  111,  111,  252,
   19,  254,  196,  111,  111,  111,  111,  111,  197,  198,
  111,  205,  111,  111,  207,  210,  216,  222,  111,   98,
  224,   98,   98,   98,  160,  104,  102,  230,  103,  232,
  105,  235,  236,  238,    6,   66,   66,   98,   98,  241,
   98,   66,   66,   66,   66,   66,  113,  242,   66,  247,
   66,   66,  258,  190,  104,  102,   66,  103,  114,  105,
  104,  102,   72,  103,    4,  105,   97,   97,   20,  184,
  203,  209,   97,   97,   97,   97,   97,  246,    0,   97,
    0,   97,   97,   27,   28,    0,    0,   97,    0,    0,
   90,   90,    0,   29,    0,    0,  161,    0,   31,   32,
   90,    0,    0,   90,   33,   90,   90,   27,   28,    0,
    0,   90,  217,  104,  102,    0,  103,   29,  105,    0,
  161,    0,   31,   32,    0,   85,   86,    0,   33,  200,
    0,    0,   95,   98,   99,  100,  101,    0,    0,    0,
   27,   28,  112,  114,   27,   28,    0,    0,  117,  147,
   29,    0,    0,  161,   29,   31,   32,    0,   30,   31,
   32,   33,  147,    0,    0,   33,  145,    0,  164,  164,
    0,    6,    6,    0,  150,  151,  152,  153,    0,    0,
  154,    6,    0,    0,    6,    6,    6,    6,    6,    0,
    6,    6,    6,    0,    6,  218,  104,  102,    0,  103,
    0,  105,  147,    0,    0,    0,    0,    8,    0,    0,
    0,   86,   86,    0,  187,  188,  164,    8,    0,    0,
    8,    8,    8,    8,    8,    0,    8,    8,    8,    0,
    8,    0,    0,    0,   98,   98,    0,    0,    0,    0,
   98,   98,   98,   98,   98,  147,    0,   98,    0,   98,
   98,    5,    6,  164,    0,   98,    5,    6,    0,    0,
    0,   86,    0,    0,    7,    5,    6,    0,    8,  228,
    9,   10,    0,    8,   11,    9,   10,    0,  243,   11,
    5,    6,    8,    0,    9,   10,    0,    0,   11,    0,
    0,   27,   28,  255,    0,    0,    0,    8,    0,    9,
   10,   29,    0,   11,    0,   49,   31,   32,   27,   28,
    0,    0,   33,    0,    0,    0,   27,   28,   29,    0,
    0,  146,    0,   31,   32,    0,   29,    0,    0,   33,
  220,   31,   32,   27,   28,    0,    0,   33,    0,    0,
    0,   27,   28,   29,    0,    0,    0,  225,   31,   32,
    0,   29,    0,    0,   33,  249,   31,   32,   27,   28,
    0,    0,   33,    0,    0,    0,   27,   28,   29,    0,
    0,    0,  251,   31,   32,    0,   29,    0,    0,   33,
  257,   31,   32,    0,    0,    0,    0,   33,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          7,
   40,   13,   45,   59,   59,   45,   13,   40,  118,   61,
   22,   40,   45,   41,   44,   22,  116,   45,   40,  155,
    0,   40,   61,  202,   46,   59,  257,   46,  257,   59,
  257,   40,   45,   44,   59,   41,  126,   46,  140,   45,
  257,  109,   61,  274,   59,   45,  257,   44,   41,   42,
   43,   44,   45,   45,   47,   44,   79,   42,  194,  269,
   20,   45,   47,  163,  275,  276,   59,   60,   44,   62,
   59,  250,   41,   42,   43,   44,   45,   44,   47,   59,
   93,  149,   93,   59,   96,   59,  176,  189,  257,   96,
   59,   60,   59,   62,   33,  118,   93,  109,   41,   61,
  200,   44,  109,  115,  116,  128,  275,  276,  115,  116,
   41,   42,   43,   44,   45,  270,   47,   40,   42,   43,
  230,   45,   61,   47,  192,  280,  281,  282,   59,   60,
   40,   62,   40,   72,   59,   59,   46,  149,  146,  267,
  268,   41,  149,   43,   44,   45,   91,  170,  257,   42,
   43,  163,   45,  161,   47,   40,  163,   41,   41,   59,
   60,   41,   62,  123,   44,   41,   59,  266,    3,    4,
   41,  270,  271,  272,   41,   40,   59,   44,  277,  191,
  192,  257,   44,   59,  191,  192,   41,  199,  200,   44,
   41,   41,  199,  200,   44,   41,   42,   43,   40,   45,
   59,   47,  257,   42,   43,   41,   45,  230,   47,  261,
   40,  257,  268,  256,  257,  258,  259,  257,  258,  259,
  228,   60,  261,   62,  257,  258,  259,  257,  257,  257,
  258,  259,  244,   59,  268,  243,  248,  244,   41,  261,
  283,  248,  261,  283,  256,  258,  259,  255,   59,  256,
  283,  257,  258,  259,  260,  283,  259,  257,  258,  259,
  220,   59,  257,  256,  257,   59,  258,  259,  257,  262,
  263,  264,  265,  266,  258,  259,  269,  283,  271,  272,
  257,  257,   91,  283,  277,  257,  267,  256,  257,  249,
  257,  251,   59,  262,  263,  264,  265,  266,   59,   59,
  269,   59,  271,  272,  257,   59,   41,  268,  277,   41,
  268,   43,   44,   45,   41,   42,   43,   40,   45,  259,
   47,   59,   41,   59,    0,  256,  257,   59,   60,   59,
   62,  262,  263,  264,  265,  266,   41,   59,  269,   59,
  271,  272,   59,   41,   42,   43,  277,   45,   41,   47,
   42,   43,  268,   45,    1,   47,  256,  257,    4,  139,
  170,  181,  262,  263,  264,  265,  266,  233,   -1,  269,
   -1,  271,  272,  256,  257,   -1,   -1,  277,   -1,   -1,
  256,  257,   -1,  266,   -1,   -1,  269,   -1,  271,  272,
  266,   -1,   -1,  269,  277,  271,  272,  256,  257,   -1,
   -1,  277,   41,   42,   43,   -1,   45,  266,   47,   -1,
  269,   -1,  271,  272,   -1,   53,   54,   -1,  277,  278,
   -1,   -1,   60,  262,  263,  264,  265,   -1,   -1,   -1,
  256,  257,   70,   71,  256,  257,   -1,   -1,   76,   96,
  266,   -1,   -1,  269,  266,  271,  272,   -1,  270,  271,
  272,  277,  109,   -1,   -1,  277,   94,   -1,  115,  116,
   -1,  256,  257,   -1,  102,  103,  104,  105,   -1,   -1,
  108,  266,   -1,   -1,  269,  270,  271,  272,  273,   -1,
  275,  276,  277,   -1,  279,   41,   42,   43,   -1,   45,
   -1,   47,  149,   -1,   -1,   -1,   -1,  256,   -1,   -1,
   -1,  139,  140,   -1,  142,  143,  163,  266,   -1,   -1,
  269,  270,  271,  272,  273,   -1,  275,  276,  277,   -1,
  279,   -1,   -1,   -1,  256,  257,   -1,   -1,   -1,   -1,
  262,  263,  264,  265,  266,  192,   -1,  269,   -1,  271,
  272,  256,  257,  200,   -1,  277,  256,  257,   -1,   -1,
   -1,  189,   -1,   -1,  269,  256,  257,   -1,  273,  269,
  275,  276,   -1,  273,  279,  275,  276,   -1,  269,  279,
  256,  257,  273,   -1,  275,  276,   -1,   -1,  279,   -1,
   -1,  256,  257,  269,   -1,   -1,   -1,  273,   -1,  275,
  276,  266,   -1,  279,   -1,  270,  271,  272,  256,  257,
   -1,   -1,  277,   -1,   -1,   -1,  256,  257,  266,   -1,
   -1,  269,   -1,  271,  272,   -1,  266,   -1,   -1,  277,
  270,  271,  272,  256,  257,   -1,   -1,  277,   -1,   -1,
   -1,  256,  257,  266,   -1,   -1,   -1,  270,  271,  272,
   -1,  266,   -1,   -1,  277,  270,  271,  272,  256,  257,
   -1,   -1,  277,   -1,   -1,   -1,  256,  257,  266,   -1,
   -1,   -1,  270,  271,  272,   -1,  266,   -1,   -1,  277,
  270,  271,  272,   -1,   -1,   -1,   -1,  277,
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

//#line 657 "gramaticacorr.y"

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
//#line 636 "Parser.java"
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
//#line 117 "gramaticacorr.y"
{
                yyerror("Error: Falta de delimitador en sentencias ejecutables, BEGIN.");
            }
break;
case 5:
//#line 121 "gramaticacorr.y"
{
                yyerror("Error: Falta de delimitador en sentencias ejecutables, END.");
            }
break;
case 6:
//#line 135 "gramaticacorr.y"
{
                yyerror("Error: Falta de ';' al final de las sentencias");
            }
break;
case 14:
//#line 152 "gramaticacorr.y"
{
                            /* Esta recuperación genérica también es la que
                               termina reportando (con mensaje genérico de
                               yyerror, ya emitido por el motor de errores
                               de yacc/byacc al entrar en modo error) los
                               casos de "falta de operando" y "falta de
                               operador" dentro de una expresión, ya que la
                               gramática de "expresion" ya no intenta
                               distinguirlos puntualmente (ver Causa #1 en
                               la sección de expresiones). */
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia declarativa", AnalizadorLexico.lineaActual);
                        }
break;
case 15:
//#line 170 "gramaticacorr.y"
{
                imprimirEstructura("Declaración de variables", AnalizadorLexico.lineaActual);
            }
break;
case 21:
//#line 183 "gramaticacorr.y"
{
                yyerror("Error: Falta de ',' en declaracion de variables");
            }
break;
case 22:
//#line 191 "gramaticacorr.y"
{
                imprimirEstructura("Declaración de función: " + val_peek(8).sval, AnalizadorLexico.lineaActual);
            }
break;
case 23:
//#line 195 "gramaticacorr.y"
{
                yyerror("Error: Falta de nombre en funcion");
            }
break;
case 29:
//#line 220 "gramaticacorr.y"
{
                yyerror("Error: Parámetro formal incompleto (falta el nombre; o, si el identificador anterior se pretendía usar como nombre, falta el tipo).");
            }
break;
case 30:
//#line 228 "gramaticacorr.y"
{
                imprimirEstructura("Declaración de clase: " + val_peek(4).sval, AnalizadorLexico.lineaActual);
            }
break;
case 39:
//#line 248 "gramaticacorr.y"
{
                imprimirEstructura("Declaración de atributo de clase", AnalizadorLexico.lineaActual);
            }
break;
case 40:
//#line 254 "gramaticacorr.y"
{
                imprimirEstructura("Declaración de método de clase: " + val_peek(8).sval, AnalizadorLexico.lineaActual);
            }
break;
case 41:
//#line 260 "gramaticacorr.y"
{
                imprimirEstructura("Cláusula friend (Tema 27): " + val_peek(1).sval, AnalizadorLexico.lineaActual);
            }
break;
case 42:
//#line 266 "gramaticacorr.y"
{
                imprimirEstructura("Cláusula herencia múltiple extends (Tema 31)", AnalizadorLexico.lineaActual);
            }
break;
case 43:
//#line 270 "gramaticacorr.y"
{
                yyerror("Error: Ausencia de nombre o lista de clases después de extends.");
            }
break;
case 44:
//#line 278 "gramaticacorr.y"
{
                imprimirEstructura("Declaración typedef enumeración (Tema 23): " + val_peek(5).sval, AnalizadorLexico.lineaActual);
            }
break;
case 45:
//#line 282 "gramaticacorr.y"
{
                yyerror("Error: Ausencia de valores para la enumeracion");
            }
break;
case 50:
//#line 299 "gramaticacorr.y"
{
                         procesarConstanteNegativaDouble(val_peek(0).sval);
                     }
break;
case 51:
//#line 307 "gramaticacorr.y"
{
                                yyval = new ParserVal();
                                yyval.ival = 0;
                            }
break;
case 52:
//#line 312 "gramaticacorr.y"
{
                                yyval = new ParserVal();
                                yyval.ival = val_peek(1).ival + 1;
                            }
break;
case 61:
//#line 333 "gramaticacorr.y"
{
                            /* Ídem nota en sentencia_declarativa: aquí cae,
                               entre otros casos, "falta de operando/
                               operador" dentro de asignaciones, pout, ret,
                               etc. con mensaje genérico. */
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia ejecutable", AnalizadorLexico.lineaActual);
                        }
break;
case 62:
//#line 351 "gramaticacorr.y"
{
                imprimirEstructura("Sentencia de asignación (:=)", AnalizadorLexico.lineaActual);
            }
break;
case 63:
//#line 359 "gramaticacorr.y"
{
                imprimirEstructura("Asignación a atributo de objeto (Tema 28/31)", AnalizadorLexico.lineaActual);
            }
break;
case 68:
//#line 375 "gramaticacorr.y"
{
                    imprimirEstructura("Sentencia IF", AnalizadorLexico.lineaActual);
                }
break;
case 69:
//#line 380 "gramaticacorr.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia IF.");
                    yyerrok();
                }
break;
case 70:
//#line 386 "gramaticacorr.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' o condición inválida en la sentencia IF.");
                    yyerrok();
                }
break;
case 71:
//#line 392 "gramaticacorr.y"
{
                    yyerror("Error sintáctico: Falta la palabra clave 'END_IF' al final del IF.");
                    yyerrok();
                }
break;
case 76:
//#line 409 "gramaticacorr.y"
{
                    imprimirEstructura("Sentencia WHILE-REPEAT (Tema 11)", AnalizadorLexico.lineaActual);
                }
break;
case 77:
//#line 414 "gramaticacorr.y"
{
                    yyerror("Error (Tema 11): Falta palabra clave 'REPEAT' en la sentencia WHILE.");
                }
break;
case 78:
//#line 423 "gramaticacorr.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' en la condición de la sentencia WHILE.");
                }
break;
case 79:
//#line 432 "gramaticacorr.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia WHILE.");
                }
break;
case 80:
//#line 446 "gramaticacorr.y"
{
                    if (val_peek(2) != null && val_peek(2).ival == 0) {
                        yyerror("Error (Tema 11): Falta de cuerpo en la sentencia WHILE-REPEAT.");
                    } else {
                        imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (bloque)", AnalizadorLexico.lineaActual);
                    }
                }
break;
case 81:
//#line 454 "gramaticacorr.y"
{
                    imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (sentencia única)", AnalizadorLexico.lineaActual);
                }
break;
case 82:
//#line 464 "gramaticacorr.y"
{
                    yyerror("Error (Tema 11): Falta de cuerpo en la sentencia WHILE-REPEAT.");
                }
break;
case 83:
//#line 472 "gramaticacorr.y"
{
                    imprimirEstructura("Sentencia POUT con cadena (Tema 9)", AnalizadorLexico.lineaActual);
                }
break;
case 84:
//#line 476 "gramaticacorr.y"
{
                    imprimirEstructura("Sentencia POUT con expresión", AnalizadorLexico.lineaActual);
                }
break;
case 85:
//#line 480 "gramaticacorr.y"
{
                    yyerror("Error: Falta argumento dentro de la sentencia POUT.");
                }
break;
case 86:
//#line 488 "gramaticacorr.y"
{
                imprimirEstructura("Sentencia RET con retorno", AnalizadorLexico.lineaActual);
            }
break;
case 87:
//#line 492 "gramaticacorr.y"
{
                imprimirEstructura("Sentencia RET sin expresión", AnalizadorLexico.lineaActual);
            }
break;
case 88:
//#line 500 "gramaticacorr.y"
{
                imprimirEstructura("Invocación a función como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 89:
//#line 508 "gramaticacorr.y"
{
                imprimirEstructura("Llamada a método como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 101:
//#line 556 "gramaticacorr.y"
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
//#line 570 "gramaticacorr.y"
{
                yyval = new ParserVal();
                yyval.ival = ID;
                yyval.sval = val_peek(0).sval;
            }
break;
case 104:
//#line 576 "gramaticacorr.y"
{
                yyval = new ParserVal();
                yyval.ival = CTE_ULONGINT;
                yyval.sval = val_peek(0).sval;
            }
break;
case 105:
//#line 582 "gramaticacorr.y"
{
                yyval = new ParserVal();
                yyval.ival = CTE_DOUBLEF;
                yyval.sval = val_peek(0).sval;
            }
break;
case 112:
//#line 598 "gramaticacorr.y"
{
                    imprimirEstructura("Invocación con orden obligatorio de evaluación (Tema 19)", AnalizadorLexico.lineaActual);
                }
break;
case 122:
//#line 621 "gramaticacorr.y"
{
                procesarConstanteNegativaDouble(val_peek(0).sval);
            }
break;
case 124:
//#line 632 "gramaticacorr.y"
{
                imprimirEstructura("Conversión explícita todf (Tema 33)", AnalizadorLexico.lineaActual);
            }
break;
case 125:
//#line 647 "gramaticacorr.y"
{
                imprimirEstructura("Asignación de expresión en expresión con '=' (Tema 17)", AnalizadorLexico.lineaActual);
            }
break;
case 126:
//#line 651 "gramaticacorr.y"
{
                yyerror("Error: Uso del símbolo de asignación normal (':=') donde debe usarse '=' (Tema 17/18).");
            }
break;
//#line 1135 "Parser.java"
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
