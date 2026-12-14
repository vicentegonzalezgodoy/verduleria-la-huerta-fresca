package cl.duoc.huerta;

import cl.duoc.huerta.modelo.*;
import java.math.BigDecimal;
import java.time.*;

public class PruebaModelo {
    private static final Proveedor PROVEEDOR = new Proveedor("12.345.678-5","Proveedor demo","912345678","Quillota");
    private static Hortaliza hortaliza(String fecha, int dia) {
        ZoneId zona = ZoneId.of("America/Santiago");
        Clock reloj = Clock.fixed(LocalDate.of(2026,12,dia).atStartOfDay(zona).toInstant(), zona);
        return new Hortaliza("LOT-002","Acelga",BigDecimal.TEN,1000,PROVEEDOR,
                Hortaliza.Cultivo.ORGANICO,fecha,3,reloj);
    }
    private static void comprobar(boolean correcto, String caso) {
        if (!correcto) throw new AssertionError(caso);
        System.out.println("OK · " + caso);
    }
    private static void rechaza(Runnable accion, String caso) {
        try { accion.run(); }
        catch (ValidacionNegocioException e) { comprobar(true, caso); return; }
        throw new AssertionError(caso);
    }
    public static void main(String[] args) {
        comprobar(PROVEEDOR.rut().equals("12345678-5"), "RUT normalizado");
        comprobar(Proveedor.normalizarRut("10000013-k").endsWith("-K"), "Verificador K");
        comprobar(Proveedor.normalizarRut("10000004-0").endsWith("-0"), "Verificador cero");
        rechaza(() -> Proveedor.normalizarRut("12.345.678-9"), "Rechaza verificador incorrecto");
        var limon = new Fruta("LOT-007", "Limón", BigDecimal.valueOf(2), 1000,
                PROVEEDOR, Fruta.Madurez.OPTIMA, false);
        comprobar(limon.calcularValorLote(10) == 1800, "Descuento del 10 %");
        comprobar(limon.calcularValorLote(0) == 2000, "Cero por ciento conserva el precio");
        comprobar(limon.calcularValorLote(100) == 0, "Descuento total");
        comprobar(limon.calcularValorLote() == 2000, "La simulación conserva el valor base");
        rechaza(() -> limon.calcularValorLote(-1), "Rechaza porcentaje negativo");
        rechaza(() -> limon.calcularValorLote(101), "Rechaza porcentaje superior a 100");
        rechaza(() -> limon.calcularValorLote(Double.NaN), "Rechaza NaN");
        var loteGrande = new Fruta("LOT-010", "Manzana", BigDecimal.valueOf(100), 1000,
                PROVEEDOR, Fruta.Madurez.OPTIMA, false);
        comprobar(loteGrande.calcularValorLote(12.345) == 87655, "Redondea solo el resultado final");

        var fruta = new Fruta("LOT-001","Pera",BigDecimal.TEN,1000,PROVEEDOR,Fruta.Madurez.MADURA,true);
        comprobar(fruta.calcularValorLote()==9775, "Recargo de frío seguido del descuento");
        rechaza(fruta::generarEtiquetaExhibicion, "Bloquea etiqueta de un lote recibido");
        rechaza(() -> fruta.marcarAgotado(true), "Impide saltar desde recibido a agotado");
        fruta.pasarAExhibicion();
        comprobar(fruta.generarEtiquetaExhibicion().contains("9775"), "Etiqueta de fruta apta");
        rechaza(() -> fruta.marcarAgotado(false), "Exige confirmar retiro total");
        fruta.marcarAgotado(true);
        comprobar(!fruta.esAptoParaVenta() && fruta.getPesoInicialKg().equals(BigDecimal.TEN), "Agotado conserva su peso inicial");
        var vigente = hortaliza("08/12/2026",10);
        vigente.pasarAExhibicion();
        comprobar(vigente.diasRestantes()==1 && vigente.esAptoParaVenta() && vigente.calcularValorLote()==11000, "Último día apto");
        var vencida = hortaliza("08/12/2026",11);
        vencida.pasarAExhibicion();
        comprobar(vencida.getEstado()==EstadoLote.EN_EXHIBICION && vencida.condicionVenta().equals("VENCIDO")
                && vencida.calcularValorLote()==0, "Vencido en exhibición con valor cero");
        rechaza(vencida::generarEtiquetaExhibicion, "Bloquea la etiqueta vencida");
        rechaza(() -> hortaliza("31/02/2026",11), "Rechaza fecha inexistente");
        rechaza(() -> hortaliza("12/12/2026",11), "Rechaza fecha futura");
    }
}
