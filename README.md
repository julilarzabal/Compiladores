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
Para probar los distintos casos de prueba, ejecutando nos nuestro compilador:

    java -jar compilador.jar casos_prueba/programa_simple.txt

para probar las distintas pruebas cambiamos el nombre del archivo, en este caso cambiariamos programa_simple.txt por el nombre del archivo a ejecutar.

La salida muestra los tokens, las estructuras sintácticas reconocidas, el reporte global de
advertencias / errores léxicos / errores sintácticos, la tabla de símbolos y el resultado final.
Código de salida: 0 si no hubo errores, 1 si hubo errores, 2 si falta el archivo o los argumentos.
