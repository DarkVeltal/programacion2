# Sesión 22 — I/O de texto y manejo seguro de recursos

## 1. Decisión del formato de configuración

Se eligió un archivo de texto con una clave por línea y el formato `clave=valor`.

Ejemplo:

```text
jugador=José
volumen=7
pantallaCompleta=true
```

**¿Por qué texto y no binario?**

Porque se puede abrir y modificar con cualquier editor de texto. También permite inspeccionar el contenido cuando ocurre un problema, sin necesitar un programa especial para interpretar los datos.

**¿Por qué una clave por línea y no posiciones fijas?**

Porque añadir una nueva configuración no obliga a cambiar la posición de los valores existentes. El lector identifica cada dato mediante su clave.

**¿Por qué nombres explícitos?**

Porque `volumen=7` permite entender el significado del valor sin consultar documentación externa.

## 2. Comparación de las APIs

Se implementaron dos versiones:

- `ConfiguracionHeredada`, con `File`, `FileWriter`, `PrintWriter`, `FileReader` y `BufferedReader`.
- `ConfiguracionModerna`, con `Path` y `Files`.

### Cantidad de objetos

En la implementación heredada se crean explícitamente dos objetos de manejo de recursos por operación: `FileWriter` y `PrintWriter` al escribir; `FileReader` y `BufferedReader` al leer.

En la versión moderna no se crean explícitamente esos objetos envoltorio. Se utilizan los métodos de `Files` directamente sobre un objeto `Path` que representa la ruta.

### Cierre de recursos

En la versión heredada hay que cerrar los escritores y lectores. Se utiliza `try` con recursos para garantizarlo.

En la versión moderna, `Files.writeString`, `Files.readAllLines` y otros métodos de esta clase abren y cierran los recursos internamente.

### Codificación

`FileWriter` y `FileReader`, en sus constructores básicos, utilizan la codificación predeterminada de la JVM.

Desde Java 18, esa codificación predeterminada es UTF-8.

La versión moderna especifica `StandardCharsets.UTF_8`, por lo que no depende de la configuración de inicio de la JVM.

### Resultado de la comparación

**Resultado observado:** pendiente de completar después de ejecutar.

Se debe comprobar que ambos archivos sean idénticos byte a byte.

## 3. Predicción y resultado del escritor sin cerrar

**Predicción antes de ejecutar:**

El archivo tendrá 0 bytes mientras el escritor permanezca abierto, porque los datos todavía pueden encontrarse en el buffer interno y no se han volcado al disco.

**Resultado observado:**

- Tamaño antes de cerrar: pendiente.
- Tamaño después de cerrar: pendiente.
- Tamaño utilizando `try` con recursos: pendiente.

La diferencia demuestra que escribir una línea no garantiza que los datos ya estén almacenados físicamente en el archivo. Cerrar el recurso permite completar la operación.

## 4. Validación de archivos

Se probarán cinco archivos incorrectos:

| Caso | Error | Responsable |
|---|---|---|
| Línea sin `=` | Formato incorrecto | Lector |
| Volumen no numérico | No se puede convertir a entero | Lector |
| Clave desconocida | Formato no reconocido | Lector |
| Claves incompletas | Falta información obligatoria | Lector |
| Volumen de 99 | Valor fuera del intervalo permitido | Constructor |

El lector se responsabiliza de interpretar la estructura del archivo. El constructor de `Configuracion` se responsabiliza de garantizar que los objetos creados respeten sus invariantes.

Cuando se produce un `NumberFormatException`, se conserva como causa de `ConfiguracionCorruptaException`, lo que permite consultar el error original.

## 5. Política del archivo ausente

Si el archivo no existe, se devuelve `Configuracion.POR_DEFECTO`. Esto representa un primer arranque normal.

Si el archivo existe pero está corrupto, se propaga el error.

No es conveniente tratar ambos casos igual porque utilizar valores por defecto ante un archivo corrupto podría sustituir silenciosamente la configuración que el jugador había guardado.

## 6. Reto: persistencia de puntuaciones

Se implementó un archivo de texto con un registro por línea:

```text
jugador=Ana|puntos=150
jugador=Luis|puntos=200
jugador=Bea|puntos=175
```

**¿Cómo se separan los registros y sus campos?**

Cada registro ocupa una línea. Dentro de cada línea, los campos se separan mediante `|`, y cada campo utiliza una clave explícita.

**¿Qué pasa si un nombre contiene el separador?**

La implementación actual rechaza nombres que contengan `|`, `=`, o saltos de línea. Es una limitación conocida del formato inicial. Una solución más flexible requeriría un mecanismo de escape o una representación diferente.

**¿Qué ocurre si un registro está corrupto?**

La implementación rechaza el archivo completo en lugar de descartar silenciosamente un registro. Así se evita presentar una tabla de puntuaciones incompleta sin advertirlo.

**¿Qué ocurre si mañana añadimos un campo?**

El lector actual espera exactamente dos campos. Una versión futura tendría que definir cómo reconocer registros antiguos y qué valor asignar al campo nuevo, o bien rechazar explícitamente los archivos de versiones anteriores.

## 7. Reflexión sobre las pruebas

Una prueba que compruebe únicamente que el objeto `Configuracion` conserva sus valores no detecta que un escritor haya dejado los datos en memoria.

La prueba debe comprobar el resultado externo de la operación: el contenido y tamaño del archivo después de cerrar el recurso.

Esto conecta con el principio de probar el comportamiento real del sistema, no solamente el estado interno de los objetos.