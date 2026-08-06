import java.awt.GraphicsEnvironment;
import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import javax.swing.SwingUtilities;

/**
 * Laboratorio 3 — Teoría de la Computación
 *
 * Lee un archivo con una expresión regular por línea y para cada una muestra:
 * infija -> tokens -> postfija (Shunting Yard del laboratorio 2) -> árbol sintáctico.
 *
 * Uso:  java src/Main.java [archivo] [--png]
 */
public class Main {

    private static final String SEPARADOR = "=".repeat(72);

    public static void main(String[] args) throws IOException {
        String archivo = "expresiones.txt";
        boolean soloPng = false;

        for (String arg : args) {
            if (arg.equals("--png")) {
                soloPng = true;
            } else {
                archivo = arg;
            }
        }

        List<String> expresiones = leerExpresiones(archivo);
        if (expresiones.isEmpty()) {
            System.out.println("El archivo '" + archivo + "' no tiene expresiones.");
            return;
        }

        System.out.println("Laboratorio 3 — Árbol sintáctico de expresiones regulares");
        System.out.println("Archivo de entrada: " + archivo);
        System.out.println();

        List<Resultado> resultados = new ArrayList<>();
        for (int i = 0; i < expresiones.size(); i++) {
            Resultado r = procesar(i + 1, expresiones.get(i));
            if (r != null) {
                resultados.add(r);
            }
        }

        if (resultados.isEmpty()) {
            return;
        }

        exportarPng(resultados);

        if (soloPng) {
            return;
        }
        if (GraphicsEnvironment.isHeadless()) {
            System.out.println("Sin entorno gráfico disponible: no se abre la ventana.");
            return;
        }
        SwingUtilities.invokeLater(() -> new VentanaArbol(resultados).setVisible(true));
    }

    private static List<String> leerExpresiones(String archivo) throws IOException {
        List<String> expresiones = new ArrayList<>();
        for (String linea : Files.readAllLines(Path.of(archivo), StandardCharsets.UTF_8)) {
            String limpia = linea.trim();
            if (!limpia.isEmpty() && !limpia.startsWith("#")) {
                expresiones.add(limpia);
            }
        }
        return expresiones;
    }

    /** Ejecuta la cadena completa sobre una expresión e imprime cada paso. */
    private static Resultado procesar(int numero, String expresion) {
        System.out.println(SEPARADOR);
        System.out.println("Expresión " + numero + ": " + expresion);
        System.out.println(SEPARADOR);

        try {
            List<String> tokens = RegexShuntingYard.tokenizar(expresion);
            List<String> postfija = RegexShuntingYard.aPostfija(expresion);
            String postfijaTexto = RegexShuntingYard.postfijaComoTexto(postfija);

            Nodo directo = ArbolSintactico.construir(postfija, false);
            Nodo expandido = ArbolSintactico.construir(postfija, true);

            System.out.println("1. Tokens (concatenación explícita): " + String.join(" ", tokens));
            System.out.println("2. Postfija (Shunting Yard):         " + postfijaTexto);
            System.out.println("   Postorden del árbol:              " + ArbolSintactico.postorden(directo)
                    + (coincide(postfija, directo) ? "  ✓ coincide" : "  ✗ NO coincide"));
            System.out.println();

            Resultado r = new Resultado(numero, expresion, tokens, postfijaTexto, directo, expandido);

            if (r.tieneExtensiones()) {
                System.out.println("3. Árbol sintáctico directo (" + directo.cantidadNodos()
                        + " nodos, altura " + directo.altura() + "):");
                System.out.println(ArbolSintactico.enTexto(directo));
                System.out.println("4. Árbol con + y ? expandidos — r+ = r.r*, r? = r|ε ("
                        + expandido.cantidadNodos() + " nodos, altura " + expandido.altura() + "):");
            } else {
                System.out.println("3. Árbol sintáctico (" + expandido.cantidadNodos()
                        + " nodos, altura " + expandido.altura() + ") — sin + ni ? que expandir:");
            }
            System.out.println(ArbolSintactico.enTexto(expandido));

            return r;
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println();
            return null;
        }
    }

    /** El postorden del árbol sin expandir debe reproducir la postfija de entrada. */
    private static boolean coincide(List<String> postfija, Nodo directo) {
        StringBuilder esperado = new StringBuilder();
        for (String token : postfija) {
            esperado.append(ArbolSintactico.normalizar(token));
        }
        return esperado.toString().equals(ArbolSintactico.postorden(directo));
    }

    private static void exportarPng(List<Resultado> resultados) {
        VistaArbol vista = new VistaArbol();
        for (Resultado r : resultados) {
            try {
                vista.setArbol(r.arbolExpandido);
                vista.guardarPng(new File("arboles/arbol_" + r.numero + "_expandido.png"));
                if (r.tieneExtensiones()) {
                    vista.setArbol(r.arbolDirecto);
                    vista.guardarPng(new File("arboles/arbol_" + r.numero + "_directo.png"));
                }
            } catch (IOException e) {
                System.out.println("No se pudo guardar el PNG de la expresión " + r.numero
                        + ": " + e.getMessage());
            }
        }
        System.out.println("Imágenes guardadas en la carpeta arboles/");
    }
}
