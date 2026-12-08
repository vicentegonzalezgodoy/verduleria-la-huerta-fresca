package cl.duoc.huerta.modelo;

public class ValidacionNegocioException extends IllegalArgumentException {
    public ValidacionNegocioException(String mensaje) {
        super(mensaje);
    }
}
