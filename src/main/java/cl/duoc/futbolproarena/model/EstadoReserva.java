package cl.duoc.futbolproarena.model;

public enum EstadoReserva {
    PENDIENTE("Pendiente"),
    CONFIRMADA("Confirmada"),
    EN_CURSO("En curso"),
    FINALIZADA("Finalizada");

    private final String etiqueta;

    EstadoReserva(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public EstadoReserva siguienteEstado() {
        return switch (this) {
            case PENDIENTE -> CONFIRMADA;
            case CONFIRMADA -> EN_CURSO;
            case EN_CURSO -> FINALIZADA;
            case FINALIZADA -> FINALIZADA;
        };
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}