#!/bin/bash
# Genera el parser con BYACC/J, compila todo y arma compilador.jar
# Uso: ./compilar.sh [ruta/a/byaccj]
BYACCJ="${1:-byaccj}"
set -e
cd "$(dirname "$0")"
"$BYACCJ" -J gramatica.y
rm -rf out && mkdir out
javac -encoding UTF-8 -d out *.java
printf 'Main-Class: Main\n' > out/manifest.txt
jar cfm compilador.jar out/manifest.txt -C out .
rm -rf out
echo "Listo: compilador.jar"
