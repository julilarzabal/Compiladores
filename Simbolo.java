import java.util.HashMap;
import java.util.Map;

public class Simbolo {
    private String lexema;
    private int idToken;
    private Map<String, Object> atributos;
    // Referencias internas del compilador (tipo, miembros de clase, parámetros...). No se muestran en la tabla.
    private Map<String, Object> internos = new HashMap<>();

    public Simbolo(String lexema, int idToken) {
        this.lexema = lexema;
        this.idToken = idToken;
        this.atributos = new HashMap<>();
    }

    public String getLexema() {
        return lexema;
    }

    public int getIdToken() {
        return idToken;
    }

    public void setIdToken(int idToken) {
        this.idToken = idToken;
    }

    public void setAtributo(String clave, Object valor) {
        this.atributos.put(clave, valor);
    }

    public Object getAtributo(String clave) {
        return this.atributos.get(clave);
    }

    public void setInterno(String clave, Object valor) {
        this.internos.put(clave, valor);
    }

    public Object getInterno(String clave) {
        return this.internos.get(clave);
    }

    public Map<String, Object> getAtributos() {
        return atributos;
    }

    @Override
    public String toString() {
        return "Lexema: '" + lexema + "' | Token ID: " + idToken + 
               (atributos.isEmpty() ? "" : " | Atributos: " + atributos);
    }
}