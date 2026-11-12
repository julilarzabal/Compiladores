# Compilador - Grupo 33 

## Requisitos
Java (JDK 8 o superior). Para regenerar el parser desde `gramatica.y`: BYACC/J.

## Compilar
Primero deberemos compilar nuestro proyecto, utilizando:
    ./compilar.sh /ruta/a/byaccj      
Lo que hace esto es regenerar Parser.java, compila y crea compilador.jar
Si no sabemos donde está nuestro archivo byacc podemos encontrar su ubicacion:
    find ~ -iname "*byaccj" 2>/dev/null
La salida la copiamos donde dice /ruta/a/byaccj

/////
Como `Parser.java` y `ParserVal.java` ya están generados en el repositorio si no tenes BYACC/J alcanza con ejecutar `javac -encoding UTF-8 *.java`.

## Ejecutar
    java -jar compilador.jar casos_prueba/tp3/ok_if_while_pout.txt
    java -jar compilador.jar -v <archivo>     # además muestra tokens y estructuras sintácticas (TP 1 y 2)

La salida muestra, en este orden: la **polaca inversa** (programa principal y cada función / método, con la
dirección de cada paso y los nombres de los símbolos con su ámbito, ej. `a:main:aa`), el reporte único de
**errores y advertencias** (léxicos, sintácticos y semánticos, cada uno con su línea), la **tabla de símbolos**
y el resultado final. Código de salida: 0 sin errores, 1 con errores, 2 si falta el archivo o los argumentos.

## Casos de prueba
- `casos_prueba/*.txt`: casos de los TP 1 y 2 (los `error_*` contienen errores a propósito).
- `casos_prueba/tp3/`: casos del TP 3 (`ok_*` son válidos; `error_semantico_*` ejercitan los chequeos semánticos).

## Representación intermedia (TP 3, grupo 33: Polaca Inversa)
- Asignación `x := e` -> `e x :=`; condición `a < b` -> `a b <`; `if` -> `cond dir BF ... dir BI ...`;
  `while` -> `cond dir BF ... inicio BI`; `pout` -> `arg POUT`; `ret(e)` -> `e RET`; `todf(e)` -> `e TODF`.
- Tema 17: `a=(e)` como operando -> `e a := a`.
- Tema 19: la invocación copia cada parámetro real al formal en el orden indicado entre corchetes
  (`real formal :=` por parámetro) y luego `funcion CALL`.
- El tipado (Temas 33 a 35) en polaca se verifica en la generación de código del TP 4, como indica el enunciado.
