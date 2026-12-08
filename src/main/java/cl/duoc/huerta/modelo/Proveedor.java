package cl.duoc.huerta.modelo;

import java.util.Locale;

public record Proveedor(String rut, String nombre, String telefono, String zonaOrigen) {
    public Proveedor {
        rut = normalizarRut(rut);
        if (nombre == null || nombre.isBlank() || zonaOrigen == null || zonaOrigen.isBlank())
            throw new ValidacionNegocioException("Indique nombre y zona de origen.");
        if (telefono == null || !telefono.matches("[0-9]{9}"))
            throw new ValidacionNegocioException("El teléfono debe tener nueve dígitos.");
        nombre = nombre.strip();
        zonaOrigen = zonaOrigen.strip();
    }

    @Override
    public String toString() {
        return rut + " · " + nombre + " (" + zonaOrigen + ")";
    }

    public static String normalizarRut(String entrada) {
        String rut = entrada == null ? "" : entrada.strip().toUpperCase(Locale.ROOT);
        if (!rut.matches("([0-9]{7,8}|[0-9]{1,2}([.][0-9]{3}){2})-[0-9K]"))
            throw new ValidacionNegocioException("Ingrese un RUT con guion y dígito verificador.");
        rut = rut.replace(".", "");
        String cuerpo = rut.substring(0, rut.indexOf('-'));
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += (cuerpo.charAt(i) - '0') * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resultado = 11 - suma % 11;
        char esperado = switch (resultado) {
            case 11 -> '0';
            case 10 -> 'K';
            default -> (char) ('0' + resultado);
        };
        if (esperado != rut.charAt(rut.length() - 1))
            throw new ValidacionNegocioException("El dígito verificador del RUT es incorrecto.");
        return rut;
    }
}