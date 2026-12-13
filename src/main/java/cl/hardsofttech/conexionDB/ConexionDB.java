package cl.hardsofttech.conexionDB;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionDB {

    // ==================== PARÁMETROS DE CONEXIÓN ====================
    private static final String HOST = "127.0.0.1";
    private static final String PUERTO = "3307";
    private static final String BASE_DATOS = "hardsofttech";
    private static final String USUARIO = "root";
    private static final String PASSWORD = "";
    // =============================================================================

    private static final String OPCIONES = "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private ConexionDB() {
    }

    public static Connection obtenerConexion() throws SQLException {
        if (!parametrosCompletos()) {
            throw new SQLException("Faltan los parámetros de conexión. Completa HOST, PUERTO, BASE_DATOS "
                    + "y USUARIO en la clase ConexionDB.");
        }
        String url = "jdbc:mysql://" + HOST + ":" + PUERTO + "/" + BASE_DATOS + OPCIONES;
        return DriverManager.getConnection(url, USUARIO, PASSWORD);
    }

    public static void cerrar(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.close();
        } catch (SQLException e) {
            System.err.println("No se pudo cerrar la conexión: " + e.getMessage());
        }
    }

    public static void revertir(Connection conexion) {
        if (conexion == null) {
            return;
        }
        try {
            conexion.rollback();
        } catch (SQLException e) {
            System.err.println("No se pudo revertir la transacción: " + e.getMessage());
        }
    }

    public static boolean probarConexion() {
        try (Connection c = obtenerConexion()) {
            return c.isValid(3);
        } catch (SQLException e) {
            return false;
        }
    }

    private static boolean parametrosCompletos() {
        return !HOST.isBlank() && !PUERTO.isBlank() && !BASE_DATOS.isBlank() && !USUARIO.isBlank();
    }
}
