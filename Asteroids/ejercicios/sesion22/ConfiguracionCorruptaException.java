package ejercicios.sesion22;

public final class ConfiguracionCorruptaException
        extends RuntimeException {

    private static final long serialVersionUID = 1L;

    private final int linea;

    public ConfiguracionCorruptaException(
            int linea,
            String problema
    ) {
        super(
                "Línea " + linea
                        + " del archivo de configuración: "
                        + problema
        );

        this.linea = linea;
    }

    public ConfiguracionCorruptaException(
            int linea,
            String problema,
            Throwable causa
    ) {
        super(
                "Línea " + linea
                        + " del archivo de configuración: "
                        + problema,
                causa
        );

        this.linea = linea;
    }

    public int linea() {
        return linea;
    }
}