package cl.hardsofttech.model;

import cl.hardsofttech.model.enums.CategoriaFalla;
import cl.hardsofttech.model.enums.TipoEquipo;
import cl.hardsofttech.util.Validador;

public class Computador extends Dispositivo {

    public static final int RAM_MIN = 2;
    public static final int RAM_MAX = 128;

    private TipoEquipo tipoEquipo;
    private int ramGb;

    public Computador(String codigo, String modelo, int anioFabricacion,
                      CategoriaFalla categoriaFalla, String descripcionProblema,
                      Propietario propietario, TipoEquipo tipoEquipo, int ramGb) {
        super(codigo, modelo, anioFabricacion, categoriaFalla, descripcionProblema, propietario);
        setTipoEquipo(tipoEquipo);
        setRamGb(ramGb);
    }

    @Override
    public int calcularCosto() {
        int costo = 25000;
        if (tipoEquipo == TipoEquipo.NOTEBOOK) {
            costo += 10000;
        }
        if (getCategoriaFalla().incluyeHardware()) {
            costo += 8000;
        }
        return costo;
    }

    @Override
    public int calcularTiempoEstimadoHoras() {
        int horas = 6;
        if (getCategoriaFalla().incluyeHardware()) {
            horas += 6;
        }
        return horas;
    }

    @Override
    public String getTipo() {
        return "Computador";
    }

    @Override
    public String getDetalle() {
        return tipoEquipo.getEtiqueta() + " (" + ramGb + " GB RAM)";
    }

    public TipoEquipo getTipoEquipo() {
        return tipoEquipo;
    }

    public int getRamGb() {
        return ramGb;
    }
    
    public void setTipoEquipo(TipoEquipo tipoEquipo) {
        this.tipoEquipo = Validador.opcionObligatoria("Tipo de equipo", tipoEquipo);
    }

    public void setRamGb(int ramGb) {
        this.ramGb = Validador.enteroEnRango("RAM (GB)", ramGb, RAM_MIN, RAM_MAX);
    }
}
