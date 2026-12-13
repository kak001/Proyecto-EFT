package cl.hardsofttech.model.enums;

public enum TipoEquipo {
    NOTEBOOK("Notebook"),
    PC_ESCRITORIO("PC Escritorio");

    private final String etiqueta;

    TipoEquipo(String etiqueta) {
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
