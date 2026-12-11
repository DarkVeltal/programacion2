# Persistencia — Sesión 23

## 1. Decisiones de diseño recuperadas de la sesión 22

**Separación de registros y campos**

La propuesta inicial utiliza un salto de línea para separar registros y `|` para separar campos. Por ejemplo:

```text
jugador=Ana|puntos=150
jugador=Luis|puntos=200
```

**Datos que contienen el separador**

Inicialmente se decidió rechazar los nombres que contuvieran `|`, `=`, `\r` o `\n`, para evitar ambigüedades al interpretar el archivo.

En esta sesión se probó otra estrategia: escapar los caracteres especiales. El formato utiliza `;` para separar campos y `\` para indicar que el siguiente carácter debe interpretarse literalmente. Por tanto, `\;` representa un punto y coma dentro del nombre y `\\` representa una barra invertida.

**Lectura de archivos anteriores**

Cuando un archivo anterior no contiene un campo nuevo, se puede asignar un valor predeterminado documentado si ese valor tiene sentido. Si el cambio altera el significado de los datos o no existe un valor seguro, se debe rechazar el archivo o realizar una migración explícita.

## 2. Comparación de los tres formatos

| Archivo | Tamaño real | Qué contiene | ¿Se puede leer a mano? |
|---|---:|---|---|
| `puntuaciones.ser` | _____ bytes | Objetos serializados, datos y metadatos de clase | No |
| `puntuaciones.dat` | _____ bytes | Versión, cantidad de registros y campos binarios | No |
| `puntuaciones-v1.txt` | _____ bytes | Versión y registros separados por campos | Sí |

El archivo `.ser` contiene información de las clases utilizadas en la serialización. Esto puede comprobarse buscando el nombre `Puntuacion` en el contenido binario.

El archivo `.dat` no necesita guardar el nombre de la clase ni su estructura interna. Al escribirlo se definió explícitamente el orden: versión, cantidad de registros, nombre y puntos.

El archivo `.txt` permite inspeccionar y corregir los datos directamente. También permite reconocer la versión sin tener que conocer la estructura interna de una clase Java.

## 3. Experimento con serialVersionUID

### Predicciones previas

**Versión 2 sin UID**

Predicción: la lectura del archivo fallará con `InvalidClassException`, porque Java calculará un UID nuevo a partir de la estructura modificada de `Puntuacion`.

**Versión 2 con UID**

Predicción: el archivo se podrá leer porque ambas versiones declaran el mismo UID. Sin embargo, el campo `fecha` no existía cuando se escribió el archivo y tendrá el valor `null`.

### Resultados reales

**Versión 2 sin UID**

Resultado obtenido:

[Completar con el mensaje real de InvalidClassException y los dos valores UID.]

**Versión 2 con UID**

Resultado obtenido:

[Completar con la salida real que muestra fecha=null.]

Se comprobó que el mensaje `>> el CONSTRUCTOR se ha ejecutado` no aparece durante la deserialización de la clase normal `Puntuacion`.

La deserialización nativa de una clase normal que implementa `Serializable` no ejecuta su constructor. Por ello, tampoco ejecuta las validaciones, normalizaciones o inicializaciones que normalmente se realizan en él. En este ejemplo, el objeto puede recuperarse con `fecha=null`, aunque el constructor nuevo rechace ese valor.

## 4. Formato explícito y compatibilidad

El formato de texto utiliza una cabecera de versión.

Versión 1:

```text
version=1
Ana;30
Bea\;la rápida;12
Luis\\García;45
```

Versión 2:

```text
version=2
Ana;30;sin-fecha
Bea\;la rápida;12;sin-fecha
Luis\\García;45;sin-fecha
```

La versión 1 contiene dos campos por registro: jugador y puntos. La versión 2 contiene un tercer campo: fecha.

La decisión de compatibilidad está escrita en el lector:

- Si la versión es 1, se asigna `sin-fecha`.
- Si la versión es 2, se lee el campo fecha del registro.

Cada registro se reconstruye mediante el constructor de `Puntuacion`, por lo que sus validaciones sí se ejecutan.

### Diferencia entre `sin-fecha` y `null`

Aunque ambos valores ocupan el lugar de un campo que no estaba presente en el archivo antiguo, su significado es diferente.

`sin-fecha` es una decisión explícita del programa. Indica que el registro proviene de un archivo anterior que no almacenaba la fecha.

`null` es el valor predeterminado que Java asignó al campo ausente durante la deserialización. No representa necesariamente una decisión válida de la aplicación y puede incumplir las invariantes de la clase.

## 5. Política de evolución del formato

Para una tercera versión se agregaría un nuevo campo y se cambiaría la cabecera a `version=3`.

El lector tendría que definir explícitamente qué hacer con cada versión:

- Versión 1: recuperar jugador y puntos; asignar valores predeterminados a fecha y al tercer campo.
- Versión 2: recuperar jugador, puntos y fecha; asignar un valor predeterminado al tercer campo.
- Versión 3: recuperar todos los campos.

Una política razonable es mantener compatibilidad con las versiones anteriores mientras exista una necesidad real de recuperar sus archivos. Si el costo de conservar lectores antiguos aumenta demasiado, se puede establecer una versión mínima admitida y proporcionar una herramienta de migración.

Eliminar un campo o cambiar su significado requiere más cuidado que añadir uno. El número de versión permite detectar que el formato cambió, pero no explica por sí solo cómo traducir un dato antiguo cuyo significado ya no coincide con el nuevo. En ese caso se necesita una migración explícita o rechazar el formato anterior.

## 6. Reflexión: invariantes y deserialización

La deserialización de una clase normal puede saltarse las operaciones que el constructor realiza además de asignar campos:

- Validación de argumentos.
- Normalización de valores.
- Cálculo de atributos derivados.
- Inicialización de estructuras auxiliares.
- Registro del objeto en otras partes del programa.

Por ello, un objeto deserializado puede parecer válido al imprimirse, pero no satisfacer las reglas que el resto del programa espera.

La serialización nativa sigue siendo útil para transferir o almacenar temporalmente grafos de objetos entre programas que utilizan versiones compatibles de las clases. No es una buena elección como formato de persistencia duradero que deba sobrevivir a cambios frecuentes de estructura.

## 7. Conclusiones

La serialización nativa simplifica mucho el guardado de objetos, pero acopla los archivos a las clases que los generaron.

`serialVersionUID` controla la compatibilidad que Java permite entre versiones de una clase, pero no migra datos ni garantiza que un objeto recuperado respete sus invariantes.

`DataOutputStream` permite definir un formato binario propio, independiente de los campos internos de una clase. Su estructura y evolución quedan bajo responsabilidad del programador.

El formato de texto versionado hace explícitas las decisiones de compatibilidad y facilita la inspección y corrección manual de los datos. También permite reconstruir los objetos mediante sus constructores.

## 8. Tarea para la sesión 24

**Formato de números y fechas**

El valor `1234567` puede presentarse como `1.234.567` en España y como `1,234,567` en Estados Unidos. La fecha `2 de diciembre de 2026` puede representarse como `02/12/2026` en España y `12/02/2026` en Estados Unidos.

**Por qué no guardar números formateados**

Un número guardado con separadores de miles o decimales dependientes de la región puede interpretarse incorrectamente en otra máquina. Por ejemplo, una coma puede significar un separador decimal o de miles, dependiendo de la configuración regional. Lo recomendable es guardar el valor en un formato estable y aplicar el formato regional únicamente al mostrarlo.

**Reglas para nombres de jugador**

[Escribir aquí la regla elegida: caracteres permitidos, longitud mínima y máxima, tratamiento de espacios, separadores y caracteres inválidos.]