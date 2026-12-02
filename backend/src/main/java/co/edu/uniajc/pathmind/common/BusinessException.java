package co.edu.uniajc.pathmind.common;

/** Error de regla de negocio: su mensaje se puede mostrar al usuario. */
public class BusinessException extends RuntimeException {
    public BusinessException(String message) { super(message); }
}
