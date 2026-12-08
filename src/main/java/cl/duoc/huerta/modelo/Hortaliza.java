package cl.duoc.huerta.modelo;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;

public final class Hortaliza extends LoteProducto {
    public enum Cultivo { TRADICIONAL, ORGANICO, HIDROPONICO }
    private static final DateTimeFormatter FORMATO =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private final Cultivo cultivo;
    private final LocalDate recepcion;
    private final int vidaUtil;
    private final Clock reloj;

    public Hortaliza(String codigo, String nombre, BigDecimal peso, int precio, Proveedor proveedor,
                     Cultivo cultivo, String fecha, int vidaUtil) {
        this(codigo, nombre, peso, precio, proveedor, cultivo, fecha, vidaUtil,
                Clock.system(ZoneId.of("America/Santiago")));
    }

    public Hortaliza(String codigo, String nombre, BigDecimal peso, int precio, Proveedor proveedor,
                     Cultivo cultivo, String fecha, int vidaUtil, Clock reloj) {
        super(codigo, nombre, peso, precio, proveedor);
        if (cultivo == null || vidaUtil < 1 || vidaUtil > 30)
            throw new ValidacionNegocioException("Indique cultivo y vida útil de 1 a 30 días.");
        try {
            recepcion = LocalDate.parse(fecha == null ? "" : fecha, FORMATO);
        } catch (DateTimeParseException e) {
            throw new ValidacionNegocioException("Ingrese una fecha válida en formato DD/MM/AAAA.");
        }
        if (recepcion.isAfter(LocalDate.now(reloj)))
            throw new ValidacionNegocioException("La fecha de recepción no puede ser futura.");
        this.cultivo = cultivo;
        this.vidaUtil = vidaUtil;
        this.reloj = reloj;
    }

    public Cultivo getCultivo() { return cultivo; }
    public LocalDate getRecepcion() { return recepcion; }
    public int getVidaUtil() { return vidaUtil; }
    public LocalDate vencimiento() { return recepcion.plusDays(vidaUtil); }
    public long diasRestantes() { return ChronoUnit.DAYS.between(LocalDate.now(reloj), vencimiento()); }

    @Override
    public String getFechaVencimientoTexto() { return FORMATO.format(vencimiento()); }

    @Override
    public String condicionVenta() { return diasRestantes() <= 0 ? "VENCIDO" : super.condicionVenta(); }

    @Override
    protected BigDecimal valorAntesDeRedondear() {
        long restantes = diasRestantes();
        if (restantes <= 0) return BigDecimal.ZERO;
        BigDecimal valor = subtotal();
        if (cultivo == Cultivo.ORGANICO) valor = valor.multiply(new BigDecimal("1.20"));
        if (restantes <= 3) valor = valor.subtract(getPesoInicialKg().multiply(BigDecimal.valueOf(100)));
        return valor;
    }
}