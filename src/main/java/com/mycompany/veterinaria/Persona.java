package com.mycompany.veterinaria;

/**
 * Persona vinculada a la clínica. Reúne los datos comunes de clientes y empleados.
 * Es abstracta porque el sistema solo trabaja con tipos concretos de persona.
 */
public abstract class Persona {

    private final int id;
    private String nombre;
    private String telefono;

    /**
     * Crea una persona con datos validados.
     *
     * @param id identificador positivo
     * @param nombre nombre completo
     * @param telefono teléfono de 7 a 9 dígitos
     * @throws DatoInvalidoException si algún dato no cumple las reglas
     */
    protected Persona(int id, String nombre, String telefono) {
        this.id = Validador.id(id);
        this.nombre = Validador.texto(nombre, "Nombre");
        this.telefono = Validador.telefono(telefono);
    }

    /**
     * Devuelve el identificador, que no puede modificarse.
     *
     * @return identificador de la persona
     */
    public int getId() {
        return id;
    }

    /**
     * Devuelve el nombre completo.
     *
     * @return nombre de la persona
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre.
     *
     * @param nombre nuevo nombre
     * @throws DatoInvalidoException si está vacío o contiene caracteres no permitidos
     */
    public void setNombre(String nombre) {
        this.nombre = Validador.texto(nombre, "Nombre");
    }

    /**
     * Devuelve el teléfono.
     *
     * @return teléfono de contacto
     */
    public String getTelefono() {
        return telefono;
    }

    /**
     * Cambia el teléfono.
     *
     * @param telefono nuevo teléfono
     * @throws DatoInvalidoException si no tiene de 7 a 9 dígitos
     */
    public void setTelefono(String telefono) {
        this.telefono = Validador.telefono(telefono);
    }

    /**
     * Indica el rol de la persona; cada subclase responde de manera distinta.
     *
     * @return nombre del rol
     */
    public abstract String obtenerRol();

    /** Muestra en consola los datos de la persona. */
    public abstract void mostrarDatos();
}
