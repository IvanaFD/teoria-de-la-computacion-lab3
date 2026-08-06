# Laboratorio 3 — Árbol sintáctico de expresiones regulares

Teoría de la Computación, CC2019 — Universidad del Valle de Guatemala

Toma el algoritmo **Shunting Yard** del laboratorio 2 (`RegexShuntingYard.java`,
sin modificaciones) y construye con su salida postfija un **árbol sintáctico**,
que se dibuja en pantalla con **Swing** (`javax.swing`, librería estándar del JDK)
y se exporta a PNG.

El programa lee un archivo de texto y procesa cada línea:

```
infija  →  tokens  →  postfija  →  árbol sintáctico  →  dibujo
```

## Requisitos

JDK 11 o superior **con soporte gráfico**. No hay dependencias externas: el dibujo
usa Swing, que viene en el JDK.

En Fedora, el paquete `java-*-openjdk-headless` **no** alcanza — no trae `javac` ni
las bibliotecas de AWT, así que el programa corre pero no abre ventana. Instalar:

```bash
sudo dnf install java-25-openjdk-devel
```

Para comprobar que el entorno gráfico está disponible:

```bash
rpm -q java-25-openjdk-devel        # debe estar instalado
find /usr/lib/jvm -name libawt_xawt.so | head -1   # debe encontrar la biblioteca
```

Sin entorno gráfico el programa avisa (`Sin entorno gráfico disponible: no se abre
la ventana`), imprime todos los pasos en consola y genera igual los PNG.

## Ejecutar

```bash
java src/Main.java
```

Usa `expresiones.txt` por defecto. Para otro archivo o para solo generar
imágenes sin abrir la ventana:

```bash
java src/Main.java mis_expresiones.txt
java src/Main.java expresiones.txt --png
```

Forma clásica (requiere `javac`, es decir el paquete `-devel`):

```bash
javac -d out src/*.java
java -cp out Main
```

La consola imprime cada paso y se abre una ventana con el árbol dibujado.
Los botones **< Anterior** / **Siguiente >** cambian de expresión, la casilla
**Expandir + y ?** alterna entre el árbol directo y el expandido, y
**Guardar PNG** escribe la imagen en `arboles/`.

## Convenciones de entrada

Para no depender de caracteres difíciles de teclear:

| Enunciado | Se escribe | Significado |
|-----------|------------|-------------|
| `ε` | `E` | cadena vacía (también se acepta `ε` directamente) |
| unión | `\|` | `a\|b` |
| concatenación | yuxtaposición o `.` | `ab` = `a.b` |
| cerradura de Kleene | `*` | `a*` |
| cerradura positiva | `+` | `a+` |
| opcional | `?` | `a?` |

`E` queda reservada como ε, así que no puede usarse como símbolo del alfabeto.
Los espacios se ignoran: `0? (1?)? 0*` y `0?(1?)?0*` son equivalentes.
En el archivo de entrada, las líneas vacías y las que empiezan con `#` se saltan.

## Expansión de `+` y `?`

El árbol se puede construir de dos formas. La expandida aplica las identidades:

| Extensión | Equivalente | Subárbol |
|-----------|-------------|----------|
| `r+` | `r . r*` | nodo `.` con `r` a la izquierda y `r*` a la derecha |
| `r?` | `r \| ε` | nodo `\|` con `r` a la izquierda y una hoja `ε` a la derecha |

Como `r+` duplica el subárbol `r`, la copia se hace con `Nodo.copia()` (copia
profunda) para que las dos ramas sean nodos independientes.

## Estructura

```
.
├── README.md
├── expresiones.txt             # las 4 expresiones del enunciado
├── arboles/                    # PNG generados
└── src/
    ├── RegexShuntingYard.java  # laboratorio 2, sin cambios: tokenizar y aPostfija
    ├── Nodo.java               # objeto que guarda cada nodo del árbol
    ├── ArbolSintactico.java    # postfija -> árbol, expansión de + y ?, dibujo en consola
    ├── VistaArbol.java         # JPanel que dibuja el árbol y exporta PNG
    ├── VentanaArbol.java       # JFrame con navegación entre expresiones
    ├── Resultado.java          # datos calculados de una expresión
    └── Main.java               # lee el archivo y ejecuta todo el flujo
```

## Cómo funciona

1. **`RegexShuntingYard.tokenizar`** — separa la expresión e inserta el `.` de la
   concatenación implícita.
2. **`RegexShuntingYard.aPostfija`** — Shunting Yard: `|` tiene precedencia 1 y `.`
   precedencia 2; `*`, `+` y `?` son unarios postfijos y pasan directo a la salida
   porque su operando ya está ahí.
