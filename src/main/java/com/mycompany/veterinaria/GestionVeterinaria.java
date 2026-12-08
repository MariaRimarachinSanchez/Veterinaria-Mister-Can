package com.mycompany.veterinaria;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/** Mantiene las colecciones en memoria y aplica las reglas de negocio, búsquedas e historial. */
public class GestionVeterinaria {

    private final ArrayList<Cliente> clientes = new ArrayList<>();
    private final ArrayList<Mascota> mascotas = new ArrayList<>();
    private final ArrayList<Veterinario> veterinarios = new ArrayList<>();
    private final ArrayList<Consulta> consultas = new ArrayList<>();
    private final ArrayList<Tratamiento> tratamientos = new ArrayList<>();

    /** Crea una gestión sin registros. */
    public GestionVeterinaria() {
        // Las colecciones se inicializan al declararlas.
    }

    // ---------- Operaciones genéricas sobre Registrable ----------

    private static <T extends Registrable> T buscar(List<T> lista, int id) {
        for (T elemento : lista) {
            if (elemento.obtenerId() == id) {
                return elemento;
            }
        }
        return null;
    }

    private static <T extends Registrable> void validarNuevo(List<T> lista, T registro, String tipo) {
        if (registro == null) {
            throw new DatoInvalidoException("Faltan los datos: " + tipo + ".");
        }
        if (buscar(lista, registro.obtenerId()) != null) {
            throw new RegistroDuplicadoException("Ya existe " + tipo + " con ID " + registro.obtenerId() + ".");
        }
    }

    private static void requerir(Object objeto, String tipo, int id) {
        if (objeto == null) {
            throw new RegistroNoEncontradoException("No existe " + tipo + " con ID " + id + ".");
        }
    }

    private static void mostrar(String titulo, List<? extends Registrable> lista) {
        System.out.println("===== " + titulo + " =====");
        if (lista.isEmpty()) {
            System.out.println("No hay registros.");
        }
        for (Registrable registro : lista) {
            registro.mostrarDatos();
            System.out.println("-------------------------");
        }
    }

    // ---------- Validación previa al registro ----------

    /**
     * Comprueba que el cliente pueda registrarse.
     *
     * @param cliente cliente nuevo
     * @throws RegistroDuplicadoException si el identificador ya existe
     */
    public void validarCliente(Cliente cliente) {
        validarNuevo(clientes, cliente, "un cliente");
    }

    /**
     * Comprueba que el veterinario pueda registrarse.
     *
     * @param veterinario veterinario nuevo
     * @throws RegistroDuplicadoException si el identificador ya existe
     */
    public void validarVeterinario(Veterinario veterinario) {
        validarNuevo(veterinarios, veterinario, "un veterinario");
    }

    /**
     * Comprueba que la mascota pueda registrarse.
     *
     * @param mascota mascota nueva
     * @param idPropietario identificador del propietario
     * @throws RegistroDuplicadoException si el identificador ya existe
     * @throws RegistroNoEncontradoException si el propietario no existe
     */
    public void validarMascota(Mascota mascota, int idPropietario) {
        validarNuevo(mascotas, mascota, "una mascota");
        requerir(buscarCliente(idPropietario), "un cliente", idPropietario);
    }

    /**
     * Comprueba que la consulta pueda registrarse.
     *
     * @param consulta consulta nueva
     * @param idMascota identificador de la mascota
     * @param idVeterinario identificador del veterinario
     * @throws RegistroDuplicadoException si el identificador ya existe
     * @throws RegistroNoEncontradoException si la mascota o el veterinario no existen
     */
    public void validarConsulta(Consulta consulta, int idMascota, int idVeterinario) {
        validarNuevo(consultas, consulta, "una consulta");
        if (consulta.getTratamiento() != null) {
            throw new DatoInvalidoException("Registre primero la consulta y después su tratamiento.");
        }
        requerir(buscarMascota(idMascota), "una mascota", idMascota);
        requerir(buscarVeterinario(idVeterinario), "un veterinario", idVeterinario);
    }

    /**
     * Comprueba que la fecha de una consulta nueva no sea posterior a hoy.
     *
     * @param consulta consulta nueva
     * @throws DatoInvalidoException si la fecha es futura
     */
    public void validarFechaNoFutura(Consulta consulta) {
        if (Validador.fecha(consulta.getFecha()).isAfter(LocalDate.now())) {
            throw new DatoInvalidoException("Fecha: no puede ser futura.");
        }
    }

