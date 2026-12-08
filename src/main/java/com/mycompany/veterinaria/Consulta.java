package com.mycompany.veterinaria;

/**
 * Atención clínica de una {@link Mascota} realizada por un {@link Veterinario}.
 * Puede tener un {@link Tratamiento} como máximo.
 */
public class Consulta implements Registrable {

    private final int idConsulta;
    private String fecha;
    private String motivo;
    private String diagnostico;
    private String observaciones;
    private Mascota mascota;
    private Veterinario veterinario;
    private Tratamiento tratamiento;

    /**
     * Crea una consulta; la mascota y el veterinario se asignan después.
     *
     * @param idConsulta identificador positivo
     * @param fecha fecha con formato dd/MM/aaaa
     * @param motivo motivo de la atención
     * @param diagnostico diagnóstico del veterinario
     * @param observaciones comentarios opcionales
     * @throws DatoInvalidoException si algún dato no cumple las reglas
     */
    public Consulta(int idConsulta, String fecha, String motivo, String diagnostico, String observaciones) {
        this.idConsulta = Validador.id(idConsulta);
        this.fecha = Validador.fecha(fecha).format(Validador.FORMATO_FECHA);
        this.motivo = Validador.texto(motivo, "Motivo");
        this.diagnostico = Validador.texto(diagnostico, "Diagnóstico");
        this.observaciones = Validador.opcional(observaciones, "Observaciones");
    }

    /**
     * Devuelve el identificador de la consulta.
     *
     * @return el identificador de la consulta
     */
    public int getIdConsulta() {
        return idConsulta;
    }

    /**
     * Devuelve la fecha con formato dd/MM/aaaa.
     *
     * @return la fecha con formato dd/MM/aaaa
     */
    public String getFecha() {
        return fecha;
    }

    /**
     * Cambia la fecha.
     *
     * @param fecha nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setFecha(String fecha) {
        this.fecha = Validador.fecha(fecha).format(Validador.FORMATO_FECHA);
    }

    /**
     * Devuelve el motivo.
     *
     * @return el motivo
     */
    public String getMotivo() {
        return motivo;
    }

    /**
     * Cambia el motivo.
     *
     * @param motivo nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setMotivo(String motivo) {
        this.motivo = Validador.texto(motivo, "Motivo");
    }

    /**
     * Devuelve el diagnóstico.
     *
     * @return el diagnóstico
     */
    public String getDiagnostico() {
        return diagnostico;
    }

    /**
     * Cambia el diagnóstico.
     *
     * @param diagnostico nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setDiagnostico(String diagnostico) {
        this.diagnostico = Validador.texto(diagnostico, "Diagnóstico");
    }

    /**
     * Devuelve las observaciones.
     *
     * @return las observaciones
     */
    public String getObservaciones() {
        return observaciones;
    }

    /**
     * Cambia las observaciones.
     *
     * @param observaciones nuevo valor
     * @throws DatoInvalidoException si el valor no cumple las reglas
     */
    public void setObservaciones(String observaciones) {
        this.observaciones = Validador.opcional(observaciones, "Observaciones");
    }

    /**
     * Devuelve la mascota atendida.
     *
     * @return la mascota atendida
     */
    public Mascota getMascota() {
        return mascota;
    }

    /**
     * Asigna la mascota atendida.
     *
     * @param mascota mascota registrada
     * @throws DatoInvalidoException si es nula
     */
    public void setMascota(Mascota mascota) {
        if (mascota == null) {
            throw new DatoInvalidoException("La consulta debe tener una mascota.");
        }
        this.mascota = mascota;
    }

    /**
     * Devuelve el veterinario que atendió.
     *
     * @return el veterinario que atendió
     */
    public Veterinario getVeterinario() {
        return veterinario;
    }

    /**
     * Asigna el veterinario que atendió.
     *
     * @param veterinario veterinario registrado
     * @throws DatoInvalidoException si es nulo
     */
    public void setVeterinario(Veterinario veterinario) {
        if (veterinario == null) {
            throw new DatoInvalidoException("La consulta debe tener un veterinario.");
        }
        this.veterinario = veterinario;
    }

    /**
     * Devuelve el tratamiento, o nulo si no tiene.
     *
     * @return el tratamiento, o nulo si no tiene
     */
    public Tratamiento getTratamiento() {
        return tratamiento;
    }

    /**
     * Asigna el tratamiento. Una consulta admite uno solo.
     *
     * @param tratamiento tratamiento indicado
     * @throws DatoInvalidoException si es nulo
     * @throws RegistroDuplicadoException si la consulta ya tiene tratamiento
     */
    public void setTratamiento(Tratamiento tratamiento) {
        if (tratamiento == null) {
            throw new DatoInvalidoException("Tratamiento: es obligatorio.");
        }
        if (this.tratamiento != null) {
            throw new RegistroDuplicadoException("La consulta " + idConsulta + " ya tiene un tratamiento.");
        }
        this.tratamiento = tratamiento;
    }

    @Override
    public int obtenerId() {
        return idConsulta;
    }

    @Override
    public String aLineaArchivo() {
        if (mascota == null || veterinario == null) {
            throw new DatoInvalidoException("La consulta debe tener mascota y veterinario.");
        }
        return String.join(";", String.valueOf(idConsulta), fecha, motivo, diagnostico, observaciones,
                String.valueOf(mascota.getIdMascota()), String.valueOf(veterinario.getId()));
    }

    @Override
    public void mostrarDatos() {
        System.out.println("ID consulta: " + idConsulta);
        System.out.println("Fecha: " + fecha);
        System.out.println("Motivo: " + motivo);
        System.out.println("Diagnóstico: " + diagnostico);
        System.out.println("Observaciones: " + observaciones);
        if (mascota != null) {
            System.out.println("Mascota atendida: " + mascota.getNombre());
        }
        if (veterinario != null) {
            System.out.println("Veterinario: " + veterinario.getNombre());
        }
        if (tratamiento != null) {
            System.out.println("Tratamiento: " + tratamiento.getNombre());
        }
    }
}
