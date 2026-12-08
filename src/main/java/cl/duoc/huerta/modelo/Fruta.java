package cl.duoc.huerta.modelo;

import java.math.BigDecimal;

public final class Fruta extends LoteProducto {
    public enum Madurez { VERDE, OPTIMA, MADURA }
    private final Madurez madurez;
    private final boolean refrigerada;

    public Fruta(String codigo, String nombre, BigDecimal peso, int precio, Proveedor proveedor,
                 Madurez madurez, boolean refrigerada) {
        super(codigo, nombre, peso, precio, proveedor);
        if (madurez == null) throw new ValidacionNegocioException("Seleccione la madurez.");
        this.madurez = madurez;
        this.refrigerada = refrigerada;
    }

    public Madurez getMadurez() { return madurez; }
    public boolean isRefrigerada() { return refrigerada; }

    @Override
    protected BigDecimal valorAntesDeRedondear() {
        BigDecimal valor = subtotal();
        if (refrigerada) valor = valor.add(getPesoInicialKg().multiply(BigDecimal.valueOf(150)));
        return madurez == Madurez.MADURA ? valor.multiply(new BigDecimal("0.85")) : valor;
    }
}