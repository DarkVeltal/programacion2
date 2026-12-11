package ejercicios.sesion22;

import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

public final class Recursos {

    private Recursos() {
    }

    public static void main(String[] args) throws IOException {

        Path directorio = Files.createTempDirectory("sesion22-");

        System.out.println("Directorio temporal: " + directorio);

        // =====================================================
        // BLOQUE 1: FORMATO Y CONFIGURACIÓN
        // =====================================================

        System.out.println("\n=== CONFIGURACIÓN ===");

        Configuracion original =
                new Configuracion("José", 7, true);

        Path archivoHeredado = directorio.resolve("heredada.txt");
        Path archivoModerno = directorio.resolve("moderna.txt");

        ConfiguracionHeredada.guardar(
                archivoHeredado.toFile(),
                original
        );

        ConfiguracionModerna.guardar(
                archivoModerno,
                original
        );

        Configuracion recuperadaHeredada =
                ConfiguracionHeredada.cargar(
                        archivoHeredado.toFile()
                );

        Configuracion recuperadaModerna =
                ConfiguracionModerna.cargarOPorDefecto(
                        archivoModerno
                );

        System.out.println("Original: " + original);
        System.out.println("Heredada: " + recuperadaHeredada);
        System.out.println("Moderna:  " + recuperadaModerna);

        boolean archivosIdenticos = java.util.Arrays.equals(
                Files.readAllBytes(archivoHeredado),
                Files.readAllBytes(archivoModerno)
        );

        System.out.println(
                "¿Archivos idénticos? " + archivosIdenticos
        );


        // =====================================================
        // BLOQUE 2: ARCHIVO AUSENTE
        // =====================================================

        System.out.println("\n=== ARCHIVO AUSENTE ===");

        Path archivoInexistente = directorio.resolve("no-existe.txt");

        Configuracion porDefecto =
                ConfiguracionModerna.cargarOPorDefecto(
                        archivoInexistente
                );

        System.out.println("Configuración recuperada: " + porDefecto);


        // =====================================================
        // BLOQUE 3: ESCRITOR SIN CERRAR
        // =====================================================

        System.out.println("\n=== ESCRITOR SIN CERRAR ===");

        Path archivoSinCerrar = directorio.resolve("sin-cerrar.txt");

        /*
         * PREDICCIÓN:
         * El tamaño antes de cerrar será de 0 bytes,
         * porque los datos siguen en el buffer del escritor.
         */

        PrintWriter escritor =
                new PrintWriter(new FileWriter(archivoSinCerrar.toFile()));

        escritor.println("jugador=Ana");
        escritor.println("volumen=7");
        escritor.println("pantallaCompleta=true");

        System.out.println(
                "Tamaño antes de cerrar: "
                        + Files.size(archivoSinCerrar)
                        + " bytes"
        );

        escritor.close();

        System.out.println(
                "Tamaño después de cerrar: "
                        + Files.size(archivoSinCerrar)
                        + " bytes"
        );


        // =====================================================
        // BLOQUE 4: ESCRITOR CON TRY CON RECURSOS
        // =====================================================

        System.out.println("\n=== ESCRITOR CON TRY CON RECURSOS ===");

        Path archivoSeguro = directorio.resolve("seguro.txt");

        try (PrintWriter seguro =
                     new PrintWriter(
                             new FileWriter(archivoSeguro.toFile())
                     )) {

            seguro.println("jugador=Ana");
            seguro.println("volumen=7");
            seguro.println("pantallaCompleta=true");
        }

        System.out.println(
                "Tamaño después del try: "
                        + Files.size(archivoSeguro)
                        + " bytes"
        );


        // =====================================================
        // BLOQUE 5: CINCO ARCHIVOS MAL FORMADOS
        // =====================================================

        System.out.println("\n=== ARCHIVOS MAL FORMADOS ===");

        probarArchivo(
                directorio,
                "sin-separador.txt",
                "jugadorAna\nvolumen=7\npantallaCompleta=true"
        );

        probarArchivo(
                directorio,
                "volumen-texto.txt",
                "jugador=Ana\nvolumen=alto\npantallaCompleta=true"
        );

        probarArchivo(
                directorio,
                "clave-desconocida.txt",
                "jugador=Ana\nvolumen=7\ncolor=rojo\npantallaCompleta=true"
        );

        probarArchivo(
                directorio,
                "claves-incompletas.txt",
                "jugador=Ana\nvolumen=7"
        );

        probarArchivo(
                directorio,
                "volumen-fuera-rango.txt",
                "jugador=Ana\nvolumen=99\npantallaCompleta=true"
        );


        // =====================================================
        // BLOQUE 6: RETO - TABLA DE PUNTUACIONES
        // =====================================================

        System.out.println("\n=== TABLA DE PUNTUACIONES ===");

        Path archivoPuntuaciones =
                directorio.resolve("puntuaciones.txt");

        List<PuntuacionArchivo> puntuaciones = List.of(
                new PuntuacionArchivo("Ana", 150),
                new PuntuacionArchivo("Luis", 200),
                new PuntuacionArchivo("Bea", 175)
        );

        PuntuacionesArchivo.guardar(
                archivoPuntuaciones,
                puntuaciones
        );

        List<PuntuacionArchivo> recuperadas =
                PuntuacionesArchivo.cargar(archivoPuntuaciones);

        System.out.println("Originales: " + puntuaciones);
        System.out.println("Recuperadas: " + recuperadas);
        System.out.println(
                "¿Son iguales? " + puntuaciones.equals(recuperadas)
        );
    }

    private static void probarArchivo(
            Path directorio,
            String nombre,
            String contenido
    ) throws IOException {

        Path archivo = directorio.resolve(nombre);

        Files.writeString(archivo, contenido);

        System.out.println("\nArchivo: " + nombre);

        try {
            Configuracion configuracion =
                    ConfiguracionModerna.cargarOPorDefecto(archivo);

            System.out.println("Aceptado: " + configuracion);

        } catch (ConfiguracionCorruptaException e) {

            System.out.println("Rechazado por el lector: " + e.getMessage());

            if (e.getCause() != null) {
                System.out.println(
                        "Causa conservada: "
                                + e.getCause().getClass().getSimpleName()
                );
            }

        } catch (IllegalArgumentException e) {

            System.out.println("Rechazado por el constructor: " + e.getMessage());
        }
    }
}