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
public final static short IF_SIN_END_IF=286;
public final static short YYERRCODE=256;
final static short yylhs[] = {                           -1,
    0,    0,    0,    0,   12,   12,   12,   13,   13,   11,
   11,   15,   15,   15,   15,   15,   15,   16,    1,    1,
    1,   20,   20,   20,   21,   24,   25,   17,   26,   27,
   28,   17,   29,   30,   31,   17,   23,   23,   22,   22,
   32,   32,   33,   35,   18,   34,   34,   36,   36,   36,
   36,   36,   37,   37,   38,   42,   43,   44,   39,   45,
   46,   47,   39,   40,   41,   41,   48,   48,   48,   50,
   19,   19,   49,   49,   51,   51,   51,   14,   14,   52,
   52,   52,   52,   52,   52,   52,   52,   52,   52,   53,
   54,   61,   61,    6,    6,   56,   56,   56,   56,   63,
   65,   66,   65,   64,   64,   57,   57,   57,   57,   67,
   68,   68,   58,   58,   58,   59,   59,   60,   55,   55,
   62,    2,    2,    2,    2,    2,    2,    3,    3,    3,
    3,    3,    3,    3,    4,    4,    4,    4,    4,    4,
    4,    5,    5,    5,    5,    5,    5,    5,    7,   69,
   71,   71,   70,   70,   73,   73,   74,   72,   72,   75,
   75,   75,    8,    8,    9,   10,   10,
};
final static short yylen[] = {                            2,
    4,    3,    3,    4,    3,    2,    2,    0,    1,    0,
    2,    1,    1,    1,    1,    1,    2,    3,    1,    1,
    1,    1,    3,    2,    0,    0,    0,   14,    0,    0,
    0,   13,    0,    0,    0,   13,    0,    2,    1,    3,
    2,    1,    0,    0,    8,    0,    2,    2,    2,    1,
    1,    2,    0,    1,    3,    0,    0,    0,   13,    0,
    0,    0,   12,    3,    3,    2,    1,    3,    2,    0,
    8,    6,    1,    3,    1,    1,    2,    0,    2,    1,
    1,    1,    1,    1,    1,    1,    1,    1,    2,    4,
    4,    1,    1,    3,    5,    9,    8,    8,    7,    0,
    0,    0,    3,    1,    4,    8,    7,    6,    6,    0,
    4,    1,    5,    5,    4,    5,    4,    2,    9,   11,
    3,    1,    1,    1,    1,    1,    1,    3,    3,    3,
    3,    2,    1,    1,    3,    3,    3,    3,    2,    1,
    5,    1,    1,    1,    1,    1,    1,    1,    6,    0,
    0,    3,    0,    1,    1,    3,    1,    1,    3,    1,
    1,    2,    8,   10,    4,    5,    5,
};
final static short yydefred[] = {                         0,
    0,    0,    0,    0,   78,    0,    0,    0,    0,    0,
   21,    0,    0,   19,   20,    0,    0,    0,   11,   12,
   13,   14,   15,    0,    9,    3,    0,    0,    0,    6,
    0,    0,  110,   88,    0,    0,   79,   80,   81,   82,
   83,   84,   85,   86,   87,    0,    0,   17,   43,   33,
    0,   22,    0,    0,    2,    5,   89,    0,  150,    0,
    0,  143,  144,    0,    0,    0,    0,  133,  145,  146,
  147,  148,  134,    0,    0,    0,    0,   93,   92,    0,
  118,    4,    1,    0,    0,    0,   25,    0,   24,   18,
    0,    0,    0,    0,    0,    0,    0,    0,  132,  100,
    0,  126,  127,  124,  125,    0,    0,    0,    0,  122,
  123,    0,  100,    0,    0,    0,    0,    0,    0,    0,
    0,   46,    0,    0,    0,    0,   23,   90,    0,    0,
    0,  155,  150,    0,    0,    0,    0,    0,    0,  100,
    0,    0,  130,  131,    0,    0,    0,  115,    0,  117,
    0,    0,  100,   91,    0,    0,    0,   39,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  140,
    0,  150,    0,  165,   78,  104,    0,    0,    0,  113,
  114,  116,  100,    0,    0,    0,   44,   54,    0,    0,
   47,    0,   50,   51,   41,    0,   34,   72,   75,   76,
    0,    0,   73,    0,   30,    0,  149,  156,    0,  150,
    0,  139,    0,    0,    0,    0,  167,  166,    0,    0,
    0,  102,    0,    0,    0,    0,   78,  112,  108,  109,
   52,    0,    0,   67,   66,    0,    0,    0,   48,   49,
   40,   37,   77,    0,    0,   26,   37,  160,  161,    0,
    0,  158,    0,    0,    0,    0,    0,  137,  138,    0,
  150,    0,    0,    0,    0,    0,    0,  107,    0,   45,
   64,   69,   65,    0,    0,    0,    0,    0,   74,   71,
   37,    0,  162,    0,  152,    0,    0,    0,    0,    0,
  105,  103,   98,    0,   97,  106,    0,   68,    0,    0,
   55,   78,   38,    0,   78,  159,  119,    0,  141,  163,
    0,   96,  111,    0,    0,    0,   78,    0,    0,    0,
   61,    0,   35,    0,   31,  120,  164,   37,   57,    0,
   27,    0,    0,   37,   36,    0,   32,   78,    0,   28,
    0,   78,   62,    0,    0,   58,   63,    0,   59,
};
final static short yydgoto[] = {                          3,
   17,  112,  129,  169,   68,   69,   70,   71,   72,   73,
    4,    6,   26,    7,  303,   20,   21,   22,   23,   54,
  125,  157,  278,  281,  336,   88,  247,  332,   85,  242,
  330,  158,   84,  155,  232,  191,  192,  239,  240,  193,
  194,  300,  334,  348,  275,  328,  345,  236,  202,  160,
  203,   37,   38,   39,   40,   41,   42,   43,   44,   45,
   80,   74,  139,  177,  223,  263,   77,  229,   93,  130,
  207,  251,  131,  132,  252,
};
final static short yysindex[] = {                      -194,
 -227, -208,    0,  357,    0,    5,  182, -227,  357,   13,
    0, -202, -158,    0,    0, -157, -206,    5,    0,    0,
    0,    0,    0,  285,    0,    0,   50,  -35,  -37,    0,
   78,   85,    0,    0,  -51,   57,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    5,    5,    0,    0,    0,
   68,    0, -111,  -28,    0,    0,    0,  -41,    0, -110,
  -34,    0,    0,  126,  -41,  -22,   59,    0,    0,    0,
    0,    0,    0,  132,   -9,   29,  -26,    0,    0,  -41,
    0,    0,    0,  -94,  142,  102,    0,  172,    0,    0,
  -53,  117,  -41,   31,  185,  199,  -13,  -41,    0,    0,
  227,    0,    0,    0,    0,  -41,  -41,  -41,  -41,    0,
    0,  -41,    0,  229,  181,  155,  213,  354,  -41,  235,
  339,    0, -182,  190,  245, -182,    0,    0,   43,  248,
  249,    0,    0,   41,   46,   46,   96,  415,  303,    0,
   91,   91,    0,    0,   43,  303,  241,    0,  247,    0,
  251,  267,    0,    0, -167,   79,  113,    0,  257,   -6,
 -182,  164,  216,  -41,  -41,  298,   12,   46,  434,    0,
  483,    0,  100,    0,    0,    0,   92,  303,   92,    0,
    0,    0,    0,  307,  307,  299,    0,    0,  110,  -44,
    0, -149,    0,    0,    0, -182,    0,    0,    0,    0,
  109,  -24,    0,  286,    0,   -4,    0,    0,  328,    0,
  336,    0,   46,   46,   46,   46,    0,    0,  -41,  338,
  432,    0,  115,   92,  124,  266,    0,    0,    0,    0,
    0,    5,  341,    0,    0,  -10,    0,  145,    0,    0,
    0,    0,    0,   -6,  348,    0,    0,    0,    0,  156,
   17,    0,  216,  -41,   46,  127,  127,    0,    0,  379,
    0,    5,  303,  363,  162,  364,  307,    0,  457,    0,
    0,    0,    0,  178,  392,    0,    1,  611,    0,    0,
    0,  625,    0,   -4,    0,  377,  396,  677,  216,  -41,
    0,    0,    0,  381,    0,    0,  382,    0, -182,  402,
    0,    0,    0,  636,    0,    0,    0,  216,    0,    0,
  404,    0,    0,  287, -182,  460,    0,  486,  419,  216,
    0,  308,    0,  489,    0,    0,    0,    0,    0,    5,
    0,    5,  650,    0,    0,    5,    0,    0,  661,    0,
  508,    0,    0,  511,  423,    0,    0,  424,    0,
};
final static short yyrindex[] = {                       238,
  530,  223,    0,  316,    0,  455,    0,  530,  316,  563,
    0,    0,    0,    0,    0,    0,    0,  455,    0,    0,
    0,    0,    0,  461,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  455,  455,    0,    0,    0,
    0,    0,  444,    0,    0,    0,    0,    0,    0,    0,
  108,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  235,  -18,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    8,    0,    0,    0,    0,  319,    0,
  422,    0,    0,    0,    0,    0,  147,    0,    0,    0,
  406,  428,    0,    0,   76,    0,    0,    0,    0,    0,
    0,  537,    0,    0, -145,  373,    0,    0,    0,    0,
    0,    0,  346,    0,  235,   -2,  706,    0,    0,    0,
    0,    0,    0,    0,    0,    0,  206,    0,  206,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  235,  384,
    0,    0,    0,    7,    0,    0,    0,    0,    0,    0,
    0,  600,    0,    0,    0,    0,  -27,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,  426,  235,    0,  140,  158,    0,    0,    0,
    0,   24,    0,    0,   84,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,  -19,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,  346,  235,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,  426,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  346,
    0,    0,    0,    0,    0,    0,    0,    0,    0,  600,
    0,  600,    0,    0,    0,  600,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,
};
final static short yygindex[] = {                         0,
  344,    0,  746, -118,  576,   -7,    2,    0,    0,    0,
  484,  136,  -17,   -3,  175,    0,    0,    0,    0,  263,
    0, -104, -200,    0,    0,    0,    0,    0,    0,    0,
    0,  310,    0,    0,    0,    0,    0,    0,    0,    0,
    0,    0,    0,    0,    0,    0,    0,    0,    0,    0,
  259, -102,    0,    0,    0,    0,    0,    0,    0,    0,
    0,  -12,  281, -100, -144,    0,    0, -147, -105, -132,
 -197,    0,    0,  356,  234,
};
final static int YYTABLESIZE=940;
static short yytable[];
static { yytable();}
static void yytable(){
yytable = new short[]{                         35,
   55,   24,   66,   65,   59,   59,  101,   65,   36,   79,
   60,   97,   60,  119,  235,   91,   35,  171,   65,  244,
   56,  162,   65,    8,   22,   36,   96,  165,   82,   83,
   90,  115,  209,  274,  225,   65,  176,  230,  201,   22,
  250,    5,   94,  176,   91,  179,  282,    8,  273,  212,
   52,   59,   70,  101,   49,  286,  204,   97,   95,  301,
  284,    1,    2,   25,  120,  101,  219,   53,  245,  117,
  133,   48,  211,   65,   11,  176,  134,  224,  268,  265,
  304,  228,  228,   99,  108,  106,  260,  107,  186,  109,
  168,  310,   14,   15,  256,  257,  258,  259,   50,   51,
  108,  106,  187,  107,  254,  109,  152,  237,   57,  285,
  319,   53,  188,  189,  190,   81,  121,   75,  110,  296,
  111,  287,  327,  228,   76,   14,   15,  333,   86,   53,
   53,   35,  108,  339,  121,  172,  288,  109,   35,   18,
   36,  173,   99,   46,   47,   87,   94,   36,  142,  142,
  142,  142,  142,  197,  142,  290,  196,  311,  108,  106,
  176,  107,  292,  109,  228,   98,  142,  142,  215,  142,
   35,  221,  113,  216,  122,  128,   35,   35,   19,   36,
  135,  123,  135,   19,  135,   36,   36,   94,   94,   94,
   94,   94,  124,   94,  314,  149,  108,  106,  136,  107,
  136,  109,  136,  127,  205,   94,   94,  196,   94,   78,
  322,  126,  234,   35,  270,   61,   62,   63,   35,   61,
   62,   63,   36,  269,  135,   58,   95,   36,   89,   21,
   61,   62,   63,  100,   61,   62,   63,   22,  136,  148,
   34,   64,   94,  137,  291,   64,  272,   61,   62,   63,
  114,  199,  200,  248,  249,   35,   64,   89,   95,   35,
   64,   35,  101,  101,   36,   70,   70,  140,   36,  147,
   36,  150,  101,   64,  101,  153,  101,  101,  101,    8,
    8,   10,  159,  101,  161,   61,   62,   63,  163,    8,
    8,    8,  164,    8,    8,    8,   10,  166,  316,  180,
    8,  318,  167,   62,   63,  181,  206,  183,   35,  182,
   35,   64,  335,  324,  337,  198,   35,   36,  340,   36,
  102,  103,  104,  105,   34,   36,  246,  321,   64,  196,
  196,  121,  121,   35,  341,  195,   35,  210,  344,   99,
   99,  121,   36,   34,  121,   36,  121,  121,  329,   99,
   99,  196,  121,   99,   99,   99,  220,  231,  222,  157,
   99,   34,  157,  142,  142,   34,  233,  243,  253,  142,
  142,  142,  142,  142,   78,  255,  142,  261,  142,  142,
  108,  106,  264,  107,  142,  109,  151,  151,  151,  151,
  151,  266,  151,  146,  151,  108,  106,  154,  107,  271,
  109,  276,   94,   94,  151,  151,  280,  151,   94,   94,
   94,   94,   94,   42,  283,   94,   42,   94,   94,  289,
  178,  293,  295,   94,   95,   95,   95,   95,   95,  294,
   95,  299,  184,  185,  298,  307,  308,   27,   28,  312,
  313,  315,   95,   95,  320,   95,  128,   29,  128,  128,
  128,   30,   31,   32,    8,  174,  108,  106,   33,  107,
    7,  109,  154,  226,  128,  128,  156,  128,  129,  156,
  129,  129,  129,  101,  217,  215,  213,  326,  214,   10,
  216,  347,  349,   29,  151,    9,  129,  129,   10,  129,
   34,   10,   10,   10,   10,   10,   10,   10,   10,   10,
  277,   10,  279,   10,  156,  241,   10,   10,   10,   10,
   10,   10,   10,   10,   10,   34,   10,  306,   34,  208,
    0,   27,   28,  218,  215,  213,    0,  214,    0,  216,
    0,   29,    0,    0,  227,  238,   31,   32,    0,  156,
   27,   28,   33,  267,   34,    0,    0,   34,    0,    0,
   29,    0,    0,    0,   56,   31,   32,    0,   27,   28,
    0,   33,   27,   28,    0,    0,   34,    0,   29,   34,
    0,  175,   29,   31,   32,  227,    0,   31,   32,   33,
    0,   78,    0,   33,    0,   78,   78,   78,   78,    0,
    0,    0,   78,    0,    0,  100,    0,    0,    0,    0,
    0,  151,  151,    0,    0,    0,    0,  151,  151,  151,
  151,  151,   10,   11,  151,    0,  151,  151,    0,    0,
    0,    0,  151,    0,    0,    5,    0,    0,    0,   12,
   13,   14,   15,    0,    0,   16,    0,    0,    0,   95,
   95,    0,  156,    0,    0,   95,   95,   95,   95,   95,
    0,    0,   95,    0,   95,   95,    0,    0,  156,    0,
   95,  128,  128,    0,    0,    0,    0,  128,  128,  128,
  128,  128,    0,    0,  128,    0,  128,  128,    0,    0,
    0,    0,  128,  129,  129,    0,    0,   27,   28,  129,
  129,  129,  129,  129,    0,    0,  129,   29,  129,  129,
    0,  262,   31,   32,  129,    0,    0,    0,   33,    0,
  170,  170,   27,   28,    0,   27,   28,  309,  215,  213,
    0,  214,   29,  216,    0,   29,  297,   31,   32,  323,
   31,   32,    0,   33,    0,    0,   33,    0,    0,    0,
    0,   27,   28,  170,   27,   28,  142,  142,  142,    0,
  142,   29,  142,    0,   29,  325,   31,   32,  331,   31,
   32,    0,   33,   27,   28,   33,   27,   28,    0,    0,
    0,    0,    0,   29,   67,    0,   29,  343,   31,   32,
  346,   31,   32,    0,   33,   78,   78,   33,  170,  170,
  170,  170,  100,  100,    0,   78,    0,    0,    0,   78,
   78,   78,  100,   92,    0,  100,   78,  100,  100,    0,
   99,   67,    0,  100,    0,    0,    0,    0,   16,   16,
  116,  118,   67,    0,    0,  121,    0,    0,   16,    0,
  170,   16,   16,   16,   16,   16,   16,   16,   16,   16,
    0,   16,    0,  138,    0,    0,    0,    0,    0,    0,
    0,  141,  142,  143,  144,    8,    8,  145,    0,    0,
    0,    0,    0,    0,   67,    8,   10,   11,    8,    8,
    8,    8,    8,    8,    8,    8,    8,    0,    8,  302,
   10,   11,    0,   12,   13,   14,   15,    0,    0,   16,
    0,   10,   11,  305,    0,    0,    0,   12,   13,   14,
   15,    0,    0,   16,  317,   10,   11,    0,   12,   13,
   14,   15,    0,    0,   16,    0,   10,   11,  338,    0,
    0,    0,   12,   13,   14,   15,    0,    0,   16,  342,
    0,    0,    0,   12,   13,   14,   15,    0,    0,   16,
};
}
static short yycheck[];
static { yycheck(); }
static void yycheck() {
yycheck = new short[] {                          7,
   18,    5,   40,   45,   40,   40,    0,   45,    7,   61,
   46,   46,   40,   40,   59,   44,   24,  136,   45,   44,
   40,  126,   45,    0,   44,   24,   61,  133,   46,   47,
   59,   41,  165,   44,  179,   45,  139,  185,   45,   59,
   45,  269,   61,  146,   44,  146,  247,  256,   59,  168,
  257,   40,   45,   66,  257,  253,  161,   46,   61,   59,
   44,  256,  257,   59,   77,   59,  172,  274,   93,   41,
   40,   59,   61,   45,  257,  178,   46,  178,  226,  224,
  281,  184,  185,    0,   42,   43,  219,   45,  256,   47,
   45,  289,  275,  276,  213,  214,  215,  216,  257,  257,
   42,   43,  270,   45,  210,   47,  119,  257,   59,   93,
  308,  257,  280,  281,  282,   59,   41,   40,   60,  267,
   62,  254,  320,  226,   40,  275,  276,  328,   61,  275,
  276,  139,   42,  334,   59,   40,  255,   47,  146,    4,
  139,   46,   59,    8,    9,  257,  257,  146,   41,   42,
   43,   44,   45,   41,   47,  261,   44,  290,   42,   43,
  263,   45,  263,   47,  267,   40,   59,   60,   42,   62,
  178,  175,   41,   47,  269,   59,  184,  185,    4,  178,
   41,   40,   43,    9,   45,  184,  185,   41,   42,   43,
   44,   45,   91,   47,  299,   41,   42,   43,   41,   45,
   43,   47,   45,  257,   41,   59,   60,   44,   62,  261,
  315,   40,  257,  221,  232,  257,  258,  259,  226,  257,
  258,  259,  221,  227,   40,  261,  261,  226,  257,  257,
  257,  258,  259,  256,  257,  258,  259,  257,   40,   59,
   59,  283,  261,  257,  262,  283,  257,  257,  258,  259,
  260,  258,  259,  258,  259,  263,  283,  257,  261,  267,
  283,  269,  256,  257,  263,  258,  259,   41,  267,   41,
  269,   59,  266,  283,  268,   41,  270,  271,  272,  256,
  257,   59,   93,  277,   40,  257,  258,  259,   41,  266,
  267,  268,   44,  270,  271,  272,   59,  257,  302,   59,
  277,  305,  257,  258,  259,   59,   91,   41,  316,   59,
  318,  283,  330,  317,  332,   59,  324,  316,  336,  318,
  262,  263,  264,  265,   59,  324,   41,   41,  283,   44,
   44,  256,  257,  341,  338,  257,  344,   40,  342,  256,
  257,  266,  341,   59,  269,  344,  271,  272,   41,  266,
  267,   44,  277,  270,  271,  272,  257,   59,  267,   41,
  277,   59,   44,  256,  257,   59,  257,  259,   41,  262,
  263,  264,  265,  266,   59,   40,  269,   40,  271,  272,
   42,   43,  268,   45,  277,   47,   41,   42,   43,   44,
   45,  268,   47,  113,   41,   42,   43,   59,   45,   59,
   47,  257,  256,  257,   59,   60,   59,   62,  262,  263,
  264,  265,  266,   41,  259,  269,   44,  271,  272,   41,
  140,   59,   59,  277,   41,   42,   43,   44,   45,  268,
   47,   40,  152,  153,  257,   59,   41,  256,  257,   59,
   59,   40,   59,   60,   41,   62,   41,  266,   43,   44,
   45,  270,  271,  272,    0,   41,   42,   43,  277,   45,
    0,   47,   41,  183,   59,   60,  123,   62,   41,  126,
   43,   44,   45,  268,   41,   42,   43,   59,   45,  257,
   47,   59,   59,   40,   59,    2,   59,   60,  266,   62,
   59,  269,  270,  271,  272,  273,  274,  275,  276,  277,
  238,  279,  244,  266,  161,  196,  269,  270,  271,  272,
  273,  274,  275,  276,  277,   59,  279,  284,   59,  164,
   -1,  256,  257,   41,   42,   43,   -1,   45,   -1,   47,
   -1,  266,   -1,   -1,  269,  192,  271,  272,   -1,  196,
  256,  257,  277,  278,   59,   -1,   -1,   59,   -1,   -1,
  266,   -1,   -1,   -1,  270,  271,  272,   -1,  256,  257,
   -1,  277,  256,  257,   -1,   -1,   59,   -1,  266,   59,
   -1,  269,  266,  271,  272,  269,   -1,  271,  272,  277,
   -1,  266,   -1,  277,   -1,  270,  271,  272,   59,   -1,
   -1,   -1,  277,   -1,   -1,   59,   -1,   -1,   -1,   -1,
   -1,  256,  257,   -1,   -1,   -1,   -1,  262,  263,  264,
  265,  266,  256,  257,  269,   -1,  271,  272,   -1,   -1,
   -1,   -1,  277,   -1,   -1,  269,   -1,   -1,   -1,  273,
  274,  275,  276,   -1,   -1,  279,   -1,   -1,   -1,  256,
  257,   -1,  299,   -1,   -1,  262,  263,  264,  265,  266,
   -1,   -1,  269,   -1,  271,  272,   -1,   -1,  315,   -1,
  277,  256,  257,   -1,   -1,   -1,   -1,  262,  263,  264,
  265,  266,   -1,   -1,  269,   -1,  271,  272,   -1,   -1,
   -1,   -1,  277,  256,  257,   -1,   -1,  256,  257,  262,
  263,  264,  265,  266,   -1,   -1,  269,  266,  271,  272,
   -1,  270,  271,  272,  277,   -1,   -1,   -1,  277,   -1,
  135,  136,  256,  257,   -1,  256,  257,   41,   42,   43,
   -1,   45,  266,   47,   -1,  266,  270,  271,  272,  270,
  271,  272,   -1,  277,   -1,   -1,  277,   -1,   -1,   -1,
   -1,  256,  257,  168,  256,  257,   41,   42,   43,   -1,
   45,  266,   47,   -1,  266,  270,  271,  272,  270,  271,
  272,   -1,  277,  256,  257,  277,  256,  257,   -1,   -1,
   -1,   -1,   -1,  266,   29,   -1,  266,  270,  271,  272,
  270,  271,  272,   -1,  277,  256,  257,  277,  213,  214,
  215,  216,  256,  257,   -1,  266,   -1,   -1,   -1,  270,
  271,  272,  266,   58,   -1,  269,  277,  271,  272,   -1,
   65,   66,   -1,  277,   -1,   -1,   -1,   -1,  256,  257,
   75,   76,   77,   -1,   -1,   80,   -1,   -1,  266,   -1,
  255,  269,  270,  271,  272,  273,  274,  275,  276,  277,
   -1,  279,   -1,   98,   -1,   -1,   -1,   -1,   -1,   -1,
   -1,  106,  107,  108,  109,  256,  257,  112,   -1,   -1,
   -1,   -1,   -1,   -1,  119,  266,  256,  257,  269,  270,
  271,  272,  273,  274,  275,  276,  277,   -1,  279,  269,
  256,  257,   -1,  273,  274,  275,  276,   -1,   -1,  279,
   -1,  256,  257,  269,   -1,   -1,   -1,  273,  274,  275,
  276,   -1,   -1,  279,  269,  256,  257,   -1,  273,  274,
  275,  276,   -1,   -1,  279,   -1,  256,  257,  269,   -1,
   -1,   -1,  273,  274,  275,  276,   -1,   -1,  279,  269,
   -1,   -1,   -1,  273,  274,  275,  276,   -1,   -1,  279,
};
}
final static short YYFINAL=3;
final static short YYMAXTOKEN=286;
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
"PREC_VACIO","IF_SIN_END_IF",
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
"$$3 :",
"declaracion_funcion : tipo FUNCTION ID $$1 '(' parametros_formales ')' $$2 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$3 opt_punto_coma",
"$$4 :",
"$$5 :",
"$$6 :",
"declaracion_funcion : tipo FUNCTION $$4 '(' parametros_formales ')' $$5 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$6 opt_punto_coma",
"$$7 :",
"$$8 :",
"$$9 :",
"declaracion_funcion : FUNCTION ID $$7 '(' parametros_formales ')' $$8 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$9 opt_punto_coma",
"sentencias_declarativas_locales :",
"sentencias_declarativas_locales : sentencias_declarativas_locales sentencia_declarativa",
"parametros_formales : parametro_formal",
"parametros_formales : parametros_formales ',' parametro_formal",
"parametro_formal : tipo ID",
"parametro_formal : tipo",
"$$10 :",
"$$11 :",
"declaracion_clase : CLASS ID $$10 BEGIN cuerpo_clase END $$11 opt_punto_coma",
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
"$$12 :",
"$$13 :",
"$$14 :",
"declaracion_metodo : tipo ID $$12 '(' parametros_formales ')' $$13 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$14 ';'",
"$$15 :",
"$$16 :",
"$$17 :",
"declaracion_metodo : ID $$15 '(' parametros_formales ')' $$16 sentencias_declarativas_locales BEGIN sentencias_ejecutables END $$17 ';'",
"clausula_friend : FRIEND ID ';'",
"clausula_extends : EXTENDS lista_clases ';'",
"clausula_extends : EXTENDS ';'",
"lista_clases : ID",
"lista_clases : lista_clases ',' ID",
"lista_clases : lista_clases ID",
"$$18 :",
"declaracion_typedef : TYPEDEF ID '=' '[' $$18 lista_valores_enumeracion ']' ';'",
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
"sentencia_if : IF '(' condicion ')' accion_bf bloque_ejecutable parte_else END_IF ';'",
"sentencia_if : IF condicion ')' accion_bf bloque_ejecutable parte_else END_IF ';'",
"sentencia_if : IF '(' error accion_bf bloque_ejecutable parte_else END_IF ';'",
"sentencia_if : IF '(' condicion ')' accion_bf bloque_ejecutable parte_else",
"accion_bf :",
"parte_else :",
"$$19 :",
"parte_else : ELSE $$19 bloque_ejecutable",
"bloque_ejecutable : sentencia_ejecutable",
"bloque_ejecutable : BEGIN sentencias_ejecutables END opt_punto_coma",
"sentencia_while : WHILE inicio_while '(' condicion ')' accion_bf REPEAT bloque_while",
"sentencia_while : WHILE inicio_while '(' condicion ')' accion_bf bloque_while",
"sentencia_while : WHILE inicio_while '(' condicion accion_bf bloque_while",
"sentencia_while : WHILE inicio_while condicion ')' accion_bf bloque_while",
"inicio_while :",
"bloque_while : BEGIN sentencias_ejecutables END ';'",
"bloque_while : sentencia_ejecutable",
"sentencia_pout : POUT '(' CADENA ')' ';'",
"sentencia_pout : POUT '(' expresion ')' ';'",
"sentencia_pout : POUT '(' ')' ';'",
"sentencia_ret : RET '(' expresion ')' ';'",
"sentencia_ret : RET '(' ')' ';'",
"sentencia_invocacion : invocacion_funcion ';'",
"sentencia_llamada_metodo : ID '.' ID '(' inicio_args lista_argumentos ')' opt_orden ';'",
"sentencia_llamada_metodo : ID '.' ID '.' ID '(' inicio_args lista_argumentos ')' opt_orden ';'",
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
"invocacion_funcion : ID '(' inicio_args lista_argumentos ')' opt_orden",
"inicio_args :",
"opt_orden :",
"opt_orden : '[' lista_constantes ']'",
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
"llamada_metodo_expr : ID '.' ID '(' inicio_args lista_argumentos ')' opt_orden",
"llamada_metodo_expr : ID '.' ID '.' ID '(' inicio_args lista_argumentos ')' opt_orden",
"conversion_todf : TODF '(' expresion ')'",
"asignacion_en_expresion : ID '=' '(' expresion_sin_asig ')'",
"asignacion_en_expresion : ID ASIG '(' expresion_sin_asig ')'",
};