    /**
     * Comprueba que el tratamiento pueda asignarse a una consulta.
     *
     * @param idConsulta identificador de la consulta
     * @param tratamiento tratamiento nuevo
     * @throws RegistroDuplicadoException si el identificador existe o la consulta ya tiene tratamiento
     * @throws RegistroNoEncontradoException si la consulta no existe
     */
    public void validarTratamiento(int idConsulta, Tratamiento tratamiento) {
        validarNuevo(tratamientos, tratamiento, "un tratamiento");
        Consulta consulta = buscarConsulta(idConsulta);
        requerir(consulta, "una consulta", idConsulta);
        if (consulta.getTratamiento() != null) {
            throw new RegistroDuplicadoException("La consulta " + idConsulta + " ya tiene un tratamiento.");
        }
    }

    // ---------- Incorporación a las colecciones ----------

    /**
     * Agrega un cliente.
     *
     * @param cliente cliente nuevo
     * @throws VeterinariaException si no supera la validación
     */
    public void agregarCliente(Cliente cliente) {
        validarCliente(cliente);
        clientes.add(cliente);
    }

    /**
     * Agrega un veterinario.
     *
     * @param veterinario veterinario nuevo
     * @throws VeterinariaException si no supera la validación
     */
    public void agregarVeterinario(Veterinario veterinario) {
        validarVeterinario(veterinario);
        veterinarios.add(veterinario);
    }

    /**
     * Agrega una mascota y la vincula con su propietario.
     *
     * @param mascota mascota nueva
     * @param idPropietario identificador del propietario
     * @throws VeterinariaException si no supera la validación
     */
    public void agregarMascota(Mascota mascota, int idPropietario) {
        validarMascota(mascota, idPropietario);
        mascota.setPropietario(buscarCliente(idPropietario));
        mascotas.add(mascota);
    }

    /**
     * Agrega una consulta y la vincula con la mascota y el veterinario.
     *
     * @param consulta consulta nueva
     * @param idMascota identificador de la mascota
     * @param idVeterinario identificador del veterinario
     * @throws VeterinariaException si no supera la validación
     */
    public void agregarConsulta(Consulta consulta, int idMascota, int idVeterinario) {
        validarConsulta(consulta, idMascota, idVeterinario);
        consulta.setMascota(buscarMascota(idMascota));
        consulta.setVeterinario(buscarVeterinario(idVeterinario));
        consultas.add(consulta);
    }

    /**
     * Agrega un tratamiento y lo vincula con su consulta. Es la única forma de incorporar
     * un tratamiento, por lo que no puede existir uno sin consulta.
     *
     * @param idConsulta identificador de la consulta
     * @param tratamiento tratamiento nuevo
     * @throws VeterinariaException si no supera la validación
     */
    public void asignarTratamiento(int idConsulta, Tratamiento tratamiento) {
        validarTratamiento(idConsulta, tratamiento);
        buscarConsulta(idConsulta).setTratamiento(tratamiento);
        tratamientos.add(tratamiento);
    }

    // ---------- Búsqueda por identificador ----------

    /**
     * Busca un cliente.
     *
     * @param id identificador
     * @return cliente encontrado, o nulo
     */
    public Cliente buscarCliente(int id) {
        return buscar(clientes, id);
    }

    /**
     * Busca una mascota.
     *
     * @param id identificador
     * @return mascota encontrada, o nulo
     */
    public Mascota buscarMascota(int id) {
        return buscar(mascotas, id);
    }

    /**
     * Busca un veterinario.
     *
     * @param id identificador
     * @return veterinario encontrado, o nulo
     */
    public Veterinario buscarVeterinario(int id) {
        return buscar(veterinarios, id);
    }

    /**
     * Busca una consulta.
     *
     * @param id identificador
     * @return consulta encontrada, o nulo
     */
    public Consulta buscarConsulta(int id) {
        return buscar(consultas, id);
    }

    /**
     * Busca un tratamiento.
     *
     * @param id identificador
     * @return tratamiento encontrado, o nulo
     */
    public Tratamiento buscarTratamiento(int id) {
        return buscar(tratamientos, id);
    }

    // ---------- Listados ----------

    /**
     * Lista los clientes.
     *
     * @return copia no modificable
     */
    public List<Cliente> listarClientes() {
        return List.copyOf(clientes);
    }

    /**
     * Lista las mascotas.
     *
     * @return copia no modificable
     */
    public List<Mascota> listarMascotas() {
        return List.copyOf(mascotas);
    }

    /**
     * Lista los veterinarios.
     *
     * @return copia no modificable
     */
    public List<Veterinario> listarVeterinarios() {
        return List.copyOf(veterinarios);
    }

    /**
     * Lista las consultas.
     *
     * @return copia no modificable
     */
    public List<Consulta> listarConsultas() {
        return List.copyOf(consultas);
    }

