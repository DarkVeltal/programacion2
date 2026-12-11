# Modelo del dominio — Space Shooter

## 1. Clases identificadas

A partir del enunciado se identificaron cinco clases:

- Juego
- Nave
- Asteroide
- Disparo
- Marcador

Se descartó una clase Jugador porque representa a la persona que controla el juego y no tiene estado ni comportamiento independiente definido en el enunciado.

También se descartó Proyectil porque es un sinónimo de Disparo.

Conceptos como tamaño, dirección, vidas, puntuación, centro y borde se representan como atributos o estados de las clases correspondientes.

## 2. Tarjetas CRC

### Juego

**Responsabilidad principal:** Coordina la ejecución de la partida.

Responsabilidades:
- Mantener las entidades activas.
- Coordinar las actualizaciones.
- Gestionar las colisiones.
- Determinar cuándo termina la partida.

Colaboradores:
- Nave
- Asteroide
- Disparo
- Marcador
- GameCanvas

### Nave

**Responsabilidad principal:** Representa el vehículo controlado por el jugador.

Responsabilidades:
- Conservar posición y orientación.
- Desplazarse y girar.
- Crear disparos.
- Gestionar sus vidas.
- Controlar la invulnerabilidad temporal.
- Reaparecer en el centro.

Colaboradores:
- Disparo
- GameCanvas

### Asteroide

**Responsabilidad principal:** Modela un obstáculo móvil que puede fragmentarse.

Responsabilidades:
- Conservar posición, tamaño y dirección.
- Avanzar.
- Girar.
- Fragmentarse en asteroides más pequeños.

Colaboradores:
- GameCanvas

### Disparo

**Responsabilidad principal:** Modela el ciclo de vida de un proyectil.

Responsabilidades:
- Conservar posición y dirección.
- Desplazarse.
- Detectar cuándo sale de la pantalla.
- Indicar cuándo deja de estar activo.

Colaboradores:
- GameCanvas

### Marcador

**Responsabilidad principal:** Registra la puntuación de la partida.

Responsabilidades:
- Conservar los puntos acumulados.
- Registrar los puntos obtenidos al destruir asteroides.
- Proporcionar la puntuación para su visualización.

Colaboradores:
- Juego

## 3. Ubicación del estado

| Información | Clase responsable |
|---|---|
| Posición y orientación de la nave | Nave |
| Vidas restantes | Nave |
| Estado de invulnerabilidad | Nave |
| Posición, tamaño y dirección del asteroide | Asteroide |
| Posición y dirección del disparo | Disparo |
| Puntuación | Marcador |
| Colecciones de entidades activas | Juego |
| Estado general de la partida | Juego |

## 4. Mapa de colaboraciones

Juego --> Nave
Juego --> Asteroide
Juego --> Disparo
Juego --> Marcador
Juego --> GameCanvas

Nave --> Disparo
Nave --> GameCanvas

Asteroide --> GameCanvas

Disparo --> GameCanvas

### Alternativa en texto

Juego solicita servicios a Nave, Asteroide, Disparo y Marcador.
También utiliza GameCanvas para mostrar información de la partida.

Nave solicita servicios a Disparo porque crea proyectiles y utiliza GameCanvas para dibujarse.

Asteroide y Disparo utilizan GameCanvas para representarse.

Marcador es utilizado por Juego para consultar la puntuación.

GameCanvas no solicita servicios a ninguna de las clases del dominio.

## 5. Preguntas de comprobación

**¿Dónde vive la puntuación?**

En Marcador, porque acumular puntos es una responsabilidad independiente del movimiento de la nave.

**¿Quién decide que un disparo desapareció?**

Disparo detecta que salió de la pantalla. Juego se encarga de retirarlo de la colección de entidades activas.

**¿Quién sabe cuántas vidas quedan?**

Nave conserva las vidas restantes. Juego consulta esa cantidad para determinar si termina la partida.

## 6. Revisión del modelo por otra persona

Pendiente de realizar el intercambio con otro estudiante.

Preguntas que no pudo responder:

- Pendiente.
- Pendiente.
- Pendiente.

Cambios realizados a partir de la revisión:

Pendiente de revisión.

Si no se realizan cambios, se justificará por qué el modelo original resulta suficientemente claro.

## 7. Decisiones de diseño

Se mantuvieron separadas las responsabilidades de movimiento, puntuación y coordinación.

Las entidades controlan su propio estado y comportamiento. Juego coordina sus interacciones sin modificar directamente los atributos internos de las entidades.

Las vidas permanecen en Nave y la puntuación en Marcador para evitar duplicar información.

## 8. Relaciones UML establecidas en la sesión 11

Se definieron asociaciones cuando una clase conserva referencias a otras mediante campos.

Juego mantiene una Nave, un Marcador y colecciones de Asteroide y Disparo.

Se definieron dependencias cuando una clase utiliza otra temporalmente.

Nave utiliza Disparo para crear proyectiles y las entidades utilizan GameCanvas para dibujarse.

Asteroide también depende de su propia clase para crear instancias más pequeñas durante la fragmentación.

Estas decisiones se representan en diagrama.md.

## 9. Decisiones pendientes de implementación

- Incorporar una referencia a Nave en Juego.
- Incorporar una referencia a Marcador en Juego.
- Implementar las clases Asteroide, Disparo y Marcador.
- Implementar la fragmentación de asteroides.
- Comprobar que las relaciones del código coincidan con el diagrama.
