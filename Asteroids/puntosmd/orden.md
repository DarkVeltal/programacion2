# Sesión 20 — Comparable, Comparator, ordenamiento y búsqueda

## 1. Respuestas de la sesión 19

**a) Criterio de orden**

Las puntuaciones se ordenan de mayor a menor. Cuando dos jugadores tienen la misma puntuación, se utiliza el nombre como criterio de desempate.

**b) ¿Es el único criterio razonable?**

Para construir una tabla de posiciones, ordenar por puntos descendentes es el criterio principal. Sin embargo, también puede ser útil mostrar los mismos registros en orden alfabético o por puntos ascendentes. Esos criterios dependen de la presentación que se quiera obtener.

**c) ¿Dónde se implementan los criterios?**

El orden principal se implementa dentro de `Puntuacion`, mediante `Comparable`. Los criterios alternativos se implementan fuera de esa clase mediante objetos `Comparator`, administrados por `Ranking`.

## 2. Orden natural

La clase `Puntuacion` implementa `Comparable<Puntuacion>`.

Su método `compareTo` utiliza dos criterios:

1. Puntos en orden descendente, mediante `Integer.compare`.
2. Nombre en orden alfabético cuando los puntos coinciden.

El desempate es importante porque dos puntuaciones con el mismo número de puntos pueden pertenecer a jugadores diferentes.

## 3. Criterios externos

La clase `Ranking` define dos comparadores:

- `POR_NOMBRE`: orden alfabético por nombre.
- `POR_PUNTOS_ASCENDENTE`: orden por puntuación, de menor a mayor.

Estos criterios se pueden seleccionar según la presentación requerida sin modificar la clase `Puntuacion`.

Los métodos de ordenamiento trabajan sobre copias de la lista interna, por lo que no modifican los datos originales.

## 4. Ordenar enemigos por cercanía

La lista de enemigos se ordena según su distancia respecto a una nave situada en las coordenadas (400, 300).

Este criterio no puede formar parte del orden natural de `Enemigo`, porque la distancia depende de la posición de la nave. El método `compareTo(otro)` únicamente recibe otro enemigo y no recibe las coordenadas de la nave.

Por ello, el criterio debe proporcionarse desde fuera mediante un `Comparator`.

## 5. Predicción y resultado de TreeSet

**Predicción antes de ejecutar:**

- `TreeSet<PuntuacionSoloPuntos>`: tamaño esperado de 1.
- `TreeSet<Puntuacion>`: tamaño esperado de 2.

La primera clase compara únicamente los puntos. Por eso, dos puntuaciones de jugadores distintos con los mismos puntos se consideran equivalentes para el `TreeSet`, aunque `equals` las considere diferentes.

La segunda clase desempata por nombre. Su `compareTo` devuelve cero únicamente cuando coinciden los dos componentes que también compara `equals`.

**Resultado esperado al ejecutar:**

- Con `PuntuacionSoloPuntos`: tamaño 1.
- Con `Puntuacion`: tamaño 2.

**Resultado observado:** pendiente de ejecutar y comprobar.

La regla es que `compareTo` debe devolver cero exactamente en los mismos casos en que `equals` devuelve `true`, cuando se pretende mantener esa coherencia.

## 6. Búsqueda binaria

La búsqueda binaria requiere que la lista esté previamente ordenada con el mismo criterio de comparación utilizado durante la búsqueda.

En el programa se utiliza esta lista desordenada:

| Jugador | Puntos | `indexOf` esperado | `binarySearch` esperado |
|---|---:|---:|---:|
| Ana | 50 | 0 | -3 |
| Luis | 90 | 1 | 1 |
| Bea | 30 | 2 | 2 |
| Caro | 20 | 3 | 3 |

Los valores de `indexOf` representan la posición real de cada elemento en la lista. Los valores de `binarySearch` corresponden a la ejecución con los datos de este ejercicio.

La búsqueda binaria acierta con algunos elementos y falla con otros porque intenta aplicar sus decisiones sobre una lista que no cumple su precondición.

**Resultado observado:** pendiente de ejecutar y comprobar.

### Reflexión: ¿por qué es peor acertar algunas veces?

Un método que falla siempre permite detectar rápidamente que algo está mal. En cambio, una búsqueda binaria sobre datos desordenados puede devolver resultados correctos por casualidad.

Esto puede generar una falsa confianza: una prueba aislada podría pasar aunque el método esté mal utilizado. Por eso es necesario probar varios elementos y verificar que la lista cumple la condición de ordenamiento antes de buscar.

## 7. Eliminación con removeIf

El método `descartarPorDebajoDe` utiliza `removeIf` para eliminar las puntuaciones inferiores al mínimo establecido.

Esto evita escribir manualmente un recorrido con `Iterator`, comprobar cada elemento y llamar a `Iterator.remove()`. La condición de eliminación queda expresada directamente mediante un predicado.

En el ejercicio se descartan las puntuaciones inferiores a 30.

## 8. Reto: criterios de orden del ranking

**¿Cuál de los criterios merece ser el natural?**

El orden por puntos descendentes, con desempate por nombre, es el orden natural elegido para una tabla de ranking.

**¿Algún criterio depende de datos externos?**

Sí. Ordenar enemigos por cercanía depende de las coordenadas de la nave. Por tanto, ese criterio debe proporcionarse mediante un `Comparator`.

También los órdenes alternativos de las puntuaciones, como el alfabético y el ascendente, se reciben desde fuera.

**¿`compareTo` y `equals` son coherentes?**

Sí, en `Puntuacion`. El `record` compara el nombre y los puntos mediante `equals`. El `compareTo` compara primero los puntos y después el nombre. Por tanto, el resultado es cero exactamente cuando ambos componentes coinciden.

Esto se comprueba con el `TreeSet` del ejercicio.

## 9. Tarea: datos que el juego debería recordar

| Información | Formato propuesto | Motivo |
|---|---|---|
| Tabla de puntuaciones | JSON o CSV | Permite consultar jugadores, puntos y fechas. CSV también puede abrirse en una hoja de cálculo. |
| Configuración | JSON | Permite almacenar opciones como resolución, volumen y controles con nombres comprensibles. |
| Progreso y contenido desbloqueado | JSON | Permite representar niveles completados, objetos desbloqueados y otros datos relacionados. |

No se implementa persistencia en esta sesión. La finalidad es identificar qué información debe sobrevivir al cierre del programa y elegir formatos legibles por una persona.