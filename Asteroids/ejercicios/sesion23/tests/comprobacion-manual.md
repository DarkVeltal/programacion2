# Comprobación manual — Sesión 23

## Guardado

- [ ] Se crearon los tres archivos.
- [ ] El nombre de prueba contiene el separador `;`.
- [ ] El nombre de prueba contiene `\`.
- [ ] El formato de texto representa correctamente ambos caracteres.
- [ ] Se anotaron los tamaños reales de los tres archivos.
- [ ] Se encontró el nombre `Puntuacion` dentro del archivo `.ser`.

## Serialización nativa

- [ ] Antes de ejecutar, se anotó la predicción para la versión 2 sin UID.
- [ ] Se obtuvo InvalidClassException.
- [ ] Se identificó el UID del archivo y el UID calculado para la clase nueva.
- [ ] Antes de ejecutar, se anotó la predicción para la versión 2 con UID.
- [ ] Se recuperaron objetos con fecha=null.
- [ ] Se comprobó que el constructor de Puntuacion no imprimió su mensaje.

## Formato explícito

- [ ] El lector reconoce version=1.
- [ ] Los registros de versión 1 reciben fecha=sin-fecha.
- [ ] El nombre que contiene ';' se recupera correctamente.
- [ ] El nombre que contiene '\' se recupera correctamente.
- [ ] Se guardó el resultado como version=2.
- [ ] Se volvió a cargar el archivo de versión 2.
- [ ] Se comprobó que el constructor sí se ejecuta al recuperar cada registro.
- [ ] Una línea inválida produce FormatoInvalidoException con su número de línea.

## Comparación

- [ ] Puedo explicar la diferencia entre fecha=null y fecha=sin-fecha.
- [ ] Puedo explicar qué hace serialVersionUID.
- [ ] Puedo explicar qué ocurre cuando la clase cambia con y sin UID explícito.
- [ ] Puedo explicar para qué sí sirve la serialización nativa.