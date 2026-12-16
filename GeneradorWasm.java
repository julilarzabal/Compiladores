import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Base64;
import java.util.Comparator;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


// Generación de código WebAssembly a partir de la Polaca Inversa del TP 3

public class GeneradorWasm {

    // Resultado de la generación: texto, binario y página que lo ejecuta.
    public static class Modulo {
        public final String wat;
        public final byte[] wasm;
        public final String html;

        Modulo(String wat, byte[] wasm, String html) {
            this.wat = wat;
            this.wasm = wasm;
            this.html = html;
        }
    }

    // Tipos del lenguaje y tipos internos de operandos
    private static final String ULONG = "ULONGINT";
    private static final String DOUBLE = "DOUBLEF";
    private static final String OBJETO = "OBJETO";
    private static final String CADENA = "CADENA";
    private static final String OTRO = "OTRO";
    private static final String ERR = "ERROR";   // resultado de una operación ya informada (evita errores en cascada)

    // Tipos de valor de WebAssembly (códigos del formato binario)
    private static final int I32 = 0x7F;
    private static final int F64 = 0x7C;

    // Clases de operando
    private enum Clase { CONST_I, CONST_F, GLOBAL, TEMP, CADENA, DIR, COND, LLAMADA, NINGUNO }

    // Descriptor de un elemento de la pila de la polaca durante la traducción.
    private static class Op {
        Clase clase = Clase.NINGUNO;
        String tipo = OTRO;
        Simbolo sim;
        long valorI;
        double valorF;
        int indice;             // GLOBAL: índice del global; TEMP: índice del local
        String nombre;          // nombre en el texto (.wat)
        int puntero, largo;     // CADENA: posición y largo en la memoria lineal
        int dir;                // DIR: dirección de salto de la polaca
        String cmp;             // COND: comparador y operandos
        Op a, b;
        Simbolo objeto;         // LLAMADA a un método de un objeto concreto
    }

    // Funciones importadas del anfitrión (JavaScript). Su índice es el orden en que se declaran.
    private static final int IMP_PRINTF_ENTERO = 0;
    private static final int IMP_PRINTF_REAL = 1;
    private static final int IMP_PRINTF_CADENA = 2;
    private static final int IMP_ERROR = 3;
    private static final int CANTIDAD_IMPORTADAS = 4;

    // estado de la generación (se reinicia en cada generar)
    private static final Set<String> usados = new HashSet<>();
    private static final List<String[]> globales = new ArrayList<>();          // {nombre, tipo}
    private static final Map<Simbolo, Integer> indiceVariable = new HashMap<>();
    private static final Map<String, Integer> indiceInstancia = new HashMap<>();
    private static final Map<Simbolo, int[]> cadenas = new LinkedHashMap<>();   // {puntero, largo}
    private static final ByteArrayOutputStream memoria = new ByteArrayOutputStream();
    private static final Map<Simbolo, Integer> indiceFuncion = new HashMap<>(); // índice absoluto de la función
    private static final Map<Simbolo, String> nombreFuncion = new HashMap<>();
    private static final Deque<Op> pila = new ArrayDeque<>();
    private static int[] msgSuma, msgProducto, msgResta, msgEnum;
    private static boolean inconsistente;

    // estado de la traducción de la polaca actual
    private static Cuerpo c;
    private static List<Polaca.Elemento> pasos;
    private static Simbolo funcionActual;
    private static final Map<Integer, Integer> bucles = new HashMap<>();   // inicio de WHILE -> dirección de su BI
    private static final Deque<int[]> bucleActivo = new ArrayDeque<>();    // {inicio, fin, número}
    private static int dirPendiente;
    private static int contadorBucles;
    private static int contadorControl;

    private static void reiniciar() {
        usados.clear();
        globales.clear();
        indiceVariable.clear();
        indiceInstancia.clear();
        cadenas.clear();
        memoria.reset();
        indiceFuncion.clear();
        nombreFuncion.clear();
        pila.clear();
        bucles.clear();
        bucleActivo.clear();
        inconsistente = false;
        contadorBucles = 0;
        contadorControl = 0;
    }

// Punto de entrada

    // Devuelve el módulo WebAssembly, o null si hay errores (de cualquier etapa) o no se pudo generar.
    public static Modulo generar(List<Polaca> polacas) {
        reiniciar();
        if (polacas.isEmpty()) return null;

        msgSuma = datoTexto("Error de ejecucion: overflow en suma de enteros (ULONGINT)");
        msgProducto = datoTexto("Error de ejecucion: overflow en producto de punto flotante (DOUBLEF)");
        msgResta = datoTexto("Error de ejecucion: resultado negativo en resta de enteros sin signo (ULONGINT)");
        msgEnum = datoTexto("Error de ejecucion: valor asignado fuera de los valores de la enumeracion");

        registrarSimbolos();

        // Funciones y métodos primero, programa principal al final (su índice es el último)
        List<Polaca> definidas = new ArrayList<>();
        for (int i = 1; i < polacas.size(); i++) {
            if (polacas.get(i).getSimbolo() != null) definidas.add(polacas.get(i));
        }
        for (int i = 0; i < definidas.size(); i++) {
            Simbolo f = definidas.get(i).getSimbolo();
            indiceFuncion.put(f, CANTIDAD_IMPORTADAS + i);
            nombreFuncion.put(f, etiqueta("$p_", f.getLexema()));
        }

        List<Cuerpo> cuerpos = new ArrayList<>();
        for (Polaca p : definidas) {
            cuerpos.add(traducir(p, p.getSimbolo()));
        }
        Cuerpo principal = traducir(polacas.get(0), null);

        if (inconsistente) {
            Errores.agregar(Errores.SEMANTICO, 0, "El código intermedio es inconsistente; no se genera WebAssembly");
        }
        if (Errores.cantidadErrores() > 0) return null;

        List<Simbolo> simbolos = new ArrayList<>();
        for (Polaca p : definidas) simbolos.add(p.getSimbolo());
        String wat = armarTexto(simbolos, cuerpos, principal);
        byte[] wasm = armarBinario(simbolos, cuerpos, principal);
        return new Modulo(wat, wasm, armarHtml(wasm));
    }

