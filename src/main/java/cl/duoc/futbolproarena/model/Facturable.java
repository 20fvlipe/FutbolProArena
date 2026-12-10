package cl.duoc.futbolproarena.model;

public interface Facturable {
    double PORCENTAJE_DESCUENTO_FRECUENTE = 0.10;
    int MINIMO_RESERVAS_FRECUENTE = 3;

    int calcularCostoSinDescuento();

    int calcularCostoFinal(boolean esClienteFrecuente);

    String generarResumenCobro(boolean esClienteFrecuente);
}