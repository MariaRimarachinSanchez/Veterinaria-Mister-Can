import com.mycompany.veterinaria.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.*;

/**
 * Pruebas de regresión de persistencia y reglas de negocio. Trabaja siempre en una carpeta
 * temporal nueva: nunca lee ni escribe la carpeta "datos" del proyecto.
 */
public class PersistenciaPrueba {

    private static int total;
    private static final String[] ARCHIVOS = {"clientes.txt", "mascotas.txt", "veterinarios.txt",
        "consultas.txt", "tratamientos.txt"};
    private static Path carpeta;

    static void comprobar(boolean correcto, String caso) {
        if (!correcto) {
            throw new AssertionError("FALLO: " + caso);
        }
        System.out.printf("OK %02d: %s%n", ++total, caso);
    }

    static void rechazo(Class<? extends VeterinariaException> tipo, Runnable accion, String caso) {
        try {
            accion.run();
        } catch (VeterinariaException e) {
            comprobar(tipo.isInstance(e), caso + " -> \"" + e.getMessage() + "\"");
            return;
        }
        throw new AssertionError("FALLO, se aceptó: " + caso);
    }

    static void carpetaNueva() throws IOException {
        carpeta = Files.createTempDirectory("mistercan-prueba-");
        System.setProperty(ArchivoUtil.PROPIEDAD_DATOS, carpeta.toString());
    }

    static ControladorVeterinaria abrir() {
        ControladorVeterinaria c = new ControladorVeterinaria(new GestionVeterinaria());
        c.iniciar();
        return c;
    }

    static void escribir(String archivo, String texto) throws IOException {
        Files.writeString(carpeta.resolve(archivo), texto);
    }

    static ControladorVeterinaria base() throws IOException {
        carpetaNueva();
        ControladorVeterinaria c = abrir();
        c.registrarCliente(new Cliente(1, "Ana Demo", "900000001", "Chiclayo"));
        c.registrarMascota(new Mascota(10, "Simón", "Perro", "Mestizo", 3), 1);
        c.registrarVeterinario(new Veterinario(20, "José Demo", "General", "900000002"));
        c.registrarConsulta(new Consulta(30, "01/12/2026", "Control", "Saludable", ""), 10, 20);
        c.registrarTratamiento(30, new Tratamiento(40, "Revisión", "Control", "7 días", 45.50));
        return c;
    }

    static boolean cantidad(ControladorVeterinaria c, int n) {
        return c.buscarClientes("").size() == n && c.buscarMascotas("").size() == n
                && c.buscarVeterinarios("").size() == n && c.buscarConsultas("").size() == n
                && c.buscarTratamientos("").size() == n;
    }

    static Map<String, String> contenidoOriginal() throws IOException {
        Map<String, String> mapa = new TreeMap<>();
        Path datos = Path.of("datos");
        if (Files.isDirectory(datos)) {
            for (String a : ARCHIVOS) {
                if (Files.exists(datos.resolve(a))) {
                    mapa.put(a, Files.readString(datos.resolve(a)));
                }
            }
        }
        return mapa;
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 1 && args[0].equals("otra-ventana")) {
            try {
                BloqueoDatos.adquirir();
                System.out.println("ABIERTA");
            } catch (PersistenciaException e) {
                System.out.println("BLOQUEADA: " + e.getMessage());
            }
            return;
        }
        Map<String, String> original = contenidoOriginal();

