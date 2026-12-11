# Sesión 20 — Comprobación manual

## Compilación
- [ ] Compila con `javac -Xlint:all` sin errores.
- [ ] Ejecuta `ejercicios.sesion20.Orden` sin abrir una ventana.

## Orden natural
- [ ] `Puntuacion` implementa `Comparable<Puntuacion>`.
- [ ] Ordena los puntos de mayor a menor.
- [ ] Desempata por nombre.
- [ ] Usa `Integer.compare`, no una resta.
- [ ] `Ranking.ordenadas()` ordena una copia.

## Criterios externos
- [ ] `Ranking` tiene un Comparator por nombre.
- [ ] `Ranking` tiene un Comparator por puntos ascendentes.
- [ ] Los dos criterios producen órdenes diferentes sobre los mismos datos.
- [ ] Ordenar una copia no modifica la colección interna.

## Tres formas de comparación
- [ ] Se implementó el criterio por nombre con clase anónima.
- [ ] Se implementó con lambda.
- [ ] Se implementó con `Comparator.comparing` y referencia a método.
- [ ] Las tres listas resultantes son iguales.

## Cercanía a la nave
- [ ] Los enemigos se ordenan respecto a la nave en (400, 300).
- [ ] Se entiende por qué el criterio depende de información externa.

## TreeSet
- [ ] Se anotó la predicción antes de ejecutar.
- [ ] El conjunto con `PuntuacionSoloPuntos` tiene tamaño 1.
- [ ] El conjunto con `Puntuacion` tiene tamaño 2.
- [ ] Se entiende la relación entre `compareTo` y `equals`.

## Búsqueda y eliminación
- [ ] `posicionDe` busca sobre una lista ordenada.
- [ ] Se probó `binarySearch` sobre una lista desordenada con cuatro elementos.
- [ ] Se compararon los resultados con `indexOf`.
- [ ] `removeIf` elimina las puntuaciones inferiores al mínimo.