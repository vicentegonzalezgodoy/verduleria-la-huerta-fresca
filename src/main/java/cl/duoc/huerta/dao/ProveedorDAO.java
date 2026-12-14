package cl.duoc.huerta.dao;

import cl.duoc.huerta.modelo.Proveedor;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface ProveedorDAO {
    List<Proveedor> listar() throws SQLException;
    Optional<Proveedor> buscarPorRut(String rut) throws SQLException;
    int resolverId(java.sql.Connection cn, Proveedor proveedor, boolean nuevo) throws SQLException;
}
