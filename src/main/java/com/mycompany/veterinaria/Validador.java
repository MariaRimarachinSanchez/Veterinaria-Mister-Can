package com.mycompany.veterinaria;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;

/**
 * Reglas de validación compartidas por los constructores y setters de las entidades.
 * Cada método devuelve el valor validado o lanza {@link DatoInvalidoException}.
 */
public final class Validador {

    /** Edad máxima admitida para una mascota, en años. */
    public static final int EDAD_MAXIMA = 100;

    /** Costo máximo admitido para un tratamiento, en soles. */
    public static final double COSTO_MAXIMO = 1_000_000;

    /** Formato estricto de fecha: rechaza días inexistentes como 31/02/2026. */
    public static final DateTimeFormatter FORMATO_FECHA =
            DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validador() {
    }

    private static void exigir(boolean condicion, String mensaje) {
        if (!condicion) {
            throw new DatoInvalidoException(mensaje);
        }
    }

    /**
     * Valida un identificador.
     *
     * @param id identificador recibido
     * @return el mismo identificador
     * @throws DatoInvalidoException si no es mayor que cero
     */
    public static int id(int id) {
        exigir(id > 0, "El ID debe ser mayor que cero.");
        return id;
    }

    /**
     * Valida un texto obligatorio que se guardará en un archivo.
     *
     * @param valor texto recibido
     * @param campo nombre del campo, usado en el mensaje de error
     * @return texto sin espacios en los extremos
     * @throws DatoInvalidoException si está vacío o contiene punto y coma o saltos de línea
     */
    public static String texto(String valor, String campo) {
        exigir(valor != null && !valor.isBlank(), campo + ": es obligatorio.");
        return opcional(valor, campo);
    }

    /**
     * Valida un texto opcional que se guardará en un archivo.
     *
     * @param valor texto recibido; puede ser nulo
     * @param campo nombre del campo, usado en el mensaje de error
     * @return texto sin espacios en los extremos, o cadena vacía
     * @throws DatoInvalidoException si contiene punto y coma o saltos de línea
     */
    public static String opcional(String valor, String campo) {
        String limpio = valor == null ? "" : valor.trim();
        exigir(!limpio.contains(";") && !limpio.contains("\n") && !limpio.contains("\r"),
                campo + ": no use punto y coma ni saltos de línea.");
        return limpio;
    }

    /**
     * Valida un número telefónico.
     *
     * @param telefono número recibido
     * @return número sin espacios en los extremos
     * @throws DatoInvalidoException si no tiene entre 7 y 9 dígitos
     */
    public static String telefono(String telefono) {
        String limpio = texto(telefono, "Teléfono");
        exigir(limpio.matches("[0-9]{7,9}"),
                "Teléfono: use de 7 a 9 dígitos, sin espacios.");
        return limpio;
    }

    /**
     * Valida la edad de una mascota.
     *
     * @param edad edad en años
     * @return la misma edad
     * @throws DatoInvalidoException si está fuera del intervalo de 0 a {@link #EDAD_MAXIMA}
     */
    public static int edad(int edad) {
        exigir(edad >= 0 && edad <= EDAD_MAXIMA, "Edad: debe estar entre 0 y " + EDAD_MAXIMA + " años.");
        return edad;
    }

    /**
     * Valida el costo de un tratamiento.
     *
     * @param costo importe en soles
     * @return el mismo importe
     * @throws DatoInvalidoException si es negativo, excesivo o tiene más de dos decimales
     */
    public static double costo(double costo) {
        exigir(Double.isFinite(costo) && costo >= 0 && costo <= COSTO_MAXIMO
                && BigDecimal.valueOf(costo).stripTrailingZeros().scale() <= 2,
                "Costo: use un importe de 0 a 1000000 con un máximo de dos decimales.");
        return costo;
    }

    /**
     * Convierte un texto en fecha.
     *
     * @param fecha texto con formato dd/MM/aaaa
     * @return fecha equivalente
     * @throws DatoInvalidoException si el formato es incorrecto o el día no existe
     */
    public static LocalDate fecha(String fecha) {
        try {
            return LocalDate.parse(texto(fecha, "Fecha"), FORMATO_FECHA);
        } catch (DateTimeParseException e) {
            throw new DatoInvalidoException("Fecha: use una fecha real con formato dd/MM/aaaa.");
        }
    }
}
