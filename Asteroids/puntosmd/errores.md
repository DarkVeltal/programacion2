
# Errores y diseño resistente — Sesión 16

## 1. Situaciones potencialmente problemáticas del proyecto

| Situación | Problema | Decisión |
|---|---|---|
| Marcador no encuentra un jugador y devuelve -1 | El valor puede entrar en operaciones aritméticas sin ser comprobado. | Convertido a JugadorDesconocidoException. |
| CargadorDeSprites no encuentra una imagen de la nave y devuelve null | El error puede pasar inadvertido y causar problemas posteriormente. | Convertido a ResourceException con contexto y causa. |
| No se encuentra el fondo decorativo | Es posible continuar sin la imagen. | Se captura y se registra mediante ultimoFallo(). |
| Constructor recibe velocidad inválida | Podría crearse un objeto en un estado incorrecto. | IllegalArgumentException. |
| Constructor recibe radio inválido | Podría romperse la invariante de la entidad. | IllegalArgumentException. |
| Deposito recibe null | Se introduciría un identificador inválido. | IllegalArgumentException. |
| Movimiento recibe null | La entidad no tendría una estrategia válida. | IllegalArgumentException. |

## 2. Excepción personalizada

Se creó JugadorDesconocidoException, que hereda de RuntimeException.

Guarda el nombre del jugador en un atributo privado y lo proporciona mediante jugador().

El catch utiliza ese atributo para registrar al jugador con cero puntos.

## 3. Conversión de errores

### Caso guiado: Marcador

Antes, puntosDeConCodigo() devolvía -1 si no encontraba al jugador.

Después, puntosDe() lanza JugadorDesconocidoException.

El método antiguo se conservó para comparar ambos comportamientos.

### Caso propio: sprite esencial de la nave

La versión inicial de cargarSpriteNave() capturaba ResourceException y devolvía null.

Se modificó para propagar una nueva ResourceException con información sobre el recurso necesario y conservar la excepción original como causa.

### Caso decorativo: sprite del fondo

Se conserva la recuperación mediante null porque el juego puede continuar sin el fondo.

Sin embargo, el error queda registrado mediante ultimoFallo(), por lo que la recuperación no es silenciosa.

## 4. Jerarquía de excepciones

Se comprobó que ResourceException puede capturarse mediante GameLabException porque es un subtipo.

También se comprobó que IllegalArgumentException pertenece a otra rama de RuntimeException.

Se verificó que un catch de GameLabException colocado antes que ResourceException impide compilar el segundo catch.

## 5. Política de recuperación

### Recurso esencial

El sprite de la nave es esencial. Si no se encuentra, la excepción se propaga con contexto y conserva su causa.

### Recurso decorativo

El fondo puede faltar sin impedir que se ejecute el juego. Se captura ResourceException, se registra y se permite continuar.

## 6. Try con recursos

Se implementó RegistroDePartida mediante AutoCloseable.

Se comprobaron dos situaciones:

- Ejecución normal.
- Ejecución interrumpida por IllegalStateException.

En ambos casos se ejecutó close().

En el segundo caso, close() se ejecutó antes de entrar al catch.

## 7. Justificación sobre la causa

La causa conserva la información de la excepción original.

Al envolver sin pasarla, se pierde la relación directa con el fallo que provocó el problema.

Conservarla permite consultar getCause() y analizar la cadena de errores sin perder el contexto de las capas inferiores.

## 8. Revisión de los catch

| Catch | Qué puede hacer |
|---|---|
| JugadorDesconocidoException | Registrar al jugador con cero puntos. |
| ResourceException en el cargador del fondo | Registrar el fallo y continuar sin el fondo. |
| ResourceException al cargar la nave | Añadir contexto y propagar. |
| ResourceException en Resistencia | Mostrar el error de recurso durante la prueba. |
| GameLabException en Resistencia | Comprobar la captura mediante el supertipo. |
| IllegalArgumentException en Resistencia | Identificar una ruta mal formada. |
| IllegalStateException en Resistencia | Mostrar la excepción provocada en el registro. |

Ningún catch está vacío.
