# Identidad e igualdad — Sesión 17

## 1. Decisión sobre la igualdad de Jugador

Se decidió que dos jugadores son iguales cuando coinciden su nombre y su número de camiseta.

Se eligieron estos campos porque ambos identifican al jugador dentro del dominio del ejercicio.

Los dos atributos son inmutables después de construir el objeto.

## 2. Diferencia entre == y equals()

Se crearon dos instancias independientes:

Jugador ana1 = new Jugador("Ana", 7);
Jugador ana2 = new Jugador("Ana", 7);

Con == se compara si ambas referencias apuntan al mismo objeto.

Con equals() se compara si los objetos representan el mismo jugador según los campos elegidos.

Resultado esperado:

- ana1 == ana2: false.
- ana1.equals(ana2): true.

## 3. Caché de Integer

Se compararon dos objetos Integer con valor 100 y dos con valor 1000.

El JDK reutiliza objetos Integer para valores entre -128 y 127.

Por eso las dos referencias de valor 100 pueden apuntar al mismo objeto.

Para 1000, el comportamiento habitual es que se creen objetos independientes.

La comparación mediante equals() devuelve true en ambos casos porque los valores numéricos coinciden.

## 4. Primera prueba: equals sin hashCode

Se implementó equals() en Jugador sin sobrescribir hashCode().

### Resultados

- guardado.equals(buscado): true.
- contains(buscado): [anotar resultado].
- hashCode de guardado: [anotar].
- hashCode de buscado: [anotar].

La colección puede no encontrar un objeto que considera igual porque primero utiliza hashCode() para determinar dónde buscar.

## 5. Segunda prueba: equals y hashCode

Se implementó hashCode() utilizando exactamente los mismos campos de equals():

- nombre.
- numero.

### Resultados

- guardado.equals(buscado): true.
- contains(buscado): true.
- Ambos objetos tienen el mismo hashCode().

La colección reconoce correctamente el objeto equivalente.

## 6. JugadorMutable

### Predicción anterior a la ejecución

- contains() antes del cambio: [predicción].
- contains() después del cambio: [predicción].
- remove() después del cambio: [predicción].

### Resultado real

- contains() antes del cambio: true.
- contains() después del cambio: false.
- remove() después del cambio: false.
- size(): 1.

Al modificar un campo utilizado por equals() y hashCode(), el objeto deja de poder localizarse en la ubicación donde fue almacenado.

Conclusión: los campos utilizados en equals() no deben cambiar mientras el objeto permanezca en una colección hash.

## 7. Puntuacion como record

Se convirtió Puntuacion en un record.

Se comprobaron automáticamente:

- equals().
- hashCode().
- toString().

Al introducir dos puntuaciones con los mismos componentes en un conjunto, el tamaño resultó ser uno.

No fue necesario implementar manualmente los métodos de igualdad.

## 8. Advertencia del compilador

Se compiló Jugador con equals() pero sin hashCode().

Con javac a secas no se mostró ninguna advertencia.

Con javac -Xlint:all apareció una advertencia indicando que se sobrescribió equals() sin sobrescribir hashCode().

Después se agregó hashCode() y se volvió a compilar.

No se utilizó SuppressWarnings.

## 9. Reto: ¿podría Jugador ser un record?

Sí, porque sus componentes son inmutables y representan los datos utilizados para determinar su igualdad.

No sería adecuado si necesitara extender otra clase, almacenar estado de instancia adicional o modificar sus componentes durante su vida.

## 10. Reto: mismo número, distinto nombre

La implementación original utiliza nombre y número.

Si solamente se considerara el número, dos jugadores con el mismo número serían iguales aunque sus nombres fueran diferentes.

Para esa versión, equals() y hashCode() tendrían que utilizar solamente numero.

Decisión final: se conserva nombre y número porque ambos forman la identidad definida para este ejercicio.

## 11. Reflexión

Un error de igualdad puede permanecer mucho tiempo en un programa porque no necesariamente produce excepciones ni errores de compilación.

Las pruebas de igualdad directa pueden funcionar mientras que las búsquedas en colecciones hash fallan silenciosamente.

Por eso es necesario comprobar equals() y hashCode() conjuntamente.
