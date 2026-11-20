# Compilador - Grupo 33 

## Requisitos
Java (nosotras usamos Java 21).
 Para regenerar el parser desde `gramatica.y`se necesita BYACC/J.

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

La salida muestra, en este orden: la **polaca inversa** (programa principal y cada función / método, con la
dirección de cada paso y los nombres de los símbolos con su ámbito, ej. `a:main:aa`), el reporte único de
**errores y advertencias** (léxicos, sintácticos y semánticos, cada uno con su línea), la **tabla de símbolos**
y el resultado final.

 Código de salida: 0 sin errores, 1 con errores, 2 si falta el archivo o los argumentos.


Una vez ejecutado nuestro programa, en la misma carpeta donde está el caso de prueba que ejecutamos, se van a generar 3 archivos (.wat, .wasm y .html). Para abrir este archivo .html debes hacer clic derecho en el archivo y seleccionar la opción de "Open In Integratede Browser" o con doble clic


## Casos de prueba
- `casos_prueba/*.txt`: casos de los TP 1 y 2 (los `error_*` contienen errores a propósito).
- `casos_prueba/tp3/`: casos del TP 3 (`ok_*` son válidos; `error_semantico_*` ejercitan los chequeos semánticos).
- `casos_prueba/tp4/`: TP 4. `ok_*` generan WebAssembly y se pueden ejecutar; `error_tipos_*` prueban el
  chequeo de tipos (Tema 33); `error_ejecucion_*` generan código que termina con el mensaje del control
  b, e, f o h de nuestro grupo.


