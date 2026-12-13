package cl.hardsofttech.model;

import cl.hardsofttech.model.enums.CategoriaFalla;
import cl.hardsofttech.model.enums.Estado;
import cl.hardsofttech.util.Validador;

import java.util.regex.Pattern;

public abstract class Dispositivo implements EvaluacionTecnica {

    public static final int ANIO_MIN = 2005;
    public static final int ANIO_MAX = 2026;
    public static final int DESCRIPCION_MAX = 1000;
    private static final Pattern PATRON_CODIGO = Pattern.compile("^ST-\\d{4}$");
    private static final double RECARGO_URGENCIA = 0.20;

    private final String codigo;
    private String modelo;
    private int anioFabricacion;
    private CategoriaFalla categoriaFalla;
    private String descripcionProblema;
    private Estado estado;
    private Propietario propietario;

    protected Dispositivo(String codigo, String modelo, int anioFabricacion,
                          CategoriaFalla categoriaFalla, String descripcionProblema,
                          Propietario propietario) {
        this.codigo = Validador.formato("Código de orden", codigo, PATRON_CODIGO, "ST-1001");
        setModelo(modelo);
        setAnioFabricacion(anioFabricacion);
        setCategoriaFalla(categoriaFalla);
        setDescripcionProblema(descripcionProblema);
        setPropietario(propietario);
        this.estado = Estado.INGRESADO;
    }

    public abstract int calcularCosto();

    public abstract String getTipo();

    public abstract String getDetalle();

    public int calcularCosto(boolean urgente) {
        int base = calcularCosto();
        return urgente ? (int) Math.round(base * (1 + RECARGO_URGENCIA)) : base;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getModelo() {
        return modelo;
    }

    public int getAnioFabricacion() {
        return anioFabricacion;
    }

    public CategoriaFalla getCategoriaFalla() {
        return categoriaFalla;
    }

    public String getDescripcionProblema() {
        return descripcionProblema;
    }

    public Estado getEstado() {
        return estado;
    }

    public Propietario getPropietario() {
        return propietario;
    }

    public void setModelo(String modelo) {
        this.modelo = Validador.textoObligatorio("Modelo", modelo);
    }

    public void setAnioFabricacion(int anioFabricacion) {
        this.anioFabricacion = Validador.enteroEnRango("Año de fabricación", anioFabricacion, ANIO_MIN, ANIO_MAX);
    }

    public void setCategoriaFalla(CategoriaFalla categoriaFalla) {
        this.categoriaFalla = Validador.opcionObligatoria("Categoría de falla", categoriaFalla);
    }

    public void setDescripcionProblema(String descripcionProblema) {
        this.descripcionProblema = Validador.textoMaximo("Descripción del problema", descripcionProblema, DESCRIPCION_MAX);
    }

    public void setEstado(Estado estado) {
        this.estado = Validador.opcionObligatoria("Estado", estado);
    }

    public void setPropietario(Propietario propietario) {
        this.propietario = Validador.opcionObligatoria("Propietario", propietario);
    }

    @Override
    public String toString() {
        return codigo + " - " + getTipo() + " " + modelo + " (" + estado + ")";
    }
}