    // Registro de datos (variables globales, memoria, nombres)

    private static String texto(Simbolo s, String clave) {
        Object v = s.getAtributo(clave);
        return v == null ? "" : v.toString();
    }

    private static String nombreFuente(Simbolo s) {
        String n = texto(s, "nombre");
        return n.isEmpty() ? s.getLexema() : n;
    }

    // Identificador válido y único para el texto WebAssembly, a partir de un nombre con name mangling.
    private static String etiqueta(String prefijo, String base) {
        StringBuilder sb = new StringBuilder(prefijo);
        for (char ch : base.toCharArray()) {
            sb.append((ch < 128 && Character.isLetterOrDigit(ch)) ? ch : '_');
        }
        String n = sb.toString();
        String r = n;
        int k = 1;
        while (!usados.add(r)) r = n + "_" + (k++);
        return r;
    }

    // Tipo con el que se opera un símbolo. Una enumeración opera como su tipo base.
    private static String tipoBase(Simbolo s) {
        Object ref = s.getInterno("tipoRef");
        if (ref instanceof Simbolo r) {
            String u = texto(r, "uso");
            if (u.equals("tipo enumerado")) {
                String b = texto(r, "tipo base");
                return b.isEmpty() ? ULONG : b;
            }
            if (u.equals("clase")) return OBJETO;
        }
        String t = texto(s, "tipo");
        return (t.equals(ULONG) || t.equals(DOUBLE)) ? t : OTRO;
    }

    private static boolean numerico(String t) {
        return t.equals(ULONG) || t.equals(DOUBLE);
    }

    private static int codigoTipo(String tipo) {
        return tipo.equals(ULONG) ? I32 : F64;
    }

    private static String nombreTipo(String tipo) {
        return tipo.equals(ULONG) ? "i32" : "f64";
    }

    private static int nuevoGlobal(String nombre, String tipo) {
        globales.add(new String[]{nombre, tipo});
        return globales.size() - 1;
    }
    
    // Variable, parámetro o atributo de clase: un global mutable inicializado en cero.
    private static int variable(Simbolo s) {
        Integer i = indiceVariable.get(s);
        if (i == null) {
            i = nuevoGlobal(etiqueta("$v_", s.getLexema()), tipoBase(s));
            indiceVariable.put(s, i);
        }
        return i;
    }

    // Espacio propio de un atributo para un objeto concreto (ej. ob.a): cada objeto tiene su copia.
    private static int instancia(Simbolo objeto, Simbolo miembro) {
        String clave = objeto.getLexema() + "|" + miembro.getLexema();
        Integer i = indiceInstancia.get(clave);
        if (i == null) {
            String t = tipoBase(miembro);
            if (!numerico(t)) return -1;
            i = nuevoGlobal(etiqueta("$o_", objeto.getLexema() + "_" + miembro.getLexema()), t);
            indiceInstancia.put(clave, i);
        }
        return i;
    }

    // Guarda un texto en la memoria lineal y devuelve {puntero, largo}.
    private static int[] datoTexto(String texto) {
        byte[] b = texto.getBytes(StandardCharsets.UTF_8);
        int[] r = {memoria.size(), b.length};
        memoria.write(b, 0, b.length);
        return r;
    }

    private static int[] cadena(Simbolo s) {
        return cadenas.computeIfAbsent(s, k -> datoTexto(k.getLexema()));
    }

    @SuppressWarnings("unchecked")
    private static List<Simbolo> atributosDe(Simbolo clase) {
        return new ArrayList<>(((Map<String, Simbolo>) clase.getInterno("atributos")).values());
    }

    @SuppressWarnings("unchecked")
    private static void jerarquia(Simbolo clase, Set<Simbolo> visitadas) {
        if (!visitadas.add(clase)) return;
        for (Simbolo p : (List<Simbolo>) clase.getInterno("padres")) jerarquia(p, visitadas);
    }

    // Atributos de una clase y de todas las que hereda (los objetos reservan espacio para todos).
    private static List<Simbolo> atributosJerarquia(Simbolo clase) {
        Set<Simbolo> clases = new LinkedHashSet<>();
        jerarquia(clase, clases);
        List<Simbolo> r = new ArrayList<>();
        for (Simbolo k : clases) r.addAll(atributosDe(k));
        return r;
    }

    // Da de alta, en orden estable, las variables, parámetros y atributos de la tabla de símbolos.
    private static void registrarSimbolos() {
        List<Simbolo> lista = new ArrayList<>(TablaSimbolos.simbolos());
        lista.sort(Comparator.comparing(Simbolo::getLexema));
        for (Simbolo s : lista) {
            if (s.getIdToken() != TablaSimbolos.TOKEN_ID) continue;
            String uso = texto(s, "uso");
            if (uso.equals("variable") || uso.equals("parámetro") || uso.equals("atributo")) {
                String t = tipoBase(s);
                if (numerico(t)) {
                    variable(s);
                } else if (t.equals(OBJETO)) {
                    for (Simbolo a : atributosJerarquia((Simbolo) s.getInterno("tipoRef"))) instancia(s, a);
                }
            }
        }
    }

// Emisor de instrucciones: texto y binario en paralelo

    // Cuerpo de una función: genera a la vez las líneas del .wat y los bytes del .wasm. 
    private static class Cuerpo {
        final String ambito;
        final List<String> lineas = new ArrayList<>();
        final ByteArrayOutputStream bin = new ByteArrayOutputStream();
        final List<Integer> locales = new ArrayList<>();      // tipo de cada local temporal, en orden
        final List<Simbolo> simbolosLocales = new ArrayList<>(); // entrada en la TS de cada local temporal
        final List<String> etiquetas = new ArrayList<>();     // etiquetas abiertas ("" si no tiene nombre)

        Cuerpo(String ambito) {
            this.ambito = ambito;
        }

        private void linea(String t) {
            lineas.add("    " + "  ".repeat(etiquetas.size()) + t);
        }

        void op(String texto, int... bytes) {
            linea(texto);
            for (int b : bytes) bin.write(b);
        }

