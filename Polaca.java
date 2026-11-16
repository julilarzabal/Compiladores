import java.util.ArrayList;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

/**
 * Código intermedio en Polaca Inversa para un ámbito (el programa principal o una función/método).
 * Estructura dinámica: lista de pasos numerados desde 1. Cada paso es una referencia a la Tabla de
 * Símbolos, un operador o una dirección de salto (que puede quedar incompleta hasta conocer su destino).
 */
public class Polaca {

    public enum Clase { SIMBOLO, OPERADOR, DIRECCION }

    public static class Elemento {
        public final Clase clase;
        public final Simbolo simbolo;   // si clase == SIMBOLO
        public final String operador;   // si clase == OPERADOR
        public int direccion = -1;      // si clase == DIRECCION (-1 = todavía incompleta)

        Elemento(Clase clase, Simbolo simbolo, String operador) {
            this.clase = clase;
            this.simbolo = simbolo;
            this.operador = operador;
        }

        /** Texto con el que se visualiza el paso: se muestran nombres, no referencias a la tabla. */
        public String mostrar() {
            switch (clase) {
                case SIMBOLO:
                    if (simbolo.getIdToken() == TablaSimbolos.TOKEN_CADENA) return "{" + simbolo.getLexema() + "}"; // diferencia los strings literales
                    return simbolo.getLexema();
                case DIRECCION:
                    return direccion < 0 ? "?" : String.valueOf(direccion);
                default:
                    return operador;
            }
        }
    }

    private final String nombre;
    private final List<Elemento> pasos = new ArrayList<>();
    private final Deque<Integer> pilaPasos = new ArrayDeque<>();   // pasos incompletos / direcciones de inicio

    public Polaca(String nombre) {
        this.nombre = nombre;
    }

    public String getNombre() {
        return nombre;
    }

    public int size() {
        return pasos.size();
    }

    /** Dirección (número de paso) que tendrá el próximo elemento que se agregue. */
    public int siguiente() {
        return pasos.size() + 1;
    }

    public void agregarSimbolo(Simbolo s) {
        pasos.add(new Elemento(Clase.SIMBOLO, s, null));
    }

    public void agregarOperador(String op) {
        pasos.add(new Elemento(Clase.OPERADOR, null, op));
    }

    /** Agrega una dirección de salto ya conocida. */
    public void agregarDireccion(int destino) {
        Elemento e = new Elemento(Clase.DIRECCION, null, null);
        e.direccion = destino;
        pasos.add(e);
    }

    /** Reserva un paso en blanco para una dirección que todavía no se conoce; devuelve su número. */
    public int reservarPaso() {
        pasos.add(new Elemento(Clase.DIRECCION, null, null));
        return pasos.size();
    }

    public void completar(int paso, int destino) {
        pasos.get(paso - 1).direccion = destino;
    }

    public void apilar(int paso) {
        pilaPasos.push(paso);
    }

    /** Desapila un paso; devuelve -1 si la pila está vacía (puede pasar tras un error sintáctico). */
    public int desapilar() {
        return pilaPasos.isEmpty() ? -1 : pilaPasos.pop();
    }

    public Elemento ultimo() {
        return pasos.isEmpty() ? null : pasos.get(pasos.size() - 1);
    }

    public void reemplazarUltimoSimbolo(Simbolo s) {
        pasos.set(pasos.size() - 1, new Elemento(Clase.SIMBOLO, s, null));
    }

    /** Quita y devuelve los pasos desde la posición dada (1-based) hasta el final. */
    public List<Elemento> extraerDesde(int posicion) {
        List<Elemento> vista = pasos.subList(posicion - 1, pasos.size());
        List<Elemento> copia = new ArrayList<>(vista);
        vista.clear();
        return copia;
    }

    public void agregarTodos(List<Elemento> elementos) {
        pasos.addAll(elementos);
    }

    public String mostrar() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < pasos.size(); i++) {
            sb.append(String.format("%4d  %s%n", i + 1, pasos.get(i).mostrar()));
        }
        return sb.toString();
    }
}
