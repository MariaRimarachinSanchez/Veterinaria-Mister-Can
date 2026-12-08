package com.mycompany.veterinaria;

import java.math.BigDecimal;
import java.util.List;

/** Resume la cantidad de consultas y el costo acumulado de sus tratamientos. */
public class ReporteConsultas {

    private final List<Consulta> consultas;
    private final int conTratamiento;
    private final BigDecimal costoTotal;

    /**
     * Calcula el reporte.
     *
     * @param consultas consultas que se resumirán
     */
    public ReporteConsultas(List<Consulta> consultas) {
        this.consultas = List.copyOf(consultas);
        int cantidad = 0;
        BigDecimal total = BigDecimal.ZERO;
        for (Consulta consulta : this.consultas) {
            if (consulta.getTratamiento() != null) {
                cantidad++;
                total = total.add(BigDecimal.valueOf(consulta.getTratamiento().getCosto()));
            }
        }
        this.conTratamiento = cantidad;
        this.costoTotal = total;
    }

    /**
     * Devuelve las consultas resumidas.
     *
     * @return lista no modificable
     */
    public List<Consulta> getConsultas() {
        return consultas;
    }

    /**
     * Devuelve el total de consultas.
     *
     * @return cantidad de consultas
     */
    public int getTotal() {
        return consultas.size();
    }

    /**
     * Devuelve las consultas con tratamiento.
     *
     * @return cantidad de consultas con tratamiento
     */
    public int getConTratamiento() {
        return conTratamiento;
    }

    /**
     * Devuelve las consultas sin tratamiento.
     *
     * @return cantidad de consultas sin tratamiento
     */
    public int getSinTratamiento() {
        return getTotal() - conTratamiento;
    }

    /**
     * Devuelve el costo acumulado. Corresponde a importes registrados, no a pagos.
     *
     * @return suma en soles
     */
    public BigDecimal getCostoTotal() {
        return costoTotal;
    }
}