3. **`ArbolSintactico.construir`** — recorre la postfija con una pila: cada símbolo
   se apila como hoja, cada operador binario desapila dos subárboles (el primero
   que sale es el hijo derecho) y cada unario desapila uno. Al final queda un solo
   nodo en la pila: la raíz. Si `expandir` es `true`, `+` y `?` se reescriben en vez
   de crear un nodo propio.
4. **`VistaArbol`** — asigna a cada nodo su coordenada `y` según la profundidad; las
   hojas ocupan columnas consecutivas y cada nodo interno se centra sobre sus hijos.
   Luego dibuja aristas y círculos con `Graphics2D`.

El recorrido en **postorden** del árbol devuelve exactamente la postfija de
entrada, que es la comprobación de que la construcción es correcta
(`ArbolSintactico.postorden`).

## Salida

### a) `(a*|b*)+`

```
1. Tokens (concatenación explícita): ( a * | b * ) +
2. Postfija (Shunting Yard):         a*b*|+
   Postorden del árbol:              a*b*|+  ✓ coincide

3. Árbol sintáctico directo (6 nodos, altura 4):
+
└── |
    ├── *
    │   └── a
    └── *
        └── b

4. Árbol con + y ? expandidos — r+ = r.r*, r? = r|ε (12 nodos, altura 5):
.
├── |
│   ├── *
│   │   └── a
│   └── *
│       └── b
└── *
    └── |
        ├── *
        │   └── a
        └── *
            └── b
```

![Árbol de (a*|b*)+](arboles/arbol_1_expandido.png)

### b) `((E|a)|b*)*`

```
1. Tokens (concatenación explícita): ( ( E | a ) | b * ) *
2. Postfija (Shunting Yard):         Ea|b*|*
   Postorden del árbol:              εa|b*|*  ✓ coincide

3. Árbol sintáctico (7 nodos, altura 4) — sin + ni ? que expandir:
*
└── |
    ├── |
    │   ├── ε
    │   └── a
    └── *
        └── b
```

![Árbol de ((E|a)|b*)*](arboles/arbol_2_expandido.png)

### c) `(a|b)*abb(a|b)*`

```
1. Tokens (concatenación explícita): ( a | b ) * . a . b . b . ( a | b ) *
2. Postfija (Shunting Yard):         ab|*a.b.b.ab|*.
   Postorden del árbol:              ab|*a.b.b.ab|*.  ✓ coincide

3. Árbol sintáctico (15 nodos, altura 7) — sin + ni ? que expandir:
.
├── .
│   ├── .
│   │   ├── .
│   │   │   ├── *
│   │   │   │   └── |
│   │   │   │       ├── a
│   │   │   │       └── b
│   │   │   └── a
│   │   └── b
│   └── b
└── *
    └── |
        ├── a
        └── b
```

![Árbol de (a|b)*abb(a|b)*](arboles/arbol_3_expandido.png)

### d) `0?(1?)?0*`

```
1. Tokens (concatenación explícita): 0 ? . ( 1 ? ) ? . 0 *
2. Postfija (Shunting Yard):         0?1??.0*.
   Postorden del árbol:              0?1??.0*.  ✓ coincide

3. Árbol sintáctico directo (9 nodos, altura 5):
.
├── .
│   ├── ?
│   │   └── 0
│   └── ?
│       └── ?
│           └── 1
└── *
    └── 0

4. Árbol con + y ? expandidos — r+ = r.r*, r? = r|ε (12 nodos, altura 5):
.
├── .
│   ├── |
│   │   ├── 0
│   │   └── ε
│   └── |
│       ├── |
│       │   ├── 1
│       │   └── ε
│       └── ε
└── *
    └── 0
```

![Árbol de 0?(1?)?0*](arboles/arbol_4_expandido.png)

## Manejo de errores

Las expresiones inválidas se reportan y el programa continúa con la línea
siguiente:

| Entrada | Mensaje |
|---------|---------|
| `(a\|b` | `Error: Parentesis desbalanceados` |
| `a\|b)` | `Error: Parentesis desbalanceados` |
| `\|a` | `Error: Faltan operandos para el operador '\|'` |
| `ab\|` | `Error: Faltan operandos para el operador '\|'` |
| `()` | `Error: Expresión vacía: no hay nada que construir` |

## Ramas del repositorio

| Rama | Contenido |
|------|-----------|
| `main` | **Este ejercicio** — árbol sintáctico (laboratorio 3) |
| `ejercicio1-lab3` | Igual que `main`, se conserva con el nombre del ejercicio |
| `ejercicio3-lab2` | Lab 2 — Shunting Yard para expresiones aritméticas |
| `ejercicio4-lab2` | Lab 2 — Shunting Yard para expresiones regulares |

Las ramas `ejercicio3-lab2` y `ejercicio4-lab2` vienen del laboratorio anterior y se
dejan solo como referencia consultable.
