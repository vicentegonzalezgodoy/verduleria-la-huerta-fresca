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

    private LoteProducto leerLote(ResultSet rs) throws SQLException {
        var proveedor = new Proveedor(rs.getString("rut"), rs.getString("proveedor_nombre"),
                rs.getString("telefono"), rs.getString("zona_origen"));
        var codigo = rs.getString("codigo_lote");
        var nombre = rs.getString("producto");
        var peso = rs.getBigDecimal("peso_inicial_kg");
        int precio = rs.getInt("precio_kg");
        LoteProducto lote = switch (rs.getString("tipo")) {
            case "FRUTA" -> new Fruta(codigo,nombre,peso,precio,proveedor,
                    Fruta.Madurez.valueOf(rs.getString("madurez")),rs.getBoolean("refrigerada"));
            case "HORTALIZA" -> new Hortaliza(codigo,nombre,peso,precio,proveedor,
                    Hortaliza.Cultivo.valueOf(rs.getString("cultivo")),
                    FECHA.format(rs.getDate("fecha_recepcion").toLocalDate()),rs.getInt("dias_vida_util"));
            default -> throw new SQLException("Tipo de lote desconocido.");
        };
        var estado = EstadoLote.valueOf(rs.getString("estado"));
        if (estado != EstadoLote.RECIBIDO) lote.pasarAExhibicion();
        if (estado == EstadoLote.AGOTADO) lote.marcarAgotado(true);
        return lote;
    }

    @Override
    public boolean cambiarEstado(String codigo, EstadoLote anterior, EstadoLote siguiente) throws SQLException {
        String sql = "UPDATE lote_producto SET estado = ? WHERE codigo_lote = ? AND estado = ?";
        try (var cn = ConexionBD.conectar(); var ps = cn.prepareStatement(sql)) {
            ps.setString(1,siguiente.name());
            ps.setString(2,codigo);
            ps.setString(3,anterior.name());
            return ps.executeUpdate() == 1;
        }
    }
}
