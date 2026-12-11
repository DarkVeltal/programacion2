import java.text.NumberFormat;
import java.text.ParsePosition;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.FormatStyle;
import java.util.List;
import java.util.Locale;
import java.util.regex.Pattern;

/**
 * Sesión 24: Locale y expresiones regulares.
 *
 * Respuestas de la tarea de la sesión 23:
 *
 * 1. El número 1234567 puede mostrarse como 1.234.567 en España
 *    y como 1,234,567 en Estados Unidos. Las fechas también cambian
 *    según la región: 07/03/2026 en España y 03/07/2026 en Estados Unidos
 *    pueden representar fechas distintas si no se conoce la convención.
 *
 * 2. Guardar un número ya formateado puede provocar que otra máquina
 *    lo interprete de forma diferente. Conviene almacenar el valor
 *    en una representación neutra y formatearlo al mostrarlo.
 *
 * 3. La regla propuesta para nombres es aceptar de 3 a 16 caracteres:
 *    letras Unicode o dígitos, con guiones bajos únicamente en medio.
 *    Los nombres que no cumplan la regla se rechazan con un mensaje
 *    que explique qué formato se esperaba.
 */
public final class Localizacion {

    private static final List<Locale> LOCALES = List.of(
            Locale.forLanguageTag("es-ES"),
            Locale.forLanguageTag("en-US"),
            Locale.forLanguageTag("de-DE")
    );

    private Localizacion() {
    }

    public static void main(String[] args) {

        mostrarNumeros();

        demostrarInterpretacionIncorrecta();

        mostrarMayusculas();

        mostrarFechas();

        probarReglasDeNombre();

        probarTrampasDeExpresionesRegulares();

        probarPerfil();
    }

    /**
     * TODO 2:
     * Formatea los mismos valores en tres configuraciones regionales.
     */
    private static void mostrarNumeros() {

        System.out.println("=== NÚMEROS EN TRES REGIONES ===");
        System.out.printf(
                "%-8s | %-15s | %-12s%n",
                "Locale",
                "1234567",
                "1234.56"
        );

        System.out.println("-----------------------------------------------");

        for (Locale locale : LOCALES) {

            NumberFormat formato =
                    NumberFormat.getNumberInstance(locale);

            String entero = formato.format(1234567);
            String decimal = formato.format(1234.56);

            System.out.printf(
                    "%-8s | %-15s | %-12s%n",
                    locale.toLanguageTag(),
                    entero,
                    decimal
            );
        }

        System.out.println();
    }

    /**
     * TODO 3:
     * Demuestra qué ocurre cuando una máquina interpreta un número
     * formateado usando una región diferente.
     */
    private static void demostrarInterpretacionIncorrecta() {

        System.out.println("=== INTERPRETACIÓN REGIONAL INCORRECTA ===");

        double valorOriginal = 1234.56;

        Locale espana = Locale.forLanguageTag("es-ES");
        Locale estadosUnidos = Locale.forLanguageTag("en-US");

        NumberFormat formatoEspana =
                NumberFormat.getNumberInstance(espana);

        NumberFormat formatoEstadosUnidos =
                NumberFormat.getNumberInstance(estadosUnidos);

        // Simulamos el valor que alguien guardaría incorrectamente.
        String textoGuardado = formatoEspana.format(valorOriginal);

        System.out.println("El valor de verdad es       -> " + valorOriginal);
        System.out.println("Se guarda en el archivo     -> " + textoGuardado);

        System.out.println("La máquina de Estados Unidos lo interpreta así:");

        /*
         * ParsePosition permite observar cuántos caracteres se leyeron.
         * NumberFormat.parse() puede aceptar solamente el prefijo válido
         * de una cadena, sin exigir que se consuma todo el texto.
         */
        ParsePosition posicion = new ParsePosition(0);

        Number interpretado = formatoEstadosUnidos.parse(
                textoGuardado,
                posicion
        );

        if (interpretado != null) {
            System.out.println("lo lee como -> " + interpretado);

            System.out.println(
                    "Caracteres interpretados: "
                            + posicion.getIndex()
                            + " de "
                            + textoGuardado.length()
            );

            if (posicion.getIndex() < textoGuardado.length()) {
                System.out.println(
                        "Texto restante ignorado -> "
                                + textoGuardado.substring(posicion.getIndex())
                );
            }

        } else {
            System.out.println("No se pudo interpretar el texto.");
        }

        System.out.println();

        // Comparación con Double.parseDouble().
        System.out.println("=== DOUBLE.PARSEDOUBLE ===");

        try {
            double recuperado = Double.parseDouble(textoGuardado);

            System.out.println("Valor recuperado -> " + recuperado);

        } catch (NumberFormatException e) {

            System.out.println(
                    "El texto fue rechazado: " + e.getMessage()
            );
        }

        System.out.println();

        System.out.println(
                "REGLA: formatea para mostrar, nunca para guardar."
        );

        System.out.println();
    }

