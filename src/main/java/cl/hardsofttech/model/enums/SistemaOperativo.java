package cl.hardsofttech.model.enums;

public enum SistemaOperativo {
    ANDROID("Android"),
    IOS("iOS");

    private final String etiqueta;

    SistemaOperativo(String etiqueta) {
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
