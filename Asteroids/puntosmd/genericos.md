# Sesión 19 — Genéricos

## 1. Problema de la sesión 18

En el proyecto existen distintas clases que administran elementos:

- `Deposito`: almacena identificadores de asteroides.
- `World`: administra objetos del juego y coordina su ciclo de actualización.
- `Partida`: administra participantes, puntuaciones e historial.

Tienen en común que administran elementos almacenados, pero no necesariamente comparten el mismo propósito ni las mismas operaciones.

La necesidad de una abstracción genérica aparece cuando queremos reutilizar operaciones de almacenamiento sin perder la información de tipos.

## 2. Almacén sin genéricos

`AlmacenDeObjetos` utiliza `Object` para guardar cualquier elemento.

Esto permite mezclar objetos de diferentes clases, pero obliga a realizar conversiones explícitas al recuperar los elementos.

Al guardar un `Jugador` y después una `Puntuacion`, intentar recuperar el segundo como `Jugador` provoca `ClassCastException`.

El error aparece durante la ejecución.

## 3. Almacén genérico

Se implementó `Almacen<T>` para almacenar elementos de un tipo determinado.

Sus operaciones principales son:

- `guardar(T elemento)`.
- `obtener(int indice)`.
- `cuantos()`.
- `absorber(Almacen<T> otro)`.

El parámetro `T` permite reutilizar la clase con diferentes tipos, manteniendo la comprobación del compilador.

No es necesario realizar casts al recuperar los elementos.

El error de introducir un tipo incorrecto ahora se detecta durante la compilación.

## 4. Invariancia

Un `Almacen<Jugador>` no puede asignarse a una variable `Almacen<Object>`.

Si la asignación estuviera permitida, podríamos guardar cualquier objeto mediante la referencia de tipo `Object`, introduciendo elementos incompatibles en el almacén original.

La herencia entre los tipos de los elementos no implica herencia entre los tipos parametrizados.

## 5. Límites de tipos

Se creó la interfaz `Identificable`, que define el método `identificador()`.

Tanto `Jugador` como `Puntuacion` implementan este contrato.

Después se implementó:

`Registro<T extends Identificable>`

El límite permite que el registro utilice `identificador()` sin conocer la clase concreta del elemento.

El mismo `Registro` puede trabajar con jugadores y puntuaciones.

La restricción se utiliza para poder solicitar operaciones que no estarían disponibles para un tipo genérico sin límite.

## 6. Método genérico

Se implementó el método `etiquetar(List<T> elementos)`.

Su parámetro de tipo está declarado en el método porque la operación puede trabajar con listas de distintos tipos identificables.

Devuelve una lista inmutable de identificadores.

Se comprobó con listas de `Jugador` y `Puntuacion`.

## 7. Borrado de tipos

Se crearon dos almacenes:

- `Almacen<Jugador>`.
- `Almacen<Puntuacion>`.

Al consultar sus clases mediante `getClass()`, ambos devolvieron la misma clase en ejecución.

Esto ocurre porque Java realiza el borrado de tipos después de utilizar la información genérica durante la compilación.

Por este motivo no se puede crear directamente un arreglo de tipo `T` ni comprobar mediante `instanceof` un parámetro genérico concreto.

## 8. Errores de compilación

Registrar aquí los mensajes literales obtenidos al descomentar cada prueba:

### Prueba 1: tipo incorrecto al guardar

[PEGAR AQUÍ EL ERROR REAL]

### Prueba 2: invariancia en una asignación

[PEGAR AQUÍ EL ERROR REAL]

### Prueba 3: almacenes incompatibles en absorber

[PEGAR AQUÍ EL ERROR REAL]

## 9. Invariancia: respuesta personal

Si `Almacen<Jugador>` pudiera asignarse a `Almacen<Object>`, se podría introducir un objeto de cualquier clase mediante la segunda referencia.

Esto permitiría que el almacén original contuviera elementos que no fueran jugadores.

## 10. Borrado de tipos: predicción y resultado

**Predicción previa:** ambos almacenes devolverán la misma clase mediante `getClass()`, porque el parámetro genérico no permanece como parte de la clase en ejecución.

**Resultado obtenido:** [REGISTRAR EL RESULTADO REAL].

## 11. Abstracciones y límites del proyecto

`Almacen<T>` unifica operaciones generales de almacenamiento: guardar, recuperar y combinar elementos del mismo tipo.

`Registro<T extends Identificable>` añade una capacidad específica: buscar elementos por identificador.

No se sustituyó `World` por `Almacen<T>`, porque `World` no es simplemente un contenedor. También administra el ciclo de actualización y las bajas de los objetos.

Unificar clases por compartir una estructura de datos no siempre es conveniente. También deben considerarse sus responsabilidades y contratos.

## 12. Conclusión

Los genéricos permiten reutilizar código sin perder la comprobación de tipos.

Su ventaja principal es detectar errores durante la compilación, antes de que el programa llegue a ejecutarlos.

Los límites permiten solicitar operaciones adicionales sobre los elementos almacenados, mientras que el borrado de tipos explica por qué la información genérica no está disponible de la misma manera durante la ejecución.