        void i32Const(long v) {
            linea("i32.const " + v);
            bin.write(0x41);
            sleb(bin, (int) v);
        }

        void f64Const(double v) {
            linea("f64.const " + Double.toString(v));
            bin.write(0x44);
            long bits = Double.doubleToRawLongBits(v);
            for (int i = 0; i < 8; i++) bin.write((int) ((bits >>> (8 * i)) & 0xFF));
        }

        void indexada(String texto, String nombre, int opcode, int indice) {
            linea(texto + " " + nombre);
            bin.write(opcode);
            uleb(bin, indice);
        }

        String nombreLocal(int i) {
            return (String) simbolosLocales.get(i).getAtributo("nombre");
        }

        void localGet(int i) { indexada("local.get", nombreLocal(i), 0x20, i); }
        void localSet(int i) { indexada("local.set", nombreLocal(i), 0x21, i); }
        void localTee(int i) { indexada("local.tee", nombreLocal(i), 0x22, i); }

        void globalGet(int i) { indexada("global.get", globales.get(i)[0], 0x23, i); }
        void globalSet(int i) { indexada("global.set", globales.get(i)[0], 0x24, i); }

        void llamar(int funcion, String nombre) { indexada("call", nombre, 0x10, funcion); }

        void abrir(String palabra, int opcode, String etiqueta) {
            linea(palabra + (etiqueta.isEmpty() ? "" : " " + etiqueta));
            bin.write(opcode);
            bin.write(0x40);                 // el bloque no devuelve valores
            etiquetas.add(etiqueta);
        }

        void block(String etiqueta) { abrir("block", 0x02, etiqueta); }
        void loop(String etiqueta) { abrir("loop", 0x03, etiqueta); }

        void fin() {
            etiquetas.remove(etiquetas.size() - 1);
            linea("end");
            bin.write(0x0B);
        }

        private int profundidad(String etiqueta) {
            return etiquetas.size() - 1 - etiquetas.lastIndexOf(etiqueta);
        }

        void br(String etiqueta) {
            linea("br " + etiqueta);
            bin.write(0x0C);
            uleb(bin, profundidad(etiqueta));
        }

        void brIf(String etiqueta) {
            linea("br_if " + etiqueta);
            bin.write(0x0D);
            uleb(bin, profundidad(etiqueta));
        }

        int nuevoLocal(String tipo) {
            int indice = locales.size();
            String nombre = "$t" + (indice + 1);
            locales.add(codigoTipo(tipo));
            Simbolo s = TablaSimbolos.alta(nombre + ":" + ambito, TablaSimbolos.TOKEN_ID);
            s.setAtributo("nombre", nombre);
            s.setAtributo("uso", "variable");
            s.setAtributo("tipo", tipo);
            s.setAtributo("ambito", ambito);
            simbolosLocales.add(s);
            return indice;
        }
    }

    // Codificación binaria (LEB128 y secciones)

    private static void uleb(ByteArrayOutputStream o, long v) {
        do {
            int b = (int) (v & 0x7F);
            v >>>= 7;
            if (v != 0) b |= 0x80;
            o.write(b);
        } while (v != 0);
    }

    private static void sleb(ByteArrayOutputStream o, long v) {
        boolean mas = true;
        while (mas) {
            int b = (int) (v & 0x7F);
            v >>= 7;
            if ((v == 0 && (b & 0x40) == 0) || (v == -1 && (b & 0x40) != 0)) mas = false;
            else b |= 0x80;
            o.write(b);
        }
    }

    private static void nombreBin(ByteArrayOutputStream o, String s) {
        byte[] b = s.getBytes(StandardCharsets.UTF_8);
        uleb(o, b.length);
        o.write(b, 0, b.length);
    }

    private static void seccion(ByteArrayOutputStream modulo, int id, ByteArrayOutputStream contenido) {
        modulo.write(id);
        uleb(modulo, contenido.size());
        byte[] b = contenido.toByteArray();
        modulo.write(b, 0, b.length);
    }

// Traducción de una polaca

    private static Cuerpo traducir(Polaca p, Simbolo funcion) {
        c = new Cuerpo(p.getNombre());
        funcionActual = funcion;
        pasos = p.getPasos();
        pila.clear();
        bucles.clear();
        bucleActivo.clear();
        dirPendiente = -1;

        // Un BI precedido de una dirección anterior a él cierra un WHILE que empieza en esa dirección
        for (int a = 2; a <= pasos.size(); a++) {
            Polaca.Elemento e = pasos.get(a - 1);
            Polaca.Elemento previo = pasos.get(a - 2);
            if (e.clase == Polaca.Clase.OPERADOR && "BI".equals(e.operador)
                    && previo.clase == Polaca.Clase.DIRECCION && previo.direccion > 0 && previo.direccion < a) {
                bucles.put(previo.direccion, a);
            }
        }

        rango(1, pasos.size(), false);

        // Valor por defecto si la función termina sin ret (del tipo devuelto por la función)
        if (funcion != null && numerico(tipoBase(funcion))) {
            if (tipoBase(funcion).equals(ULONG)) c.i32Const(0);
            else c.f64Const(0.0);
        }
        return c;
    }

    private static void error(Polaca.Elemento e, String mensaje) {
        Errores.agregar(Errores.SEMANTICO, e.linea, mensaje);
    }

    private static Op pop() {
        if (pila.isEmpty()) {
            inconsistente = true;
            Op o = new Op();
            o.clase = Clase.CONST_I;
            o.tipo = ULONG;
            return o;
        }
        return pila.pop();
    }

    
    // Traduce los pasos de la polaca entre dos direcciones (inclusive). Reconoce las construcciones de control:
    // un inicio de WHILE abre block + loop, y un BF abre block(s) con br_if (o sale del loop si es la condición del WHILE).
     
