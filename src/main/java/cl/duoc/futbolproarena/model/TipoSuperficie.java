package cl.duoc.futbolproarena.model;

public enum TipoSuperficie {
    PASTO_SINTETICO("Pasto sintético", 0),
    PASTO_NATURAL("Pasto natural", 10000);

    private final String etiqueta;
    private final int recargoF11;

    TipoSuperficie(String etiqueta, int recargoF11) {
        this.etiqueta = etiqueta;
        this.recargoF11 = recargoF11;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getRecargoF11() {
        return recargoF11;
    }

    @Override
    public String toString() {
        return recargoF11 > 0 ? etiqueta + " (+$10.000)" : etiqueta;
    }
}
