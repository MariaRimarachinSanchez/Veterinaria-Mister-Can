package com.mycompany.veterinaria;

/**
 * Persona que trabaja en la clínica y posee un código interno.
 * Es el nivel intermedio de la jerarquía Persona, Empleado, Veterinario.
 */
public abstract class Empleado extends Persona {

    private String codigoEmpleado;

    /**
     * Crea un empleado con datos validados.
     *
     * @param id identificador positivo
     * @param nombre nombre completo
     * @param telefono teléfono de 7 a 9 dígitos
     * @param codigoEmpleado código interno
     * @throws DatoInvalidoException si algún dato no cumple las reglas
     */
    protected Empleado(int id, String nombre, String telefono, String codigoEmpleado) {
        super(id, nombre, telefono);
        this.codigoEmpleado = Validador.texto(codigoEmpleado, "Código de empleado");
    }

    /**
     * Devuelve el código interno.
     *
     * @return código de empleado
     */
    public String getCodigoEmpleado() {
        return codigoEmpleado;
    }

    /**
     * Cambia el código interno.
     *
     * @param codigoEmpleado nuevo código
     * @throws DatoInvalidoException si está vacío o contiene caracteres no permitidos
     */
    public void setCodigoEmpleado(String codigoEmpleado) {
        this.codigoEmpleado = Validador.texto(codigoEmpleado, "Código de empleado");
    }
}
