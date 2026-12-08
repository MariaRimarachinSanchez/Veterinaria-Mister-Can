package com.mycompany.veterinaria;

/**
 * Indicaciones, duración y costo definidos en una {@link Consulta}.
 */
public class Tratamiento implements Registrable {

    private final int idTratamiento;
    private String nombre;
    private String descripcion;
    private String duracion;
    private double costo;

    /**
     * Crea un tratamiento con datos validados.
     *
     * @param idTratamiento identificador positivo
     * @param nombre nombre del tratamiento
     * @param descripcion indicaciones
     * @param duracion duración, por ejemplo "7 días"
     * @param costo importe en soles
     * @throws DatoInvalidoException si algún dato no cumple las reglas
     */
    public Tratamiento(int idTratamiento, String nombre, String descripcion, String duracion, double costo) {
        this.idTratamiento = Validador.id(idTratamiento);
        this.nombre = Validador.texto(nombre, "Nombre");
        this.descripcion = Validador.texto(descripcion, "Descripción");
        this.duracion = Validador.texto(duracion, "Duración");
        this.costo = Validador.costo(costo);
    }

    /**
     * Devuelve el identificador del tratamiento.
     *
     * @return el identificador del tratamiento
     */
    public int getIdTratamiento() {
        return idTratamiento;
    }

    /**
     * Devuelve el nombre.
     *
     * @return el nombre
     */
    public String getNombre() {
        return nombre;
    }

    /**
     * Cambia el nombre.
     *
     * @param nombre nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setNombre(String nombre) {
        this.nombre = Validador.texto(nombre, "Nombre");
    }

    /**
     * Devuelve la descripción.
     *
     * @return la descripción
     */
    public String getDescripcion() {
        return descripcion;
    }

    /**
     * Cambia la descripción.
     *
     * @param descripcion nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setDescripcion(String descripcion) {
        this.descripcion = Validador.texto(descripcion, "Descripción");
    }

    /**
     * Devuelve la duración.
     *
     * @return la duración
     */
    public String getDuracion() {
        return duracion;
    }

    /**
     * Cambia la duración.
     *
     * @param duracion nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setDuracion(String duracion) {
        this.duracion = Validador.texto(duracion, "Duración");
    }

    /**
     * Devuelve el costo en soles.
     *
     * @return el costo en soles
     */
    public double getCosto() {
        return costo;
    }

    /**
     * Cambia el costo.
     *
     * @param costo nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setCosto(double costo) {
        this.costo = Validador.costo(costo);
    }

    @Override
    public int obtenerId() {
        return idTratamiento;
    }

    @Override
    public String aLineaArchivo() {
        return String.join(";", String.valueOf(idTratamiento), nombre,
                descripcion, duracion, String.valueOf(costo));
    }

    @Override
    public void mostrarDatos() {
        System.out.println("ID tratamiento: " + idTratamiento);
        System.out.println("Nombre: " + nombre);
        System.out.println("Descripción: " + descripcion);
        System.out.println("Duración: " + duracion);
        System.out.println("Costo: S/ " + costo);
    }
}
