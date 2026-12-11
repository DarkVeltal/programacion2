# Hilos — Sesión 25

## 1. Respuestas de la tarea de la sesión 24

**Operaciones simultáneas**

El bucle principal puede actualizar y dibujar la partida mientras un worker carga los recursos de la siguiente pantalla o nivel.

**Consecuencia de una carga de cinco segundos**

Si la carga ocurre en el hilo principal, el juego deja de dibujar, actualizar y procesar entradas durante ese tiempo. Para el jugador parece que se congeló.

Si ocurre en un hilo independiente, el bucle principal puede continuar mientras la operación de carga se ejecuta.

**Datos compartidos**

Podrían compartir la colección de entidades de `World`, los recursos del nivel y la información del jugador. Si ambos hilos modifican o recorren simultáneamente una colección, puede producirse una excepción o un estado inconsistente.

## 2. Predicciones y resultados del experimento de fotogramas

### Predicción previa

- Carga en el mismo hilo: 0 fotogramas durante la carga.
- Carga en otro hilo: aproximadamente 30 fotogramas durante los 600 ms.

### Resultados reales

| Ejecución | Mismo hilo | Otro hilo |
|---|---:|---:|
| Primera | 0 | 20 |
| Segunda | 0 | 19 |
| Tercera | 0 | 19 |
| Cuarta | 0 | 19 |

La primera predicción se cumplió exactamente. La segunda se cumplió en el sentido de que el hilo principal continuó ejecutándose, aunque el número medido fue inferior a los 30 fotogramas previstos.

Esto se debe a que `Thread.sleep(20)` no garantiza una suspensión de exactamente 20 ms. La precisión de los temporizadores y la planificación del sistema operativo pueden prolongar el tiempo efectivo, al que también se suma el procesamiento del bucle.

### Interpretación

Cuando la carga se ejecuta en el hilo principal, este no puede continuar con el bucle de actualización y dibujo hasta que la carga termine.

Cuando la carga se ejecuta en otro hilo, el principal puede seguir ejecutando el bucle mientras el worker realiza su tarea.

## 3. Las dos formas de crear hilos

**Herencia de Thread**

La clase hereda de `Thread`, por lo que representa directamente un hilo y define su comportamiento sobrescribiendo `run()`.

Esta alternativa combina la tarea y el mecanismo de ejecución. Además, consume la posibilidad de heredar de otra clase.

**Implementación de Runnable**

La clase implementa `Runnable` y define únicamente la tarea en `run()`.

La ejecución queda abierta: otro objeto puede encargarse de ejecutarla mediante un `Thread`, el hilo actual o posteriormente un ejecutor.

**Preferencia**

Se prefiere `Runnable` cuando solo necesitamos representar una tarea, porque separa el trabajo que debe realizarse de la manera en que se ejecuta.

**Diferencia entre start() y run()**

`start()` inicia un hilo nuevo y provoca que Java ejecute su método `run()`.

Invocar `run()` directamente no inicia otro hilo: ejecuta el método en el hilo que realizó la llamada.

La prueba mostró que el objeto `Thread` permaneció en estado `NEW` antes y después de invocar directamente `run()`, y que la tarea se ejecutó en `main`.

## 4. Estados de un hilo

Los tres estados afirmables del ejercicio son:

| Momento | Estado |
|---|---|
| Antes de `start()` | `NEW` |
| Mientras ejecuta `Thread.sleep()` | `TIMED_WAITING` |
| Después de que `join()` termina | `TERMINATED` |

El conjunto de estados observados fue:

```text
[RUNNABLE, TIMED_WAITING]
```

Se obtuvo el mismo conjunto en las cuatro ejecuciones.

Se utiliza un `Set` porque interesa registrar los diferentes estados que fueron observados, sin repetirlos ni afirmar que aparecieron en un orden temporal fijo.

`RUNNABLE` puede representar un hilo ejecutándose o listo para ejecutarse. Java no distingue esos dos casos mediante un estado independiente.

## 5. Modificación concurrente

La prueba produjo correctamente:

```text
Se detectó ConcurrentModificationException.
Elementos recorridos antes del fallo: 100
La lista fue modificada desde otro hilo.
```