//#line 684 "gramatica.y"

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
//#line 821 "Parser.java"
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
//#line 72 "gramatica.y"
{
                Semantica.confirmarNombrePrograma();
                assert val_peek(3).sval.equals(Semantica.getNombrePrograma())
                        : "El nombre del programa confirmado ('" + val_peek(3).sval + "') no coincide con el registrado ('"
                                + Semantica.getNombrePrograma() + "')";
                imprimirEstructura("Programa: " + val_peek(3).sval, AnalizadorLexico.lineaActual);
                nivelFuncion = 0;
            }
break;
case 2:
//#line 81 "gramatica.y"
{
                yyerror("Error: Falta nombre del programa");
                yyerrok();
            }
break;
case 3:
//#line 86 "gramatica.y"
{
                yyerror("Error: estructura del programa inválida (nombre o declaraciones). Se recupera en BEGIN.");
                yyerrok();
            }
break;
case 4:
//#line 91 "gramatica.y"
{
                yyerror("Error: declaraciones del programa inválidas. Se recupera en BEGIN.");
                yyerrok();
            }
break;
case 6:
//#line 99 "gramatica.y"
{
                yyerror("Error: Falta de delimitador en sentencias ejecutables, BEGIN.");
            }
break;
case 7:
//#line 103 "gramatica.y"
{
                yyerror("Error: Falta de delimitador en sentencias ejecutables, END.");
            }
