package cl.duoc.huerta.dao;

import cl.duoc.huerta.conexion.ConexionBD;
import cl.duoc.huerta.modelo.Proveedor;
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
    public int obtenerOInsertar(Proveedor p) throws SQLException {
        String buscarSql = "SELECT id FROM proveedor WHERE rut = ?";
        try (var cn = ConexionBD.conectar()) {
            try (var psBuscar = cn.prepareStatement(buscarSql)) {
                psBuscar.setString(1, p.rut());
                try (var rs = psBuscar.executeQuery()) {
                    if (rs.next()) return rs.getInt("id");
                }
            }
            String insertarSql = "INSERT INTO proveedor (rut, nombre, telefono, zona_origen) VALUES (?, ?, ?, ?)";
            try (var psIns = cn.prepareStatement(insertarSql, Statement.RETURN_GENERATED_KEYS)) {
                psIns.setString(1, p.rut());
                psIns.setString(2, p.nombre());
                psIns.setString(3, p.telefono());
                psIns.setString(4, p.zonaOrigen());
                if (psIns.executeUpdate() != 1) {
                    throw new SQLException("No se pudo registrar el proveedor.");
                }
                try (var keys = psIns.getGeneratedKeys()) {
                    if (keys.next()) return keys.getInt(1);
                }
            }
        }
        throw new SQLException("No se obtuvo el identificador del proveedor.");
    }
}