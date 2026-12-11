# Comprobación manual — Sesión 24

## Locale

- [ ] Formateé 1234567 y 1234.56 en es-ES, en-US y de-DE.
- [ ] Comprobé el número que España formatea como 1.234,56.
- [ ] Predije que Estados Unidos podría interpretarlo como 1.234.
- [ ] Comprobé la interpretación parcial mediante ParsePosition.
- [ ] Comprobé que Double.parseDouble rechaza el texto.
- [ ] Expliqué por qué es preferible lanzar una excepción a devolver un valor incorrecto.
- [ ] Probé el efecto de Locale sobre las mayúsculas.
- [ ] Expliqué por qué las comparaciones internas usan Locale.ROOT.

## Fechas

- [ ] Mostré la misma fecha en tres regiones.
- [ ] Comprendí la ambigüedad entre día y mes.
- [ ] Identifiqué el formato ISO como la representación adecuada para guardar.

## Expresiones regulares

- [ ] Escribí la regla en palabras antes de escribir la expresión regular.
- [ ] Implementé INGENUA.
- [ ] Implementé UNICODE.
- [ ] Implementé COMPLETA.
- [ ] Comprobé que la regla ingenua rechaza José.
- [ ] Comprobé que UNICODE permite guiones bajos al principio y al final.
- [ ] Comprobé que COMPLETA los rechaza.

## Perfil

- [ ] La validación está en el constructor compacto de Perfil.
- [ ] Un nombre válido permite construir el objeto.
- [ ] Un nombre inválido produce IllegalArgumentException.
- [ ] El mensaje explica qué formato se esperaba.

## Trampas

- [ ] matches() rechaza el texto con contenido adicional.
- [ ] find() encuentra jugador_1 dentro de ese texto.
- [ ] El patrón con punto sin escapar acepta 2026X03.
- [ ] El patrón con punto escapado rechaza 2026X03.
- [ ] Comprendí que matches() comprueba la cadena completa.

## Proyecto principal

- [ ] Busqué llamadas a toUpperCase() y toLowerCase().
- [ ] Revisé si alguna comparación interna necesita Locale.ROOT.
- [ ] Busqué conversiones de números o fechas a texto antes de guardarlos.
- [ ] Revisé las reglas de validación de las clases del juego.
- [ ] Escribí las reglas del proyecto en palabras y en un solo documento.