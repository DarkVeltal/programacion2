# Sesión 26 — Condiciones de carrera y sincronización

## 1. Predicción de la sesión 25

**Mi número predicho: 430,000**

**Resultado teórico esperado: 400,000**

Mi predicción superó el resultado esperado por 30,000 incrementos.

### Resultado experimental

En la ejecución normal obtuve:

| Intento | Resultado | Incrementos perdidos |
|---|---:|---:|
| 1 | 258,405 | 141,595 |
| 2 | 363,779 | 36,221 |
| 3 | 400,000 | 0 |
| 4 | 400,000 | 0 |
| 5 | 400,000 | 0 |

Tres de los cinco intentos terminaron con el resultado exacto.

Esto no significa que la carrera se haya corregido. El programa
sigue compartiendo un contador sin proteger la operación de incremento.

## 2. Reproducción de la condición de carrera

Dos hilos realizan 200.000 incrementos cada uno.

Resultado esperado: 400.000.

### Ejecución normal

| Intento | Resultado | Incrementos perdidos |
|---|---:|---:|
| 1 | 258,405 | 141,595 |
| 2 | 363,779 | 36,221 |
| 3 | 400,000 | 0 |
| 4 | 400,000 | 0 |
| 5 | 400,000 | 0 |

Intentos exactos: 3/5.

### Ejecución con -Xint

Se realizaron 50 intentos.

Intentos exactos: 0/50.

Los resultados oscilaron entre 175,217 y 293,749.
Todos perdieron incrementos.

### Interpretación

En ejecución normal, tres intentos produjeron el resultado
exacto, a pesar de que el contador no tenía protección.

Al ejecutar con -Xint, ninguno de los 50 intentos produjo
el resultado esperado.

Esto muestra que el comportamiento observable de una carrera
puede cambiar según las optimizaciones y condiciones de ejecución.

Un intento exacto no demuestra que la operación esté protegida.

## 3. Predicción sobre volatile

La predicción teórica es que volatile no corregirá la pérdida
de incrementos, porque proporciona visibilidad, pero no atomicidad.

Resultado observado:

La estrategia volatile produjo 299,100 en lugar de 400,000.
Se perdieron 100,900 incrementos.

Por lo tanto, volatile no resolvió la condición de carrera.

## 4. Tabla de las cinco estrategias

### Ejecución normal

| Estrategia | Resultado | Correcto | Tiempo |
|---|---:|---|---:|
| Sin proteger | 285,249 | No | 11.534 ms |
| volatile | 299,100 | No | 14.032 ms |
| synchronized | 400,000 | Sí | 15.768 ms |
| AtomicInteger | 400,000 | Sí | 11.736 ms |
| Cada hilo la suya | 400,000 | Sí | 4.817 ms |

### Ejecución con -Xint

| Estrategia | Resultado | Correcto | Tiempo |
|---|---:|---|---:|
| Sin proteger | 259,840 | No | 16.611 ms |
| volatile | 311,876 | No | 19.080 ms |
| synchronized | 400,000 | Sí | 99.302 ms |
| AtomicInteger | 400,000 | Sí | 56.215 ms |
| Cada hilo la suya | 400,000 | Sí | 1.814 ms |

Los tiempos pertenecen a entornos de ejecución diferentes
y no deben compararse directamente.

La quinta estrategia utiliza una variable local por hilo.
Cada hilo realiza 200,000 incrementos localmente y solamente
al terminar agrega su resultado al contador compartido.

Por eso realiza únicamente dos operaciones compartidas,
una por cada hilo.

Los tiempos corresponden a una sola ejecución y no permiten
establecer un rendimiento definitivo.

## 5. Visibilidad de las banderas

| Modo | Bandera | ¿El lector seguía vivo tras el aviso? |
|---|---|---|
| Normal | Sin volatile | true |
| Normal | Con volatile | false |
| -Xint | Sin volatile | false |
| -Xint | Con volatile | false |

En modo normal, el lector sin volatile seguía girando
después de dos segundos.

En modo interpretado, ambos lectores terminaron.

Esto no demuestra que la bandera normal sea segura.
Sin volatile no existe una garantía de visibilidad entre
los dos hilos. El resultado puede depender de las
condiciones de ejecución.

Con volatile sí existe una garantía de visibilidad.

## 6. Estado BLOCKED

| Hilo | Estado observado |
|---|---|
| Propietario del cerrojo | TIMED_WAITING |
| Hilo que espera | BLOCKED |

El propietario conserva el cerrojo mientras duerme.
El otro hilo no puede entrar al bloque synchronized hasta
que el propietario lo libere.

## 7. Orden de decisión

1. Evitar compartir datos: utilizar variables locales o copias independientes.
2. Compartir datos inmutables.
3. Utilizar clases que ya proporcionan operaciones atómicas.
4. Utilizar `synchronized` cuando las alternativas anteriores no sean adecuadas.

**¿Por cuál suele empezar la gente?**

Generalmente se empieza utilizando `synchronized`, porque parece la solución más directa cuando varios hilos necesitan acceder al mismo dato. Sin embargo, esto puede introducir bloqueos innecesarios y complicar el diseño.

**¿Por cuál conviene empezar?**

Conviene empezar por evitar compartir datos. Si cada hilo puede trabajar con sus propias variables o copias independientes, no existe competencia por modificar esos datos. Si es necesario compartir información, se debe preferir que sea inmutable y después considerar herramientas como `AtomicInteger` o `synchronized`, según las necesidades.

