# Laboratorio 2 — Teoría de la Computación

Implementación del algoritmo **Shunting Yard**: convierte expresiones aritméticas
infijas a notación postfija (RPN) y las evalúa.

Operadores: `+` `-` `*` `/` y paréntesis.

## Requisitos

JDK 11 o superior. En Fedora:

```bash
sudo dnf install java-25-openjdk-devel
```

## Ejecutar

Forma corta (JDK 11+, sin compilar):

```bash
java src/Main.java
```

Forma clásica (compilar y luego correr):

```bash
javac -d out src/*.java
java -cp out Main
```

## Uso

Escribe una expresión por línea y presiona Enter. `Ctrl+C` para salir.

```
Laboratorio 2 Teoría de la Computación

Escribe una expresión:
3 + 4 * 2
Expresión: 3 + 4 * 2
Postfija:  3 4 2 * +
Resultado: 11

(1 + 2) * (3 + 4)
Expresión: (1 + 2) * (3 + 4)
Postfija:  1 2 + 3 4 + *
Resultado: 21
```

Los resultados enteros se muestran sin decimales; `10 / 4` da `2.5`.

Errores manejados: paréntesis desbalanceados, carácter inválido,
división entre cero y expresión mal formada.

```
5/0
Error: Division entre cero
```

## Estructura

```
.
├── README.md
└── src/
    ├── Main.java          # lectura de expresiones y salida
    └── ShuntingYard.java  # tokenizar, aPostfija, evaluarPostfija
```

## Cómo funciona

1. **`tokenizar`** — separa la expresión en números (multidígito y decimales),
   operadores y paréntesis.
2. **`aPostfija`** — Shunting Yard: los números pasan directo a la salida y los
   operadores se apilan, sacando primero los de precedencia mayor o igual
   (todos son asociativos por la izquierda). Los paréntesis delimitan subexpresiones.
3. **`evaluarPostfija`** — recorre la RPN con una pila: cada operador saca dos
   operandos y apila el resultado.
