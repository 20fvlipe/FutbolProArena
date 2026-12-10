package cl.duoc.futbolproarena.model;

public enum CategoriaFutbol11 {
    INFANTIL("Infantil (25+25 min)", 50, 45000),
    JUVENIL("Juvenil (30+30 min)", 60, 50000),
    SENIOR("Senior (35+35 min)", 70, 55000),
    ADULTA("Adulta (45+45 min)", 90, 65000);

    private final String etiqueta;
    private final int duracionMinutos;
    private final int tarifaBase;

    CategoriaFutbol11(String etiqueta, int duracionMinutos, int tarifaBase) {
        this.etiqueta = etiqueta;
        this.duracionMinutos = duracionMinutos;
        this.tarifaBase = tarifaBase;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getDuracionMinutos() {
        return duracionMinutos;
    }

    public int getTarifaBase() {
        return tarifaBase;
    }

    @Override
    public String toString() {
        return etiqueta;
    }
}
