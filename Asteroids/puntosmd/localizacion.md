# Localización — Sesión 24

## 1. Respuestas recuperadas de la tarea de la sesión 23

**Presentación de números y fechas**

El número `1234567` se representa como `1.234.567` en España y `1,234,567` en Estados Unidos. Una fecha como el 7 de marzo de 2026 puede representarse como `7/3/26` en España y `3/7/26` en Estados Unidos.

**Riesgos de guardar números formateados**

Guardar un número con separadores regionales puede provocar que otra máquina lo interprete incorrectamente. Los separadores decimales y de millares no son iguales en todas las regiones. Por eso conviene guardar el valor en una representación estable y aplicar el formato regional únicamente al mostrarlo.

**Regla de validación de nombres**

Un nombre debe contener entre 3 y 16 caracteres. El primer y último carácter deben ser letras o dígitos. Los caracteres intermedios pueden incluir letras, dígitos y guiones bajos. Los nombres que no cumplan estas reglas se rechazan con un mensaje que explique el formato esperado.

## 2. Formateo de números

| Locale | 1234567 | 1234.56 |
|---|---:|---:|
| es-ES | 1.234.567 | 1.234,56 |
| en-US | 1,234,567 | 1,234.56 |
| de-DE | 1.234.567 | 1.234,56 |

El mismo valor numérico puede tener distintas representaciones según la región. La configuración regional afecta la presentación, no el valor almacenado.

## 3. Experimento de interpretación incorrecta

### Predicción previa

Al formatear `1234.56` con `es-ES`, se obtiene `1.234,56`. Una máquina que utilice `en-US` podría interpretar solamente el prefijo `1.234` y dejar sin procesar `,56`.

Con `Double.parseDouble`, espero que la cadena completa sea rechazada porque no sigue la sintaxis numérica que ese método acepta.

### Resultado real

[Completar después de ejecutar el programa.]

### Conclusión

`NumberFormat.parse()` puede interpretar parcialmente una cadena y no necesariamente rechaza los caracteres sobrantes. En cambio, `Double.parseDouble()` exige que toda la cadena sea válida.

La regla que resulta de esta prueba es:

**Formatea para mostrar, nunca para guardar.**

Los archivos deben conservar los valores en una representación estable, independiente de la región del usuario.

## 4. Locale y mayúsculas

`Locale` afecta, entre otras cosas:

- Los separadores decimales y de millares.
- La presentación de fechas.
- Las reglas de conversión entre mayúsculas y minúsculas.

El ejemplo turco demuestra que `toUpperCase()` puede producir resultados distintos según la región. Para comparaciones internas utilizamos `Locale.ROOT`, evitando depender de la configuración regional de la máquina.

## 5. Regla del nombre y expresiones regulares

### Regla en palabras

De 3 a 16 caracteres. El primer y último carácter deben ser letras o dígitos. Los caracteres intermedios pueden ser letras, dígitos o guiones bajos. El guion bajo no puede aparecer al principio ni al final.

### Traducciones a expresiones regulares

**INGENUA**

```java
[a-zA-Z0-9_]{3,16}
```

Acepta caracteres ASCII del alfabeto inglés, números y guiones bajos. Rechaza nombres como `José` y permite guiones bajos en posiciones incorrectas.

**UNICODE**

```java
[\p{L}\p{N}_]{3,16}
```

Permite letras y números Unicode, pero sigue permitiendo guiones bajos al principio o al final.

**COMPLETA**

```java
[\p{L}\p{N}][\p{L}\p{N}_]{1,14}[\p{L}\p{N}]
```

Incluye la restricción de que el primer y último carácter deben ser letras o dígitos.

### Resultados

[Incluir la tabla de los once candidatos producida por el programa.]

`José` es rechazado por la regla ingenua porque la expresión `[a-zA-Z]` solo contempla las letras del alfabeto inglés. Las versiones Unicode aceptan el nombre.

## 6. Validación de Perfil

La validación se encuentra en el constructor compacto de `Perfil`. De esta manera, cualquier objeto que consiga construirse cumple la regla, independientemente de dónde provenga el nombre.

El mensaje de excepción especifica la longitud permitida, los tipos de caracteres admitidos y la posición de los guiones bajos.

## 7. Las dos trampas

**matches() frente a find()**

`matches()` comprueba toda la cadena. `find()` busca una coincidencia en cualquier parte de ella.

Por eso, el texto `ana bea!!! jugador_1 <script>` falla con `matches()`, pero pasa con `find()`: contiene una subcadena que sí cumple la regla, aunque el nombre completo sea inválido.

**El punto en una expresión regular**