    /**
     * Lista los tratamientos.
     *
     * @return copia no modificable
     */
    public List<Tratamiento> listarTratamientos() {
        return List.copyOf(tratamientos);
    }

    // ---------- Búsqueda por texto, sin distinguir tildes ni mayúsculas ----------

    private static String normalizar(String texto) {
        String limpio = texto == null ? "" : texto.trim();
        return Normalizer.normalize(limpio, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "").toLowerCase(Locale.ROOT);
    }

    private static <T> List<T> filtrar(List<T> lista, String texto, Function<T, String> clave) {
        String criterio = normalizar(texto);
        List<T> resultado = new ArrayList<>();
        for (T elemento : lista) {
            if (normalizar(clave.apply(elemento)).contains(criterio)) {
                resultado.add(elemento);
            }
        }
        return List.copyOf(resultado);
    }

    /**
     * Busca clientes por nombre.
     *
     * @param nombre texto buscado; si está vacío devuelve todos
     * @return clientes que coinciden
     */
    public List<Cliente> buscarClientes(String nombre) {
        return filtrar(clientes, nombre, Cliente::getNombre);
    }

    /**
     * Busca mascotas por nombre.
     *
     * @param nombre texto buscado; si está vacío devuelve todas
     * @return mascotas que coinciden
     */
    public List<Mascota> buscarMascotas(String nombre) {
        return filtrar(mascotas, nombre, Mascota::getNombre);
    }

    /**
     * Busca veterinarios por nombre.
     *
     * @param nombre texto buscado; si está vacío devuelve todos
     * @return veterinarios que coinciden
     */
    public List<Veterinario> buscarVeterinarios(String nombre) {
        return filtrar(veterinarios, nombre, Veterinario::getNombre);
    }

    /**
     * Busca consultas por el nombre de la mascota o del veterinario.
     *
     * @param texto texto buscado; si está vacío devuelve todas
     * @return consultas que coinciden
     */
    public List<Consulta> buscarConsultas(String texto) {
        return filtrar(consultas, texto,
                c -> c.getMascota().getNombre() + "\n" + c.getVeterinario().getNombre());
    }

    /**
     * Busca tratamientos por nombre.
     *
     * @param nombre texto buscado; si está vacío devuelve todos
     * @return tratamientos que coinciden
     */
    public List<Tratamiento> buscarTratamientos(String nombre) {
        return filtrar(tratamientos, nombre, Tratamiento::getNombre);
    }

    // ---------- Historial y reporte ----------

    /**
     * Obtiene las consultas de una mascota, de la más reciente a la más antigua.
     *
     * @param idMascota identificador de la mascota
     * @return consultas de la mascota
     * @throws RegistroNoEncontradoException si la mascota no existe
     */
    public List<Consulta> historialMascota(int idMascota) {
        requerir(buscarMascota(idMascota), "una mascota", idMascota);
        List<Consulta> historial = new ArrayList<>();
        for (Consulta consulta : consultas) {
            if (consulta.getMascota().getIdMascota() == idMascota) {
                historial.add(consulta);
            }
        }
        historial.sort(Comparator.comparing((Consulta c) -> Validador.fecha(c.getFecha())).reversed());
        return List.copyOf(historial);
    }

    /**
     * Resume las consultas registradas.
     *
     * @return reporte con totales y costos
     */
    public ReporteConsultas generarReporte() {
        return new ReporteConsultas(consultas);
    }

    // ---------- Salida por consola ----------

    /** Muestra los clientes en consola. */
    public void mostrarClientes() {
        mostrar("CLIENTES", clientes);
    }

    /** Muestra las mascotas en consola. */
    public void mostrarMascotas() {
        mostrar("MASCOTAS", mascotas);
    }

    /** Muestra los veterinarios en consola. */
    public void mostrarVeterinarios() {
        mostrar("VETERINARIOS", veterinarios);
    }

    /** Muestra las consultas en consola. */
    public void mostrarConsultas() {
        mostrar("CONSULTAS", consultas);
    }

    /** Muestra los tratamientos en consola. */
    public void mostrarTratamientos() {
        mostrar("TRATAMIENTOS", tratamientos);
    }

    /**
     * Muestra en consola el historial de una mascota.
     *
     * @param idMascota identificador de la mascota
     * @throws RegistroNoEncontradoException si la mascota no existe
     */
    public void mostrarHistorial(int idMascota) {
        List<Consulta> historial = historialMascota(idMascota);
        Mascota mascota = buscarMascota(idMascota);
        mostrar("HISTORIAL DE " + mascota.getNombre().toUpperCase(Locale.ROOT)
                + " (propietario: " + mascota.getPropietario().getNombre() + ")", historial);
    }
}
