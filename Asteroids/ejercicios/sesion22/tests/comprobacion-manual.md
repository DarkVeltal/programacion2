# Sesión 22 — Comprobación manual

## Configuración
- [ ] Configuracion valida el nombre.
- [ ] Configuracion valida el volumen entre 0 y 10.
- [ ] La configuración se guarda con una clave por línea.

## API heredada
- [ ] Se utiliza File.
- [ ] Se utiliza FileWriter y PrintWriter.
- [ ] Se utiliza FileReader y BufferedReader.
- [ ] Las operaciones utilizan try con recursos.

## API moderna
- [ ] Se utiliza Path y Files.
- [ ] La escritura especifica UTF-8.
- [ ] La lectura especifica UTF-8.
- [ ] Se comprueba que ambos archivos sean idénticos.

## Validación
- [ ] Se rechaza una línea sin "=".
- [ ] Se rechaza un volumen no numérico.
- [ ] Se rechaza una clave desconocida.
- [ ] Se rechazan claves obligatorias ausentes.
- [ ] Se rechaza un volumen fuera de rango.
- [ ] Los errores de formato indican la línea.
- [ ] NumberFormatException se conserva como causa.
- [ ] El orden de las claves no altera la lectura.

## Recursos
- [ ] Se predijo el tamaño del archivo antes de cerrar.
- [ ] Se comprobó el tamaño sin cerrar.
- [ ] Se comprobó el tamaño después de cerrar.
- [ ] Se repitió la escritura con try con recursos.

## Archivo ausente
- [ ] Un archivo inexistente produce Configuracion.POR_DEFECTO.
- [ ] Un archivo corrupto no se sustituye silenciosamente por valores por defecto.

## Reto: puntuaciones
- [ ] Se guardan varios registros.
- [ ] Se recuperan todos los registros.
- [ ] Se comprueba la igualdad entre los registros originales y recuperados.
- [ ] Se documentan las limitaciones del separador utilizado.