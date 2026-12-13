package cl.hardsofttech.model.enums;

public enum EstadoPantalla {
    INTACTA("Intacta"),
    TRIZADA("Trizada"),
    SIN_IMAGEN("Sin imagen");

    private final String etiqueta;

    EstadoPantalla(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
    
    @Override
    public String toString() {
        return etiqueta;
    }
}
