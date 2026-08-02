# Laboratorio 2 — Teoría de la Computación

Proyecto base en Java.

## Requisitos

JDK (no solo JRE). En Fedora:

```bash
sudo dnf install java-25-openjdk-devel
```

## Compilar y ejecutar

```bash
make run
```

O manualmente:

```bash
javac -d out src/Main.java
java -cp out Main
```

## Limpiar

```bash
make clean
```

## Estructura

```
.
├── Makefile
├── README.md
└── src/
    └── Main.java
```