    private static void rango(int desde, int hasta, boolean omitirBucleEnDesde) {
        int a = desde;
        while (a <= hasta) {
            if (!(omitirBucleEnDesde && a == desde) && bucles.containsKey(a)) {
                a = bucle(a);
                continue;
            }
            Polaca.Elemento e = pasos.get(a - 1);
            switch (e.clase) {
                case SIMBOLO -> {
                    pila.push(operando(e));
                    a++;
                }
                case DIRECCION -> {
                    dirPendiente = e.direccion;
                    a++;
                }
                case OPERADOR -> {
                    if ("BF".equals(e.operador)) {
                        a = bifurcacion(a);
                    } else {
                        operador(e);
                        a++;
                    }
                }
            }
        }
    }

    // WHILE: block $exit { loop $loop { condición; br_if $exit si falso; cuerpo; br $loop } }
    private static int bucle(int inicio) {
        int fin = bucles.get(inicio);               // dirección del BI que vuelve al inicio
        int numero = ++contadorBucles;
        String salida = "$salida" + numero;
        String vuelta = "$vuelta" + numero;
        c.block(salida);
        c.loop(vuelta);
        bucleActivo.push(new int[]{inicio, fin, numero});
        rango(inicio, fin - 2, true);               // sin la dirección y el BI finales
        bucleActivo.pop();
        c.br(vuelta);
        c.fin();
        c.fin();
        pila.clear();
        return fin + 1;
    }

    // BF: salto por falso. Según el destino es la salida de un WHILE, un IF-ELSE o un IF simple.
    private static int bifurcacion(int a) {
        int destino = dirPendiente;
        Op cond = pop();
        pila.clear();
        if (!cond.tipo.equals(ERR) && cond.clase != Clase.COND) {
            inconsistente = true;
        }

        // Condición de un WHILE: si es falsa se sale del loop
        if (!bucleActivo.isEmpty() && destino == bucleActivo.peek()[1] + 1) {
            cargarCondicion(cond);
            c.op("i32.eqz", 0x45);
            c.brIf("$salida" + bucleActivo.peek()[2]);
            return a + 1;
        }

        // IF-ELSE: el paso anterior al destino es un BI hacia adelante precedido por su dirección
        int bi = destino - 1;
        if (bi - 1 > a && pasos.get(bi - 1).clase == Polaca.Clase.OPERADOR && "BI".equals(pasos.get(bi - 1).operador)
                && pasos.get(bi - 2).clase == Polaca.Clase.DIRECCION && pasos.get(bi - 2).direccion > bi) {
            int finElse = pasos.get(bi - 2).direccion;
            int numero = ++contadorControl;
            String fin = "$finIf" + numero;
            String sino = "$elseIf" + numero;
            c.block(fin);
            c.block(sino);
            cargarCondicion(cond);
            c.op("i32.eqz", 0x45);
            c.brIf(sino);
            rango(a + 1, bi - 2, false);
            pila.clear();
            c.br(fin);
            c.fin();
            rango(destino, finElse - 1, false);
            pila.clear();
            c.fin();
            return finElse;
        }

        // IF simple: block $fin { condición; i32.eqz; br_if $fin; cuerpo }
        String fin = "$finIf" + (++contadorControl);
        c.block(fin);
        cargarCondicion(cond);
        c.op("i32.eqz", 0x45);
        c.brIf(fin);
        rango(a + 1, destino - 1, false);
        pila.clear();
        c.fin();
        return destino;
    }

// Operandos

    private static Op constanteEntera(long v) {
        Op o = new Op();
        o.clase = Clase.CONST_I;
        o.tipo = ULONG;
        o.valorI = v;
        return o;
    }

    private static Op global(Simbolo s, int indice, String tipo) {
        Op o = new Op();
        o.clase = Clase.GLOBAL;
        o.tipo = tipo;
        o.sim = s;
        o.indice = indice;
        return o;
    }

    private static Op temporal(String tipo) {
        Op o = new Op();
        o.clase = Clase.TEMP;
        o.tipo = tipo;
        o.indice = c.nuevoLocal(tipo);
        return o;
    }

    // Operando de la polaca: variable, constante, cadena o símbolo invocable.
    private static Op operando(Polaca.Elemento e) {
        Simbolo s = e.simbolo;
        Op o = new Op();
        o.sim = s;
        if (s.getIdToken() == TablaSimbolos.TOKEN_CADENA) {
            int[] d = cadena(s);
            o.clase = Clase.CADENA;
            o.tipo = CADENA;
            o.puntero = d[0];
            o.largo = d[1];
            return o;
        }
        if (s.getIdToken() == TablaSimbolos.TOKEN_CTE) {
            String t = texto(s, "tipo");
            if (t.equals(ULONG)) {
                return constanteEntera(((Number) s.getAtributo("valor")).longValue());
            }
            o.clase = Clase.CONST_F;
            o.tipo = DOUBLE;
            o.valorF = ((Number) s.getAtributo("valor")).doubleValue();
            return o;
        }
        String uso = texto(s, "uso");
        switch (uso) {
            case "variable", "parámetro", "atributo" -> {
                String t = tipoBase(s);
                if (numerico(t)) return global(s, variable(s), t);
                o.tipo = t;                      // objeto: solo puede usarse en asignaciones entre objetos
            }
            case "atributo de objeto" -> {
                String t = tipoBase(s);
                int i = instancia((Simbolo) s.getInterno("objeto"), (Simbolo) s.getInterno("miembro"));
                if (i >= 0) return global(s, i, t);
                o.tipo = t;
            }
            case "función", "método" -> o.clase = Clase.LLAMADA;
            case "método de objeto" -> {
                o.clase = Clase.LLAMADA;
                o.objeto = (Simbolo) s.getInterno("objeto");
                o.sim = (Simbolo) s.getInterno("miembro");
            }
            default -> error(e, "El símbolo '" + nombreFuente(s) + "' no puede usarse como operando en el código generado");
        }
        return o;
    }

    // Apila en WebAssembly el valor de un operando (constante, variable o temporal).
    private static void cargar(Op o) {
        switch (o.clase) {
            case CONST_I -> c.i32Const(o.valorI);
            case CONST_F -> c.f64Const(o.valorF);
            case GLOBAL -> c.globalGet(o.indice);
            case TEMP -> c.localGet(o.indice);
            default -> { }
        }
    }

// Operadores

