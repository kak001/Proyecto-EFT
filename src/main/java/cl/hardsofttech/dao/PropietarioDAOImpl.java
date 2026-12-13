package cl.hardsofttech.dao;

import cl.hardsofttech.conexionDB.ConexionDB;
import cl.hardsofttech.exception.AccesoDatosException;
import cl.hardsofttech.exception.ValidacionException;
import cl.hardsofttech.model.Propietario;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;

public class PropietarioDAOImpl implements PropietarioDAO {

    private static final String SQL_INSERTAR =
            "INSERT INTO propietario (rut, nombre_completo, telefono) VALUES (?, ?, ?)";
    private static final String SQL_ACTUALIZAR =
            "UPDATE propietario SET nombre_completo = ?, telefono = ? WHERE rut = ?";
    private static final String SQL_BUSCAR =
            "SELECT rut, nombre_completo, telefono FROM propietario WHERE rut = ?";

    @Override
    public boolean insertar(Propietario propietario) throws AccesoDatosException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_INSERTAR)) {
            ps.setString(1, propietario.getRut());
            ps.setString(2, propietario.getNombreCompleto());
            ps.setString(3, propietario.getTelefono());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo registrar al propietario " + propietario.getRut()
                    + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean actualizar(Propietario propietario) throws AccesoDatosException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_ACTUALIZAR)) {
            ps.setString(1, propietario.getNombreCompleto());
            ps.setString(2, propietario.getTelefono());
            ps.setString(3, propietario.getRut());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo actualizar al propietario " + propietario.getRut()
                    + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Propietario> buscarPorRut(String rut) throws AccesoDatosException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, rut);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Propietario(rs.getString("rut"),
                            rs.getString("nombre_completo"), rs.getString("telefono")));
                }
                return Optional.empty();
            }
        } catch (SQLException | ValidacionException e) {
            throw new AccesoDatosException("No se pudo consultar al propietario " + rut + ": " + e.getMessage(), e);
        }
    }
}
