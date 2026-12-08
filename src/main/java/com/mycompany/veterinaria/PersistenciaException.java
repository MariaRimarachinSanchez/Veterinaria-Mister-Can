package com.mycompany.veterinaria;

/**
 * Indica que los archivos de datos no pudieron leerse, escribirse o bloquearse.
 */
public class PersistenciaException extends VeterinariaException {

    private static final long serialVersionUID = 1L;

    /**
     * Crea la excepción.
     *
     * @param mensaje explicación para el usuario
     */
    public PersistenciaException(String mensaje) {
        super(mensaje);
    }
}
