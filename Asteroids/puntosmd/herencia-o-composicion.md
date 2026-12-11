# Herencia frente a composición — Sesión 14

## 1. Reutilización mediante herencia

Se creó EntidadMovil como clase abstracta.

Contiene las coordenadas x e y y proporciona el método protegido desplazar().

Asteroide y Disparo heredan de esta clase mediante extends.

Ambas clases siguen implementando Efimero, además de cumplir el contrato GameObject heredado de EntidadMovil.

Los campos de EntidadMovil son privados para conservar el encapsulamiento.

## 2. Código reutilizado

En las clases originales se repetían:

- Las declaraciones de las coordenadas x e y.
- Las asignaciones de las coordenadas en los constructores.
- Los métodos de consulta de las coordenadas.

Se centralizaron estos elementos en EntidadMovil.

Con el formato utilizado, desaparecieron 14 líneas de las clases hijas: cuatro declaraciones de campos, cuatro asignaciones y seis líneas de métodos de consulta.

Los métodos update() permanecieron en ambas clases, pero ahora utilizan desplazar() para modificar la posición.

## 3. Prueba del es un

Un asteroide es una entidad móvil.

Un disparo es una entidad móvil.

La relación resulta natural porque ambos tienen una posición y se desplazan.

## 4. EntidadZigzag

Se creó una clase EntidadZigzag que hereda de EntidadMovil.

Implementa su propio movimiento alternando la dirección vertical cada cierta cantidad de pasos.

La clase padre no tuvo que modificarse porque proporciona una operación general de desplazamiento.

Esto demuestra que una nueva especialización puede añadirse sin modificar el estado común.

Sin embargo, crear una subclase distinta no permite cambiar el comportamiento de una instancia existente durante la ejecución.

## 5. Reutilización mediante composición

Se creó la interfaz Movimiento con el método aplicar(Entidad entidad).

Se implementaron dos estrategias:

- MovimientoRecto.
- MovimientoZigzag.

La clase Entidad contiene una referencia a Movimiento y delega en ella su actualización.

El atributo movimiento no es final porque debe poder sustituirse durante la ejecución.

## 6. Cambio de comportamiento en ejecución

Se creó una Entidad inicialmente configurada con MovimientoRecto.

Después de tres actualizaciones se sustituyó su estrategia por MovimientoZigzag.

La misma instancia continuó existiendo y cambió su trayectoria.

Esto demuestra que la composición permite sustituir un componente sin reemplazar el objeto que lo utiliza.

## 7. Respuestas al reto

### ¿Cuál tiene menos líneas?

La versión con herencia es más compacta para compartir el estado y el desplazamiento de las entidades móviles.

La versión con composición requiere más clases porque separa las estrategias de movimiento.

### ¿Cuál admite un movimiento nuevo sin tocar nada existente?

La composición permite agregar una nueva implementación de Movimiento sin modificar Entidad ni las estrategias anteriores.

La herencia también permite agregar una nueva subclase, pero cada tipo queda ligado a su comportamiento especializado.

### ¿Cuál permite cambiar el movimiento de una instancia?

La composición, porque el atributo Movimiento puede sustituirse mediante cambiarMovimiento().

### ¿Cuál elegiría para el proyecto?

Utilizaría herencia para compartir el estado y las operaciones comunes de Asteroide y Disparo.

Utilizaría composición cuando una entidad necesite intercambiar su estrategia de movimiento durante la partida.

## 8. Reflexión

La herencia facilita compartir estado y comportamiento, pero puede resultar rígida cuando las variantes del comportamiento necesitan cambiar durante la ejecución.

La composición permite sustituir componentes sin reemplazar al objeto principal.

Por eso conviene elegir la relación según el comportamiento que se necesita, en lugar de utilizar herencia únicamente para evitar repetir código.