---

## 8. Aplicación al proyecto Asteroids

La operación considerada es guardar una partida mientras el juego continúa funcionando.

El hilo principal administra y modifica las entidades durante el ciclo de actualización, mientras que el worker necesita consultar sus datos para preparar el archivo de guardado.

| Dato compartido | ¿Quién lo lee? | ¿Quién lo modifica? | Estrategia elegida | Justificación |
|---|---|---|---|---|
| Coordenadas, radio y vidas de `Nave` | Worker mediante una copia | Hilo principal | No compartir instancias; utilizar una copia inmutable | El worker no necesita modificar la nave ni consultar directamente el objeto original. |
| Posiciones y estados de asteroides | Worker mediante una copia | Hilo principal | No compartir instancias; utilizar una colección de datos inmutables | Se evita que el worker lea posiciones mientras el juego las actualiza. |
| Posiciones y estados de enemigos | Worker mediante una copia | Hilo principal | No compartir instancias; utilizar una colección de datos inmutables | El guardado puede trabajar con una representación independiente de los enemigos. |
| Posiciones y estados de disparos | Worker mediante una copia | Hilo principal | No compartir instancias; utilizar una colección de datos inmutables | El worker solamente necesita conocer el estado de los disparos en el momento del guardado. |
| Colección de entidades de `World` | Worker mediante una copia independiente | Hilo principal | No compartir la colección original | Se evita modificar o recorrer simultáneamente la misma colección desde dos hilos. |

**Si se elige no compartir:**

- **¿Cuándo se entrega el resultado?**

  El hilo principal prepara una instantánea completa del estado de la partida y, una vez terminada, la entrega al worker. Así, el worker trabaja con los datos correspondientes a un instante concreto, aunque la partida continúe evolucionando.

- **¿Cómo se protege ese único momento compartido?**

  Se puede utilizar un mecanismo seguro de publicación, como un `Executor` o una cola concurrente. El worker recibe la instantánea una vez construida y no necesita acceder a los objetos originales del juego.

**Si se elige synchronized:**

No sería mi estrategia principal para este caso. Si fuera necesario proteger una operación breve de acceso a un dato compartido, utilizaría un cerrojo propio y protegería tanto las lecturas como las escrituras. Evitaría realizar operaciones de entrada/salida dentro del bloque, porque podrían mantener esperando al hilo principal durante demasiado tiempo.

---

## 9. Reflexión: ¿cómo se demuestra que una carrera está arreglada?

**¿Qué habría ocurrido si una prueba exigiera que el resultado fuera siempre 400,000?**

La prueba podría fallar cuando se pierden incrementos, pero también podría pasar en una ejecución donde, por casualidad, ambos hilos completaran sus operaciones sin perder ninguna suma.

Esto ocurrió en mi experimento: tres de los cinco intentos normales produjeron exactamente 400,000, a pesar de que el contador no tenía protección. Por lo tanto, una prueba que compruebe únicamente el resultado final podría dar una falsa sensación de seguridad.

**¿Por qué una prueba que pasa una vez no demuestra que la carrera esté solucionada?**

Porque el resultado depende de cómo se intercalen las operaciones de los hilos. Una ejecución puede producir el resultado esperado sin que exista ninguna garantía de atomicidad. Otras ejecuciones, con condiciones de planificación diferentes, pueden perder incrementos.

**¿Qué evidencia permite justificar que la solución es correcta?**

La solución debe estar respaldada por un mecanismo que garantice las propiedades necesarias del acceso concurrente, de acuerdo con el modelo de memoria de Java.

En este experimento, `synchronized` protege el incremento completo y `AtomicInteger.incrementAndGet()` proporciona una operación atómica. La estrategia de variables locales evita que los hilos compitan durante los incrementos y reduce el acceso compartido a una única operación por hilo.

Las pruebas repetidas y los experimentos con diferentes condiciones ayudan a detectar errores, pero la justificación principal debe provenir de las garantías que ofrece el mecanismo elegido, no de haber obtenido un resultado correcto una sola vez.

---

## 10. Tarea para la sesión 27: cola vacía

**¿Qué debería hacer un consumidor cuando la cola está vacía?**

Debería esperar hasta que otro hilo introduzca un elemento en la cola. No debería intentar extraer un elemento inexistente ni continuar como si la extracción hubiera sido exitosa.

**Si debe esperar, ¿cómo sería el bucle?**

Una primera aproximación sería comprobar continuamente si la cola tiene elementos:

```java
while (cola.estaVacia()) {
    // Esperar a que otro hilo introduzca un elemento.
}

Elemento elemento = cola.sacar();
```

Este pseudocódigo representa una espera activa (*busy waiting*): el consumidor vuelve a comprobar repetidamente la condición hasta que la cola deja de estar vacía.

**¿Qué está haciendo el procesador mientras ejecuta ese bucle?**

El procesador continúa ejecutando las comprobaciones de la condición, aunque no haya ningún elemento disponible. Por lo tanto, el hilo consume tiempo de CPU sin realizar trabajo útil.

Si la espera dura mucho tiempo, este mecanismo desperdicia recursos del procesador. Sería preferible utilizar un mecanismo que permita suspender temporalmente al consumidor y despertarlo cuando el productor introduzca un elemento.

La implementación de ese mecanismo queda pendiente para la sesión 27, sin modificar todavía la cola.