package cl.hardsofttech.model.enums;

public enum Estado {
    INGRESADO("Ingresado"),
    EN_DIAGNOSTICO("En diagnóstico"),
    EN_REPARACION("En reparación"),
    LISTO_PARA_RETIRO("Listo para retiro"),
    ENTREGADO("Entregado");

    private final String etiqueta;

    Estado(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean esUltimo() {
        return this == ENTREGADO;
    }

    public Estado siguiente() {
        if (esUltimo()) {
            throw new IllegalStateException("El estado '" + etiqueta + "' es el último; no tiene siguiente.");
        }
        return values()[ordinal() + 1];
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
