package cl.hardsofttech.model;

import cl.hardsofttech.model.enums.CategoriaFalla;
import cl.hardsofttech.model.enums.EstadoPantalla;
import cl.hardsofttech.model.enums.SistemaOperativo;
import cl.hardsofttech.util.Validador;

public class Celular extends Dispositivo {

    private SistemaOperativo sistemaOperativo;
    private EstadoPantalla estadoPantalla;

    public Celular(String codigo, String modelo, int anioFabricacion,
                   CategoriaFalla categoriaFalla, String descripcionProblema,
                   Propietario propietario, SistemaOperativo sistemaOperativo,
                   EstadoPantalla estadoPantalla) {
        super(codigo, modelo, anioFabricacion, categoriaFalla, descripcionProblema, propietario);
        setSistemaOperativo(sistemaOperativo);
        setEstadoPantalla(estadoPantalla);
    }

    @Override
    public int calcularCosto() {
        int costo = 20000;
        if (estadoPantalla == EstadoPantalla.TRIZADA || estadoPantalla == EstadoPantalla.SIN_IMAGEN) {
            costo += 15000;
        }
        if (sistemaOperativo == SistemaOperativo.IOS) {
            costo += 5000;
        }
        return costo;
    }
    
    @Override
    public int calcularTiempoEstimadoHoras() {
        int horas = 3;
        if (estadoPantalla != EstadoPantalla.INTACTA) {
            horas += 2;
        }
        return horas;
    }

    @Override
    public String getTipo() {
        return "Celular";
    }

    @Override
    public String getDetalle() {
        return sistemaOperativo.getEtiqueta() + " - Pantalla: " + estadoPantalla.getEtiqueta();
    }

    public SistemaOperativo getSistemaOperativo() {
        return sistemaOperativo;
    }

    public EstadoPantalla getEstadoPantalla() {
        return estadoPantalla;
    }

    public void setSistemaOperativo(SistemaOperativo sistemaOperativo) {
        this.sistemaOperativo = Validador.opcionObligatoria("Sistema operativo", sistemaOperativo);
    }

    public void setEstadoPantalla(EstadoPantalla estadoPantalla) {
        this.estadoPantalla = Validador.opcionObligatoria("Estado de pantalla", estadoPantalla);
    }
}
