package br.com.rionegro.otimizacao.dominio;

/** Ponto geográfico em graus decimais (WGS 84). */
public record Coordenada(double latitude, double longitude) {

    private static final double RAIO_TERRA_KM = 6371.0088;

    public Coordenada {
        if (latitude < -90 || latitude > 90 || longitude < -180 || longitude > 180) {
            throw new IllegalArgumentException("Coordenada fora do intervalo válido");
        }
    }

    /** Distância ortodrômica pela fórmula de haversine, em quilômetros. */
    public double distanciaKm(Coordenada outra) {
        double dLat = Math.toRadians(outra.latitude - latitude);
        double dLon = Math.toRadians(outra.longitude - longitude);
        double a = Math.pow(Math.sin(dLat / 2), 2)
                + Math.cos(Math.toRadians(latitude)) * Math.cos(Math.toRadians(outra.latitude))
                * Math.pow(Math.sin(dLon / 2), 2);
        return 2 * RAIO_TERRA_KM * Math.asin(Math.sqrt(a));
    }
}
