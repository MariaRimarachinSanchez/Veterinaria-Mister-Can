package com.mycompany.veterinaria;

/**
 * Mascota atendida en la clínica; pertenece a un {@link Cliente} propietario.
 */
public class Mascota implements Registrable {

    private final int idMascota;
    private String nombre;
    private String especie;
    private String raza;
    private int edad;
    private Cliente propietario;

    /**
     * Crea una mascota; el propietario se asigna después con {@link #setPropietario(Cliente)}.
     *
     * @param idMascota identificador positivo
     * @param nombre nombre de la mascota
     * @param especie especie
     * @param raza raza
     * @param edad edad en años
     * @throws DatoInvalidoException si algún dato no cumple las reglas
     */
    public Mascota(int idMascota, String nombre, String especie, String raza, int edad) {
        this.idMascota = Validador.id(idMascota);
        this.nombre = Validador.texto(nombre, "Nombre");
        this.especie = Validador.texto(especie, "Especie");
        this.raza = Validador.texto(raza, "Raza");
        this.edad = Validador.edad(edad);
    }

    /**
     * Devuelve el identificador de la mascota.
     *
     * @return el identificador de la mascota
     */
    public int getIdMascota() {
        return idMascota;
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
     * Devuelve la especie.
     *
     * @return la especie
     */
    public String getEspecie() {
        return especie;
    }

    /**
     * Cambia la especie.
     *
     * @param especie nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setEspecie(String especie) {
        this.especie = Validador.texto(especie, "Especie");
    }

    /**
     * Devuelve la raza.
     *
     * @return la raza
     */
    public String getRaza() {
        return raza;
    }

    /**
     * Cambia la raza.
     *
     * @param raza nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setRaza(String raza) {
        this.raza = Validador.texto(raza, "Raza");
    }

    /**
     * Devuelve la edad en años.
     *
     * @return la edad en años
     */
    public int getEdad() {
        return edad;
    }

    /**
     * Cambia la edad.
     *
     * @param edad nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setEdad(int edad) {
        this.edad = Validador.edad(edad);
    }

    /**
     * Devuelve el propietario.
     *
     * @return el propietario
     */
    public Cliente getPropietario() {
        return propietario;
    }

    /**
     * Asigna el propietario.
     *
     * @param propietario cliente registrado
     * @throws DatoInvalidoException si es nulo
     */
    public void setPropietario(Cliente propietario) {
        if (propietario == null) {
            throw new DatoInvalidoException("La mascota debe tener un propietario.");
        }
        this.propietario = propietario;
    }

    @Override
    public int obtenerId() {
        return idMascota;
    }

    @Override
    public String aLineaArchivo() {
        if (propietario == null) {
            throw new DatoInvalidoException("La mascota debe tener un propietario.");
        }
        return String.join(";", String.valueOf(idMascota), nombre, especie, raza,
                String.valueOf(edad), String.valueOf(propietario.getId()));
    }

    @Override
    public void mostrarDatos() {
        System.out.println("ID mascota: " + idMascota);
        System.out.println("Nombre: " + nombre);
        System.out.println("Especie: " + especie);
        System.out.println("Raza: " + raza);
        System.out.println("Edad: " + edad);
        if (propietario != null) {
            System.out.println("Propietario: " + propietario.getNombre());
        }
    }
}
