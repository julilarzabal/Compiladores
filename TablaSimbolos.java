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
        tabla.put(clave(pr, TOKEN_PALABRA_RESERVADA), s);
    }

    // La clave depende del tipo de entrada, así una cadena, una constante y un identificador
    // con el mismo texto no se pisan. Ids y palabras reservadas son insensibles a mayúsculas;
    // constantes y cadenas conservan su texto exacto.
    private static String clave(String lexema, int idToken) {
        switch (idToken) {
            case TOKEN_CADENA: return "S:" + lexema;
            case TOKEN_CTE: return "C:" + lexema;
            default: return "I:" + lexema.toLowerCase();
        }
    }

    // busca un simbolo en la tabla de simbolos (identificador o palabra reservada)
    public static Simbolo buscar(String lexema) {
        return buscar(lexema, TOKEN_ID);
    }

    public static Simbolo buscar(String lexema, int idToken) {
        if (lexema == null) return null;
        return tabla.get(clave(lexema, idToken));
    }

    // si no existe el simbolo, lo agrega, si ya existe devuelve la referencia al simbolo existente
    public static Simbolo alta(String lexema, int idToken) {
        String clave = clave(lexema, idToken);
        Simbolo existente = tabla.get(clave);
        if (existente != null) {
            return existente;
        }
        Simbolo nuevo = new Simbolo(lexema, idToken);
        tabla.put(clave, nuevo);
        return nuevo;
    }

    // verifica si un lexema es una palabra reservada
    public static boolean esPalabraReservada(String lexema) {
        Simbolo s = buscar(lexema);
        return s != null && s.getIdToken() == TOKEN_PALABRA_RESERVADA;
    }

    public static java.util.Collection<Simbolo> simbolos() {
        return tabla.values();
    }

    // Los identificadores que el léxico dio de alta con su lexema "crudo" y que no fueron declarados con su
    // ámbito (name mangling) son reemplazados por las entradas con ámbito, por lo que se quitan al finalizar.
    public static void eliminarIdentificadoresSinAmbito() {
        tabla.values().removeIf(s -> s.getIdToken() == TOKEN_ID && s.getAtributo("ambito") == null);
    }

    // imprime el contenido de la tabla de simbolos (las palabras reservadas no se listan)
    public static void imprimirTabla() {
        System.out.println("\n==========================================");
        System.out.println("       CONTENIDO DE LA TABLA DE SÍMBOLOS   ");
        System.out.println("==========================================");
        java.util.List<Simbolo> lista = new java.util.ArrayList<>();
        for (Simbolo s : tabla.values()) {
            if (s.getIdToken() != TOKEN_PALABRA_RESERVADA) lista.add(s);
        }
        lista.sort(java.util.Comparator.comparing((Simbolo s) -> categoria(s))
                .thenComparing(Simbolo::getLexema));
        String actual = "";
        for (Simbolo s : lista) {
            String cat = categoria(s);
            if (!cat.equals(actual)) {
                actual = cat;
                System.out.println("\n-- " + nombreCategoria(s) + " --");
            }
            StringBuilder sb = new StringBuilder("  " + s.getLexema());
            for (java.util.Map.Entry<String, Object> e : s.getAtributos().entrySet()) {
                if (e.getKey().equals("nombre") || e.getKey().equals("ambito") && s.getIdToken() != TOKEN_ID) continue;
                sb.append(" | ").append(e.getKey()).append(": ").append(e.getValue());
            }
            System.out.println(sb);
        }
        System.out.println("==========================================\n");
    }

    private static String categoria(Simbolo s) {
        if (s.getIdToken() == TOKEN_CTE) return "2";
        if (s.getIdToken() == TOKEN_CADENA) return "3";
        return "1";
    }

    private static String nombreCategoria(Simbolo s) {
        if (s.getIdToken() == TOKEN_CTE) return "Constantes";
        if (s.getIdToken() == TOKEN_CADENA) return "Cadenas de caracteres";
        return "Identificadores (nombre:ámbito)";
    }
}
