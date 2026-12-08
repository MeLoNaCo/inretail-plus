package com.example.demo.model;

/** Promedio, total y distribución (1 a 5 estrellas) de las reseñas visibles de un producto. */
public class ResumenResena {

    public static final ResumenResena VACIO = new ResumenResena(0.0, 0, new long[6]);

    private final double promedio;
    private final long total;
    private final long[] distribucion; // índices 1..5

    public ResumenResena(double promedio, long total, long[] distribucion) {
        this.promedio = promedio;
        this.total = total;
        this.distribucion = distribucion;
    }

    public double getPromedio() { return promedio; }
    public long getTotal() { return total; }

    public long cantidad(int estrellas) {
        return estrellas >= 1 && estrellas <= 5 ? distribucion[estrellas] : 0;
    }

    public int porcentaje(int estrellas) {
        return total == 0 ? 0 : (int) Math.round(cantidad(estrellas) * 100.0 / total);
    }
}
