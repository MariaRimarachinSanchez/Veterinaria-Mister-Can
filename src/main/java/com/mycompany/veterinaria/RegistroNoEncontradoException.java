package com.mycompany.veterinaria;

/**
 * Indica que una entidad requerida no está registrada.
 */
public class RegistroNoEncontradoException extends VeterinariaException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación para el usuario
     */
    public RegistroNoEncontradoException(String mensaje) {
        super(mensaje);
    }
}