break;
case 8:
//#line 110 "gramatica.y"
{
                yyerror("Error: Falta de ';' al final de las sentencias");
            }
break;
case 16:
//#line 127 "gramatica.y"
{
                            yyerror("Error: declaración inválida en el programa.");
                            yyerrok();
                        }
break;
case 17:
//#line 132 "gramatica.y"
{
                            yyerror("Error: declaración inválida; se recupera en ';'.");
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia declarativa", AnalizadorLexico.lineaActual);
                        }
break;
case 18:
//#line 142 "gramatica.y"
{
                imprimirEstructura("Declaración de variables", AnalizadorLexico.lineaActual);
            }
break;
case 19:
//#line 147 "gramatica.y"
{ yyval.sval = Semantica.tipoBasico("ULONGINT"); }
break;
case 20:
//#line 148 "gramatica.y"
{ yyval.sval = Semantica.tipoBasico("DOUBLEF"); }
break;
case 21:
//#line 149 "gramatica.y"
{ yyval.sval = Semantica.tipoDefinido(val_peek(0).sval); }
break;
case 22:
//#line 153 "gramatica.y"
{
                Semantica.declararVariable(val_peek(0).sval);
            }
break;
case 23:
//#line 157 "gramatica.y"
{
                Semantica.declararVariable(val_peek(0).sval);
            }
