package cl.duoc.huerta.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConexionBD {
    private static final String URL_DEFECTO = "jdbc:mysql://localhost:3306/verduleria_eft";
    private static final String USUARIO_DEFECTO = "root";
    private static final String CLAVE_DEFECTO = "";

    private ConexionBD() {}

    public static Connection conectar() throws SQLException {
        var entorno = System.getenv();
        return DriverManager.getConnection(
                entorno.getOrDefault("HUERTA_DB_URL", URL_DEFECTO),
                entorno.getOrDefault("HUERTA_DB_USER", USUARIO_DEFECTO),
                entorno.getOrDefault("HUERTA_DB_PASSWORD", CLAVE_DEFECTO));
    }

    public static void cerrar(Connection conexion) {
        if (conexion != null) {
            try {
                if (!conexion.isClosed()) conexion.close();
            } catch (SQLException ignored) {
            }
        }
    }

    public static void main(String[] args) {
        try (var conexion = conectar();
             var consulta = conexion.prepareStatement(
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