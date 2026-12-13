package cl.hardsofttech.model;

import cl.hardsofttech.model.enums.CategoriaFalla;
import cl.hardsofttech.model.enums.MarcaConsola;
import cl.hardsofttech.util.Validador;

public class Consola extends Dispositivo {

    public static final int CONTROLES_MIN = 0;
    public static final int CONTROLES_MAX = 4;

    private MarcaConsola marca;
    private int cantidadControles;

    public Consola(String codigo, String modelo, int anioFabricacion,
                   CategoriaFalla categoriaFalla, String descripcionProblema,
                   Propietario propietario, MarcaConsola marca, int cantidadControles) {
        super(codigo, modelo, anioFabricacion, categoriaFalla, descripcionProblema, propietario);
        setMarca(marca);
        setCantidadControles(cantidadControles);
    }

    @Override
    public int calcularCosto() {
        int costo = 22000 + 3000 * cantidadControles;
        if (getCategoriaFalla().incluyeHardware()) {
            costo += 7000;
        }
        return costo;
    }
    
    @Override
    public int calcularTiempoEstimadoHoras() {
        int horas = 4;
        if (getCategoriaFalla().incluyeHardware()) {
            horas += 4;
        }
        return horas;
    }

    @Override
    public String getTipo() {
        return "Consola";
    }

    @Override
    public String getDetalle() {
        return marca.getEtiqueta() + " - " + cantidadControles + " control(es)";
    }

    public MarcaConsola getMarca() {
        return marca;
    }

    public int getCantidadControles() {
        return cantidadControles;
    }

    public void setMarca(MarcaConsola marca) {
        this.marca = Validador.opcionObligatoria("Marca", marca);
    }

    public void setCantidadControles(int cantidadControles) {
        this.cantidadControles = Validador.enteroEnRango("Cantidad de controles", cantidadControles,
                CONTROLES_MIN, CONTROLES_MAX);
    }
}
