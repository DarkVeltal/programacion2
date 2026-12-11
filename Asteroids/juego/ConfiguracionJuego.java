package juego;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Objects;

/**
 * Configuración inicial del videojuego.
 *
 * Se puede cargar desde un archivo de texto clave=valor.
 */
public record ConfiguracionJuego(
        int vidasIniciales,
        int asteroidesIniciales,
        int municionAmetralladora) {

    public ConfiguracionJuego {

        vidasIniciales = Math.max(1, vidasIniciales);
        asteroidesIniciales = Math.max(1, asteroidesIniciales);
        municionAmetralladora = Math.max(1, municionAmetralladora);
    }

    /**
     * Configuración predeterminada.
     */
    public static ConfiguracionJuego porDefecto() {

        return new ConfiguracionJuego(
                3,
                3,
                100);
    }

    /**
     * Carga la configuración desde un archivo UTF-8.
     *
     * Los parámetros desconocidos se ignoran.
     * Los valores inválidos conservan el valor predeterminado.
     */
    public static ConfiguracionJuego cargar(
            Path archivo) throws IOException {

        Objects.requireNonNull(
                archivo,
                "La ruta del archivo no puede ser null.");

        ConfiguracionJuego defecto = porDefecto();

        int vidas = defecto.vidasIniciales();
        int asteroides = defecto.asteroidesIniciales();
        int municion = defecto.municionAmetralladora();

        if (!Files.exists(archivo)) {
            return defecto;
        }

        try (BufferedReader reader =
                Files.newBufferedReader(
                        archivo,
                        StandardCharsets.UTF_8)) {

            String linea;

            while ((linea = reader.readLine()) != null) {

                String contenido = linea.strip();

                if (contenido.isEmpty()
                        || contenido.startsWith("#")) {
                    continue;
                }

                int separador = contenido.indexOf('=');

                if (separador <= 0) {
                    continue;
                }

                String clave =
                        contenido.substring(0, separador).strip();

                String valor =
                        contenido.substring(separador + 1).strip();

                try {

                    int numero = Integer.parseInt(valor);

                    numero = Math.max(1, numero);

                    switch (clave) {

                        case "vidasIniciales" ->
                                vidas = numero;

                        case "asteroidesIniciales" ->
                                asteroides = numero;

                        case "municionAmetralladora" ->
                                municion = numero;

                        default -> {
                            // Las propiedades desconocidas se ignoran.
                        }
                    }

                } catch (NumberFormatException invalido) {
                    // Conserva el valor anterior.
                }
            }
        }

        return new ConfiguracionJuego(
                vidas,
                asteroides,
                municion);
    }
}