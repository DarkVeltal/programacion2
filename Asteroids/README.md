# Proyecto Java — organización hasta la sesión 13

## Estructura

- `juego/`: código principal del Space Shooter.
- `juego/config/`: constantes y configuración compartida.
- `juego/entidades/`: Player, Asteroide, Disparo, Efimero y Estrella.
- `ejercicios/sesion12/`: ejercicios independientes de composición, agregación y World.
- `ejercicios/sesion13/`: comprobación de los contratos del proyecto.
- `puntosmd/`: documentación del curso.
- `lib/`: bibliotecas de GameLab.
- `out/`: destino de los archivos compilados; no se versiona.

`EntidadMovil.java` todavía no existe. Se abordará en la sesión 14.

## Bibliotecas

Coloca `gamelab-1.0.1.jar` en `lib/`. El archivo `gamelab-1.0.0.jar` y el archivo de fuentes pueden conservarse ahí como referencia. No incluyas las dos versiones del JAR en el mismo classpath.

## Compilar todo en Windows PowerShell

Desde la raíz del proyecto:

```powershell
New-Item -ItemType Directory -Force out | Out-Null
$fuentes = Get-ChildItem -Recurse -Filter *.java | ForEach-Object { $_.FullName }
javac -cp "lib\gamelab-1.0.1.jar" -d out $fuentes
```

## Ejecutar las comprobaciones

```powershell
java -cp "out;lib\gamelab-1.0.1.jar" ejercicios.sesion12.Comprobacion
java -cp "out;lib\gamelab-1.0.1.jar" ejercicios.sesion12.MundoDemo
java -cp "out;lib\gamelab-1.0.1.jar" ejercicios.sesion13.Comprobacion
```

La clase `juego.Juego` es por ahora un coordinador y no contiene `main()` ni hereda de `Game`; por ello se compila, pero no se ejecuta directamente.

## Nota sobre GameLab

El código usa las firmas de `GameObject` y `World` indicadas en las sesiones. La compilación local con el JAR real es la verificación definitiva de compatibilidad con la versión instalada.
