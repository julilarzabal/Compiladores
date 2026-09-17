import java.util.List;
import java.util.ArrayList;
import java.io.IOException;

/*
 * // Generado con asistencia de IA (Claude, Anthropic) para que el
 * // consumidor de tokens compile e integre con los cambios de
 * // AnalizadorLexico y AccionSemantica.
 */

public class Main {
    public static void main(String[] args) throws IOException {
        if (args.length < 1) {
            System.err.println("Uso: java Main <archivo-fuente>");
            return;
        }

        AnalizadorLexico lexico = new AnalizadorLexico(args[0]); // Archivo pasado por parámetro
        List<Token> tokensDetectados = new ArrayList<>();
        StringBuilder buffer = new StringBuilder(); // Buffer para acumular caracteres del token

        Token token = lexico.getToken(buffer);

        // Consumidor de tokens: se ejecuta mientras no sea Fin de Archivo (EOF)
        while (token == null || !"EOF".equals(token.getTipo())) {
            /*
            Evaluación token == null (true): Al ocurrir un error léxico (o un
            identificador inválido), token vale null. Como la primera parte
            de la condición (token == null) es verdadera, el operador ||
            (OR) no evalúa el lado derecho y decide entrar directamente al
            while, pidiendo el próximo token. Evita que de error al intentar acceder a token.getTipo() cuando token es null.
            */
            if (token != null) {
                tokensDetectados.add(token);
                System.out.println("Token detectado: " + token);
            }

            // Solicita el siguiente token al Analizador Léxico
            token = lexico.getToken(buffer);
        }

        // Al finalizar la lectura completa del archivo, imprime el reporte final
        TablaSimbolos.imprimirTabla(); 
    }
}