break;
case 24:
//#line 161 "gramatica.y"
{
                yyerror("Error: Falta de ',' en declaracion de variables");
                Semantica.declararVariable(val_peek(0).sval);
            }
break;
case 25:
//#line 169 "gramatica.y"
{ Semantica.abrirFuncion(val_peek(0).sval); }
break;
case 26:
//#line 169 "gramatica.y"
{ nivelFuncion++; }
break;
case 27:
//#line 169 "gramatica.y"
{ nivelFuncion--; Semantica.cerrarFuncion(); }
break;
case 28:
//#line 170 "gramatica.y"
{
                imprimirEstructura("Declaración de función: " + val_peek(11).sval, AnalizadorLexico.lineaActual);
            }
break;
case 29:
//#line 173 "gramatica.y"
{ Semantica.abrirFuncion(null); }
break;
case 30:
//#line 173 "gramatica.y"
{ nivelFuncion++; }
break;
case 31:
//#line 173 "gramatica.y"
{ nivelFuncion--; Semantica.cerrarFuncion(); }
break;
case 32:
//#line 174 "gramatica.y"
{
                yyerror("Error: Falta de nombre en funcion");
            }
break;
case 33:
//#line 177 "gramatica.y"
{ Semantica.limpiarTipo(); Semantica.abrirFuncion(val_peek(0).sval); }
break;
case 34:
//#line 177 "gramatica.y"
{ nivelFuncion++; }
break;
case 35:
//#line 177 "gramatica.y"
{ nivelFuncion--; Semantica.cerrarFuncion(); }
break;
case 36:
//#line 178 "gramatica.y"
{
                yyerror("Error: Falta el tipo de retorno en la declaración de la función " + val_peek(11).sval);
            }
