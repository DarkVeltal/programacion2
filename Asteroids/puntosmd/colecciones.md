# Sesión 18 — Colecciones e iteradores

## 1. Casos de uso

| Caso | Estructura | Justificación |
|---|---|---|
| Historial de disparos | List | Conserva el orden y admite elementos repetidos. |
| Identificadores de mejoras | Set | Evita registrar varias veces el mismo identificador. |
| Puntuaciones de jugadores | Map | Asocia un jugador con su puntuación y permite consultar mediante una clave. |

## 2. Declaración por interfaz

En `Partida` se utilizaron tres estructuras:

- `List<String>` implementada mediante `ArrayList`.
- `Set<Jugador>` implementada mediante `LinkedHashSet`.
- `Map<Jugador, Integer>` implementada mediante `LinkedHashMap`.

La ventaja de declarar por interfaz es que podemos sustituir la implementación sin modificar el código que utiliza las operaciones generales de la colección.

Por ejemplo, podemos sustituir `ArrayList` por `LinkedList` conservando la declaración `List<String>`.

Se eligieron las implementaciones `Linked...` para conservar el orden de inserción durante los recorridos.

`HashSet` y `HashMap` no garantizan un orden de recorrido.

## 3. Igualdad y colecciones hash

Se comprobó que dos objetos `Jugador` pueden ser referencias diferentes y, al mismo tiempo, considerarse iguales mediante `equals()`.

Al intentar registrar dos jugadores con los mismos datos, el `Set` aceptó el primero y rechazó el segundo.

También se comprobó que el `Map` podía recuperar los puntos utilizando una referencia distinta, pero equivalente, a la utilizada al guardar la puntuación.

Esto depende de que `Jugador` implemente correctamente `equals()` y `hashCode()`.

## 4. Iteradores

Se utilizó `Iterator.remove()` para eliminar elementos mientras se recorría una colección.

El iterador permite eliminar el último elemento devuelto por `next()` y mantener correctamente el estado del recorrido.

La misma técnica se utilizó sobre un `Set` mediante el método `expulsarALosDeCero()`.

En el proyecto principal, `World` también administra las bajas de objetos durante las actualizaciones. Su mecanismo difiere las eliminaciones para evitar modificar directamente la colección durante su recorrido.

## 5. Protección de colecciones

Se compararon dos métodos:

- `historialSinProteger()` devuelve la colección interna.
- `historial()` devuelve una copia inmutable mediante `List.copyOf()`.

Al ejecutar `clear()` sobre la colección expuesta directamente, el historial interno queda vacío.

Al ejecutar `clear()` sobre la copia inmutable, se produce `UnsupportedOperationException` y el historial original permanece intacto.

`final` impide reasignar la referencia, pero no impide modificar el objeto al que apunta.

### Predicción previa

1. Al llamar a `clear()` sobre `historialSinProteger()`, el número de anotaciones será cero.
2. Al llamar a `clear()` sobre la copia devuelta por `historial()`, se producirá `UnsupportedOperationException` y el número de anotaciones seguirá siendo uno.

### Resultado esperado

Los resultados coinciden con ambas predicciones. Deben contrastarse con la salida obtenida durante la ejecución local.

## 6. Auditoría del proyecto

| Clase o componente | Colección o almacenamiento | Observación |
|---|---|---|
| `Juego` | `World` | Administra los objetos del juego; no se expone directamente una colección interna. |
| `Configuracion` | Lista de colores | Utiliza `List.of()`, que proporciona una lista inmutable. |
| `Deposito` (ejercicio de sesión 12) | `List<String>` | Conserva identificadores y devuelve una copia protegida. |
| `Partida` (ejercicio de sesión 18) | `List`, `Set`, `Map` | Mantiene sus colecciones encapsuladas; el método sin protección existe únicamente para la demostración. |

Esta auditoría se basa en las clases revisadas hasta la sesión 18. Las clases que no almacenan colecciones no necesitan aparecer en ella.

## 7. Conexión con la siguiente sesión

En el proyecto existen distintas clases que administran información:

- `Deposito` almacena identificadores de asteroides.
- `Partida` administra participantes y puntuaciones.
- `Juego` administra los objetos activos mediante `World`.

Tienen en común que encapsulan almacenamiento y proporcionan operaciones para trabajar con los elementos.

Si quisiéramos desarrollar una única clase genérica de almacenamiento, aparecería el problema de cómo representar y restringir los distintos tipos de datos y operaciones que necesita cada caso.

Este problema queda pendiente para la sesión 19.