        System.out.println("--- Regresión: los 9 casos de la versión anterior ---");
        ControladorVeterinaria c = base();
        for (String a : ARCHIVOS) {
            escribir(a, "﻿" + Files.readString(carpeta.resolve(a)).stripTrailing());
        }
        c.registrarCliente(new Cliente(2, "Beto Demo", "900000003", "Chiclayo"));
        c.registrarMascota(new Mascota(11, "Luna", "Perro", "Mestizo", 2), 2);
        c.registrarVeterinario(new Veterinario(21, "Eva Demo", "General", "900000004"));
        c.registrarConsulta(new Consulta(31, "02/12/2026", "Control", "Saludable", ""), 11, 21);
        c.registrarTratamiento(31, new Tratamiento(41, "Control", "Control", "2 días", 10));
        ControladorVeterinaria r = abrir();
        comprobar(cantidad(r, 2) && !r.isSoloConsulta(), "Cinco TXT con BOM y sin salto final: se conservan los dos registros de cada tipo");
        Consulta c31 = r.buscarConsultas("luna").get(0);
        comprobar(c31.getMascota().getPropietario().getId() == 2 && c31.getVeterinario().getId() == 21
                && c31.getTratamiento().getIdTratamiento() == 41, "Todas las relaciones se recuperan al reabrir");
        comprobar(r.buscarMascotas("simon").size() == 1 && r.buscarVeterinarios("jose").size() == 1
                && r.buscarConsultas("SIMON").size() == 1 && r.buscarTratamientos("revision").size() == 1, "Búsquedas sin tildes ni mayúsculas");
        rechazo(DatoInvalidoException.class, () -> r.registrarCliente(new Cliente(3, "Demo", "abc", "Chiclayo")), "Teléfono inválido");
        rechazo(DatoInvalidoException.class, () -> r.registrarMascota(new Mascota(12, "Demo", "Perro", "X", 999), 1), "Edad excesiva");
        rechazo(DatoInvalidoException.class, () -> r.registrarConsulta(new Consulta(32, "01/01/2999", "Control", "Bien", ""), 10, 20), "Fecha futura");
        rechazo(RegistroDuplicadoException.class, () -> r.registrarTratamiento(30, new Tratamiento(42, "Demo", "X", "2 días", 1)), "Segundo tratamiento en la misma consulta");
        rechazo(DatoInvalidoException.class, () -> new Tratamiento(42, "Demo", "X", "2 días", 1e300), "Costo excesivo");
        Files.writeString(carpeta.resolve("clientes.txt"), "linea_danada\n", StandardOpenOption.APPEND);
        ControladorVeterinaria d = abrir();
        comprobar(cantidad(d, 2) && d.getIncidencias().equals(List.of("clientes.txt, línea 3: tiene 1 campos y se esperaban 4.")),
                "Línea dañada: se informa archivo, línea y motivo sin perder registros válidos");

        System.out.println("--- Identificadores de registros dañados ---");
        base();
        escribir("clientes.txt", "1;Ana Demo;9000\n5;Beto Demo;900000003;Chiclayo\n");
        ControladorVeterinaria s = abrir();
        String antes = Files.readString(carpeta.resolve("clientes.txt"));
        rechazo(PersistenciaException.class, () -> s.registrarCliente(new Cliente(1, "Otra persona", "911111111", "X")), "Reutilizar el ID de un cliente dañado");
        comprobar(antes.equals(Files.readString(carpeta.resolve("clientes.txt"))), "El archivo dañado no se modifica");
        rechazo(PersistenciaException.class, () -> s.registrarVeterinario(new Veterinario(99, "X", "X", "911111111")), "Solo consulta: ningún módulo permite registrar");
        escribir("clientes.txt", "1;Ana Demo;900000001;Chiclayo\n5;Beto Demo;900000003;Chiclayo\n");
        ControladorVeterinaria rep = abrir();
        comprobar(!rep.isSoloConsulta() && rep.buscarMascotas("simon").get(0).getPropietario().getNombre().equals("Ana Demo"),
                "Al corregir el archivo, la mascota conserva a su propietaria original");
        base();
        Files.delete(carpeta.resolve("clientes.txt"));
        rechazo(PersistenciaException.class, () -> abrir().registrarCliente(new Cliente(1, "Otra", "911111111", "X")), "Archivo de clientes eliminado: tampoco se reutiliza su ID");

        System.out.println("--- Archivos ---");
        base();
        escribir("clientes.txt", "\n1;Ana Demo;900000001;Chiclayo\n\n   \n");
        ControladorVeterinaria v = abrir();
        comprobar(cantidad(v, 1) && v.getIncidencias().isEmpty(), "Las líneas vacías se ignoran sin aviso");
        base();
        Files.write(carpeta.resolve("clientes.txt"), "1;José;900000001;Chiclayo\n".getBytes("ISO-8859-1"));
        comprobar(abrir().getIncidencias().get(0).contains("UTF-8"), "Archivo con otra codificación: se informa");
        base();
        Files.writeString(carpeta.resolve("clientes.txt"), "1;Repetida;900000009;Lima\n", StandardOpenOption.APPEND);
        comprobar(abrir().getIncidencias().get(0).startsWith("clientes.txt, línea 2: Ya existe un cliente con ID 1"), "ID repetido en el archivo: se informa la línea");
        base();
        escribir("mascotas.txt", "10;Simón;Perro;Mestizo;3;77\n");
        comprobar(abrir().getIncidencias().get(0).equals("mascotas.txt, línea 1: No existe un cliente con ID 77."), "Referencia inexistente: se informa el motivo exacto");

