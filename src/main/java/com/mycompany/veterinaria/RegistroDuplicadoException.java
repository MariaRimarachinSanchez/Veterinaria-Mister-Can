package com.mycompany.veterinaria;

/**
 * Indica que el identificador o la relación ya existen.
 */
public class RegistroDuplicadoException extends VeterinariaException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación para el usuario
     */
    public RegistroDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
