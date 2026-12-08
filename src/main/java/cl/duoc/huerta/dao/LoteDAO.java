package cl.duoc.huerta.dao;

import cl.duoc.huerta.modelo.*;
import java.sql.SQLException;
import java.util.List;

public interface LoteDAO {
    List<LoteProducto> listar() throws SQLException;
    boolean cambiarEstado(String codigo, EstadoLote anterior, EstadoLote siguiente) throws SQLException;
}
