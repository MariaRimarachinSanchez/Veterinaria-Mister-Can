package com.mycompany.veterinaria;

/**
 * Indica un valor que incumple una regla de validación.
 */
public class DatoInvalidoException extends VeterinariaException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación para el usuario
     */
    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
