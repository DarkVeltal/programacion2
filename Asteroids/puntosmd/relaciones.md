# Relaciones entre objetos — Sesiones 11 y 12

| Desde | Hacia | Tipo UML | Composición / agregación | Justificación |
|---|---|---|---|---|
| Juego | Nave | Asociación | Pendiente de confirmar | Falta definir quién crea la nave y si sobrevive al juego. |
| Juego | Asteroide | Asociación | Agregación provisional | El juego administra objetos agregados; falta confirmar el lugar de creación y ciclo de vida. |
| Juego | Disparo | Asociación | Agregación provisional | El juego administra disparos activos; falta confirmar el lugar de creación y ciclo de vida. |
| Juego | Marcador | Asociación | Pendiente de confirmar | Falta implementar la clase y definir su ciclo de vida. |
| Nave | Disparo | Dependencia | No aplica | La nave utiliza Disparo para crear proyectiles. |
| Nave | Arma | Asociación | Composición en el ejercicio de sesión 12 | La nave crea y conserva su arma; no expone la referencia. |
| Deposito | Identificadores | Asociación conceptual | Agregación en el ejercicio | El depósito recibe identificadores externos y protege su colección. Los elementos son String, no objetos Asteroide. |
| World | GameObject | Asociación conceptual | Agregación provisional | World recibe objetos creados externamente y administra los activos. |
| Nave | GameCanvas | Dependencia | No aplica | Recibe el lienzo como parámetro para dibujarse. |
| Asteroide | GameCanvas | Dependencia | No aplica | Recibe el lienzo como parámetro para dibujarse. |
| Disparo | GameCanvas | Dependencia | No aplica | Recibe el lienzo como parámetro para dibujarse. |

Las relaciones provisionales deberán confirmarse cuando las clases del juego estén implementadas y se conozca quién crea cada objeto y qué ocurre con él al terminar la partida.
