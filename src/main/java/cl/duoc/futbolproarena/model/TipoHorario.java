package cl.duoc.futbolproarena.model;

public enum TipoHorario {
    DIURNO("Diurno (08:00 - 17:59)"),
    NOCTURNO("Nocturno (18:00 - 23:00)");

    private final String etiqueta;

    TipoHorario(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
