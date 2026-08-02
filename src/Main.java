import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Laboratorio 2 Teoría de la Computación");
        System.out.println();
        System.out.println("Escribe una expresión:");

        Scanner sc = new Scanner(System.in);
        while (sc.hasNextLine()) {
            String linea = sc.nextLine().trim();
            if (!linea.isEmpty()) {
                mostrar(linea);
            }
        }
        sc.close();
    }

    private static void mostrar(String expresion) {
        try {
            List<String> postfija = ShuntingYard.aPostfija(expresion);
            double resultado = ShuntingYard.evaluarPostfija(postfija);

            System.out.println("Expresión: " + expresion);
            System.out.println("Postfija:  " + ShuntingYard.postfijaComoTexto(postfija));
            System.out.println("Resultado: " + formatear(resultado));
            System.out.println();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println();
        }
    }

    private static String formatear(double valor) {
        if (valor == Math.floor(valor) && !Double.isInfinite(valor)) {
            return String.valueOf((long) valor);
        }
        return String.valueOf(valor);
    }
}
