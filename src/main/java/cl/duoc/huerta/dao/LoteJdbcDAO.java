package cl.duoc.huerta.dao;

import cl.duoc.huerta.conexion.ConexionBD;
import cl.duoc.huerta.modelo.*;
import java.sql.*;
import java.time.format.DateTimeFormatter;
import java.util.*;

public final class LoteJdbcDAO implements LoteDAO {
    private static final DateTimeFormatter FECHA = DateTimeFormatter.ofPattern("dd/MM/uuuu");

    @Override
    public List<LoteProducto> listar() throws SQLException {
        String sql = """
            SELECT l.*, p.rut, p.nombre AS proveedor_nombre, p.telefono, p.zona_origen
            FROM lote_producto l JOIN proveedor p ON p.id = l.proveedor_id
            ORDER BY l.codigo_lote
            """;
        List<LoteProducto> lotes = new ArrayList<>();
        try (var cn = ConexionBD.conectar(); var ps = cn.prepareStatement(sql); var rs = ps.executeQuery()) {
            while (rs.next()) lotes.add(leerLote(rs));
        }
        return lotes;
    }

    @Override
    public boolean existeCodigo(String codigo) throws SQLException {
        String sql = "SELECT 1 FROM lote_producto WHERE codigo_lote = ?";
        try (var cn = ConexionBD.conectar(); var ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            try (var rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    @Override
    public boolean insertar(LoteProducto lote, int proveedorId) throws SQLException {
        String sql = """
            INSERT INTO lote_producto
            (codigo_lote, proveedor_id, tipo, producto, peso_inicial_kg, precio_kg, estado,
             madurez, refrigerada, cultivo, fecha_recepcion, dias_vida_util)
            VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
            """;
        try (var cn = ConexionBD.conectar(); var ps = cn.prepareStatement(sql)) {
            ps.setString(1, lote.getCodigo());
            ps.setInt(2, proveedorId);
            ps.setString(3, lote instanceof Fruta ? "FRUTA" : "HORTALIZA");
            ps.setString(4, lote.getProducto());
            ps.setBigDecimal(5, lote.getPesoInicialKg());
            ps.setInt(6, lote.getPrecioKg());
            ps.setString(7, lote.getEstado().name());
            asignarAtributosSubtipo(ps, lote, 8);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean actualizar(LoteProducto lote, int proveedorId) throws SQLException {
        String sql = """
            UPDATE lote_producto
            SET proveedor_id = ?, tipo = ?, producto = ?, peso_inicial_kg = ?, precio_kg = ?,
                estado = ?, madurez = ?, refrigerada = ?, cultivo = ?, fecha_recepcion = ?, dias_vida_util = ?
            WHERE codigo_lote = ?
            """;
        try (var cn = ConexionBD.conectar(); var ps = cn.prepareStatement(sql)) {
            ps.setInt(1, proveedorId);
            ps.setString(2, lote instanceof Fruta ? "FRUTA" : "HORTALIZA");
            ps.setString(3, lote.getProducto());
            ps.setBigDecimal(4, lote.getPesoInicialKg());
            ps.setInt(5, lote.getPrecioKg());
            ps.setString(6, lote.getEstado().name());
            asignarAtributosSubtipo(ps, lote, 7);
            ps.setString(12, lote.getCodigo());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean eliminar(String codigo) throws SQLException {
        String sql = "DELETE FROM lote_producto WHERE codigo_lote = ?";
        try (var cn = ConexionBD.conectar(); var ps = cn.prepareStatement(sql)) {
            ps.setString(1, codigo);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean cambiarEstado(String codigo, EstadoLote anterior, EstadoLote siguiente) throws SQLException {
        String sql = "UPDATE lote_producto SET estado = ? WHERE codigo_lote = ? AND estado = ?";
        try (var cn = ConexionBD.conectar(); var ps = cn.prepareStatement(sql)) {
            ps.setString(1, siguiente.name());
            ps.setString(2, codigo);
            ps.setString(3, anterior.name());
            return ps.executeUpdate() == 1;
        }
    }

    private void asignarAtributosSubtipo(PreparedStatement ps, LoteProducto lote, int inicioIdx) throws SQLException {
        if (lote instanceof Fruta f) {
            ps.setString(inicioIdx, f.getMadurez().name());
            ps.setBoolean(inicioIdx + 1, f.isRefrigerada());
            ps.setNull(inicioIdx + 2, Types.VARCHAR);
            ps.setNull(inicioIdx + 3, Types.DATE);
            ps.setNull(inicioIdx + 4, Types.INTEGER);
        } else if (lote instanceof Hortaliza h) {
            ps.setNull(inicioIdx, Types.VARCHAR);
            ps.setNull(inicioIdx + 1, Types.BOOLEAN);
            ps.setString(inicioIdx + 2, h.getCultivo().name());
            ps.setDate(inicioIdx + 3, java.sql.Date.valueOf(h.getRecepcion()));
            ps.setInt(inicioIdx + 4, h.getVidaUtil());
        }
    }

    private LoteProducto leerLote(ResultSet rs) throws SQLException {
        var proveedor = new Proveedor(rs.getString("rut"), rs.getString("proveedor_nombre"),
                rs.getString("telefono"), rs.getString("zona_origen"));
        var codigo = rs.getString("codigo_lote");
        var nombre = rs.getString("producto");
        var peso = rs.getBigDecimal("peso_inicial_kg");
        int precio = rs.getInt("precio_kg");
        LoteProducto lote = switch (rs.getString("tipo")) {
            case "FRUTA" -> new Fruta(codigo, nombre, peso, precio, proveedor,
                    Fruta.Madurez.valueOf(rs.getString("madurez")), rs.getBoolean("refrigerada"));
            case "HORTALIZA" -> new Hortaliza(codigo, nombre, peso, precio, proveedor,
                    Hortaliza.Cultivo.valueOf(rs.getString("cultivo")),
                    FECHA.format(rs.getDate("fecha_recepcion").toLocalDate()), rs.getInt("dias_vida_util"));
            default -> throw new SQLException("Tipo de lote desconocido.");
        };
        var estado = EstadoLote.valueOf(rs.getString("estado"));
        if (estado != EstadoLote.RECIBIDO) lote.pasarAExhibicion();
        if (estado == EstadoLote.AGOTADO) lote.marcarAgotado(true);
        return lote;
    }
}