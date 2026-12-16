import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;


public class Semantica {

    private enum Tipo { PROGRAMA, FUNCION, CLASE, METODO }

    private static class Ambito {
        final String nombre;
        final Tipo tipo;
        final Simbolo simbolo;
        Ambito(String nombre, Tipo tipo, Simbolo simbolo) {
            this.nombre = nombre;
            this.tipo = tipo;
            this.simbolo = simbolo;
        }
    }

    private static class Frame {
        final int inicio;
        final List<Integer> fines = new ArrayList<>();
        Frame(int inicio) { this.inicio = inicio; }
    }

    private static final String USO_VARIABLE = "variable";
    private static final String USO_PARAMETRO = "parámetro";
    private static final String USO_FUNCION = "función";
    private static final String USO_METODO = "método";
    private static final String USO_CLASE = "clase";
    private static final String USO_ATRIBUTO = "atributo";
    private static final String USO_ENUM = "tipo enumerado";
    private static final String USO_PROGRAMA = "programa";

    private static final List<Ambito> ambitos = new ArrayList<>();
    private static final List<Polaca> polacasActivas = new ArrayList<>();
    private static final List<Polaca> polacas = new ArrayList<>();
    private static final List<Frame> frames = new ArrayList<>();
    private static final List<Object[]> amigosPendientes = new ArrayList<>(); // {clase, nombre, linea}

    private static String nombrePrograma = "main";
    private static boolean nombreConfirmado = false;
    private static boolean iniciado = false;
    private static int duplicados = 0;

    private static String ultimoTipo = null;
    private static Simbolo ultimoTipoRef = null;
    private static boolean privadoPendiente = false;
    private static List<Simbolo> valoresEnum = new ArrayList<>();
    private static List<Object> ordenConstantes = new ArrayList<>();


    // inicialización y estado general
    

    public static void reiniciar() {
        ambitos.clear();
        polacasActivas.clear();
        polacas.clear();
        frames.clear();
        amigosPendientes.clear();
        nombrePrograma = "main";
        nombreConfirmado = false;
        iniciado = false;
        duplicados = 0;
        ultimoTipo = null;
        ultimoTipoRef = null;
        privadoPendiente = false;
        valoresEnum = new ArrayList<>();
        ordenConstantes = new ArrayList<>();
    }

    private static void iniciar() {
        if (iniciado) return;
        iniciado = true;
        ambitos.add(new Ambito(nombrePrograma, Tipo.PROGRAMA, null));
        Polaca principal = new Polaca(nombrePrograma);
        polacas.add(principal);
        polacasActivas.add(principal);
    }

    // El primer token del programa, si es un identificador, es el nombre del programa (= ámbito global)
    public static void setNombrePrograma(String nombre) {
        if (!iniciado) nombrePrograma = nombre;
    }

    public static void confirmarNombrePrograma() {
        nombreConfirmado = true;
    }

    public static String getNombrePrograma() {
        return nombrePrograma;
    }

    public static List<Polaca> getPolacas() {
        return polacas;
    }

    private static void error(String mensaje) {
        Errores.agregar(Errores.SEMANTICO, AnalizadorLexico.lineaActual, mensaje);
    }

    private static String ambitoCadena() {
        iniciar();
        return unir(ambitos.size());
    }

