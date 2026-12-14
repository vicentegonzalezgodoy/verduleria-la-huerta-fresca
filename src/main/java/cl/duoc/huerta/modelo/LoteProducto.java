package cl.duoc.huerta.modelo;

import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class LoteProducto implements VerificableCalidad {
    private final String codigo;
    private final String producto;
    private final BigDecimal pesoInicialKg;
    private final int precioKg;
    private final Proveedor proveedor;
    private EstadoLote estado = EstadoLote.RECIBIDO;

    protected LoteProducto(String codigo, String producto, BigDecimal peso, int precio, Proveedor proveedor) {
        if (codigo == null || !codigo.matches("LOT-[0-9]{3}"))
            throw new ValidacionNegocioException("Use un código como LOT-001.");
        if (producto == null || producto.isBlank() || proveedor == null)
            throw new ValidacionNegocioException("Indique producto y proveedor.");
        if (peso == null || peso.compareTo(BigDecimal.ONE) < 0 || peso.compareTo(BigDecimal.valueOf(500)) > 0)
            throw new ValidacionNegocioException("El peso inicial debe estar entre 1 y 500 kg.");
        if (precio < 300 || precio > 15000)
            throw new ValidacionNegocioException("El precio por kilo debe estar entre $300 y $15.000.");
        this.codigo = codigo;
        this.producto = producto.strip();
        this.pesoInicialKg = peso;
        this.precioKg = precio;
        this.proveedor = proveedor;
    }

    public String getProducto() { return producto; }
    public Proveedor getProveedor() { return proveedor; }
    public EstadoLote getEstado() { return estado; }
    public BigDecimal getPesoInicialKg() { return pesoInicialKg; }
    public int getPrecioKg() { return precioKg; }
    public String getCodigo() { return codigo; }
    public String getTipoTexto() { return this instanceof Fruta ? "Fruta" : "Hortaliza"; }
    public String getFechaVencimientoTexto() { return "No aplica"; }

    public void pasarAExhibicion() {
        if (estado != EstadoLote.RECIBIDO)
            throw new ValidacionNegocioException("Solo un lote recibido puede pasar a exhibición.");
        estado = EstadoLote.EN_EXHIBICION;
    }

    public void marcarAgotado(boolean retiroTotalConfirmado) {
        if (estado != EstadoLote.EN_EXHIBICION || !retiroTotalConfirmado)
            throw new ValidacionNegocioException("Confirme el retiro total de un lote en exhibición.");
        estado = EstadoLote.AGOTADO;
    }

    protected BigDecimal subtotal() { return pesoInicialKg.multiply(BigDecimal.valueOf(precioKg)); }
    protected abstract BigDecimal valorAntesDeRedondear();

    public long calcularValorLote() {
        return valorAntesDeRedondear().setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    public long calcularValorLote(double porcentajeDescuento) {
        if (!Double.isFinite(porcentajeDescuento) || porcentajeDescuento < 0 || porcentajeDescuento > 100)
            throw new ValidacionNegocioException("El porcentaje de descuento debe estar entre 0 y 100.");
        BigDecimal factor = BigDecimal.ONE.subtract(
                BigDecimal.valueOf(porcentajeDescuento).movePointLeft(2));
        return valorAntesDeRedondear().multiply(factor).setScale(0, RoundingMode.HALF_UP).longValueExact();
    }

    public String condicionVenta() {
        return estado == EstadoLote.EN_EXHIBICION ? "APTO" : "FUERA DE VENTA";
    }

    @Override
    public boolean esAptoParaVenta() { return condicionVenta().equals("APTO"); }

    @Override
    public String generarEtiquetaExhibicion() {
        if (!esAptoParaVenta())
            throw new ValidacionNegocioException("Etiqueta bloqueada: " + estado + " / " + condicionVenta());
        return "%s | %s | %s | $%d".formatted(codigo, producto, proveedor.zonaOrigen(), calcularValorLote());
    }
}
