package cl.duoc.futbolproarena.exception;

public class PersistenciaException extends FutbolProException {
    public PersistenciaException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }

    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}
