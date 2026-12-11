package cl.duoc.huerta.dao;

import cl.duoc.huerta.conexion.ConexionBD;
import cl.duoc.huerta.modelo.Proveedor;
import cl.duoc.huerta.modelo.ValidacionNegocioException;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public final class ProveedorJdbcDAO implements ProveedorDAO {

    @Override
    public List<Proveedor> listar() throws SQLException {
        String sql = "SELECT rut, nombre, telefono, zona_origen FROM proveedor ORDER BY nombre";
        List<Proveedor> lista = new ArrayList<>();
        try (var cn = ConexionBD.conectar();
             var ps = cn.prepareStatement(sql);
             var rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(new Proveedor(
                        rs.getString("rut"),
                        rs.getString("nombre"),
                        rs.getString("telefono"),
                        rs.getString("zona_origen")
                ));
            }
        }
        return lista;
    }

    @Override
    public Optional<Proveedor> buscarPorRut(String rut) throws SQLException {
        String sql = "SELECT rut, nombre, telefono, zona_origen FROM proveedor WHERE rut = ?";
        try (var cn = ConexionBD.conectar();
             var ps = cn.prepareStatement(sql)) {
            ps.setString(1, rut);
            try (var rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(new Proveedor(
                            rs.getString("rut"),
                            rs.getString("nombre"),
                            rs.getString("telefono"),
                            rs.getString("zona_origen")
                    ));
                }
            }
        }
        return Optional.empty();
    }

    @Override
    public int resolverId(Connection cn, Proveedor proveedor, boolean nuevo) throws SQLException {
        if (!nuevo) {
            try (var ps = cn.prepareStatement("SELECT id FROM proveedor WHERE rut = ?")) {
                ps.setString(1, proveedor.rut());
                try (var filas = ps.executeQuery()) {
                    if (filas.next()) return filas.getInt("id");
                }
            }
            throw new SQLException("El proveedor seleccionado ya no existe. Recargue la lista.");
        }

        String sql = "INSERT INTO proveedor (rut, nombre, telefono, zona_origen) VALUES (?, ?, ?, ?)";
        try (var ps = cn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, proveedor.rut());
            ps.setString(2, proveedor.nombre());
            ps.setString(3, proveedor.telefono());
            ps.setString(4, proveedor.zonaOrigen());
            ps.executeUpdate();
            try (var claves = ps.getGeneratedKeys()) {
                if (claves.next()) return claves.getInt(1);
            }
        } catch (SQLException e) {
            if (e.getErrorCode() == 1062) {
                throw new ValidacionNegocioException("El RUT ya existe. Desmarque Nuevo proveedor y selecciónelo en la lista.");
            }
            throw e;
        }
        throw new SQLException("No se obtuvo el identificador del proveedor.");
    }
}
