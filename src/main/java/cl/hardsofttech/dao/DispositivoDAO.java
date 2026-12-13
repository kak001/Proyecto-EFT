package cl.hardsofttech.dao;

import cl.hardsofttech.exception.AccesoDatosException;
import cl.hardsofttech.model.Dispositivo;
import cl.hardsofttech.model.enums.Estado;

import java.util.List;
import java.util.Optional;

public interface DispositivoDAO {

    boolean insertar(Dispositivo dispositivo) throws AccesoDatosException;

    boolean actualizar(Dispositivo dispositivo) throws AccesoDatosException;

    boolean actualizarEstado(String codigo, Estado nuevoEstado) throws AccesoDatosException;

    boolean eliminar(String codigo) throws AccesoDatosException;

    Optional<Dispositivo> buscarPorCodigo(String codigo) throws AccesoDatosException;

    List<Dispositivo> listarTodos() throws AccesoDatosException;

    boolean existeCodigo(String codigo) throws AccesoDatosException;

    int contarActivosPorPropietario(String rut) throws AccesoDatosException;

    int contarActivosPorTipo(String tipo) throws AccesoDatosException;

    String siguienteCodigo() throws AccesoDatosException;
}
