# Sobreescritura y polimorfismo — Sesión 15

## 1. Sobreescritura

Se agregó descripcion() a EntidadMovil para proporcionar una descripción general de la posición.

Asteroide y Disparo sobrescriben ese método y utilizan super.descripcion() para extender la información del padre sin repetir las coordenadas.

También se sobrescribió toString() en Asteroide, Disparo, Estrella y Enemigo.

toString() proviene de Object, por lo que todas las clases lo heredan aunque no pertenezcan a la misma jerarquía.

Todas las sobreescrituras incluyen @Override.

## 2. Polimorfismo por herencia

Se implementó actualizarTodas(List<EntidadMovil> entidades).

El método recorre una lista de entidades móviles y ejecuta update() sin conocer las clases concretas.

En nuestro ejemplo, alcanza a Asteroide, Disparo y Enemigo.

No alcanza a Estrella porque esta no extiende EntidadMovil.

La versión que se ejecuta depende del objeto real al que apunta cada referencia. Esto es despacho dinámico.

## 3. Polimorfismo por interfaces

Los cuatro objetos implementan GameObject, directa o indirectamente.

Asteroide, Disparo y Enemigo heredan el contrato mediante EntidadMovil.

Estrella implementa GameObject directamente.

World puede actualizar los cuatro objetos sin conocer sus clases concretas.

El alcance de este polimorfismo es mayor porque depende de un contrato común que las cuatro clases cumplen.

## 4. Sobrecarga frente a sobreescritura

Se implementaron dos métodos sobrecargados:

- describir(EntidadMovil)
- describir(Asteroide)

Se utilizó una referencia declarada como EntidadMovil que apunta a un Asteroide.

### Predicción antes de ejecutar

[Escribir aquí mi predicción.]

### Resultado real

[Escribir aquí lo que realmente imprimió el programa.]

La sobrecarga es resuelta por el compilador utilizando el tipo declarado del argumento.

La sobreescritura es resuelta durante la ejecución utilizando el objeto real.

Cambiar el orden de las declaraciones de los métodos sobrecargados no modifica el resultado.

## 5. Cadena de instanceof

El Despachador reconocía Asteroide, Disparo y Estrella.

Cuando se agregó Enemigo, la cadena devolvió "desconocido" porque no se agregó una nueva condición.

Para incorporar el tipo nuevo habrían sido necesarias:

- Una importación.
- Tres líneas para agregar otra condición.

Total: cuatro líneas modificadas en Despachador.

El compilador no advertía que faltaba la condición.

Finalmente se eliminó Despachador y se utilizó toString() para obtener la descripción de cada objeto.

Con el despacho mediante sobrescritura no es necesario modificar una clase central cuando aparece un tipo nuevo.

## 6. Incorporación de Enemigo

Se creó Enemigo.java como una nueva subclase de EntidadMovil.

No fue necesario modificar:

- EntidadMovil.
- Asteroide.
- Disparo.
- Estrella.
- actualizarTodas().
- World.

La nueva clase implementó su comportamiento y su descripción.

## 7. Método final

Se conservó desplazar() como método protected final en EntidadMovil.

Esto prohíbe que las clases hijas sobrescriban el mecanismo común de desplazamiento, aunque sí pueden utilizarlo desde sus métodos update().

## 8. Reflexión

El polimorfismo permite agregar clases nuevas sin tener que modificar todo el código que utiliza los objetos.

Cada clase proporciona su propio comportamiento mediante los contratos y métodos que implementa.

Esto evita depender de una lista de tipos concretos que debe actualizarse manualmente cada vez que aparece una nueva clase.
