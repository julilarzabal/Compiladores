# Compilador - Grupo 33 (TP1 y TP2)

## Requisitos
Java (JDK 8 o superior). Para regenerar el parser desde `gramatica.y`: BYACC/J.

## Compilar
    ./compilar.sh /ruta/a/byaccj      # regenera Parser.java, compila y crea compilador.jar

(`Parser.java` y `ParserVal.java` ya están generados en el repo; sin BYACC/J alcanza con
`javac -encoding UTF-8 *.java`.)

## Ejecutar
    java -jar compilador.jar casos_prueba/programa_simple.txt

La salida muestra los tokens, las estructuras sintácticas reconocidas, el reporte global de
advertencias / errores léxicos / errores sintácticos, la tabla de símbolos y el resultado final.
Código de salida: 0 si no hubo errores, 1 si hubo errores, 2 si falta el archivo o los argumentos.

## Casos de prueba
`casos_prueba/`: los archivos `error_*.txt` contienen errores a propósito; el resto son programas válidos.
