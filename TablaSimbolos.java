import java.util.HashMap;
import java.util.Map;

public class TablaSimbolos {

    // Identificadores de tokens arbitrarios (ajustar según tus constantes globales)
    public static final int TOKEN_ID = 273;
    public static final int TOKEN_CTE = 274;
    public static final int TOKEN_CADENA = 275;
    public static final int TOKEN_PALABRA_RESERVADA = 276;

    // Estructura dinámica usando HashMap
    private static Map<String, Simbolo> tabla = new HashMap<>();

    static {
        // Carga de Palabras Reservadas generales del enunciado (insensibles a mayúsculas/minúsculas)
        cargarPalabraReservada("if");
        cargarPalabraReservada("else");
        cargarPalabraReservada("end_if");
        cargarPalabraReservada("begin");
        cargarPalabraReservada("end");
        cargarPalabraReservada("pout");
        cargarPalabraReservada("ret");
        cargarPalabraReservada("class");
        cargarPalabraReservada("function");

        // Carga de Palabras Reservadas específicas de nuestro grupo (insensibles a mayúsculas/minúsculas)
        cargarPalabraReservada("ulongint"); // Tema 6
        cargarPalabraReservada("doublef");  // Tema 8
        cargarPalabraReservada("while");    // Tema 11
        cargarPalabraReservada("repeat");   // Tema 11
        cargarPalabraReservada("typedef");  // Tema 23
        cargarPalabraReservada("private");  // Tema 27
        cargarPalabraReservada("friend");   // Tema 27
        cargarPalabraReservada("extends");  // Tema 31
        cargarPalabraReservada("todf");     // Tema 33
    }

    private static void cargarPalabraReservada(String pr) {
        // Se guardan en minúsculas para facilitar búsquedas insensibles a mayúsculas/minúsculas
        Simbolo s = new Simbolo(pr.toLowerCase(), TOKEN_PALABRA_RESERVADA);
        s.setAtributo("tipo", "PALABRA_RESERVADA");
        tabla.put(pr.toLowerCase(), s);
    }

    /**
     * Busca un símbolo en la Tabla de Símbolos.
     */
    public static Simbolo buscar(String lexema) {
        if (lexema == null) return null;
        return tabla.get(lexema.toLowerCase());
    }

    /**
     * Inserta un símbolo si no existe, o retorna la referencia si ya está presente.
     */
    public static Simbolo alta(String lexema, int idToken) {
        String clave = lexema.toLowerCase();
        if (tabla.containsKey(clave)) {
            return tabla.get(clave);
        }
        Simbolo nuevo = new Simbolo(lexema, idToken);
        tabla.put(clave, nuevo);
        return nuevo;
    }

    /**
     * Verifica si un lexema corresponde a una Palabra Reservada.
     */
    public static boolean esPalabraReservada(String lexema) {
        Simbolo s = buscar(lexema);
        return s != null && s.getIdToken() == TOKEN_PALABRA_RESERVADA;
    }

    /**
     * Imprime el contenido de la Tabla de Símbolos para las salidas del TP01.
     */
    public static void imprimirTabla() {
        System.out.println("\n==========================================");
        System.out.println("       CONTENIDO DE LA TABLA DE SÍMBOLOS   ");
        System.out.println("==========================================");
        for (Map.Entry<String, Simbolo> entry : tabla.entrySet()) {
            System.out.println(entry.getValue());
        }
        System.out.println("==========================================\n");
    }
}