    private static String unir(int cantidad) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < cantidad; i++) {
            if (i > 0) sb.append(':');
            sb.append(ambitos.get(i).nombre);
        }
        return sb.toString();
    }

    private static Polaca polacaActual() {
        iniciar();
        return polacasActivas.get(polacasActivas.size() - 1);
    }

    private static Ambito cima() {
        iniciar();
        return ambitos.get(ambitos.size() - 1);
    }

    private static String texto(Simbolo s, String clave) {
        Object v = s.getAtributo(clave);
        return v == null ? "" : v.toString();
    }

    private static String uso(Simbolo s) {
        return texto(s, "uso");
    }

    private static String nombreOriginal(Simbolo s) {
        return texto(s, "nombre");
    }


    // declaraciones y búsqueda de símbolos 


    // con name mangling da de alta una entidad en el ámbito en el que estoy parado (si no hay una con el mismo nombre en el mismo ámbito)

    private static Simbolo declarar(String nombre, String uso, String tipo) {
        String mangled = nombre + ":" + ambitoCadena();
        if (TablaSimbolos.buscar(mangled, TablaSimbolos.TOKEN_ID) != null) {
            error(mayuscula(uso) + " '" + nombre + "' redeclarado/a en el ámbito '" + ambitoCadena() + "'");
            return null;
        }
        Simbolo s = TablaSimbolos.alta(mangled, TablaSimbolos.TOKEN_ID);
        s.setAtributo("nombre", nombre);
        s.setAtributo("uso", uso);
        s.setAtributo("ambito", ambitoCadena());
        if (tipo != null) {
            s.setAtributo("tipo", tipo);
        }
        return s;
    }

    private static String mayuscula(String s) {
        return s.isEmpty() ? s : Character.toUpperCase(s.charAt(0)) + s.substring(1);
    }

    //busca un nombre desde el ámbito actual hacia los ámbitos que lo contienen
    private static Simbolo buscar(String nombre) {
        iniciar();
        for (int i = ambitos.size(); i >= 1; i--) {
            Simbolo s = TablaSimbolos.buscar(nombre + ":" + unir(i), TablaSimbolos.TOKEN_ID);
            if (s != null) return s;
        }
        return null;
    }

    private static boolean esDato(Simbolo s) {
        String u = uso(s);
        return u.equals(USO_VARIABLE) || u.equals(USO_PARAMETRO) || u.equals(USO_ATRIBUTO);
    }

    // Un identificador usado como variable (operando o destino de una asignación)
    public static Simbolo usarVariable(String nombre) {
        Simbolo s = buscar(nombre);
        if (s == null && nombre.equals(nombrePrograma)) {
            error("Uso incorrecto de '" + nombre + "': es el nombre del programa y se usa como variable");
            return null;
        }
        if (s == null) {
            error("Variable '" + nombre + "' no declarada o no visible en el ámbito '" + ambitoCadena() + "'");
            return null;
        }
        if (!esDato(s)) {
            error("Uso incorrecto de '" + nombre + "': es " + articulo(uso(s)) + " y se usa como variable");
            return null;
        }
        return s;
    }

    private static String articulo(String uso) {
        if (uso.equals(USO_FUNCION) || uso.equals(USO_CLASE) || uso.equals(USO_VARIABLE)) return "una " + uso;
        if (uso.equals(USO_PROGRAMA)) return "el nombre del programa";
        return "un " + uso;
    }


    public static String tipoBasico(String nombre) {
        ultimoTipo = nombre;
        ultimoTipoRef = null;
        return nombre;
    }

    // tipo definido por el usuario: debe ser una clase o una enumeración (typedef) visible
    public static String tipoDefinido(String nombre) {
        ultimoTipo = nombre;
        ultimoTipoRef = null;
        Simbolo t = buscar(nombre);
        if (t == null) {
            error("Tipo '" + nombre + "' no declarado o no visible en el ámbito '" + ambitoCadena() + "'");
        } else if (!uso(t).equals(USO_CLASE) && !uso(t).equals(USO_ENUM)) {
            error("'" + nombre + "' no es un tipo (es " + articulo(uso(t)) + ")");
        } else {
            ultimoTipoRef = t;
        }
        return nombre;
    }

    public static void limpiarTipo() {
        ultimoTipo = null;
        ultimoTipoRef = null;
    }

    private static void asignarTipo(Simbolo s) {
        if (ultimoTipoRef != null) s.setInterno("tipoRef", ultimoTipoRef);
    }

    // variables y atributos

    @SuppressWarnings("unchecked")
    public static void declararVariable(String nombre) {
        Ambito a = cima();
        boolean atributo = a.tipo == Tipo.CLASE;
        Simbolo s = declarar(nombre, atributo ? USO_ATRIBUTO : USO_VARIABLE, ultimoTipo);
        if (s == null) return;
        asignarTipo(s);
        if (atributo) {
            s.setInterno("privado", privadoPendiente);
            if (privadoPendiente) s.setAtributo("visibilidad", "private");
            ((Map<String, Simbolo>) a.simbolo.getInterno("atributos")).put(nombre, s);
        }
    }

    public static void setPrivado(boolean privado) {
        privadoPendiente = privado;
    }

    // funciones y métodos

    private static String nombreAmbitoUnico(String nombre, Simbolo declarado) {
        return declarado != null ? nombre : nombre + "#dup" + (++duplicados);
    }

    private static void abrirCuerpo(String nombre, Simbolo s, Tipo tipo) {
        if (s != null) {
            s.setInterno("parametros", new ArrayList<Simbolo>());
            s.setAtributo("parámetros", "");
        }
        Simbolo referencia = s != null ? s : new Simbolo(nombre, TablaSimbolos.TOKEN_ID);
        if (s == null) referencia.setInterno("parametros", new ArrayList<Simbolo>());
        ambitos.add(new Ambito(nombreAmbitoUnico(nombre, s), tipo, referencia));
        Polaca p = new Polaca(unir(ambitos.size()));
        p.setSimbolo(s);
        polacas.add(p);
        polacasActivas.add(p);
    }

    public static void abrirFuncion(String nombre) {
        String n = nombre == null ? "?" : nombre;
        Simbolo s = nombre == null ? null : declarar(n, USO_FUNCION, ultimoTipo);
        if (s != null) asignarTipo(s);
        abrirCuerpo(n, s, Tipo.FUNCION);
    }

    @SuppressWarnings("unchecked")
    public static void abrirMetodo(String nombre) {
        Ambito clase = cima();
        Simbolo s = declarar(nombre, USO_METODO, ultimoTipo);
        if (s != null) {
            asignarTipo(s);
            s.setInterno("privado", privadoPendiente);
            if (privadoPendiente) s.setAtributo("visibilidad", "private");
            if (clase.tipo == Tipo.CLASE) {
                ((Map<String, Simbolo>) clase.simbolo.getInterno("metodos")).put(nombre, s);
            }
        }
        abrirCuerpo(nombre, s, Tipo.METODO);
    }

    @SuppressWarnings("unchecked")
    public static void declararParametro(String nombre) {
        Ambito a = cima();
        Simbolo p = declarar(nombre, USO_PARAMETRO, ultimoTipo);
        if (p == null) return;
        asignarTipo(p);
        List<Simbolo> params = (List<Simbolo>) a.simbolo.getInterno("parametros");
        params.add(p);
        Simbolo f = a.simbolo;
        String prev = texto(f, "parámetros");
        f.setAtributo("parámetros", (prev.isEmpty() ? "" : prev + ", ") + ultimoTipo + " " + nombre);
    }

    public static void cerrarFuncion() {
        if (ambitos.size() > 1) ambitos.remove(ambitos.size() - 1);
        if (polacasActivas.size() > 1) polacasActivas.remove(polacasActivas.size() - 1);
    }

    // operaciones con clases

    public static void abrirClase(String nombre) {
        Simbolo c = declarar(nombre, USO_CLASE, null);
        Simbolo referencia = c != null ? c : new Simbolo(nombre, TablaSimbolos.TOKEN_ID);
        referencia.setInterno("atributos", new LinkedHashMap<String, Simbolo>());
        referencia.setInterno("metodos", new LinkedHashMap<String, Simbolo>());
        referencia.setInterno("padres", new ArrayList<Simbolo>());
        referencia.setInterno("amigos", new LinkedHashSet<Simbolo>());
        referencia.setInterno("amigosNombres", new LinkedHashSet<String>());
        ambitos.add(new Ambito(nombreAmbitoUnico(nombre, c), Tipo.CLASE, referencia));
        privadoPendiente = false;
    }

    public static void cerrarClase() {
        if (ambitos.size() > 1) ambitos.remove(ambitos.size() - 1);
    }

    @SuppressWarnings("unchecked")
    public static void agregarPadre(String nombre) {
        Ambito a = cima();
        if (a.tipo != Tipo.CLASE) return;
        Simbolo p = buscar(nombre);
        if (p == null) {
            error("Clase '" + nombre + "' no declarada o no visible; no se puede heredar de ella");
        } else if (!uso(p).equals(USO_CLASE)) {
            error("'" + nombre + "' no es una clase; no se puede heredar de ella");
        } else if (p == a.simbolo) {
            error("La clase '" + nombre + "' no puede heredar de sí misma");
        } else {
            List<Simbolo> padres = (List<Simbolo>) a.simbolo.getInterno("padres");
            if (padres.contains(p)) {
                error("La clase '" + nombre + "' aparece repetida en la lista de herencia");
                return;
            }
            padres.add(p);
            String prev = texto(a.simbolo, "hereda de");
            a.simbolo.setAtributo("hereda de", (prev.isEmpty() ? "" : prev + ", ") + nombre);
        }
    }

    @SuppressWarnings("unchecked")
    public static void agregarAmigo(String nombre) {
        Ambito a = cima();
        if (a.tipo != Tipo.CLASE) return;
        Set<String> nombres = (Set<String>) a.simbolo.getInterno("amigosNombres");
        nombres.add(nombre);
        String prev = texto(a.simbolo, "amigos");
        a.simbolo.setAtributo("amigos", (prev.isEmpty() ? "" : prev + ", ") + nombre);
        // La clase/función amiga puede declararse más adelante: se verifica al final del programa
        amigosPendientes.add(new Object[]{a.simbolo, nombre, AnalizadorLexico.lineaActual});
    }

    // enumeraciones (Tema 23)

    public static void iniciarEnum() {
        valoresEnum = new ArrayList<>();
    }

    public static void agregarValorEnum(Simbolo valor) {
        if (valor != null) valoresEnum.add(valor);
    }

    public static void declararEnumeracion(String nombre) {
        Simbolo t = declarar(nombre, USO_ENUM, null);
        if (t == null) return;
        List<Simbolo> valores = new ArrayList<>(valoresEnum);
        t.setInterno("valores", valores);
        StringBuilder sb = new StringBuilder("[");
        String tipoBase = null;
        for (int i = 0; i < valores.size(); i++) {
            Simbolo v = valores.get(i);
            sb.append(i > 0 ? ", " : "").append(v.getLexema());
            String tv = texto(v, "tipo");
            if (tipoBase == null) {
                tipoBase = tv;
            } else if (!tipoBase.equals(tv)) {
                error("La enumeración '" + nombre + "' mezcla valores de distinto tipo (" + tipoBase + " y " + tv + ")");
            }
        }
        t.setAtributo("valores", sb.append("]").toString());
        if (tipoBase != null) t.setAtributo("tipo base", tipoBase);
    }

    // Código intermedio: operandos, operadores y asignaciones

    public static void emitirSimbolo(Simbolo s) {
        if (s != null) polacaActual().agregarSimbolo(s);
    }

    public static void emitirOperador(String op) {
        polacaActual().agregarOperador(op);
    }

    /** Identificador usado como operando de una expresión: se verifica su declaración y se agrega a la polaca. */
    public static Simbolo operandoVariable(String nombre) {
        Simbolo s = usarVariable(nombre);
        emitirSimbolo(s);
        return s;
    }

    public static Simbolo operandoConstante(String lexema) {
        Simbolo s = TablaSimbolos.buscar(lexema, TablaSimbolos.TOKEN_CTE);
        emitirSimbolo(s);
        return s;
    }

    public static Simbolo operandoAtributo(Object referencia) {
        Simbolo s = (Simbolo) referencia;
        emitirSimbolo(s);
        return s;
    }

    //Destino de una asignación (identificador): variable declarada y visible, no una función/clase. 

    public static Simbolo destinoAsignacion(String nombre) {
        Simbolo s = buscar(nombre);
        if (s == null && nombre.equals(nombrePrograma)) {
            error("Uso incorrecto de '" + nombre + "': es el nombre del programa y no puede estar en el lado izquierdo de una asignación");
            return null;
        }
        if (s == null) {
            error("Variable '" + nombre + "' no declarada o no visible en el ámbito '" + ambitoCadena() + "' (lado izquierdo de la asignación)");
            return null;
        }
        if (!esDato(s)) {
            error("Uso incorrecto de '" + nombre + "': es " + articulo(uso(s)) + " y no puede estar en el lado izquierdo de una asignación");
            return null;
        }
        return s;
    }

    
    public static void asignar(Object destino, Object valor) {
        if (!(destino instanceof Simbolo)) return;
        Simbolo d = (Simbolo) destino;
        emitirSimbolo(d);
        emitirOperador(":=");
        verificarEnumeracion(d, valor);
    }

    // Tema 17: a=(expr) como operando  =>  expr a := a  (asigna y deja disponible el valor asignado).
    public static Simbolo asignarEnExpresion(String nombre, Object valor) {
        Simbolo d = destinoAsignacion(nombre);
        if (d == null) return null;
        verificarEnumeracion(d, valor);
        emitirSimbolo(d);
        emitirOperador(":=");
        emitirSimbolo(d);
        return d;
    }

    // Devuelve la constante de la tabla de símbolos con la que termina un tramo, o null si no es constante.
    // Un menos unario sobre una constante doublef se reemplaza en la polaca por el símbolo ya negado.
    private static Simbolo constanteDe(List<Polaca.Elemento> tramo) {
        if (tramo.isEmpty()) return null;
        Polaca.Elemento e = tramo.get(tramo.size() - 1);
        if (e.clase == Polaca.Clase.SIMBOLO && e.simbolo != null
                && e.simbolo.getIdToken() == TablaSimbolos.TOKEN_CTE) {
            return e.simbolo;
        }
        if (e.clase == Polaca.Clase.OPERADOR && "NEG".equals(e.operador) && tramo.size() >= 2) {
            Polaca.Elemento previo = tramo.get(tramo.size() - 2);
            if (previo.clase == Polaca.Clase.SIMBOLO && previo.simbolo != null
                    && previo.simbolo.getIdToken() == TablaSimbolos.TOKEN_CTE) {
                return TablaSimbolos.buscar("-" + previo.simbolo.getLexema(), TablaSimbolos.TOKEN_CTE);
            }
        }
        return null;
    }

    // Tema 23: si se asigna una constante a una variable de tipo enumerado, debe ser uno de sus valores. 
    @SuppressWarnings("unchecked")
    private static void verificarEnumeracion(Simbolo destino, Object valor) {
        Object ref = destino.getInterno("tipoRef");
        if (!(ref instanceof Simbolo) || !uso((Simbolo) ref).equals(USO_ENUM)) return;
        if (!(valor instanceof Simbolo) || ((Simbolo) valor).getIdToken() != TablaSimbolos.TOKEN_CTE) {
            return; // valor no conocido en compilación: el chequeo se posterga a la etapa siguiente
        }
        Simbolo enumeracion = (Simbolo) ref;
        Simbolo cte = (Simbolo) valor;
        for (Simbolo v : (List<Simbolo>) enumeracion.getInterno("valores")) {
            if (texto(v, "tipo").equals(texto(cte, "tipo")) && v.getAtributo("valor") != null
                    && v.getAtributo("valor").equals(cte.getAtributo("valor"))) {
                return;
            }
        }
        error("El valor " + cte.getLexema() + " asignado a '" + nombreOriginal(destino) + "' no pertenece a la enumeración '"
                + nombreOriginal(enumeracion) + "' " + texto(enumeracion, "valores"));
    }

    // Menos unario. Una constante doublef se reemplaza por la constante negativa; otro operando usa NEG.
    public static Object negar(Object operando) {
        Polaca p = polacaActual();
        if (operando instanceof Simbolo && ((Simbolo) operando).getIdToken() == TablaSimbolos.TOKEN_CTE) {
            Simbolo c = (Simbolo) operando;
            if (texto(c, "tipo").equals("DOUBLEF")) {
                Simbolo neg = TablaSimbolos.alta("-" + c.getLexema(), TablaSimbolos.TOKEN_CTE);
                neg.setAtributo("tipo", "DOUBLEF");
                neg.setAtributo("valor", -((Double) c.getAtributo("valor")));
                p.reemplazarUltimoSimbolo(neg);
                return neg;
            }
            error("No se puede aplicar el signo menos a la constante ULONGINT " + c.getLexema() + " (es sin signo)");
            return null;
        }
        p.agregarOperador("NEG");
        return null;
    }

   
    // Sentencias de control (Tema 11: while repeat, y selección)
   
    // Fin de la condición: se genera BF con destino incompleto y se apila el paso incompleto.

    public static void generarBF() {
        Polaca p = polacaActual();
        int paso = p.reservarPaso();
        p.apilar(paso);
        p.agregarOperador("BF");
    }

    // IF sin ELSE: el salto por falso va a la siguiente sentencia.
    public static void finIfSinElse() {
        Polaca p = polacaActual();
        int bf = p.desapilar();
        if (bf > 0) p.completar(bf, p.siguiente());
    }

    // Fin del bloque THEN con ELSE: se completa el BF (saltando el BI) y se genera el BI incompleto
    public static void inicioElse() {
        Polaca p = polacaActual();
        int bf = p.desapilar();
        int bi = p.reservarPaso();
        p.apilar(bi);
        p.agregarOperador("BI");
        if (bf > 0) p.completar(bf, p.siguiente());
    }

    // Fin del bloque ELSE: se completa el BI con la dirección siguiente
    public static void finElse() {
        Polaca p = polacaActual();
        int bi = p.desapilar();
        if (bi > 0) p.completar(bi, p.siguiente());
    }

    // Inicio del WHILE: se apila la dirección donde empieza la evaluación de la condición
    public static void inicioWhile() {
        Polaca p = polacaActual();
        p.apilar(p.siguiente());
    }

    // Fin del cuerpo del WHILE: se genera el BI hacia la condición y se completa el BF
    public static void finWhile() {
        Polaca p = polacaActual();
        int bf = p.desapilar();
        int inicio = p.desapilar();
        if (inicio > 0) {
            p.agregarDireccion(inicio);
            p.agregarOperador("BI");
        }
        if (bf > 0) p.completar(bf, p.siguiente());
    }

 
    // Atributos y métodos de objetos (Temas 27, 28 y 31)

    @SuppressWarnings("unchecked")
    private static Simbolo miembro(Simbolo clase, String tabla, String nombre) {
        return ((Map<String, Simbolo>) clase.getInterno(tabla)).get(nombre);
    }

    @SuppressWarnings("unchecked")
    private static List<Simbolo> padres(Simbolo clase) {
        return (List<Simbolo>) clase.getInterno("padres");
    }

    // La propia clase o alguna de la que hereda (directa o indirectamente), buscada por nombre
    private static Simbolo claseEnJerarquia(Simbolo clase, String nombre) {
        if (nombreOriginal(clase).equals(nombre)) return clase;
        for (Simbolo p : padres(clase)) {
            Simbolo r = claseEnJerarquia(p, nombre);
            if (r != null) return r;
        }
        return null;
    }

    private static Simbolo miembroEnAncestros(Simbolo clase, String tabla, String nombre) {
        for (Simbolo p : padres(clase)) {
            Simbolo m = miembro(p, tabla, nombre);
            if (m != null) return p;
            Simbolo r = miembroEnAncestros(p, tabla, nombre);
            if (r != null) return r;
        }
        return null;
    }

    // Clase (símbolo) más interna que contiene al punto actual, o null.
    private static Simbolo claseActual() {
        for (int i = ambitos.size() - 1; i >= 0; i--) {
            if (ambitos.get(i).tipo == Tipo.CLASE) return ambitos.get(i).simbolo;
        }
        return null;
    }

    private static Simbolo funcionActualSimbolo() {
        for (int i = ambitos.size() - 1; i >= 0; i--) {
            Tipo t = ambitos.get(i).tipo;
            if (t == Tipo.METODO) return null; // el contexto de método se compara por su clase
            if (t == Tipo.FUNCION) return ambitos.get(i).simbolo;
        }
        return null;
    }

    // Resuelve un amigo (clase o función) en la tabla de símbolos desde el ámbito que contiene a la clase.
    private static Simbolo resolverAmigo(Simbolo clase, String nombre) {
        String ambito = texto(clase, "ambito");
        if (ambito.isEmpty()) return null;
        String[] partes = ambito.split(":");
        for (int i = partes.length; i >= 1; i--) {
            StringBuilder prefijo = new StringBuilder();
            for (int j = 0; j < i; j++) {
                if (j > 0) prefijo.append(':');
                prefijo.append(partes[j]);
            }
            Simbolo s = TablaSimbolos.buscar(nombre + ":" + prefijo, TablaSimbolos.TOKEN_ID);
            if (s != null) {
                String u = uso(s);
                if (u.equals(USO_CLASE) || u.equals(USO_FUNCION)) return s;
                return null;
            }
        }
        return null;
    }

    @SuppressWarnings("unchecked")
    private static boolean esAmigo(Simbolo duena, Simbolo contexto) {
        if (contexto == null) return false;
        Set<Simbolo> resueltos = (Set<Simbolo>) duena.getInterno("amigos");
        if (resueltos.contains(contexto)) return true;
        Set<String> nombres = (Set<String>) duena.getInterno("amigosNombres");
        if (nombres != null) {
            for (String nombre : nombres) {
                Simbolo amigo = resolverAmigo(duena, nombre);
                if (amigo != null) {
                    resueltos.add(amigo);
                    if (amigo == contexto) return true;
                }
            }
        }
        return false;
    }

     
    //se verifica quien puede ver los miembros de la clase
 
    private static boolean visible(Simbolo miembro, Simbolo duena) {
        if (!Boolean.TRUE.equals(miembro.getInterno("privado"))) return true;
        Simbolo contextoClase = claseActual();
        if (contextoClase == duena) return true;
        if (esAmigo(duena, contextoClase)) return true;
        return esAmigo(duena, funcionActualSimbolo());
    }

    private static Simbolo claseDe(Simbolo objeto) {
        Object ref = objeto.getInterno("tipoRef");
        if (ref instanceof Simbolo && uso((Simbolo) ref).equals(USO_CLASE)) return (Simbolo) ref;
        return null;
    }

    // resuelve obj.atributo (Tema 28) u obj.clase.atributo (Tema 31) verificando existencia y visibilidad
    public static Object resolverAtributo(String objeto, String prefijo, String atributo) {
        return resolverMiembro(objeto, prefijo, atributo, "atributos", "atributo");
    }

    private static Simbolo resolverMiembro(String objeto, String prefijo, String nombre, String tabla, String queEs) {
        Simbolo o = usarVariable(objeto);
        if (o == null) return null;
        Simbolo clase = claseDe(o);
        if (clase == null) {
            error("'" + objeto + "' no es un objeto de una clase; no se puede acceder al " + queEs + " '" + nombre + "'");
            return null;
        }
        Simbolo duena = clase;
        if (prefijo != null) {
            duena = claseEnJerarquia(clase, prefijo);
            if (duena == null) {
                error("'" + prefijo + "' no es la clase de '" + objeto + "' ni una clase de la que hereda");
                return null;
            }
        }
        Simbolo m = miembro(duena, tabla, nombre);
        if (m == null) {
            if (prefijo == null) {
                Simbolo anc = miembroEnAncestros(clase, tabla, nombre);
                if (anc != null) {
                    error("El " + queEs + " '" + nombre + "' pertenece a la clase heredada '" + nombreOriginal(anc)
                            + "'; debe indicarse explícitamente (" + objeto + "." + nombreOriginal(anc) + "." + nombre + ")");
                } else {
                    error("El " + queEs + " '" + nombre + "' no existe en la clase '" + nombreOriginal(clase) + "'");
                }
            } else {
                error("El " + queEs + " '" + nombre + "' no existe en la clase '" + nombreOriginal(duena) + "'");
            }
            return null;
        }
        if (!visible(m, duena)) {
            error("El " + queEs + " '" + nombre + "' es privado de la clase '" + nombreOriginal(duena)
                    + "' y no es accesible desde este ámbito");
            return null;
        }
        return instancia(o, prefijo, m, queEs.equals("atributo") ? "atributo de objeto" : "método de objeto");
    }

    // entrada de la tabla que representa el miembro de un objeto concreto (ej. "obj.a:programa")
    private static Simbolo instancia(Simbolo objeto, String prefijo, Simbolo miembro, String uso) {
        String lex = nombreOriginal(objeto) + "." + (prefijo != null ? prefijo + "." : "")
                + nombreOriginal(miembro) + ":" + texto(objeto, "ambito");
        Simbolo s = TablaSimbolos.alta(lex, TablaSimbolos.TOKEN_ID);
        s.setAtributo("nombre", lex.substring(0, lex.indexOf(':')));
        s.setAtributo("uso", uso);
        s.setAtributo("ambito", texto(objeto, "ambito"));
        if (miembro.getAtributo("tipo") != null) s.setAtributo("tipo", miembro.getAtributo("tipo"));
        s.setInterno("objeto", objeto);
        s.setInterno("miembro", miembro);
        if (miembro.getInterno("tipoRef") != null) s.setInterno("tipoRef", miembro.getInterno("tipoRef"));
        return s;
    }

    @SuppressWarnings("unchecked")
    private static List<Simbolo> atributosDe(Simbolo clase) {
        return new ArrayList<>(((Map<String, Simbolo>) clase.getInterno("atributos")).values());
    }

    // Da de alta en la tabla los atributos propios y heredados de un objeto, aunque todavía no se usen.
    private static void registrarAtributosObjeto(Simbolo objeto) {
        Simbolo clase = claseDe(objeto);
        if (clase == null) return;
        registrarAtributosObjeto(objeto, clase, clase, new LinkedHashSet<Simbolo>());
    }

    private static void registrarAtributosObjeto(Simbolo objeto, Simbolo raiz, Simbolo clase, Set<Simbolo> visitadas) {
        if (!visitadas.add(clase)) return;
        String prefijo = clase == raiz ? null : nombreOriginal(clase);
        for (Simbolo a : atributosDe(clase)) {
            instancia(objeto, prefijo, a, "atributo de objeto");
        }
        for (Simbolo p : padres(clase)) {
            registrarAtributosObjeto(objeto, raiz, p, visitadas);
        }
    }

    // Invocaciones: chequeos, copia de parámetros y Tema 19 (orden de evaluación)


    public static void iniciarArgumentos() {
        frames.add(new Frame(polacaActual().siguiente()));
    }

    public static void finArgumento() {
        if (!frames.isEmpty()) frames.get(frames.size() - 1).fines.add(polacaActual().siguiente());
    }

    // Tema 19: valores constantes que indican el orden de evaluación de los parámetros reales.
    public static void agregarOrden(Simbolo constante) {
        if (constante == null) {
            ordenConstantes.add(null);
            return;
        }
        Object valor = "ULONGINT".equals(texto(constante, "tipo")) ? constante.getAtributo("valor") : null;
        ordenConstantes.add(valor);
    }

    public static Object invocarFuncion(String nombre) {
        Simbolo f = buscar(nombre);
        if (f == null) {
            error("Función '" + nombre + "' no declarada o no visible en el ámbito '" + ambitoCadena() + "'");
        } else if (!uso(f).equals(USO_FUNCION) && !uso(f).equals(USO_METODO)) {
            error("Uso incorrecto de '" + nombre + "': es " + articulo(uso(f)) + " y se invoca como función");
            f = null;
        }
        cerrarInvocacion(f, f, true);
        return null;
    }

    public static Object invocarMetodo(String objeto, String prefijo, String metodo) {
        Simbolo inst = resolverMiembro(objeto, prefijo, metodo, "metodos", "método");
        Simbolo m = inst == null ? null : (Simbolo) inst.getInterno("miembro");
        cerrarInvocacion(m, inst, true);
        return null;
    }


    //chequea la cantidad de parámetros reales contra los formales, 
    @SuppressWarnings("unchecked")
    private static void cerrarInvocacion(Simbolo declaracion, Simbolo operandoLlamada, boolean exigeOrden) {
        Frame frame = frames.isEmpty() ? null : frames.remove(frames.size() - 1);
        List<Object> orden = ordenConstantes;
        ordenConstantes = new ArrayList<>();
        if (frame == null) return;
        Polaca p = polacaActual();
        List<Polaca.Elemento> codigo = p.extraerDesde(frame.inicio);
        if (declaracion == null) return;

        List<Simbolo> formales = (List<Simbolo>) declaracion.getInterno("parametros");
        int n = formales.size();
        int k = frame.fines.size();
        String nombre = nombreOriginal(declaracion);

        if (k != n) {
            error("La invocación de '" + nombre + "' tiene " + k + " parámetro(s) real(es) pero se declararon " + n);
            return;
        }

        // Tramos de código de cada parámetro real, en el orden en que aparecen
        List<List<Polaca.Elemento>> tramos = new ArrayList<>();
        int desde = 0;
        for (int fin : frame.fines) {
            int hasta = fin - frame.inicio;
            tramos.add(new ArrayList<>(codigo.subList(desde, hasta)));
            desde = hasta;
        }

        for (int i = 0; i < n; i++) {
            verificarEnumeracion(formales.get(i), constanteDe(tramos.get(i)));
        }

        List<Integer> secuencia = new ArrayList<>();
        if (exigeOrden && n > 0 && orden.isEmpty()) {
            error("Tema 19: la invocación de '" + nombre + "' debe indicar el orden de evaluación de los parámetros reales ([...])");
            return;
        }
        if (orden.isEmpty()) {
            for (int i = 1; i <= n; i++) secuencia.add(i);
        } else {
            if (orden.size() != n) {
                error("Tema 19: la invocación de '" + nombre + "' indica " + orden.size() + " valor(es) de orden pero tiene " + n + " parámetro(s)");
                return;
            }
            boolean[] usado = new boolean[n + 1];
            for (Object o : orden) {
                long v = o instanceof Long ? (Long) o : -1;
                if (v < 1 || v > n || usado[(int) v]) {
                    error("Tema 19: el orden de evaluación de '" + nombre + "' debe ser una permutación de 1 a " + n);
                    return;
                }
                usado[(int) v] = true;
                secuencia.add((int) v);
            }
        }

        for (int pos : secuencia) {
            p.agregarTodos(tramos.get(pos - 1));
            p.agregarSimbolo(formales.get(pos - 1));
            p.agregarOperador(":=");
        }
        p.agregarSimbolo(operandoLlamada);
        p.agregarOperador("CALL");
    }


    // Chequeos que dependen de haber visto todo el programa y limpieza de la tabla de símbolos
    @SuppressWarnings("unchecked")
    public static void finalizar() {
        iniciar();
        for (Object[] a : amigosPendientes) {
            Simbolo clase = (Simbolo) a[0];
            String nombre = (String) a[1];
            Simbolo amigo = resolverAmigo(clase, nombre);
            if (amigo == null) {
                Errores.agregar(Errores.SEMANTICO, (Integer) a[2], "La clase o función amiga '" + nombre
                        + "' declarada en la clase '" + nombreOriginal(clase) + "' no existe");
            } else {
                ((Set<Simbolo>) clase.getInterno("amigos")).add(amigo);
            }
        }
        if (nombreConfirmado) {
            Simbolo prog = TablaSimbolos.alta(nombrePrograma, TablaSimbolos.TOKEN_ID);
            prog.setAtributo("nombre", nombrePrograma);
            prog.setAtributo("uso", USO_PROGRAMA);
            prog.setAtributo("ambito", nombrePrograma);
        }
        // Copia defensiva: instancia() da de alta nuevos símbolos mientras se recorre la tabla.
        for (Simbolo s : new ArrayList<>(TablaSimbolos.simbolos())) {
            if (s.getIdToken() != TablaSimbolos.TOKEN_ID) continue;
            String u = uso(s);
            if (!u.equals(USO_VARIABLE) && !u.equals(USO_PARAMETRO) && !u.equals(USO_ATRIBUTO)) continue;
            registrarAtributosObjeto(s);
        }
        TablaSimbolos.eliminarIdentificadoresSinAmbito();
    }
}
