package cl.hardsofttech.dao;

import cl.hardsofttech.exception.AccesoDatosException;
import cl.hardsofttech.model.Propietario;

import java.util.Optional;

public interface PropietarioDAO {

    boolean insertar(Propietario propietario) throws AccesoDatosException;

    boolean actualizar(Propietario propietario) throws AccesoDatosException;

    Optional<Propietario> buscarPorRut(String rut) throws AccesoDatosException;
}
