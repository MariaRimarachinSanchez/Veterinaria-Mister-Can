package com.mycompany.veterinaria;

/**
 * Excepción base de las reglas de negocio. No es comprobada: hereda de RuntimeException.
 */
public class VeterinariaException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación para el usuario
     */
    public VeterinariaException(String mensaje) {
        super(mensaje);
    }
}