La excepción ocurrió cuando el hilo principal intentó continuar utilizando un iterador después de que otro hilo modificara estructuralmente la lista.

En el ejercicio de la sesión 18, el origen de la modificación podía localizarse dentro del mismo flujo de ejecución.

En esta sesión, la modificación procede de otra línea de ejecución. El código que recorre la colección puede no mostrar directamente quién está modificándola.

La `ConcurrentModificationException` no significa que Java haya protegido la lista. Es una detección de modificación incompatible con el iterador, no un mecanismo de sincronización.

**Regla para el proyecto:**

El bucle del juego corre en su hilo y solo él modifica los datos que administra. Un worker calcula o prepara un resultado y lo comunica para que el bucle principal lo procese cuando corresponda.

## 6. Resultado impredecible

Se ejecutaron cuatro programas completos, cada uno con tres intentos internos.

Los resultados fueron:

| Ejecución del programa | Intento 1 | Intento 2 | Intento 3 |
|---|---|---|---|
| Primera | B-A | B-A | B-A |
| Segunda | A-B | A-B | A-B |
| Tercera | B-A | A-B | A-B |
| Cuarta | B-A | A-B | A-B |

En cada caso, A-B representa doce caracteres `A` seguidos de doce caracteres `B`; B-A representa el orden inverso.

Todos los resultados tuvieron longitud 24 y conservaron las doce letras de cada hilo.

No se observó una alternancia carácter por carácter. El planificador permitió que cada hilo completara sus doce operaciones de escritura consecutivamente.

Esto también es un resultado válido: `StringBuffer` sincroniza cada operación individual, pero no obliga a que los dos bucles alternen.

Se utiliza `StringBuffer` porque sus operaciones de modificación están sincronizadas. Así se protege el contenido frente a escrituras concurrentes.

Sin embargo, la sincronización no determina qué hilo realizará primero cada escritura. El orden final puede variar.

No utilizar `sleep()` entre las escrituras evita introducir pausas artificiales en el experimento.

## 7. Reto del proyecto principal

### Operación elegida

Guardar una partida mientras el juego continúa funcionando.

Esta funcionalidad todavía no está implementada en `juego/`; se plantea como una posible incorporación futura.

### Datos que utilizaría el worker

- Coordenadas, radio y vidas de `Player`.
- Posiciones y estados de asteroides.
- Posiciones y estados de enemigos.
- Posiciones y estados de disparos.
- Información necesaria de la colección de entidades de `World`.

### Datos compartidos con el bucle principal

El hilo principal actualiza las posiciones y estados de las entidades mientras el worker necesita leerlos para preparar el guardado.

Por ello, el worker podría obtener información de diferentes instantes de la partida si lee directamente los objetos vivos.

La colección de entidades también debe tratarse con cuidado: el hilo principal es responsable de administrarla y actualizarla.

### Consecuencias de una terminación prematura

El archivo podría quedar incompleto o truncado. Si se sobrescribe directamente el último guardado, podría perderse una partida previamente válida.

Una alternativa futura sería escribir primero en un archivo temporal y sustituir el anterior solo después de completar correctamente el guardado.

## 8. Reflexión: qué significa que una prueba pase

Una prueba que pasa demuestra que, en esa ejecución y bajo esas condiciones, se obtuvo el resultado esperado.

No demuestra que un programa concurrente esté libre de errores de sincronización, que el orden de ejecución sea fijo o que nunca aparezca una condición de carrera.

Un error que aparece una vez de cada mil ejecuciones puede requerir repetir pruebas, variar las condiciones de ejecución, controlar los puntos de coordinación y comprobar las invariantes del programa.

La ausencia de un fallo en una prueba no demuestra por sí sola la ausencia del problema.

La prueba de esta sesión fue deliberadamente coordinada mediante `AtomicBoolean` para reproducir la modificación concurrente. En un programa real, no debemos depender de que aparezca una excepción para descubrir que el diseño es incorrecto.

## 9. Tarea para la sesión 26

**Situación:** dos hilos incrementan una misma puntuación 200.000 veces cada uno, partiendo de cero.

Resultado esperado:

400.000 puntos.

Mi predicción antes de ejecutar:

430k

Descomposición de `puntos = puntos + 1`:
