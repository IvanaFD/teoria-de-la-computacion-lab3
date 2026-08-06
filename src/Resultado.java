import java.util.List;

/** Todo lo que se calcula para una línea del archivo de entrada. */
public class Resultado {

    public final int numero;
    public final String expresion;
    public final List<String> tokens;
    public final String postfija;
    public final Nodo arbolDirecto;
    public final Nodo arbolExpandido;

    public Resultado(int numero, String expresion, List<String> tokens, String postfija,
                     Nodo arbolDirecto, Nodo arbolExpandido) {
        this.numero = numero;
        this.expresion = expresion;
        this.tokens = tokens;
        this.postfija = postfija;
        this.arbolDirecto = arbolDirecto;
        this.arbolExpandido = arbolExpandido;
    }

    /** true si la expresión usa + o ?, es decir si la expansión cambia algo. */
    public boolean tieneExtensiones() {
        return tokens.contains("+") || tokens.contains("?");
    }
}