    private static void operador(Polaca.Elemento e) {
        String op = e.operador;
        switch (op) {
            case ":=" -> asignar(e);
            case "+", "-", "*", "/" -> aritmetica(e, op);
            case "<", ">", "<=", ">=", "==", "!=" -> comparar(e, op);
            case "NEG" -> negar(e);
            case "TODF" -> todf(e);
            case "POUT" -> imprimir(e);
            case "RET" -> retorno(e);
            case "CALL" -> llamada(e);
            default -> inconsistente = true;   // BI y BF fuera de una construcción reconocida
        }
    }

    // Asignación (Temas 17 y 23) 

    private static boolean esDestino(Op d) {
        if (d.sim == null) return false;
        String u = texto(d.sim, "uso");
        return u.equals("variable") || u.equals("parámetro") || u.equals("atributo") || u.equals("atributo de objeto");
    }

    private static void asignar(Polaca.Elemento e) {
        Op d = pop();
        Op v = pop();
        if (!esDestino(d)) {
            error(e, "El lado izquierdo de la asignación no es una variable");
            return;
        }
        String nombre = nombreFuente(d.sim);
        if (v.tipo.equals(ERR)) return;
        if (d.tipo.equals(OBJETO)) {
            asignarObjetos(e, d, v, nombre);
            return;
        }
        if (!numerico(v.tipo)) {
            error(e, "Tipos incompatibles en la asignación a '" + nombre + "': el valor asignado no es numérico (" + v.tipo + ")");
            return;
        }
        if (!d.tipo.equals(v.tipo)) {
            if (d.tipo.equals(DOUBLE)) {
                error(e, "Tipos incompatibles en la asignación a '" + nombre + "': " + DOUBLE + " := " + ULONG
                        + "; se requiere la conversión explícita todf (Tema 33)");
            } else {
                error(e, "Tipos incompatibles en la asignación a '" + nombre + "': " + ULONG + " := " + DOUBLE
                        + "; no existe conversión de " + DOUBLE + " a " + ULONG);
            }
            return;
        }
        if (d.clase != Clase.GLOBAL) {
            inconsistente = true;
            return;
        }

        // Tema 23: los valores constantes se chequearon en compilación; el resto se controla al ejecutar (control h)
        Object ref = d.sim.getInterno("tipoRef");
        boolean esEnum = ref instanceof Simbolo r && texto(r, "uso").equals("tipo enumerado");
        boolean constante = v.clase == Clase.CONST_I || v.clase == Clase.CONST_F;
        if (esEnum && !constante) chequearEnumeracion(v, (Simbolo) ref);

        // Tema 17: "expr a := a" se traduce igual que una asignación común; el segundo "a" de la polaca es
        // un operando más y se vuelve a leer del global ya asignado.
        cargar(v);
        c.globalSet(d.indice);
    }

    // Control h: el valor debe ser igual a alguno de los valores de la enumeración; si no, error y fin. 
    @SuppressWarnings("unchecked")
    private static void chequearEnumeracion(Op v, Simbolo enumeracion) {
        boolean primero = true;
        for (Simbolo valor : (List<Simbolo>) enumeracion.getInterno("valores")) {
            cargar(v);
            if (v.tipo.equals(ULONG)) {
                c.i32Const(((Number) valor.getAtributo("valor")).longValue());
                c.op("i32.eq", 0x46);
            } else {
                c.f64Const(((Number) valor.getAtributo("valor")).doubleValue());
                c.op("f64.eq", 0x61);
            }
            if (!primero) c.op("i32.or", 0x72);
            primero = false;
        }
        c.op("i32.eqz", 0x45);
        errorSi(msgEnum);
    }

    // Con una condición i32 en la pila: si es verdadera informa el error de ejecución y termina.
    private static void errorSi(int[] mensaje) {
        // El valor ya está en la pila; se guarda para poder evaluarlo dentro del block.
        int cond = c.nuevoLocal(ULONG);
        c.localSet(cond);
        String fin = "$finError" + (++contadorControl);
        c.block(fin);
        c.localGet(cond);
        c.op("i32.eqz", 0x45);
        c.brIf(fin);
        c.i32Const(mensaje[0]);
        c.i32Const(mensaje[1]);
        c.llamar(IMP_ERROR, "$runtime_error");
        c.op("unreachable", 0x00);
        c.fin();
    }

    // Asignación entre objetos de la misma clase: se copian todos sus atributos.
    private static void asignarObjetos(Polaca.Elemento e, Op d, Op v, String nombre) {
        Object cd = d.sim.getInterno("tipoRef");
        Object cv = v.sim == null ? null : v.sim.getInterno("tipoRef");
        if (!v.tipo.equals(OBJETO) || cd != cv) {
            error(e, "Tipos incompatibles en la asignación a '" + nombre + "': solo se pueden asignar objetos de la misma clase");
            return;
        }
        for (Simbolo a : atributosJerarquia((Simbolo) cd)) {
            int origen = instancia(v.sim, a);
            int destino = instancia(d.sim, a);
            if (origen >= 0 && destino >= 0) {
                c.globalGet(origen);
                c.globalSet(destino);
            }
        }
    }

    // Operaciones aritméticas, con los controles b, e y f 

    // Tipo de la operación si los operandos son compatibles; si no, informa el error y devuelve null.
    private static String tipoOperacion(Polaca.Elemento e, Op a, Op b, String op) {
        if (a.tipo.equals(ERR) || b.tipo.equals(ERR)) return null;
        if (!numerico(a.tipo) || !numerico(b.tipo)) {
            error(e, "Operación '" + op + "' no válida: los operandos deben ser numéricos (" + a.tipo + " y " + b.tipo + ")");
            return null;
        }
        if (!a.tipo.equals(b.tipo)) {
            error(e, "Tipos incompatibles en la operación '" + op + "': " + a.tipo + " y " + b.tipo
                    + "; se requiere la conversión explícita todf del operando entero (Tema 33)");
            return null;
        }
        return a.tipo;
    }

    private static Op resultadoError() {
        Op r = new Op();
        r.tipo = ERR;
        return r;
    }

