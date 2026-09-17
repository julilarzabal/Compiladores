import java.util.HashMap;
import java.util.Map;

public class Simbolo {
    private String lexema;
    private int idToken;
    private Map<String, Object> atributos;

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

    @Override
    public String toString() {
        return "Lexema: '" + lexema + "' | Token ID: " + idToken + 
               (atributos.isEmpty() ? "" : " | Atributos: " + atributos);
    }
}