    /**
     * TODO 2, complemento:
     * Locale también influye en la conversión entre mayúsculas y minúsculas.
     */
    private static void mostrarMayusculas() {

        System.out.println("=== MAYÚSCULAS Y LOCALE ===");

        String texto = "title";

        Locale espana = Locale.forLanguageTag("es-ES");
        Locale turquia = Locale.forLanguageTag("tr-TR");

        System.out.println(
                "Español -> " + texto.toUpperCase(espana)
        );

        System.out.println(
                "Turco   -> " + texto.toUpperCase(turquia)
        );

        System.out.println(
                "ROOT    -> " + texto.toUpperCase(Locale.ROOT)
        );

        System.out.println();
    }

    /**
     * TODO 7:
     * Muestra una misma fecha con tres convenciones regionales.
     *
     * LocalDate y DateTimeFormatter se usan como portadores de una fecha.
     * No son el objetivo de aprendizaje de esta sesión.
     */
    private static void mostrarFechas() {

        System.out.println("=== FECHAS EN TRES REGIONES ===");

        LocalDate fecha = LocalDate.of(2026, 3, 7);

        for (Locale locale : LOCALES) {

            DateTimeFormatter formato =
                    DateTimeFormatter
                            .ofLocalizedDate(FormatStyle.SHORT)
                            .withLocale(locale);

            System.out.println(
                    locale.toLanguageTag()
                            + " -> "
                            + fecha.format(formato)
            );
        }

        System.out.println(
                "Formato neutro ISO -> " + fecha
        );

        System.out.println();
    }

    /**
     * TODO 4:
     * Ejecuta los mismos candidatos contra las tres reglas.
     */
    private static void probarReglasDeNombre() {

        System.out.println("=== REGLAS DE NOMBRE ===");

        String[] candidatos = {
                "Ana",
                "José",
                "_ana",
                "ana bea",
                "Ana_2",
                "Ñandú",
                "123",
                "ab",
                "ana_",
                "_ab",
                "a-b"
        };

        System.out.printf(
                "%-12s | %-8s | %-8s | %-8s%n",
                "Candidato",
                "INGENUA",
                "UNICODE",
                "COMPLETA"
        );

        System.out.println("-----------------------------------------------");

        for (String candidato : candidatos) {

            boolean ingenua = ReglasDeNombre.aceptaEntero(
                    ReglasDeNombre.INGENUA,
                    candidato
            );

            boolean unicode = ReglasDeNombre.aceptaEntero(
                    ReglasDeNombre.UNICODE,
                    candidato
            );

            boolean completa = ReglasDeNombre.aceptaEntero(
                    ReglasDeNombre.COMPLETA,
                    candidato
            );

            System.out.printf(
                    "%-12s | %-8s | %-8s | %-8s%n",
                    candidato,
                    ingenua,
                    unicode,
                    completa
            );
        }

        System.out.println();
    }

    /**
     * TODO 6:
     * Comprueba matches(), find() y el significado del punto en regex.
     */
    private static void probarTrampasDeExpresionesRegulares() {

        System.out.println("=== MATCHES() FRENTE A FIND() ===");

        String candidato =
                "ana bea!!! jugador_1 <script>";

        System.out.println("Candidato: " + candidato);

        System.out.println(
                "matches() -> "
                        + ReglasDeNombre.aceptaEntero(
                                ReglasDeNombre.COMPLETA,
                                candidato
                        )
        );

        System.out.println(
                "find()    -> "
                        + ReglasDeNombre.apareceEnAlgunSitio(
                                ReglasDeNombre.COMPLETA,
                                candidato
                        )
        );

        System.out.println();

        System.out.println("=== EL PUNTO EN UNA EXPRESIÓN REGULAR ===");

        Pattern puntoSinEscapar =
                Pattern.compile("[0-9]{4}.[0-9]{2}");

        Pattern puntoEscapado =
                Pattern.compile("[0-9]{4}\\.[0-9]{2}");

        String[] fechas = {
                "2026.03",
                "2026X03",
                "2026-03"
        };

        System.out.printf(
                "%-12s | %-16s | %-16s%n",
                "Candidato",
                "Punto libre",
                "Punto escapado"
        );

        System.out.println("-----------------------------------------------");

        for (String fecha : fechas) {

            boolean libre =
                    puntoSinEscapar.matcher(fecha).matches();

            boolean escapado =
                    puntoEscapado.matcher(fecha).matches();

            System.out.printf(
                    "%-12s | %-16s | %-16s%n",
                    fecha,
                    libre,
                    escapado
            );
        }

        System.out.println();
    }

    /**
     * TODO 5:
     * Comprueba la validación dentro del constructor de Perfil.
     */
    private static void probarPerfil() {

        System.out.println("=== VALIDACIÓN DEL PERFIL ===");

        try {

            Perfil valido = new Perfil("José_2", 250);

            System.out.println("Perfil válido: " + valido);

        } catch (IllegalArgumentException e) {

            System.out.println("No se pudo crear el perfil: " + e.getMessage());
        }

        try {

            Perfil invalido = new Perfil("_ana", 100);

            System.out.println("Perfil válido: " + invalido);

        } catch (IllegalArgumentException e) {

            System.out.println("Perfil rechazado: " + e.getMessage());
        }

        System.out.println();
    }
}