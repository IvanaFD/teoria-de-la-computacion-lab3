import java.util.List;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("Laboratorio 2 Teoría de la Computación");
        System.out.println();
        System.out.println("Escribe una expresión regular:");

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
            List<String> postfija = RegexShuntingYard.aPostfija(expresion);
            List<String> descripcion = RegexShuntingYard.describir(postfija);

            System.out.println("Expresión: " + expresion);
            System.out.println("Postfija:  " + RegexShuntingYard.postfijaComoTexto(postfija));
            System.out.println("Leyendo de derecha a izquierda:");
            for (int i = 0; i < descripcion.size(); i++) {
                System.out.println("  " + romano(i + 1) + ". " + descripcion.get(i));
            }
            System.out.println();
        } catch (RuntimeException e) {
            System.out.println("Error: " + e.getMessage());
            System.out.println();
        }
    }

    private static String romano(int numero) {
        int[] valores = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
        String[] simbolos = {"m", "cm", "d", "cd", "c", "xc", "l", "xl", "x", "ix", "v", "iv", "i"};

        String resultado = "";
        for (int i = 0; i < valores.length; i++) {
            while (numero >= valores[i]) {
                resultado += simbolos[i];
                numero -= valores[i];
            }
        }
        return resultado;
    }
}