break;
case 41:
//#line 193 "gramatica.y"
{
                Semantica.declararParametro(val_peek(0).sval);
            }
break;
case 42:
//#line 197 "gramatica.y"
{
                yyerror("Error: Parámetro formal incompleto (falta el nombre; o, si el identificador anterior se pretendía usar como nombre, falta el tipo).");
            }
break;
case 43:
//#line 204 "gramatica.y"
{ Semantica.abrirClase(val_peek(0).sval); }
break;
case 44:
//#line 204 "gramatica.y"
{ Semantica.cerrarClase(); }
break;
case 45:
//#line 205 "gramatica.y"
{
                imprimirEstructura("Declaración de clase: " + val_peek(6).sval, AnalizadorLexico.lineaActual);
            }
break;
case 52:
//#line 219 "gramatica.y"
{
                      yyerror("Error: declaración inválida dentro de la clase; se recupera en ';'.");
                      yyerrok();
                  }
break;
case 53:
//#line 225 "gramatica.y"
{ Semantica.setPrivado(false); }
break;
case 54:
//#line 226 "gramatica.y"
{ Semantica.setPrivado(true); }
break;
case 55:
//#line 230 "gramatica.y"
{
                imprimirEstructura("Declaración de atributo de clase", AnalizadorLexico.lineaActual);
            }
