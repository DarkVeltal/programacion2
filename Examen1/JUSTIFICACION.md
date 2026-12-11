`capacidad` y `nivel` son privados para evitar que otras partes del programa puedan modificarlos.
De esta manera, los cambios en el tanque solo pueden hacerse mediante los métodos que realmente son para eso.
Esto evita que el usuario incremente o disminuya o haga cosas raras con la capaidad y el nivel del tanque.
La clase tiene como regla que el nivel siempre debe estar entre cero y la capacidad.
El constructor también verifica que la capacidad sea mayor que cero antes de crear el objeto.
Los métodos `llenar` y `consumir` comprueban las cantidades recibidas antes de modificar el nivel.
Así, el objeto siempre conserva un estado válido aunque se intente usarlo de forma que solo los usuarios saben que intentan.
