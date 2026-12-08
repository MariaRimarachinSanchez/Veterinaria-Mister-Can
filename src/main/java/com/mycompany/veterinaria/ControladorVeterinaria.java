package com.mycompany.veterinaria;

import java.util.ArrayList;
import java.util.List;

/**
 * Controlador del patrón MVC: recibe las solicitudes de las vistas, valida con la gestión,
 * guarda en los archivos y, solo si el guardado fue correcto, actualiza la memoria.
 */
public class ControladorVeterinaria {

    private final GestionVeterinaria gestion;
    private final ArchivoClientes archivoClientes = new ArchivoClientes();
    private final ArchivoMascotas archivoMascotas = new ArchivoMascotas();
    private final ArchivoVeterinarios archivoVeterinarios = new ArchivoVeterinarios();
    private final ArchivoConsultas archivoConsultas = new ArchivoConsultas();
    private final ArchivoTratamientos archivoTratamientos = new ArchivoTratamientos();
    private final List<String> incidencias = new ArrayList<>();

    /**
     * Crea el controlador.
     *
     * @param gestion colecciones y reglas de negocio
     */
    public ControladorVeterinaria(GestionVeterinaria gestion) {
        this.gestion = gestion;
    }

    /**
     * Carga los cinco archivos en orden de dependencia. Debe llamarse una vez al iniciar.
     * Si encuentra incidencias, el sistema queda en modo de solo consulta.
     */
    public void iniciar() {
        incidencias.clear();
        incidencias.addAll(archivoClientes.cargar(gestion));
        incidencias.addAll(archivoMascotas.cargar(gestion));
        incidencias.addAll(archivoVeterinarios.cargar(gestion));
        incidencias.addAll(archivoConsultas.cargar(gestion));
        incidencias.addAll(archivoTratamientos.cargar(gestion));
    }

    /**
     * Devuelve las incidencias de la carga.
     *
     * @return mensajes con el archivo, la línea y el motivo
     */
    public List<String> getIncidencias() {
        return List.copyOf(incidencias);
    }

    /**
     * Indica si el sistema solo permite consultar. Ocurre cuando hay líneas dañadas: si se
     * reutilizara el identificador de un registro omitido, sus datos pasarían a otra persona.
     *
     * @return verdadero si no se permite registrar
     */
    public boolean isSoloConsulta() {
        return !incidencias.isEmpty();
    }

    private void exigirRegistroPermitido() {
        if (isSoloConsulta()) {
            throw new PersistenciaException("Modo de solo consulta: corrija los archivos de datos "
                    + "indicados al iniciar y vuelva a abrir el sistema.");
        }
    }

    // ---------- Registro: validar, guardar y agregar ----------

    /**
     * Registra un cliente.
     *
     * @param cliente cliente nuevo
     * @throws VeterinariaException si los datos no son válidos o no se pudo guardar
     */
    public void registrarCliente(Cliente cliente) {
        exigirRegistroPermitido();
        gestion.validarCliente(cliente);
        archivoClientes.guardar(cliente);
        gestion.agregarCliente(cliente);
    }

    /**
     * Registra un veterinario.
     *
     * @param veterinario veterinario nuevo
     * @throws VeterinariaException si los datos no son válidos o no se pudo guardar
     */
    public void registrarVeterinario(Veterinario veterinario) {
        exigirRegistroPermitido();
        gestion.validarVeterinario(veterinario);
        archivoVeterinarios.guardar(veterinario);
        gestion.agregarVeterinario(veterinario);
    }

    /**
     * Registra una mascota.
     *
     * @param mascota mascota nueva
     * @param idPropietario identificador del propietario
     * @throws VeterinariaException si los datos no son válidos o no se pudo guardar
     */
    public void registrarMascota(Mascota mascota, int idPropietario) {
        exigirRegistroPermitido();
        gestion.validarMascota(mascota, idPropietario);
        mascota.setPropietario(gestion.buscarCliente(idPropietario));
        archivoMascotas.guardar(mascota);
        gestion.agregarMascota(mascota, idPropietario);
    }

    /**
     * Registra una consulta.
     *
     * @param consulta consulta nueva
     * @param idMascota identificador de la mascota
     * @param idVeterinario identificador del veterinario
     * @throws VeterinariaException si los datos no son válidos o no se pudo guardar
     */
    public void registrarConsulta(Consulta consulta, int idMascota, int idVeterinario) {
        exigirRegistroPermitido();
        gestion.validarConsulta(consulta, idMascota, idVeterinario);
        gestion.validarFechaNoFutura(consulta);
        consulta.setMascota(gestion.buscarMascota(idMascota));
        consulta.setVeterinario(gestion.buscarVeterinario(idVeterinario));
        archivoConsultas.guardar(consulta);
        gestion.agregarConsulta(consulta, idMascota, idVeterinario);
    }

    /**
     * Registra el tratamiento de una consulta.
     *
     * @param idConsulta identificador de la consulta
     * @param tratamiento tratamiento nuevo
     * @throws VeterinariaException si los datos no son válidos o no se pudo guardar
     */
    public void registrarTratamiento(int idConsulta, Tratamiento tratamiento) {
        exigirRegistroPermitido();
        gestion.validarTratamiento(idConsulta, tratamiento);
        archivoTratamientos.guardar(tratamiento, idConsulta);
        gestion.asignarTratamiento(idConsulta, tratamiento);
    }

    // ---------- Consulta de información ----------

    /**
     * Busca clientes por nombre.
     *
     * @param nombre texto buscado; vacío para listar todos
     * @return clientes que coinciden
     */
    public List<Cliente> buscarClientes(String nombre) {
        return gestion.buscarClientes(nombre);
    }

    /**
     * Busca mascotas por nombre.
     *
     * @param nombre texto buscado; vacío para listar todas
     * @return mascotas que coinciden
     */
    public List<Mascota> buscarMascotas(String nombre) {
        return gestion.buscarMascotas(nombre);
    }

    /**
     * Busca veterinarios por nombre.
     *
     * @param nombre texto buscado; vacío para listar todos
     * @return veterinarios que coinciden
     */
    public List<Veterinario> buscarVeterinarios(String nombre) {
        return gestion.buscarVeterinarios(nombre);
    }

    /**
     * Busca consultas por mascota o veterinario.
     *
     * @param texto texto buscado; vacío para listar todas
     * @return consultas que coinciden
     */
    public List<Consulta> buscarConsultas(String texto) {
        return gestion.buscarConsultas(texto);
    }

    /**
     * Busca tratamientos por nombre.
     *
     * @param nombre texto buscado; vacío para listar todos
     * @return tratamientos que coinciden
     */
    public List<Tratamiento> buscarTratamientos(String nombre) {
        return gestion.buscarTratamientos(nombre);
    }

    /**
     * Obtiene el historial médico de una mascota.
     *
     * @param idMascota identificador de la mascota
     * @return consultas, de la más reciente a la más antigua
     * @throws RegistroNoEncontradoException si la mascota no existe
     */
    public List<Consulta> historial(int idMascota) {
        return gestion.historialMascota(idMascota);
    }

    /**
     * Genera el reporte de consultas.
     *
     * @return totales y costos
     */
    public ReporteConsultas reporte() {
        return gestion.generarReporte();
    }
}
