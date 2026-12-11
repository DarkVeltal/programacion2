# Contratos e interfaces — Sesión 13

## 1. GameObject

`GameObject` es el contrato proporcionado por GameLab. Exige que un objeto implemente `update()` y `draw(GameCanvas canvas)`. `World` puede administrar implementaciones diferentes sin conocer sus clases concretas.

## 2. Efimero

`Efimero` es un contrato propio que declara `debeDesaparecer()`. Lo implementan `Asteroide` y `Disparo`, porque pueden salir de la pantalla. `Estrella` no lo implementa porque regresa al inicio al alcanzar el borde y no debe retirarse.

## 3. Juego y World

`Juego` mantiene un único `World` y recibe objetos mediante `agregar(GameObject objeto)`. La actualización y el dibujo se delegan a `World`.

El método `retirarSiDebeDesaparecer(GameObject objeto)` comprueba si el objeto también implementa `Efimero`. Si cumple el contrato y debe desaparecer, solicita su eliminación del mundo.

## 4. Recuento de cambios

Antes de `World`, agregar un tercer tipo requería modificar cinco lugares de `Juego`: una lista, un método de inserción, un bucle de actualización, un bucle de dibujo y el conteo total. El recuento de referencia fue de 11 líneas en cinco lugares.

Después de utilizar `World` y `GameObject`, no es necesario modificar `Juego` para incorporar otro tipo compatible: se agrega una instancia mediante el método existente.

## 5. Estrella

`Estrella` implementa `GameObject`, pero no `Efimero`. No necesita afirmar que puede desaparecer; simplemente vuelve a la coordenada inicial al alcanzar el borde. Se creó como archivo nuevo sin modificar la lógica de administración de `Juego`.

## 6. Reflexión

`World` puede administrar clases que no conocía al ser programado porque depende de un contrato común (`GameObject`) y no de implementaciones concretas.
