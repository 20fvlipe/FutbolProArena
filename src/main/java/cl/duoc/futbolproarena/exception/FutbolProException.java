package cl.duoc.futbolproarena.exception;

public class FutbolProException extends Exception {
    public FutbolProException(String mensaje) {
        super(mensaje);
    }

    public FutbolProException(String mensaje, Throwable causa) {
        super(mensaje, causa);
    }
}