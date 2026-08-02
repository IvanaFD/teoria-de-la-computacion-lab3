# Laboratorio 2 — Teoría de la Computación

Cada ejercicio del laboratorio vive en su propia rama. Esta rama (`main`) solo
contiene este README con la guía de navegación.

## Organización

| Rama | Ejercicio | Contenido |
|------|-----------|-----------|
| `main` | — | Este README |
| `ejercicio3` | 3 | Shunting Yard para expresiones aritméticas (`+ - * /`) |
| `ejercicio4` | 4 | Shunting Yard para expresiones regulares (`\| . * + ?`) |

## Cómo ver un ejercicio

```bash
git checkout ejercicio3   # o ejercicio4
```

Cada rama trae su propio README con requisitos, instrucciones de ejecución y
ejemplos de uso.

## Requisitos

JDK 11 o superior. En Fedora:

```bash
sudo dnf install java-25-openjdk-devel
```

## Ejecutar

Igual en las dos ramas, desde la raíz del proyecto:

```bash
java src/Main.java
```

`Ctrl+C` para salir.

## Resumen de cada ejercicio

### Ejercicio 3 — Expresiones aritméticas

Convierte una expresión infija a postfija (RPN) y la evalúa.
Operadores `+ - * /` y paréntesis.

```
Expresión: 3 + 4 * 2
Postfija:  3 4 2 * +
Resultado: 11
```

### Ejercicio 4 — Expresiones regulares

Convierte una expresión regular a postfija y la describe leyendo la postfija
de derecha a izquierda, un mensaje por símbolo. Operadores `|` (unión),
`.` (concatenación, explícita o implícita), `*` (Kleene), `+`, `?` y paréntesis.

```
Expresión: (a|b)*abb
Postfija:  ab|*a.b.b.
Leyendo de derecha a izquierda:
  i. Concatenación con
  ii. b de
  ...
  x. a
```
