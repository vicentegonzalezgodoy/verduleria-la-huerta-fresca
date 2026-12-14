package cl.duoc.huerta.repository;

import cl.duoc.huerta.conexion.ConexionBD;
import cl.duoc.huerta.dao.LoteDAO;
import cl.duoc.huerta.dao.ProveedorDAO;
import cl.duoc.huerta.dao.ProveedorJdbcDAO;
import cl.duoc.huerta.modelo.*;
import java.sql.SQLException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public final class LotesRepository {
    private final LoteDAO loteDao;
    private final ProveedorDAO proveedorDao;
    private final ObservableList<LoteProducto> lotesObservables = FXCollections.observableArrayList();
    private final ObservableList<Proveedor> proveedoresObservables = FXCollections.observableArrayList();

    public LotesRepository(LoteDAO loteDao) {
        this(loteDao, new ProveedorJdbcDAO());
    }

    public LotesRepository(LoteDAO loteDao, ProveedorDAO proveedorDao) {
        this.loteDao = loteDao;
        this.proveedorDao = proveedorDao;
    }

    public ObservableList<LoteProducto> getLotesObservables() { return lotesObservables; }
    public ObservableList<Proveedor> getProveedoresObservables() { return proveedoresObservables; }

    public void recargarTodo() throws SQLException {
        lotesObservables.setAll(loteDao.listar());
        proveedoresObservables.setAll(proveedorDao.listar());
    }

    public List<LoteProducto> listar() throws SQLException {
        recargarTodo();
        return List.copyOf(lotesObservables);
    }

    public void guardar(LoteProducto lote, boolean esAlta, boolean proveedorNuevo) throws SQLException {
        if (esAlta && loteDao.existeCodigo(lote.getCodigo())) {
            throw new ValidacionNegocioException("El código " + lote.getCodigo() + " ya está registrado.");
        }

        try (var cn = ConexionBD.conectar()) {
            cn.setAutoCommit(false);
            try {
                int id = proveedorDao.resolverId(cn, lote.getProveedor(), proveedorNuevo);
                boolean guardado = esAlta ? loteDao.insertar(cn, lote, id) : loteDao.actualizar(cn, lote, id);
                if (!guardado) {
                    throw new ValidacionNegocioException("No se encontró el lote para guardar los cambios.");
                }
                cn.commit();
            } catch (SQLException | RuntimeException e) {
                try {
                    cn.rollback();
                } catch (SQLException falloReversion) {
                    e.addSuppressed(falloReversion);
                }
                throw e;
            }
        }
    }

    public void eliminar(LoteProducto lote) throws SQLException {
        if (!loteDao.eliminar(lote.getCodigo())) {
            throw new ValidacionNegocioException("No se encontró el lote " + lote.getCodigo() + " para eliminar.");
        }
        recargarTodo();
    }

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
        if (!loteDao.cambiarEstado(lote.getCodigo(), anterior, siguiente))
            throw new ValidacionNegocioException("El lote cambió. Actualice la tabla antes de continuar.");
        recargarTodo();
    }
}