    private static void aritmetica(Polaca.Elemento e, String op) {
        Op b = pop();
        Op a = pop();
        String t = tipoOperacion(e, a, b, op);
        if (t == null) {
            pila.push(resultadoError());
            return;
        }
        Op r = temporal(t);
        if (t.equals(ULONG)) {
            switch (op) {
                case "+" -> {
                    cargar(a);
                    cargar(b);
                    c.op("i32.add", 0x6A);
                    c.localSet(r.indice);
                    // Control b: una suma sin signo desbordó si el resultado es menor que un sumando
                    cargar(r);
                    cargar(a);
                    c.op("i32.lt_u", 0x49);
                    errorSi(msgSuma);
                }
                case "-" -> {
                    // Control f: si el minuendo es menor que el sustraendo el resultado sería negativo
                    cargar(a);
                    cargar(b);
                    c.op("i32.lt_u", 0x49);
                    errorSi(msgResta);
                    cargar(a);
                    cargar(b);
                    c.op("i32.sub", 0x6B);
                    c.localSet(r.indice);
                }
                case "*" -> {
                    cargar(a);
                    cargar(b);
                    c.op("i32.mul", 0x6C);
                    c.localSet(r.indice);
                }
                default -> {
                    cargar(a);
                    cargar(b);
                    c.op("i32.div_u", 0x6E);
                    c.localSet(r.indice);
                }
            }
        } else {
            cargar(a);
            cargar(b);
            switch (op) {
                case "+" -> c.op("f64.add", 0xA0);
                case "-" -> c.op("f64.sub", 0xA1);
                case "*" -> c.op("f64.mul", 0xA2);
                default -> c.op("f64.div", 0xA3);
            }
            c.localSet(r.indice);
            if (op.equals("*")) {
                // Control e: el producto no puede superar el máximo representable de DOUBLEF (también cubre infinito)
                cargar(r);
                c.op("f64.abs", 0x99);
                c.f64Const(Double.MAX_VALUE);
                c.op("f64.gt", 0x64);
                errorSi(msgProducto);
            }
        }
        pila.push(r);
    }

    private static void comparar(Polaca.Elemento e, String op) {
        Op b = pop();
        Op a = pop();
        String t = tipoOperacion(e, a, b, op);
        Op cond = new Op();
        cond.clase = Clase.COND;
        cond.tipo = t == null ? ERR : "BOOL";
        cond.cmp = op;
        cond.a = a;
        cond.b = b;
        pila.push(cond);
    }

    // Apila (como i32 0/1) el resultado de una comparación.
    private static void cargarCondicion(Op cond) {
        if (cond.clase != Clase.COND || cond.tipo.equals(ERR)) return;
        cargar(cond.a);
        cargar(cond.b);
        boolean entero = cond.a.tipo.equals(ULONG);
        switch (cond.cmp) {
            case "<" -> { if (entero) c.op("i32.lt_u", 0x49); else c.op("f64.lt", 0x63); }
            case ">" -> { if (entero) c.op("i32.gt_u", 0x4B); else c.op("f64.gt", 0x64); }
            case "<=" -> { if (entero) c.op("i32.le_u", 0x4D); else c.op("f64.le", 0x65); }
            case ">=" -> { if (entero) c.op("i32.ge_u", 0x4F); else c.op("f64.ge", 0x66); }
            case "==" -> { if (entero) c.op("i32.eq", 0x46); else c.op("f64.eq", 0x61); }
            default -> { if (entero) c.op("i32.ne", 0x47); else c.op("f64.ne", 0x62); }
        }
    }

    private static void negar(Polaca.Elemento e) {
        Op a = pop();
        if (a.tipo.equals(ERR)) {
            pila.push(resultadoError());
            return;
        }
        if (!a.tipo.equals(DOUBLE)) {
            error(e, "El signo menos no es aplicable a un operando " + a.tipo + " (ULONGINT es sin signo)");
            pila.push(resultadoError());
            return;
        }
        Op r = temporal(DOUBLE);
        cargar(a);
        c.op("f64.neg", 0x9A);
        c.localSet(r.indice);
        pila.push(r);
    }

    // Tema 33: conversión explícita de entero a punto flotante (todf).
    private static void todf(Polaca.Elemento e) {
        Op a = pop();
        if (!a.tipo.equals(ULONG)) {
            if (!a.tipo.equals(ERR)) error(e, "Conversión todf no válida: el operando debe ser ULONGINT y es " + a.tipo);
            pila.push(resultadoError());
            return;
        }
        Op r = temporal(DOUBLE);
        cargar(a);
        c.op("f64.convert_i32_u", 0xB8);
        c.localSet(r.indice);
        pila.push(r);
    }

    // pout, ret e invocaciones 

    private static void imprimir(Polaca.Elemento e) {
        Op a = pop();
        switch (a.tipo) {
            case CADENA -> {
                c.i32Const(a.puntero);
                c.i32Const(a.largo);
                c.llamar(IMP_PRINTF_CADENA, "$printf_cadena");
            }
            case ULONG -> {
                cargar(a);
                c.llamar(IMP_PRINTF_ENTERO, "$printf_ulongint");
            }
            case DOUBLE -> {
                cargar(a);
                c.llamar(IMP_PRINTF_REAL, "$printf_doublef");
            }
            case ERR -> { }
            default -> error(e, "pout no puede imprimir un valor de tipo " + a.tipo);
        }
    }

    private static void retorno(Polaca.Elemento e) {
        Op a = pop();
        if (funcionActual == null) {
            error(e, "ret fuera de una función");
            return;
        }
        String tf = tipoBase(funcionActual);
        if (a.tipo.equals(ERR)) return;
        if (!numerico(a.tipo) || !a.tipo.equals(tf)) {
            error(e, "Tipos incompatibles en ret de '" + nombreFuente(funcionActual) + "': la función devuelve " + tf
                    + " y la expresión es " + a.tipo + (tf.equals(DOUBLE) && a.tipo.equals(ULONG) ? "; se requiere todf (Tema 33)" : ""));
            return;
        }
        cargar(a);
        c.op("return", 0x0F);
    }

