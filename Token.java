public class Token {
    private String tipo;    // ej. "PALABRA_RESERVADA", "IDENTIFICADOR", "CONSTANTE"
    private String lexema;  // ej. "ULONGINT", "var_x", "100$ul"
    private int linea;      // Número de línea donde se detectó

    public Token(String tipo, String lexema, int linea) {
        this.tipo = tipo;
        this.lexema = lexema;
        this.linea = linea;
    }

    public String getTipo() {
        return tipo;
    }

    public String getLexema() {
        return lexema;
    }

    public int getLinea() {
        return linea;
    }

    @Override
    public String toString() {
        return "Token{" +
                "tipo='" + tipo + '\'' +
                ", lexema='" + lexema + '\'' +
                ", linea=" + linea +
                '}';
    }
}