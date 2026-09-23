import java.util.List;
import java.util.ArrayList;
import java.io.IOException;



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
