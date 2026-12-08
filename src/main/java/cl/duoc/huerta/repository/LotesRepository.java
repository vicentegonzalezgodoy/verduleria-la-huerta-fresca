package cl.duoc.huerta.repository;

import cl.duoc.huerta.dao.LoteDAO;
import cl.duoc.huerta.modelo.*;
import java.sql.SQLException;
import java.util.List;

public final class LotesRepository {
    private final LoteDAO dao;
    public LotesRepository(LoteDAO dao) { this.dao = dao; }
    public List<LoteProducto> listar() throws SQLException { return dao.listar(); }

    public void avanzar(LoteProducto lote, boolean retiroConfirmado) throws SQLException {
        var anterior = lote.getEstado();
        var siguiente = switch (anterior) {
            case RECIBIDO -> EstadoLote.EN_EXHIBICION;
            case EN_EXHIBICION -> {
                if (!retiroConfirmado) throw new ValidacionNegocioException("Confirme el retiro total.");
                yield EstadoLote.AGOTADO;
            }
            case AGOTADO -> throw new ValidacionNegocioException("El lote ya está agotado.");
        };
        if (!dao.cambiarEstado(lote.getCodigo(), anterior, siguiente))
            throw new ValidacionNegocioException("El lote cambió. Actualice la tabla antes de continuar.");
    }
}
