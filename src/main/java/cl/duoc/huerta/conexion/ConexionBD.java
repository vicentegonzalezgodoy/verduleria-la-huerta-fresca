package cl.duoc.huerta.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private ConexionBD() {}

    public static Connection conectar() throws SQLException {
        var entorno = System.getenv();
        return DriverManager.getConnection(
                entorno.getOrDefault("HUERTA_DB_URL", "jdbc:mysql://localhost:3306/verduleria_eft"),
                entorno.getOrDefault("HUERTA_DB_USER", "root"),
                entorno.getOrDefault("HUERTA_DB_PASSWORD", ""));
    }

    public static void main(String[] args) {
        try (var conexion = conectar(); var consulta = conexion.prepareStatement(
                "SELECT COUNT(*) FROM lote_producto JOIN proveedor ON proveedor.id = lote_producto.proveedor_id");
             var filas = consulta.executeQuery()) {
            filas.next();
            System.out.println("Conexión correcta. Lotes registrados: " + filas.getLong(1));
        } catch (SQLException e) {
            System.err.println("Revise el servicio MySQL, el script y las credenciales. SQLState: " + e.getSQLState());
            System.exit(1);
        }
    }
}
