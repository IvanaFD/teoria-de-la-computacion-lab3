# Laboratorio 2 — Ejercicio 4

Implementación del algoritmo **Shunting Yard** para **expresiones regulares**:
las convierte a notación postfija (polaca inversa) y luego describe la expresión
leyendo la postfija de derecha a izquierda, imprimiendo un mensaje por símbolo.

Operadores:

| Símbolo | Operación | Precedencia |
|---------|-----------|-------------|
| `\|` | unión | 1 (menor) |
| `.` | concatenación | 2 |
| `*` | cerradura de Kleene | unario postfijo |
| `+` | cerradura positiva | unario postfijo |
| `?` | opcional | unario postfijo |

También acepta paréntesis. La concatenación puede escribirse explícita
(`a.b`) o implícita (`ab`): el programa inserta el `.` donde corresponde.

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

Escribe una expresión regular por línea y presiona Enter. `Ctrl+C` para salir.

```
Laboratorio 2 Teoría de la Computación

Escribe una expresión regular:
(a|b)*abb
Expresión: (a|b)*abb
Postfija:  ab|*a.b.b.
Leyendo de derecha a izquierda:
  i. Concatenación con
  ii. b de
  iii. Concatenación con
  iv. b de
  v. Concatenación con
  vi. a de
  vii. Kleene de
  viii. Unión con
  ix. b de
  x. a
```

Escribir la concatenación a mano da el mismo resultado:
`(a|b)*.a.b.b` también produce `ab|*a.b.b.`

Los paréntesis desbalanceados se reportan como error:

```
(a|b
Error: Parentesis desbalanceados
```

## Estructura

```
.
├── README.md
└── src/
    ├── Main.java               # lectura de expresiones y salida
    └── RegexShuntingYard.java  # tokenizar, aPostfija, describir
```

## Cómo funciona

1. **`tokenizar`** — separa la expresión carácter por carácter e inserta el `.`
   de la concatenación implícita: va un `.` cuando el token anterior cierra un
   operando (símbolo, `)`, `*`, `+`, `?`) y el siguiente abre uno (símbolo o `(`).
2. **`aPostfija`** — Shunting Yard: los símbolos pasan directo a la salida; los
   operadores binarios se apilan sacando primero los de precedencia mayor o igual;
   los unarios postfijos van directo a la salida porque su operando ya está ahí.
   Los paréntesis delimitan subexpresiones.
3. **`describir`** — recorre la postfija de derecha a izquierda y traduce cada
   token a un mensaje. El último símbolo (el más a la izquierda) se imprime solo,
   sin el "de".

## Ejemplos

| Expresión | Postfija |
|-----------|----------|
| `(a\|b)*abb` | `ab\|*a.b.b.` |
| `ab\|c` | `ab.c\|` — `.` tiene más precedencia que `\|` |
| `a\|b\|c` | `ab\|c\|` |
| `(a\|b)(c\|d)` | `ab\|cd\|.` |
| `(ab)*` | `ab.*` |
| `(0\|1)*1(0\|1)` | `01\|*1.01\|.` |
