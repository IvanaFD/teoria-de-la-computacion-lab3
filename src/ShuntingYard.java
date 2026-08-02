import java.util.ArrayList;
import java.util.List;
import java.util.Stack;

public class ShuntingYard {

    private static int precedencia(char op) {
        if (op == '+' || op == '-') {
            return 1;
        }
        if (op == '*' || op == '/') {
            return 2;
        }
        return 0;
    }

    private static boolean esOperador(char c) {
        return c == '+' || c == '-' || c == '*' || c == '/';
    }

    public static List<String> tokenizar(String expresion) {
        List<String> tokens = new ArrayList<>();
        int i = 0;

        while (i < expresion.length()) {
            char c = expresion.charAt(i);

            if (c == ' ') {
                i++;
            } else if (Character.isDigit(c) || c == '.') {
                String numero = "";
                while (i < expresion.length()
                        && (Character.isDigit(expresion.charAt(i)) || expresion.charAt(i) == '.')) {
                    numero += expresion.charAt(i);
                    i++;
                }
                tokens.add(numero);
            } else if (esOperador(c) || c == '(' || c == ')') {
                tokens.add(String.valueOf(c));
                i++;
            } else {
                throw new IllegalArgumentException("Caracter no valido: " + c);
            }
        }

        return tokens;
    }

    public static List<String> aPostfija(String expresion) {
        List<String> salida = new ArrayList<>();
        Stack<String> pila = new Stack<>();

        for (String token : tokenizar(expresion)) {
            char c = token.charAt(0);

            if (Character.isDigit(c) || (token.length() > 1 && c == '.')) {
                salida.add(token);
            } else if (esOperador(c)) {
                while (!pila.isEmpty()
                        && esOperador(pila.peek().charAt(0))
                        && precedencia(pila.peek().charAt(0)) >= precedencia(c)) {
                    salida.add(pila.pop());
                }
                pila.push(token);
            } else if (c == '(') {
                pila.push(token);
            } else if (c == ')') {
                while (!pila.isEmpty() && !pila.peek().equals("(")) {
                    salida.add(pila.pop());
                }
                if (pila.isEmpty()) {
                    throw new IllegalArgumentException("Parentesis desbalanceados");
                }
                pila.pop();
            }
        }

        while (!pila.isEmpty()) {
            if (pila.peek().equals("(")) {
                throw new IllegalArgumentException("Parentesis desbalanceados");
            }
            salida.add(pila.pop());
        }

        return salida;
    }

    public static double evaluarPostfija(List<String> postfija) {
        Stack<Double> pila = new Stack<>();

        for (String token : postfija) {
            char c = token.charAt(0);

            if (token.length() == 1 && esOperador(c)) {
                if (pila.size() < 2) {
                    throw new IllegalArgumentException("Expresion mal formada");
                }
                double b = pila.pop();
                double a = pila.pop();

                switch (c) {
                    case '+':
                        pila.push(a + b);
                        break;
                    case '-':
                        pila.push(a - b);
                        break;
                    case '*':
                        pila.push(a * b);
                        break;
                    case '/':
                        if (b == 0) {
                            throw new ArithmeticException("Division entre cero");
                        }
                        pila.push(a / b);
                        break;
                }
            } else {
                pila.push(Double.parseDouble(token));
            }
        }

        if (pila.size() != 1) {
            throw new IllegalArgumentException("Expresion mal formada");
        }

        return pila.pop();
    }

    public static double evaluar(String expresion) {
        return evaluarPostfija(aPostfija(expresion));
    }

    public static String postfijaComoTexto(List<String> postfija) {
        return String.join(" ", postfija);
    }
}
