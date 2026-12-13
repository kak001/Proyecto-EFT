package cl.hardsofttech.dao;

import cl.hardsofttech.conexionDB.ConexionDB;
import cl.hardsofttech.exception.AccesoDatosException;
import cl.hardsofttech.exception.ValidacionException;
import cl.hardsofttech.model.Celular;
import cl.hardsofttech.model.Computador;
import cl.hardsofttech.model.Consola;
import cl.hardsofttech.model.Dispositivo;
import cl.hardsofttech.model.Propietario;
import cl.hardsofttech.model.enums.CategoriaFalla;
import cl.hardsofttech.model.enums.Estado;
import cl.hardsofttech.model.enums.EstadoPantalla;
import cl.hardsofttech.model.enums.MarcaConsola;
import cl.hardsofttech.model.enums.SistemaOperativo;
import cl.hardsofttech.model.enums.TipoEquipo;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class DispositivoDAOImpl implements DispositivoDAO {

    private static final String SQL_SELECT = """
            SELECT d.codigo, d.modelo, d.anio_fabricacion, d.categoria_falla, d.descripcion,
                   d.estado, d.tipo,
                   p.rut, p.nombre_completo, p.telefono,
                   c.tipo_equipo, c.ram_gb,
                   ce.sistema_operativo, ce.estado_pantalla,
                   co.marca, co.cantidad_controles
            FROM dispositivo d
            JOIN propietario p ON p.rut = d.rut_propietario
            LEFT JOIN computador c ON c.codigo = d.codigo
            LEFT JOIN celular ce ON ce.codigo = d.codigo
            LEFT JOIN consola co ON co.codigo = d.codigo
            """;

    private static final String SQL_LISTAR = SQL_SELECT + " ORDER BY d.codigo";
    private static final String SQL_BUSCAR = SQL_SELECT + " WHERE d.codigo = ?";

    private static final String SQL_INSERT_DISPOSITIVO =
            "INSERT INTO dispositivo (codigo, modelo, anio_fabricacion, categoria_falla, descripcion, "
                    + "estado, tipo, rut_propietario) VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_INSERT_COMPUTADOR =
            "INSERT INTO computador (codigo, tipo_equipo, ram_gb) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_CELULAR =
            "INSERT INTO celular (codigo, sistema_operativo, estado_pantalla) VALUES (?, ?, ?)";
    private static final String SQL_INSERT_CONSOLA =
            "INSERT INTO consola (codigo, marca, cantidad_controles) VALUES (?, ?, ?)";

    private static final String SQL_UPDATE_DISPOSITIVO =
            "UPDATE dispositivo SET modelo = ?, anio_fabricacion = ?, categoria_falla = ?, "
                    + "descripcion = ?, estado = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_COMPUTADOR =
            "UPDATE computador SET tipo_equipo = ?, ram_gb = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_CELULAR =
            "UPDATE celular SET sistema_operativo = ?, estado_pantalla = ? WHERE codigo = ?";
    private static final String SQL_UPDATE_CONSOLA =
            "UPDATE consola SET marca = ?, cantidad_controles = ? WHERE codigo = ?";

    private static final String SQL_UPDATE_ESTADO = "UPDATE dispositivo SET estado = ? WHERE codigo = ?";
    private static final String SQL_DELETE = "DELETE FROM dispositivo WHERE codigo = ?";
    private static final String SQL_EXISTE = "SELECT COUNT(*) FROM dispositivo WHERE codigo = ?";
    private static final String SQL_CONTAR_PROPIETARIO =
            "SELECT COUNT(*) FROM dispositivo WHERE rut_propietario = ? AND estado <> ?";
    private static final String SQL_CONTAR_TIPO =
            "SELECT COUNT(*) FROM dispositivo WHERE tipo = ? AND estado <> ?";
    private static final String SQL_MAX_CODIGO = "SELECT MAX(codigo) FROM dispositivo";

    @Override
    public boolean insertar(Dispositivo d) throws AccesoDatosException {
        Connection con = null;
        try {
            con = ConexionDB.obtenerConexion();
            con.setAutoCommit(false);
            boolean insertado = insertarBase(con, d) && insertarSubtipo(con, d);
            if (insertado) {
                con.commit();
            } else {
                ConexionDB.revertir(con);
            }
            return insertado;
        } catch (SQLException e) {
            ConexionDB.revertir(con);
            throw new AccesoDatosException("No se pudo registrar el dispositivo " + d.getCodigo()
                    + ": " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrar(con);
        }
    }

    @Override
    public boolean actualizar(Dispositivo d) throws AccesoDatosException {
        Connection con = null;
        try {
            con = ConexionDB.obtenerConexion();
            con.setAutoCommit(false);
            boolean actualizado = actualizarBase(con, d) && actualizarSubtipo(con, d);
            if (actualizado) {
                con.commit();
            } else {
                ConexionDB.revertir(con);
            }
            return actualizado;
        } catch (SQLException e) {
            ConexionDB.revertir(con);
            throw new AccesoDatosException("No se pudo actualizar el dispositivo " + d.getCodigo()
                    + ": " + e.getMessage(), e);
        } finally {
            ConexionDB.cerrar(con);
        }
    }

    @Override
    public boolean actualizarEstado(String codigo, Estado nuevoEstado) throws AccesoDatosException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_UPDATE_ESTADO)) {
            ps.setString(1, nuevoEstado.name());
            ps.setString(2, codigo);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo cambiar el estado de " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String codigo) throws AccesoDatosException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_DELETE)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo eliminar el dispositivo " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Dispositivo> buscarPorCodigo(String codigo) throws AccesoDatosException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_BUSCAR)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapear(rs, new HashMap<>()));
                }
                return Optional.empty();
            }
        } catch (SQLException | ValidacionException e) {
            throw new AccesoDatosException("No se pudo consultar el dispositivo " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public List<Dispositivo> listarTodos() throws AccesoDatosException {
        List<Dispositivo> lista = new ArrayList<>();
        Map<String, Propietario> propietarios = new HashMap<>();
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_LISTAR);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs, propietarios));
            }
            return lista;
        } catch (SQLException | ValidacionException e) {
            throw new AccesoDatosException("No se pudieron cargar los dispositivos: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean existeCodigo(String codigo) throws AccesoDatosException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_EXISTE)) {
            ps.setString(1, codigo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo verificar el código " + codigo + ": " + e.getMessage(), e);
        }
    }

    @Override
    public int contarActivosPorPropietario(String rut) throws AccesoDatosException {
        return contar(SQL_CONTAR_PROPIETARIO, rut);
    }

    @Override
    public int contarActivosPorTipo(String tipo) throws AccesoDatosException {
        return contar(SQL_CONTAR_TIPO, tipo.toUpperCase(Locale.ROOT));
    }

    @Override
    public String siguienteCodigo() throws AccesoDatosException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(SQL_MAX_CODIGO);
             ResultSet rs = ps.executeQuery()) {
            int siguiente = 1001;
            if (rs.next() && rs.getString(1) != null) {
                siguiente = Integer.parseInt(rs.getString(1).substring(3)) + 1;
            }
            if (siguiente > 9999) {
                throw new AccesoDatosException("Se agotaron los códigos de orden disponibles (ST-9999).");
            }
            return String.format("ST-%04d", siguiente);
        } catch (SQLException | NumberFormatException e) {
            throw new AccesoDatosException("No se pudo calcular el siguiente código: " + e.getMessage(), e);
        }
    }

    private int contar(String sql, String filtro) throws AccesoDatosException {
        try (Connection con = ConexionDB.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, filtro);
            ps.setString(2, Estado.ENTREGADO.name());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        } catch (SQLException e) {
            throw new AccesoDatosException("No se pudo contar los dispositivos activos: " + e.getMessage(), e);
        }
    }

    private boolean insertarBase(Connection con, Dispositivo d) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_DISPOSITIVO)) {
            ps.setString(1, d.getCodigo());
            ps.setString(2, d.getModelo());
            ps.setInt(3, d.getAnioFabricacion());
            ps.setString(4, d.getCategoriaFalla().name());
            ps.setString(5, d.getDescripcionProblema());
            ps.setString(6, d.getEstado().name());
            ps.setString(7, d.getTipo().toUpperCase(Locale.ROOT));
            ps.setString(8, d.getPropietario().getRut());
            return ps.executeUpdate() == 1;
        }
    }

    private boolean insertarSubtipo(Connection con, Dispositivo d) throws SQLException {
        if (d instanceof Computador c) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_COMPUTADOR)) {
                ps.setString(1, c.getCodigo());
                ps.setString(2, c.getTipoEquipo().name());
                ps.setInt(3, c.getRamGb());
                return ps.executeUpdate() == 1;
            }
        } else if (d instanceof Celular ce) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_CELULAR)) {
                ps.setString(1, ce.getCodigo());
                ps.setString(2, ce.getSistemaOperativo().name());
                ps.setString(3, ce.getEstadoPantalla().name());
                return ps.executeUpdate() == 1;
            }
        } else if (d instanceof Consola co) {
            try (PreparedStatement ps = con.prepareStatement(SQL_INSERT_CONSOLA)) {
                ps.setString(1, co.getCodigo());
                ps.setString(2, co.getMarca().name());
                ps.setInt(3, co.getCantidadControles());
                return ps.executeUpdate() == 1;
            }
        }
        throw new SQLException("Tipo de dispositivo no soportado: " + d.getClass().getSimpleName());
    }

    private boolean actualizarBase(Connection con, Dispositivo d) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_DISPOSITIVO)) {
            ps.setString(1, d.getModelo());
            ps.setInt(2, d.getAnioFabricacion());
            ps.setString(3, d.getCategoriaFalla().name());
            ps.setString(4, d.getDescripcionProblema());
            ps.setString(5, d.getEstado().name());
            ps.setString(6, d.getCodigo());
            return ps.executeUpdate() == 1;
        }
    }

    private boolean actualizarSubtipo(Connection con, Dispositivo d) throws SQLException {
        if (d instanceof Computador c) {
            try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_COMPUTADOR)) {
                ps.setString(1, c.getTipoEquipo().name());
                ps.setInt(2, c.getRamGb());
                ps.setString(3, c.getCodigo());
                return ps.executeUpdate() == 1;
            }
        } else if (d instanceof Celular ce) {
            try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_CELULAR)) {
                ps.setString(1, ce.getSistemaOperativo().name());
                ps.setString(2, ce.getEstadoPantalla().name());
                ps.setString(3, ce.getCodigo());
                return ps.executeUpdate() == 1;
            }
        } else if (d instanceof Consola co) {
            try (PreparedStatement ps = con.prepareStatement(SQL_UPDATE_CONSOLA)) {
                ps.setString(1, co.getMarca().name());
                ps.setInt(2, co.getCantidadControles());
                ps.setString(3, co.getCodigo());
                return ps.executeUpdate() == 1;
            }
        }
        throw new SQLException("Tipo de dispositivo no soportado: " + d.getClass().getSimpleName());
    }
    
    private Dispositivo mapear(ResultSet rs, Map<String, Propietario> propietarios) throws SQLException {
        String rut = rs.getString("rut");
        Propietario propietario = propietarios.get(rut);
        if (propietario == null) {
            propietario = new Propietario(rut, rs.getString("nombre_completo"), rs.getString("telefono"));
            propietarios.put(rut, propietario);
        }

        String codigo = rs.getString("codigo");
        String modelo = rs.getString("modelo");
        int anio = rs.getInt("anio_fabricacion");
        CategoriaFalla falla = convertir(CategoriaFalla.class, rs.getString("categoria_falla"));
        String descripcion = rs.getString("descripcion");
        String tipo = rs.getString("tipo");

        Dispositivo dispositivo;
        switch (tipo) {
            case "COMPUTADOR" -> dispositivo = new Computador(codigo, modelo, anio, falla, descripcion, propietario,
                    convertir(TipoEquipo.class, rs.getString("tipo_equipo")), rs.getInt("ram_gb"));
            case "CELULAR" -> dispositivo = new Celular(codigo, modelo, anio, falla, descripcion, propietario,
                    convertir(SistemaOperativo.class, rs.getString("sistema_operativo")),
                    convertir(EstadoPantalla.class, rs.getString("estado_pantalla")));
            case "CONSOLA" -> dispositivo = new Consola(codigo, modelo, anio, falla, descripcion, propietario,
                    convertir(MarcaConsola.class, rs.getString("marca")), rs.getInt("cantidad_controles"));
            default -> throw new SQLException("Tipo de dispositivo desconocido en la BD: " + tipo);
        }
        dispositivo.setEstado(convertir(Estado.class, rs.getString("estado")));
        propietario.agregarDispositivo(dispositivo);
        return dispositivo;
    }

    private static <E extends Enum<E>> E convertir(Class<E> tipoEnum, String valor) throws SQLException {
        if (valor == null) {
            throw new SQLException("Falta un dato obligatorio (" + tipoEnum.getSimpleName() + ") en la BD.");
        }
        try {
            return Enum.valueOf(tipoEnum, valor);
        } catch (IllegalArgumentException e) {
            throw new SQLException("Valor '" + valor + "' no válido para " + tipoEnum.getSimpleName() + ".");
        }
    }
}