break;
case 56:
//#line 235 "gramatica.y"
{ Semantica.abrirMetodo(val_peek(0).sval); }
break;
case 57:
//#line 235 "gramatica.y"
{ nivelFuncion++; }
break;
case 58:
//#line 235 "gramatica.y"
{ nivelFuncion--; Semantica.cerrarFuncion(); }
break;
case 59:
//#line 236 "gramatica.y"
{
                imprimirEstructura("Declaración de método de clase: " + val_peek(11).sval, AnalizadorLexico.lineaActual);
            }
break;
case 60:
//#line 239 "gramatica.y"
{ Semantica.limpiarTipo(); Semantica.abrirMetodo(val_peek(0).sval); }
break;
case 61:
//#line 239 "gramatica.y"
{ nivelFuncion++; }
break;
case 62:
//#line 239 "gramatica.y"
{ nivelFuncion--; Semantica.cerrarFuncion(); }
break;
case 63:
//#line 240 "gramatica.y"
{
                yyerror("Error: Falta el tipo de retorno en la declaración del método " + val_peek(11).sval);
            }
break;
case 64:
//#line 246 "gramatica.y"
{
                Semantica.agregarAmigo(val_peek(1).sval);
                imprimirEstructura("Cláusula friend (Tema 27): " + val_peek(1).sval, AnalizadorLexico.lineaActual);
            }
break;
case 65:
//#line 253 "gramatica.y"
{
                imprimirEstructura("Cláusula herencia múltiple extends (Tema 31)", AnalizadorLexico.lineaActual);
            }
break;
case 66:
//#line 257 "gramatica.y"
{
                yyerror("Error: Ausencia de nombre o lista de clases después de extends.");
            }
break;
case 67:
//#line 263 "gramatica.y"
{
                Semantica.agregarPadre(val_peek(0).sval);
            }
