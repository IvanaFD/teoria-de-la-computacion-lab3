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

El programa muestra varios ejemplos y luego entra en modo interactivo:
escribe una expresión por línea y presiona Enter. Línea vacía para salir.

```
3 + 4 * 2  ->  postfija: 3 4 2 * +  ->  resultado: 11.0
```

## Estructura

```
.
├── README.md
└── src/
    ├── Main.java          # ejemplos + modo interactivo
    └── ShuntingYard.java  # tokenizar, aPostfija, evaluarPostfija
```