    private static void llamada(Polaca.Elemento e) {
        Op f = pop();
        if (f.clase != Clase.LLAMADA) {
            inconsistente = true;
            return;
        }
        Simbolo s = f.sim;
        Integer indice = indiceFuncion.get(s);
        if (indice == null) {
            inconsistente = true;
            return;
        }
        String t = tipoBase(s);
        if (!numerico(t)) {
            error(e, "La función '" + nombreFuente(s) + "' devuelve un tipo que no se puede operar en el código generado");
            pila.push(resultadoError());
            return;
        }
        if (f.objeto != null) copiarAtributos(f.objeto, s, true);
        c.llamar(indice, nombreFuncion.get(s));
        Op r = temporal(t);
        c.localSet(r.indice);
        if (f.objeto != null) copiarAtributos(f.objeto, s, false);
        pila.push(r);
    }

    
    // Método invocado sobre un objeto: sus atributos viven en el espacio propio del objeto (ob.a) y el cuerpo del
    // método usa los atributos de la clase (a). Antes de la llamada se copian al método y al volver se devuelven.
    
    private static void copiarAtributos(Simbolo objeto, Simbolo metodo, boolean entrada) {
        String ambito = texto(metodo, "ambito");
        int i = ambito.lastIndexOf(':');
        if (i < 0) return;
        Simbolo clase = TablaSimbolos.buscar(ambito.substring(i + 1) + ":" + ambito.substring(0, i), TablaSimbolos.TOKEN_ID);
        if (clase == null || !texto(clase, "uso").equals("clase")) return;
        for (Simbolo a : atributosDe(clase)) {
            if (!numerico(tipoBase(a))) continue;
            int propio = instancia(objeto, a);
            int deClase = variable(a);
            if (entrada) {
                c.globalGet(propio);
                c.globalSet(deClase);
            } else {
                c.globalGet(deClase);
                c.globalSet(propio);
            }
        }
    }

// Armado del módulo: texto (.wat)

    private static String firma(Simbolo f) {
        if (f == null) return "";
        String t = tipoBase(f);
        return numerico(t) ? " (result " + nombreTipo(t) + ")" : "";
    }

    private static String armarTexto(List<Simbolo> funciones, List<Cuerpo> cuerpos, Cuerpo principal) {
        StringBuilder sb = new StringBuilder();
        sb.append(";; Codigo WebAssembly generado por el compilador (Grupo 33, TP 4)\n");
        sb.append(";; ULONGINT -> i32 (sin signo), DOUBLEF -> f64. Controles de ejecucion: b, e, f, h.\n");
        sb.append(";; El anfitrion (JavaScript) provee printf_* y runtime_error; ver el .html generado.\n");
        sb.append("(module\n");
        sb.append("  (import \"env\" \"printf_ulongint\" (func $printf_ulongint (param i32)))\n");
        sb.append("  (import \"env\" \"printf_doublef\" (func $printf_doublef (param f64)))\n");
        sb.append("  (import \"env\" \"printf_cadena\" (func $printf_cadena (param i32 i32)))\n");
        sb.append("  (import \"env\" \"runtime_error\" (func $runtime_error (param i32 i32)))\n\n");
        sb.append("  (memory (export \"memory\") ").append(paginas()).append(")\n");
        sb.append("  (data (i32.const 0) \"").append(escapar(memoria.toByteArray())).append("\")\n\n");
        for (String[] g : globales) {
            sb.append("  (global ").append(g[0]).append(" (mut ").append(nombreTipo(g[1])).append(") (")
              .append(nombreTipo(g[1])).append(".const 0))\n");
        }
        sb.append('\n');
        for (int i = 0; i < funciones.size(); i++) {
            Simbolo f = funciones.get(i);
            sb.append("  (func ").append(nombreFuncion.get(f)).append(firma(f))
              .append("    ;; ").append(f.getLexema()).append('\n');
            cuerpoTexto(sb, cuerpos.get(i));
            sb.append("  )\n\n");
        }
        sb.append("  (func $main    ;; programa principal\n");
        cuerpoTexto(sb, principal);
        sb.append("  )\n\n");
        sb.append("  (export \"main\" (func $main))\n");
        sb.append(")\n");
        return sb.toString();
    }

    private static void cuerpoTexto(StringBuilder sb, Cuerpo cuerpo) {
        for (int i = 0; i < cuerpo.locales.size(); i++) {
            sb.append("    (local ").append(cuerpo.nombreLocal(i)).append(' ')
              .append(cuerpo.locales.get(i) == I32 ? "i32" : "f64").append(")\n");
        }
        for (String l : cuerpo.lineas) sb.append(l).append('\n');
    }

    private static int paginas() {
        return Math.max(1, (memoria.size() + 65535) / 65536);
    }

    private static String escapar(byte[] datos) {
        StringBuilder sb = new StringBuilder();
        for (byte b : datos) {
            int v = b & 0xFF;
            if (v >= 32 && v < 127 && v != '"' && v != '\\') sb.append((char) v);
            else sb.append(String.format("\\%02x", v));
        }
        return sb.toString();
    }

// Armado del módulo: binario (.wasm)

    private static int tipoFuncion(List<String> tipos, String firma) {
        int i = tipos.indexOf(firma);
        if (i < 0) {
            tipos.add(firma);
            i = tipos.size() - 1;
        }
        return i;
    }

    private static void inicializador(ByteArrayOutputStream o, String tipo) {
        if (tipo.equals(ULONG)) {
            o.write(0x41);
            o.write(0x00);
        } else {
            o.write(0x44);
            for (int i = 0; i < 8; i++) o.write(0);
        }
        o.write(0x0B);
    }

