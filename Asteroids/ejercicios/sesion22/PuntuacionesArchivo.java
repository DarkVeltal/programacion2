package ejercicios.sesion22;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public final class PuntuacionesArchivo {

    private PuntuacionesArchivo() {
    }

    public static void guardar(
            Path destino,
            List<PuntuacionArchivo> puntuaciones
    ) throws IOException {

        List<String> lineas = new ArrayList<>();

        for (PuntuacionArchivo puntuacion : puntuaciones) {
            lineas.add(
                    "jugador=" + puntuacion.jugador()
                            + "|puntos=" + puntuacion.puntos()
            );
        }

        Files.write(
                destino,
                lineas,
                StandardCharsets.UTF_8
        );
    }

    public static List<PuntuacionArchivo> cargar(Path origen)
            throws IOException {

        List<String> lineas = Files.readAllLines(
                origen,
                StandardCharsets.UTF_8
        );

        List<PuntuacionArchivo> resultado = new ArrayList<>();

        for (int i = 0; i < lineas.size(); i++) {

            int numeroLinea = i + 1;
            String linea = lineas.get(i);

            String[] campos = linea.split("\\|", -1);

            if (campos.length != 2
                    || !campos[0].startsWith("jugador=")
                    || !campos[1].startsWith("puntos=")) {

                throw new IllegalArgumentException(
                        "Línea " + numeroLinea
                                + ": formato de puntuación incorrecto."
                );
            }

            String jugador = campos[0].substring("jugador=".length());
            String textoPuntos = campos[1].substring("puntos=".length());

            int puntos;

            try {
                puntos = Integer.parseInt(textoPuntos);
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Línea " + numeroLinea
                                + ": los puntos no son un entero.",
                        e
                );
            }

            try {
                resultado.add(new PuntuacionArchivo(jugador, puntos));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException(
                        "Línea " + numeroLinea
                                + ": registro de puntuación inválido.",
                        e
                );
            }
        }

        return List.copyOf(resultado);
    }
}