        System.out.println("--- Fallo de escritura: no se agrega a memoria ---");
        for (String a : ARCHIVOS) {
            ControladorVeterinaria f = base();
            f.registrarConsulta(new Consulta(33, "01/12/2026", "Otra", "Bien", ""), 10, 20);
            Files.delete(carpeta.resolve(a));
            Files.createDirectory(carpeta.resolve(a));
            String estado = estado(f);
            Runnable accion = switch (a) {
                case "clientes.txt" -> () -> f.registrarCliente(new Cliente(9, "X", "911111111", "X"));
                case "mascotas.txt" -> () -> f.registrarMascota(new Mascota(9, "X", "X", "X", 1), 1);
                case "veterinarios.txt" -> () -> f.registrarVeterinario(new Veterinario(9, "X", "X", "911111111"));
                case "consultas.txt" -> () -> f.registrarConsulta(new Consulta(9, "01/12/2026", "X", "X", ""), 10, 20);
                default -> () -> f.registrarTratamiento(33, new Tratamiento(9, "X", "X", "X", 1));
            };
            rechazo(PersistenciaException.class, accion, "Escritura imposible en " + a);
            comprobar(estado.equals(estado(f)) && f.buscarConsultas("").get(1).getTratamiento() == null, "La memoria no cambió tras el fallo en " + a);
        }

        System.out.println("--- Tratamientos y setters ---");
        ControladorVeterinaria t = base();
        rechazo(RegistroNoEncontradoException.class, () -> t.registrarTratamiento(999, new Tratamiento(50, "X", "X", "X", 1)), "Tratamiento sin consulta");
        rechazo(RegistroNoEncontradoException.class, () -> new GestionVeterinaria().asignarTratamiento(1, new Tratamiento(50, "X", "X", "X", 1)), "Tratamiento sin consulta directamente en la gestión");
        Cliente cli = t.buscarClientes("").get(0);
        Mascota mas = t.buscarMascotas("").get(0);
        Consulta con = t.buscarConsultas("").get(0);
        Tratamiento tra = t.buscarTratamientos("").get(0);
        rechazo(DatoInvalidoException.class, () -> cli.setNombre(" "), "setNombre vacío");
        rechazo(DatoInvalidoException.class, () -> cli.setTelefono("12-34"), "setTelefono con guion");
        rechazo(DatoInvalidoException.class, () -> cli.setDireccion("Av; 1"), "setDireccion con punto y coma");
        rechazo(DatoInvalidoException.class, () -> mas.setEdad(-1), "setEdad negativa");
        rechazo(DatoInvalidoException.class, () -> mas.setPropietario(null), "setPropietario nulo");
        rechazo(DatoInvalidoException.class, () -> con.setFecha("31/02/2026"), "setFecha inexistente");
        rechazo(DatoInvalidoException.class, () -> tra.setCosto(1.234), "setCosto con tres decimales");
        rechazo(RegistroDuplicadoException.class, () -> con.setTratamiento(tra), "setTratamiento cuando ya existe uno");
        cli.setNombre("  Ana María  ");
        comprobar(cli.getNombre().equals("Ana María") && mas.getEdad() == 3 && con.getFecha().equals("01/12/2026"),
                "Un setter válido se aplica y los rechazados conservan el valor anterior");

        System.out.println("--- Instancias y escrituras simultáneas ---");
        carpetaNueva();
        BloqueoDatos bloqueo = BloqueoDatos.adquirir();
        comprobar(otraVentana().startsWith("BLOQUEADA"), "Una segunda ventana (otro proceso) es rechazada");
        bloqueo.close();
        comprobar(otraVentana().equals("ABIERTA"), "Al cerrar la primera, otra ventana puede abrirse");
        ExecutorService hilos = Executors.newFixedThreadPool(8);
        for (int i = 1; i <= 400; i++) {
            int id = i;
            hilos.submit(() -> ArchivoUtil.guardar("clientes.txt", new Cliente(id, "Cliente " + id, "900000000", "X"), ""));
        }
        hilos.shutdown();
        hilos.awaitTermination(30, TimeUnit.SECONDS);
        ControladorVeterinaria h = abrir();
        comprobar(h.buscarClientes("").size() == 400 && !h.isSoloConsulta(), "400 escrituras desde 8 hilos: ninguna línea se mezcla ni se pierde");

        System.out.println("--- Protección de los datos originales ---");
        comprobar(original.equals(contenidoOriginal()), "La carpeta datos del proyecto no cambió ("
                + original.size() + " archivos comparados)");
        System.out.println("PRUEBA FINALIZADA: " + total + " comprobaciones correctas");
    }

    static String estado(ControladorVeterinaria c) {
        return c.buscarClientes("").size() + "/" + c.buscarMascotas("").size() + "/" + c.buscarVeterinarios("").size()
                + "/" + c.buscarConsultas("").size() + "/" + c.buscarTratamientos("").size();
    }

    static String otraVentana() throws Exception {
        Process p = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java").toString(),
                "-D" + ArchivoUtil.PROPIEDAD_DATOS + "=" + carpeta, "-cp", System.getProperty("java.class.path"),
                "PersistenciaPrueba", "otra-ventana").redirectError(ProcessBuilder.Redirect.DISCARD).start();
        return new String(p.getInputStream().readAllBytes()).trim();
    }
}
