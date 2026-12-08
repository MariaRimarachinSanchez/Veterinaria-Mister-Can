package com.mycompany.veterinaria;

/**
 * Profesional que atiende las consultas. Hereda de {@link Empleado} y, por medio de él,
 * de {@link Persona}: son los dos niveles de herencia del sistema.
 */
public class Veterinario extends Empleado implements Registrable {

    private String especialidad;

    /**
     * Crea un veterinario; su código de empleado se genera como VET-ID.
     *
     * @param id identificador positivo
     * @param nombre nombre completo
     * @param especialidad especialidad profesional
     * @param telefono teléfono de 7 a 9 dígitos
     * @throws DatoInvalidoException si algún dato no cumple las reglas
     */
    public Veterinario(int id, String nombre, String especialidad, String telefono) {
        super(id, nombre, telefono, "VET-" + id);
        this.especialidad = Validador.texto(especialidad, "Especialidad");
    }

    /**
     * Devuelve la especialidad.
     *
     * @return la especialidad
     */
    public String getEspecialidad() {
        return especialidad;
    }

    /**
     * Cambia la especialidad.
     *
     * @param especialidad nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setEspecialidad(String especialidad) {
        this.especialidad = Validador.texto(especialidad, "Especialidad");
    }

    @Override
    public int obtenerId() {
        return getId();
    }

    @Override
    public String obtenerRol() {
        return "Veterinario";
    }

    @Override
    public String aLineaArchivo() {
        return String.join(";", String.valueOf(getId()), getNombre(),
                especialidad, getTelefono());
    }

    @Override
    public void mostrarDatos() {
        System.out.println("ID veterinario: " + getId());
        System.out.println("Código de empleado: " + getCodigoEmpleado());
        System.out.println("Nombre: " + getNombre());
        System.out.println("Especialidad: " + especialidad);
        System.out.println("Teléfono: " + getTelefono());
    }
}
