package cl.hardsofttech.repository;

import cl.hardsofttech.dao.DispositivoDAO;
import cl.hardsofttech.dao.PropietarioDAO;
import cl.hardsofttech.exception.AccesoDatosException;
import cl.hardsofttech.exception.ValidacionException;
import cl.hardsofttech.model.Dispositivo;
import cl.hardsofttech.model.Propietario;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public class DispositivoRepository {

    private static final Map<String, Integer> CAPACIDAD_POR_TIPO = Map.of(
            "Computador", 15,
            "Celular", 20,
            "Consola", 10);

    private final DispositivoDAO dispositivoDAO;
    private final PropietarioDAO propietarioDAO;
    private final ObservableList<Dispositivo> dispositivos = FXCollections.observableArrayList();

    public DispositivoRepository(DispositivoDAO dispositivoDAO, PropietarioDAO propietarioDAO) {
        this.dispositivoDAO = dispositivoDAO;
        this.propietarioDAO = propietarioDAO;
    }

    public ObservableList<Dispositivo> getDispositivos() {
        return dispositivos;
    }

    public void cargarDesdeBD() throws AccesoDatosException {
        List<Dispositivo> desdeBD = dispositivoDAO.listarTodos();
        dispositivos.setAll(desdeBD);
    }

    public void registrar(Dispositivo dispositivo) throws AccesoDatosException {
        if (dispositivoDAO.existeCodigo(dispositivo.getCodigo())) {
            throw new ValidacionException("Ya existe una orden con el código " + dispositivo.getCodigo() + ".");
        }
        validarLimites(dispositivo);
        guardarPropietario(dispositivo.getPropietario());
        if (!dispositivoDAO.insertar(dispositivo)) {
            throw new AccesoDatosException("No se registró el dispositivo (ninguna fila afectada).");
        }
        cargarDesdeBD();
    }

    public void modificar(Dispositivo dispositivo) throws AccesoDatosException {
        if (!dispositivoDAO.actualizar(dispositivo)) {
            throw new AccesoDatosException("No se encontró la orden " + dispositivo.getCodigo() + " para actualizar.");
        }
        cargarDesdeBD();
    }

    public void avanzarEstado(Dispositivo dispositivo) throws AccesoDatosException {
        if (dispositivo.getEstado().esUltimo()) {
            throw new ValidacionException("La orden " + dispositivo.getCodigo()
                    + " ya está en el estado final (" + dispositivo.getEstado() + ").");
        }
        if (!dispositivoDAO.actualizarEstado(dispositivo.getCodigo(), dispositivo.getEstado().siguiente())) {
            throw new AccesoDatosException("No se encontró la orden " + dispositivo.getCodigo() + ".");
        }
        cargarDesdeBD();
    }

    public void eliminar(Dispositivo dispositivo) throws AccesoDatosException {
        if (!dispositivoDAO.eliminar(dispositivo.getCodigo())) {
            throw new AccesoDatosException("No se encontró la orden " + dispositivo.getCodigo() + " para eliminar.");
        }
        cargarDesdeBD();
    }

    public String sugerirCodigo() throws AccesoDatosException {
        return dispositivoDAO.siguienteCodigo();
    }

    public Optional<Propietario> buscarPropietario(String rut) throws AccesoDatosException {
        return propietarioDAO.buscarPorRut(rut);
    }

    private void validarLimites(Dispositivo d) throws AccesoDatosException {
        int activosPropietario = dispositivoDAO.contarActivosPorPropietario(d.getPropietario().getRut());
        if (activosPropietario >= Propietario.MAX_DISPOSITIVOS_ACTIVOS) {
            throw new ValidacionException("El propietario ya tiene " + Propietario.MAX_DISPOSITIVOS_ACTIVOS
                    + " dispositivos activos. Debe retirar alguno antes de ingresar otro.");
        }
        int capacidad = CAPACIDAD_POR_TIPO.getOrDefault(d.getTipo(), Integer.MAX_VALUE);
        if (dispositivoDAO.contarActivosPorTipo(d.getTipo()) >= capacidad) {
            throw new ValidacionException("El taller alcanzó su capacidad máxima de " + capacidad
                    + " órdenes activas de tipo " + d.getTipo() + ".");
        }
    }
    
    private void guardarPropietario(Propietario propietario) throws AccesoDatosException {
        Optional<Propietario> existente = propietarioDAO.buscarPorRut(propietario.getRut());
        boolean ok = existente.isPresent()
                ? propietarioDAO.actualizar(propietario)
                : propietarioDAO.insertar(propietario);
        if (!ok) {
            throw new AccesoDatosException("No se pudo guardar al propietario " + propietario.getRut() + ".");
        }
    }
}
