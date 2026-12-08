package com.mycompany.veterinaria;

/**
 * Propietario de una o más mascotas.
 */
public class Cliente extends Persona implements Registrable {

    private String direccion;

    /**
     * Crea un cliente con datos validados.
     *
     * @param id identificador positivo
     * @param nombre nombre completo
     * @param telefono teléfono de 7 a 9 dígitos
     * @param direccion dirección del domicilio
     * @throws DatoInvalidoException si algún dato no cumple las reglas
     */
    public Cliente(int id, String nombre, String telefono, String direccion) {
        super(id, nombre, telefono);
        this.direccion = Validador.texto(direccion, "Dirección");
    }

    /**
     * Devuelve la dirección.
     *
     * @return la dirección
     */
    public String getDireccion() {
        return direccion;
    }

    /**
     * Cambia la dirección.
     *
     * @param direccion nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setDireccion(String direccion) {
        this.direccion = Validador.texto(direccion, "Dirección");
    }

    @Override
    public int obtenerId() {
        return getId();
    }

    @Override
    public String obtenerRol() {
        return "Cliente";
    }

    @Override
    public String aLineaArchivo() {
        return String.join(";", String.valueOf(getId()), getNombre(),
                getTelefono(), direccion);
    }

    @Override
    public void mostrarDatos() {
        System.out.println("ID cliente: " + getId());
        System.out.println("Nombre: " + getNombre());
        System.out.println("Teléfono: " + getTelefono());
        System.out.println("Dirección: " + direccion);
    }
}
