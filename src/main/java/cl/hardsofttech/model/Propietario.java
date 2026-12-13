package cl.hardsofttech.model;

import cl.hardsofttech.model.enums.Estado;
import cl.hardsofttech.util.Validador;

import java.util.ArrayList;
import java.util.List;

public class Propietario {

    public static final int MAX_DISPOSITIVOS_ACTIVOS = 4;

    private final String rut;
    private String nombreCompleto;
    private String telefono;
    private final List<Dispositivo> dispositivos = new ArrayList<>();

    public Propietario(String rut, String nombreCompleto, String telefono) {
        this.rut = Validador.rut(rut);
        setNombreCompleto(nombreCompleto);
        setTelefono(telefono);
    }

    public void agregarDispositivo(Dispositivo dispositivo) {
        Validador.opcionObligatoria("Dispositivo", dispositivo);
        dispositivos.add(dispositivo);
    }

    public boolean quitarDispositivo(Dispositivo dispositivo) {
        return dispositivos.remove(dispositivo);
    }

    public int cantidadDispositivosActivos() {
        int activos = 0;
        for (Dispositivo d : dispositivos) {
            if (d.getEstado() != Estado.ENTREGADO) {
                activos++;
            }
        }
        return activos;
    }

    public String getRut() {
        return rut;
    }

    public String getNombreCompleto() {
        return nombreCompleto;
    }

    public String getTelefono() {
        return telefono;
    }

    public List<Dispositivo> getDispositivos() {
        return List.copyOf(dispositivos);
    }

    public void setNombreCompleto(String nombreCompleto) {
        this.nombreCompleto = Validador.textoObligatorio("Nombre completo", nombreCompleto);
    }

    public void setTelefono(String telefono) {
        this.telefono = Validador.telefono(telefono);
    }

    @Override
    public String toString() {
        return nombreCompleto + " (" + rut + ")";
    }
}
