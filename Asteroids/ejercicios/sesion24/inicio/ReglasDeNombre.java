import java.util.regex.Pattern;

/**
 * Reglas para validar nombres de jugadores.
 *
 * REGLA EN PALABRAS:
 *
 * De 3 a 16 caracteres.
 * El primer y último carácter deben ser letras o dígitos.
 * Los caracteres intermedios pueden ser letras, dígitos o guiones bajos.
 * Por lo tanto, el guion bajo solo puede aparecer en medio.
 */
public final class ReglasDeNombre {

    /*
     * Primera versión:
     * letras inglesas, números y guiones bajos.
     *
     * El guion bajo puede aparecer en cualquier posición.
     */
    public static final Pattern INGENUA =
            Pattern.compile("[a-zA-Z0-9_]{3,16}");

    /*
     * Segunda versión:
     * letras Unicode, números Unicode y guiones bajos.
     *
     * Sigue permitiendo guiones bajos al principio y al final.
     */
    public static final Pattern UNICODE =
            Pattern.compile("[\\p{L}\\p{N}_]{3,16}");

    /*
     * Tercera versión:
     * el primer carácter debe ser letra o número;
     * los caracteres interiores pueden incluir guiones bajos;
     * el último carácter debe ser letra o número.
     */
    public static final Pattern COMPLETA =
            Pattern.compile(
                    "[\\p{L}\\p{N}][\\p{L}\\p{N}_]{1,14}[\\p{L}\\p{N}]"
            );

    private ReglasDeNombre() {
    }

    /**
     * Comprueba que toda la cadena cumpla la regla.
     */
    public static boolean aceptaEntero(
            Pattern regla,
            String candidato) {

        return candidato != null
                && regla.matcher(candidato).matches();
    }

    /**
     * Comprueba si existe alguna parte de la cadena
     * que cumpla la expresión regular.
     *
     * Este método sirve para demostrar el error de utilizar find()
     * al validar nombres completos.
     */
    public static boolean apareceEnAlgunSitio(
            Pattern regla,
            String candidato) {

        return candidato != null
                && regla.matcher(candidato).find();
    }
}