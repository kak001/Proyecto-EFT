package cl.hardsofttech.model.enums;

public enum CategoriaFalla {
    HARDWARE("Hardware"),
    SOFTWARE("Software"),
    AMBOS("Ambos");

    private final String etiqueta;

    CategoriaFalla(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }

    public boolean incluyeHardware() {
        return this == HARDWARE || this == AMBOS;
    }
}
