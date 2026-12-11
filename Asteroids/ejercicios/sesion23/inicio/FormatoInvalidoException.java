
public final class FormatoInvalidoException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int linea;

    public FormatoInvalidoException(int linea, String problema) {
        super("Línea " + linea + ": " + problema);
        this.linea = linea;
    }

    public FormatoInvalidoException(
            int linea,
            String problema,
            Throwable causa) {

        super("Línea " + linea + ": " + problema, causa);
        this.linea = linea;
    }

    public int linea() {
        return linea;
    }
}