break;
case 68:
//#line 267 "gramatica.y"
{
                Semantica.agregarPadre(val_peek(0).sval);
            }
break;
case 69:
//#line 271 "gramatica.y"
{
                yyerror("Error: Falta de ',' en la lista de clases de extends");
                Semantica.agregarPadre(val_peek(0).sval);
            }
break;
case 70:
//#line 279 "gramatica.y"
{ Semantica.iniciarEnum(); }
break;
case 71:
//#line 280 "gramatica.y"
{
                Semantica.declararEnumeracion(val_peek(6).sval);
                imprimirEstructura("Declaración typedef enumeración (Tema 23): " + val_peek(6).sval, AnalizadorLexico.lineaActual);
            }
break;
case 72:
//#line 285 "gramatica.y"
{
                yyerror("Error: Ausencia de valores para la enumeracion");
            }
break;
case 75:
//#line 295 "gramatica.y"
{
                         Semantica.agregarValorEnum(TablaSimbolos.buscar(val_peek(0).sval, TablaSimbolos.TOKEN_CTE));
                     }
break;
case 76:
//#line 299 "gramatica.y"
{
                         Semantica.agregarValorEnum(TablaSimbolos.buscar(val_peek(0).sval, TablaSimbolos.TOKEN_CTE));
                     }
break;
case 77:
//#line 303 "gramatica.y"
{
                         Semantica.agregarValorEnum(procesarConstanteNegativaDouble(val_peek(0).sval));
                     }
break;
case 78:
//#line 311 "gramatica.y"
{
                                yyval = new ParserVal();
                                yyval.ival = 0;
                            }
break;
case 79:
//#line 316 "gramatica.y"
{
                                yyval = new ParserVal();
                                yyval.ival = val_peek(1).ival + 1;
                            }
break;
case 88:
//#line 332 "gramatica.y"
{
                            yyerror("Error: sentencia vacía o ';' sobrante en el bloque de sentencias ejecutables.");
                        }
break;
case 89:
//#line 336 "gramatica.y"
{
                            yyerror("Error: sentencia ejecutable inválida; se recupera en ';'.");
                            yyerrok();
                            imprimirEstructura("Recuperación de error en sentencia ejecutable", AnalizadorLexico.lineaActual);
                        }
break;
case 90:
//#line 346 "gramatica.y"
{
                Semantica.asignar(Semantica.destinoAsignacion(val_peek(3).sval), val_peek(1).obj);
                imprimirEstructura("Sentencia de asignación (:=)", AnalizadorLexico.lineaActual);
            }
break;
case 91:
//#line 355 "gramatica.y"
{
                Semantica.asignar(val_peek(3).obj, val_peek(1).obj);
                imprimirEstructura("Asignación a atributo de objeto (Tema 28/31)", AnalizadorLexico.lineaActual);
            }
break;
case 94:
//#line 368 "gramatica.y"
{
                yyval.obj = Semantica.resolverAtributo(val_peek(2).sval, null, val_peek(0).sval);
            }
break;
case 95:
//#line 372 "gramatica.y"
{
                yyval.obj = Semantica.resolverAtributo(val_peek(4).sval, val_peek(2).sval, val_peek(0).sval);
            }
break;
case 96:
//#line 380 "gramatica.y"
{
                    imprimirEstructura("Sentencia IF", AnalizadorLexico.lineaActual);
                }
break;
case 97:
//#line 385 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia IF.");
                    yyerrok();
                }
break;
case 98:
//#line 391 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' o condición inválida en la sentencia IF.");
                    yyerrok();
                }
break;
case 99:
//#line 397 "gramatica.y"
{
                    yyerror("Error sintáctico: Falta la palabra clave 'END_IF' al final del IF.");
                    yyerrok();
                }
break;
case 100:
//#line 404 "gramatica.y"
{
                Semantica.generarBF();
            }
break;
case 101:
//#line 410 "gramatica.y"
{
                    Semantica.finIfSinElse();
                }
break;
case 102:
//#line 414 "gramatica.y"
{
                    Semantica.inicioElse();
                }
break;
case 103:
//#line 418 "gramatica.y"
{
                    Semantica.finElse();
                }
break;
case 106:
//#line 430 "gramatica.y"
{
                    Semantica.finWhile();
                    imprimirEstructura("Sentencia WHILE-REPEAT (Tema 11)", AnalizadorLexico.lineaActual);
                }
break;
case 107:
//#line 436 "gramatica.y"
{
                    Semantica.finWhile();
                    yyerror("Error (Tema 11): Falta palabra clave 'REPEAT' en la sentencia WHILE.");
                }
break;
case 108:
//#line 442 "gramatica.y"
{
                    Semantica.finWhile();
                    yyerror("Error sintáctico: Falta paréntesis de cierre ')' en la condición de la sentencia WHILE.");
                }
break;
case 109:
//#line 447 "gramatica.y"
{
                    Semantica.finWhile();
                    yyerror("Error sintáctico: Falta paréntesis de apertura '(' en la condición de la sentencia WHILE.");
                }
break;
case 110:
//#line 454 "gramatica.y"
{
                    Semantica.inicioWhile();
                }
break;
case 111:
//#line 460 "gramatica.y"
{
                    if (val_peek(2) != null && val_peek(2).ival == 0) {
                        yyerror("Error (Tema 11): Falta de cuerpo en la sentencia WHILE-REPEAT.");
                    } else {
                        imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (bloque)", AnalizadorLexico.lineaActual);
                    }
                }
break;
case 112:
//#line 468 "gramatica.y"
{
                    imprimirEstructura("Cuerpo de iteración WHILE-REPEAT (sentencia única)", AnalizadorLexico.lineaActual);
                }
break;
case 113:
//#line 476 "gramatica.y"
{
                    Semantica.emitirSimbolo(TablaSimbolos.buscar(val_peek(2).sval, TablaSimbolos.TOKEN_CADENA));
                    Semantica.emitirOperador("POUT");
                    imprimirEstructura("Sentencia POUT con cadena (Tema 9)", AnalizadorLexico.lineaActual);
                }
break;
case 114:
//#line 482 "gramatica.y"
{
                    Semantica.emitirOperador("POUT");
                    imprimirEstructura("Sentencia POUT con expresión", AnalizadorLexico.lineaActual);
                }