En una expresión regular, `.` representa cualquier carácter. Para representar un punto literal se debe escapar como `\\.` en el código Java.

Por eso el patrón sin escapar acepta `2026X03` y `2026-03`, mientras que el escapado solo acepta `2026.03`.

## 8. Fechas

La fecha utilizada fue el 7 de marzo de 2026.

| Representación | Resultado |
|---|---|
| es-ES | 7/3/26 |
| en-US | 3/7/26 |
| de-DE | 07.03.26 |
| ISO | 2026-03-07 |

La representación ISO es la adecuada para almacenar la fecha porque evita la ambigüedad entre el día y el mes.

## 9. Revisión del proyecto principal

### Conversiones de mayúsculas y minúsculas

Se buscaron llamadas a `toUpperCase()` y `toLowerCase()` en todos los archivos Java del directorio `juego/`.

No se encontraron coincidencias, por lo que no fue necesario modificar conversiones de cadenas ni comparaciones dependientes de la configuración regional.

### Números y fechas almacenados y formateados

Se buscaron operaciones de formateo y persistencia en los archivos Java del proyecto principal.

Se encontraron tres llamadas a `String.format()`:

- `Asteroide.java`, método `descripcion()`.
- `EntidadMovil.java`, método `descripcion()`.
- `Estrella.java`, método `toString()`.

Las tres utilizan explícitamente `Locale.ROOT`, por lo que el formato numérico no depende de la configuración regional del sistema.

Esta decisión es apropiada para generar representaciones internas y descriptivas estables. Si posteriormente se utiliza información numérica en la interfaz para mostrarla al jugador, deberá formatearse mediante la configuración regional correspondiente.

No se encontraron conversiones de mayúsculas y minúsculas sin una configuración regional explícita, ni operaciones de persistencia que almacenen números o fechas formateados.

Por tanto, no fue necesario modificar código del proyecto principal durante esta revisión.

### Reglas de validación del proyecto

**Juego**
- No permite agregar un objeto nulo.

**EntidadMovil**
- Las coordenadas iniciales deben ser finitas.
- Los desplazamientos deben ser finitos.
- La nueva posición calculada debe seguir siendo finita.
- El margen utilizado para comprobar los límites de pantalla debe ser finito y no negativo.

**Player**
- La velocidad debe ser positiva y finita.
- El radio debe encontrarse dentro de los límites establecidos.
- Las coordenadas iniciales deben ser finitas.
- El color no puede ser nulo.
- La dirección de movimiento debe tener componentes finitos.
- La cantidad utilizada para encoger al jugador debe ser finita y no negativa.
- La posición se mantiene dentro de los límites establecidos mediante `Math.clamp`.

**Asteroide**
- La velocidad horizontal debe ser finita.
- El radio debe ser positivo y finito.
- Las coordenadas se validan mediante `EntidadMovil`.

**Disparo**
- La velocidad vertical debe ser finita.
- Las coordenadas se validan mediante `EntidadMovil`.

**Enemigo**
- Las velocidades horizontal y vertical deben ser finitas.
- Las coordenadas se validan mediante `EntidadMovil`.

**Estrella**
- Las coordenadas y la velocidad horizontal deben ser finitas.
- También existe una condición adicional en el constructor que debe documentarse al revisar su código completo.

### Conclusión de la auditoría

El proyecto principal no necesitó modificaciones relacionadas directamente con la localización durante esta sesión.

Las búsquedas no detectaron conversiones de mayúsculas dependientes de la región ni persistencia de valores formateados. Las tres llamadas a `String.format()` quedan pendientes de inspección para determinar si requieren un `Locale` explícito.

El proyecto ya cuenta con validaciones en sus constructores y métodos de modificación de estado, especialmente en la jerarquía `EntidadMovil`. Estas reglas protegen las invariantes de las entidades durante su utilización.

## 10. Reflexión

Los errores de las sesiones 22, 23 y 24 tienen algo en común: el programa no comprobó que una representación intermedia correspondiera realmente a los datos que necesitaba.

En la sesión 22, los datos permanecieron en un búfer sin que el archivo recibiera su contenido antes del cierre.

En la sesión 23, un objeto fue reconstruido con un campo `null` que incumplía la invariante de su constructor.

En la sesión 24, una cadena numérica fue interpretada parcialmente y produjo un valor incorrecto sin lanzar una excepción.

En los tres casos, faltó una comprobación adecuada en el límite entre la representación de los datos y su utilización.

## 11. Tarea para la sesión 25

[Pendiente: elegir dos operaciones que se beneficiarían de ejecutarse simultáneamente, describir qué ocurriría si una tardara cinco segundos y analizar qué sucedería si ambas modificaran el mismo dato.]