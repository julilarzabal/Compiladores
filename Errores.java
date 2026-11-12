import java.util.ArrayList;
import java.util.List;

/**
 * Reporte único de la compilación: errores léxicos, sintácticos y semánticos (generación de código
 * intermedio) más las advertencias, todos juntos con su descripción y la línea en que se detectaron.
 */
public class Errores {
    public static final String LEXICO = "Léxico";
    public static final String SINTACTICO = "Sintáctico";
    public static final String SEMANTICO = "Semántico";
    public static final String ADVERTENCIA = "Advertencia";

    /** Si es true se muestran también los tokens y las estructuras sintácticas (salida de los TP 1 y 2). */
    public static boolean verbose = false;

    private record Entrada(int linea, String etapa, String mensaje, int orden) {}

    private static final List<Entrada> entradas = new ArrayList<>();

    public static void reiniciar() {
        entradas.clear();
    }

    public static void agregar(String etapa, int linea, String mensaje) {
        entradas.add(new Entrada(linea, etapa, mensaje, entradas.size()));
    }

    /** Reemplaza el último error de una etapa (el mensaje específico pisa al genérico del mismo error). */
    public static void reemplazarUltimo(String etapa, int linea, String mensaje) {
        for (int i = entradas.size() - 1; i >= 0; i--) {
            if (entradas.get(i).etapa().equals(etapa)) {
                entradas.set(i, new Entrada(linea, etapa, mensaje, entradas.get(i).orden()));
                return;
            }
        }
        agregar(etapa, linea, mensaje);
    }

    public static int cantidadErrores() {
        int n = 0;
        for (Entrada e : entradas) if (!e.etapa().equals(ADVERTENCIA)) n++;
        return n;
    }

    public static int cantidadErrores(String etapa) {
        int n = 0;
        for (Entrada e : entradas) if (e.etapa().equals(etapa)) n++;
        return n;
    }

    public static void imprimir() {
        System.out.println("\n==========================================");
        System.out.println("        ERRORES Y ADVERTENCIAS             ");
        System.out.println("==========================================");
        if (entradas.isEmpty()) {
            System.out.println("No se detectaron errores ni advertencias.");
            return;
        }
        // Se ordenan por línea (a igual línea, por orden de detección)
        List<Entrada> ordenadas = new ArrayList<>(entradas);
        ordenadas.sort((a, b) -> a.linea() != b.linea() ? Integer.compare(a.linea(), b.linea())
                                                        : Integer.compare(a.orden(), b.orden()));
        for (Entrada e : ordenadas) {
            System.out.println("Línea " + e.linea() + " [" + e.etapa() + "] " + e.mensaje());
        }
    }
}