break;
case 115:
//#line 487 "gramatica.y"
{
                    yyerror("Error: Falta argumento dentro de la sentencia POUT.");
                }
break;
case 116:
//#line 495 "gramatica.y"
{
                if (nivelFuncion == 0) {
                    yyerror("Error: RET solo está permitido dentro de una función o método.");
                } else {
                    Semantica.emitirOperador("RET");
                    imprimirEstructura("Sentencia RET con retorno", AnalizadorLexico.lineaActual);
                }
            }
break;
case 117:
//#line 504 "gramatica.y"
{
                yyerror("Error: RET requiere una expresión de retorno; 'ret()' no es válido.");
            }
break;
case 118:
//#line 512 "gramatica.y"
{
                imprimirEstructura("Invocación a función como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 119:
//#line 520 "gramatica.y"
{
                Semantica.invocarMetodo(val_peek(8).sval, null, val_peek(6).sval);
                imprimirEstructura("Llamada a método como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 120:
//#line 525 "gramatica.y"
{
                Semantica.invocarMetodo(val_peek(10).sval, val_peek(8).sval, val_peek(6).sval);
                imprimirEstructura("Llamada a método con prefijo de clase como sentencia", AnalizadorLexico.lineaActual);
            }
break;
case 121:
//#line 534 "gramatica.y"
{
                Semantica.emitirOperador(val_peek(1).sval);
            }
break;
case 122:
//#line 539 "gramatica.y"
{ yyval.sval = "<"; }
break;
case 123:
//#line 540 "gramatica.y"
{ yyval.sval = ">"; }
break;
case 124:
//#line 541 "gramatica.y"
{ yyval.sval = "<="; }
break;
case 125:
//#line 542 "gramatica.y"
{ yyval.sval = ">="; }
break;
case 126:
//#line 543 "gramatica.y"
{ yyval.sval = "=="; }
break;
case 127:
//#line 544 "gramatica.y"
{ yyval.sval = "!="; }
break;
case 128:
//#line 550 "gramatica.y"
{ Semantica.emitirOperador("+"); yyval.obj = null; }
break;
case 129:
//#line 551 "gramatica.y"
{ Semantica.emitirOperador("-"); yyval.obj = null; }
break;
case 130:
//#line 552 "gramatica.y"
{ Semantica.emitirOperador("*"); yyval.obj = null; }
break;
case 131:
//#line 553 "gramatica.y"
{ Semantica.emitirOperador("/"); yyval.obj = null; }
break;
case 132:
//#line 554 "gramatica.y"
{ yyval.obj = Semantica.negar(val_peek(0).obj); }
break;
case 135:
//#line 562 "gramatica.y"
{ Semantica.emitirOperador("+"); yyval.obj = null; }
break;
case 136:
//#line 563 "gramatica.y"
{ Semantica.emitirOperador("-"); yyval.obj = null; }
break;
case 137:
//#line 564 "gramatica.y"
{ Semantica.emitirOperador("*"); yyval.obj = null; }
break;
case 138:
//#line 565 "gramatica.y"
{ Semantica.emitirOperador("/"); yyval.obj = null; }
break;
case 139:
//#line 566 "gramatica.y"
{ yyval.obj = Semantica.negar(val_peek(0).obj); }
break;
case 141:
//#line 569 "gramatica.y"
{
                yyerror("Error: no se permite el anidamiento de asignaciones dentro de una expresión.");
                yyval.obj = null;
            }
break;
case 142:
//#line 576 "gramatica.y"
{
                yyval.obj = Semantica.operandoVariable(val_peek(0).sval);
            }
break;
case 143:
//#line 580 "gramatica.y"
{
                yyval.obj = Semantica.operandoConstante(val_peek(0).sval);
            }
break;
case 144:
//#line 584 "gramatica.y"
{
                yyval.obj = Semantica.operandoConstante(val_peek(0).sval);
            }
break;
case 145:
//#line 588 "gramatica.y"
{
                yyval.obj = Semantica.operandoAtributo(val_peek(0).obj);
            }
break;
case 149:
//#line 600 "gramatica.y"
{
                yyval.obj = Semantica.invocarFuncion(val_peek(5).sval);
                imprimirEstructura("Invocación de función " + val_peek(5).sval + " (Tema 19)", AnalizadorLexico.lineaActual);
            }
break;
case 150:
//#line 607 "gramatica.y"
{
                Semantica.iniciarArgumentos();
            }
break;
case 157:
//#line 625 "gramatica.y"
{
                Semantica.finArgumento();
            }
break;
case 160:
//#line 635 "gramatica.y"
{
                Semantica.agregarOrden(TablaSimbolos.buscar(val_peek(0).sval, TablaSimbolos.TOKEN_CTE));
            }
break;
case 161:
//#line 639 "gramatica.y"
{
                Semantica.agregarOrden(TablaSimbolos.buscar(val_peek(0).sval, TablaSimbolos.TOKEN_CTE));
            }
break;
case 162:
//#line 643 "gramatica.y"
{
                Semantica.agregarOrden(procesarConstanteNegativaDouble(val_peek(0).sval));
            }
break;
case 163:
//#line 649 "gramatica.y"
{
                yyval.obj = Semantica.invocarMetodo(val_peek(7).sval, null, val_peek(5).sval);
            }
break;
case 164:
//#line 653 "gramatica.y"
{
                yyval.obj = Semantica.invocarMetodo(val_peek(9).sval, val_peek(7).sval, val_peek(5).sval);
            }
break;
case 165:
//#line 661 "gramatica.y"
{
                Semantica.emitirOperador("TODF");
                yyval.obj = null;
                imprimirEstructura("Conversión explícita todf (Tema 33)", AnalizadorLexico.lineaActual);
            }
break;
case 166:
//#line 672 "gramatica.y"
{
                yyval.obj = Semantica.asignarEnExpresion(val_peek(4).sval, val_peek(1).obj);
                imprimirEstructura("Asignación de expresión en expresión con '=' (Tema 17)", AnalizadorLexico.lineaActual);
            }
break;
case 167:
//#line 677 "gramatica.y"
{
                yyerror("Error: Uso del símbolo de asignación normal (':=') donde debe usarse '=' (Tema 17/18).");
                yyval.obj = null;
            }
break;
//#line 1667 "Parser.java"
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
