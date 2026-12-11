package cl.duoc.futbolproarena.model;

import java.time.LocalTime;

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

    public static TipoHorario desdeHora(LocalTime horaInicio) {
        if (horaInicio == null) {
            return DIURNO;
        }
        return horaInicio.getHour() >= 18 ? NOCTURNO : DIURNO;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}