    private static byte[] armarBinario(List<Simbolo> funciones, List<Cuerpo> cuerpos, Cuerpo principal) {
        // Firmas de función ("parámetros>resultados" en hexadecimal) en orden de aparición
        List<String> tipos = new ArrayList<>();
        int tEntero = tipoFuncion(tipos, "7f>");
        int tReal = tipoFuncion(tipos, "7c>");
        int tCadena = tipoFuncion(tipos, "7f7f>");
        int tVacio = tipoFuncion(tipos, ">");
        List<Integer> tipoDe = new ArrayList<>();
        for (Simbolo f : funciones) {
            String t = tipoBase(f);
            tipoDe.add(tipoFuncion(tipos, numerico(t) ? ">" + Integer.toHexString(codigoTipo(t)) : ">"));
        }
        tipoDe.add(tVacio);   // $main

        ByteArrayOutputStream modulo = new ByteArrayOutputStream();
        byte[] cabecera = {0x00, 0x61, 0x73, 0x6D, 0x01, 0x00, 0x00, 0x00};
        modulo.write(cabecera, 0, cabecera.length);

        // Sección 1: tipos
        ByteArrayOutputStream s = new ByteArrayOutputStream();
        uleb(s, tipos.size());
        for (String f : tipos) {
            String[] partes = f.split(">", -1);
            s.write(0x60);
            uleb(s, partes[0].length() / 2);
            for (int i = 0; i < partes[0].length(); i += 2) s.write(Integer.parseInt(partes[0].substring(i, i + 2), 16));
            uleb(s, partes[1].length() / 2);
            for (int i = 0; i < partes[1].length(); i += 2) s.write(Integer.parseInt(partes[1].substring(i, i + 2), 16));
        }
        seccion(modulo, 1, s);

        // Sección 2: importaciones (printf_ulongint, printf_doublef, printf_cadena, runtime_error)
        s = new ByteArrayOutputStream();
        uleb(s, CANTIDAD_IMPORTADAS);
        String[] importadas = {"printf_ulongint", "printf_doublef", "printf_cadena", "runtime_error"};
        int[] tiposImportadas = {tEntero, tReal, tCadena, tCadena};
        for (int i = 0; i < CANTIDAD_IMPORTADAS; i++) {
            nombreBin(s, "env");
            nombreBin(s, importadas[i]);
            s.write(0x00);
            uleb(s, tiposImportadas[i]);
        }
        seccion(modulo, 2, s);

        // Sección 3: funciones definidas (primero las del programa, al final $main)
        s = new ByteArrayOutputStream();
        uleb(s, tipoDe.size());
        for (int t : tipoDe) uleb(s, t);
        seccion(modulo, 3, s);

        // Sección 5: memoria lineal
        s = new ByteArrayOutputStream();
        uleb(s, 1);
        s.write(0x00);
        uleb(s, paginas());
        seccion(modulo, 5, s);

        // Sección 6: variables globales
        s = new ByteArrayOutputStream();
        uleb(s, globales.size());
        for (String[] g : globales) {
            s.write(codigoTipo(g[1]));
            s.write(0x01);               // mutable
            inicializador(s, g[1]);
        }
        seccion(modulo, 6, s);

        // Sección 7: exportaciones (main y memory)
        s = new ByteArrayOutputStream();
        uleb(s, 2);
        nombreBin(s, "main");
        s.write(0x00);
        uleb(s, CANTIDAD_IMPORTADAS + funciones.size());
        nombreBin(s, "memory");
        s.write(0x02);
        uleb(s, 0);
        seccion(modulo, 7, s);

        // Sección 10: código
        s = new ByteArrayOutputStream();
        uleb(s, cuerpos.size() + 1);
        List<Cuerpo> todos = new ArrayList<>(cuerpos);
        todos.add(principal);
        for (Cuerpo cu : todos) {
            ByteArrayOutputStream f = new ByteArrayOutputStream();
            uleb(f, cu.locales.size());
            for (int t : cu.locales) {
                uleb(f, 1);
                f.write(t);
            }
            byte[] codigo = cu.bin.toByteArray();
            f.write(codigo, 0, codigo.length);
            f.write(0x0B);
            uleb(s, f.size());
            byte[] fb = f.toByteArray();
            s.write(fb, 0, fb.length);
        }
        seccion(modulo, 10, s);

        // Sección 11: datos (cadenas y mensajes en la memoria lineal)
        s = new ByteArrayOutputStream();
        uleb(s, 1);
        s.write(0x00);
        s.write(0x41);
        s.write(0x00);
        s.write(0x0B);
        uleb(s, memoria.size());
        byte[] m = memoria.toByteArray();
        s.write(m, 0, m.length);
        seccion(modulo, 11, s);

        return modulo.toByteArray();
    }

// Página que ejecuta el módulo (el anfitrión JavaScript)

    private static String armarHtml(byte[] wasm) {
        String html = """
                <!DOCTYPE html>
                <html lang="es">
                <head>
                <meta charset="utf-8">
                <title>Programa WebAssembly</title>
                </head>
                <body>
                <h3>Salida del programa</h3>
                <pre id="salida"></pre>
                <script>
                const salida = document.getElementById('salida');
                let memoria = null;

                function escribir(texto) {
                  salida.textContent += texto + '\\n';
                }

                // Lee un texto de la memoria del módulo a partir de su posición y su largo
                function cadena(puntero, largo) {
                  return new TextDecoder().decode(new Uint8Array(memoria.buffer, puntero, largo));
                }

                // Funciones que importa el módulo: imprimen como printf con %u, %f y %s
                const importaciones = { env: {
                  printf_ulongint: (v) => escribir(v >>> 0),
                  printf_doublef: (v) => escribir(Math.abs(v) >= 1e21 ? BigInt(v) + '.000000' : v.toFixed(6)),
                  printf_cadena: (p, l) => escribir(cadena(p, l)),
                  runtime_error: (p, l) => { escribir(cadena(p, l)); throw new Error('error de ejecución'); }
                } };

                // El programa viaja dentro de la página, codificado en base64
                const bytes = Uint8Array.from(atob('__WASM__'), (c) => c.charCodeAt(0));
                WebAssembly.instantiate(bytes, importaciones).then(({ instance }) => {
                  memoria = instance.exports.memory;
                  instance.exports.main();
                  escribir('[fin del programa]');
                }).catch((e) => escribir('[programa terminado: ' + e.message + ']'));
                </script>
                </body>
                </html>
                """;
        return html.replace("__WASM__", Base64.getEncoder().encodeToString(wasm));
    }
}
