import com.mycompany.veterinaria.*;
import java.awt.*;
import java.io.File;
import java.lang.reflect.*;
import java.nio.file.*;
import java.util.*;
import java.util.List;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.Timer;
import javax.swing.table.TableModel;
import javax.swing.text.JTextComponent;

/**
 * Pruebas de la interfaz gráfica. Pulsa los botones reales de la ventana y trabaja en una
 * carpeta temporal. Con el argumento "resolucion" verifica el tamaño de la ventana.
 */
public class GuiPrueba {

    private static int total;
    private static VentanaPrincipal ventana;
    private static String mensaje = "";
    private static Path carpeta;

    static void comprobar(boolean correcto, String caso) {
        if (!correcto) {
            throw new AssertionError("FALLO: " + caso + " | último mensaje: " + mensaje);
        }
        System.out.printf("OK %02d: %s%n", ++total, caso);
    }

    static Object campo(Object objeto, String nombre) throws Exception {
        Field f = objeto.getClass().getDeclaredField(nombre);
        f.setAccessible(true);
        return f.get(objeto);
    }

    static ControladorVeterinaria controlador() throws Exception {
        return (ControladorVeterinaria) campo(ventana, "controlador");
    }

    static Object panel(String seccion) throws Exception {
        return ((Map<?, ?>) campo(ventana, "paneles")).get(seccion);
    }

    static <T extends Component> T buscar(Container c, Class<T> tipo, String texto) {
        for (Component hijo : c.getComponents()) {
            if (tipo.isInstance(hijo) && (texto == null || hijo instanceof JButton b && texto.equals(b.getText()))) {
                return tipo.cast(hijo);
            }
            if (hijo instanceof Container interno) {
                T hallado = buscar(interno, tipo, texto);
                if (hallado != null) {
                    return hallado;
                }
            }
        }
        return null;
    }

    static void enPantalla(Callable accion) throws Exception {
        Exception[] error = new Exception[1];
        SwingUtilities.invokeAndWait(() -> {
            try {
                accion.ejecutar();
            } catch (Exception e) {
                error[0] = e;
            }
        });
        if (error[0] != null) {
            throw error[0];
        }
    }

    interface Callable {
        void ejecutar() throws Exception;
    }

    static void navegar(String titulo) throws Exception {
        enPantalla(() -> buscar(ventana.getContentPane(), JButton.class, titulo).doClick());
    }

    static void pulsar(Object panel, String boton, String... valores) throws Exception {
        mensaje = "";
        enPantalla(() -> {
            for (int i = 0; i < valores.length; i += 2) {
                ((JTextComponent) campo(panel, valores[i])).setText(valores[i + 1]);
            }
            Timer cierre = new Timer(250, e -> {
                for (Window w : Window.getWindows()) {
                    if (w instanceof JDialog dialogo && dialogo.isVisible()) {
                        mensaje = String.valueOf(buscar(dialogo.getContentPane(), JOptionPane.class, null).getMessage());
                        dialogo.dispose();
                    }
                }
            });
            cierre.start();
            buscar((Container) panel, JButton.class, boton).doClick();
            cierre.stop();
        });
    }

    static TableModel tabla(Object panel) throws Exception {
        return (TableModel) campo(panel, "modelo");
    }

    static void abrir() throws Exception {
        enPantalla(() -> {
            VentanaPrincipal.configurarApariencia();
            ventana = new VentanaPrincipal();
            ventana.setVisible(true);
        });
    }

    static List<String> lineas(String archivo) throws Exception {
        Path p = carpeta.resolve(archivo);
        return Files.exists(p) ? Files.readAllLines(p) : List.of();
    }

    public static void main(String[] args) throws Exception {
        carpeta = Files.createTempDirectory("mistercan-gui-");
        System.setProperty(ArchivoUtil.PROPIEDAD_DATOS, carpeta.toString());
        if (args.length > 0 && args[0].equals("resolucion")) {
            resolucion();
        } else {
            funcional();
        }
        System.out.println("PRUEBA FINALIZADA: " + total + " comprobaciones correctas");
        System.exit(0);
    }

    static void funcional() throws Exception {
        abrir();
        System.out.println("--- Las 10 comprobaciones gráficas de la versión anterior ---");
        navegar("Clientes");
        Object pc = panel("CLIENTES");
        pulsar(pc, "Registrar cliente", "txtId", "1", "txtNombre", "Ana Demo", "txtTelefono", "900000001", "txtDireccion", "Chiclayo");
        comprobar(controlador().buscarClientes("").size() == 1, "Registrar cliente");
        pulsar(pc, "Registrar cliente", "txtId", "1", "txtNombre", "Duplicado", "txtTelefono", "900000001", "txtDireccion", "X");
        comprobar(lineas("clientes.txt").size() == 1 && mensaje.contains("Ya existe"), "ID duplicado no se guarda -> \"" + mensaje + "\"");
        navegar("Mascotas");
        pulsar(panel("MASCOTAS"), "Registrar mascota", "txtId", "10", "txtNombre", "Simón", "txtEspecie", "Perro", "txtRaza", "Labrador", "txtEdad", "3");
        comprobar(controlador().buscarMascotas("").get(0).getPropietario().getId() == 1, "Registrar mascota vinculada a su propietaria");
        navegar("Veterinarios");
        pulsar(panel("VETERINARIOS"), "Registrar veterinario", "txtId", "20", "txtNombre", "José Demo", "txtEspecialidad", "Medicina general", "txtTelefono", "900000002");
        comprobar(controlador().buscarVeterinarios("").size() == 1, "Registrar veterinario");
        navegar("Consultas");
        Object pk = panel("CONSULTAS");
        pulsar(pk, "Registrar consulta", "txtId", "30", "txtFecha", "31/02/2026", "txtMotivo", "Control", "txtDiagnostico", "Revisión");
        comprobar(lineas("consultas.txt").isEmpty() && mensaje.contains("fecha real"), "Fecha inexistente no se guarda -> \"" + mensaje + "\"");
        pulsar(pk, "Registrar consulta", "txtId", "30", "txtFecha", "01/12/2026", "txtMotivo", "Revisión general", "txtDiagnostico", "Saludable");
        comprobar(controlador().buscarConsultas("").size() == 1, "Registrar consulta");
        navegar("Tratamientos");
        Object pt = panel("TRATAMIENTOS");
        pulsar(pt, "Registrar tratamiento", "txtId", "40", "txtNombre", "Control preventivo", "txtDescripcion", "Seguimiento", "txtDuracion", "7 días", "txtCosto", "45.50");
        comprobar(controlador().buscarConsultas("").get(0).getTratamiento() != null, "Registrar tratamiento asignado a la consulta");
        enPantalla(() -> ventana.dispose());
        abrir();
        ControladorVeterinaria c = controlador();
        comprobar(c.buscarClientes("").size() == 1 && c.buscarMascotas("").size() == 1 && c.buscarVeterinarios("").size() == 1
                && c.buscarConsultas("").size() == 1 && c.buscarTratamientos("").size() == 1, "Al cerrar y reabrir se recuperan los cinco archivos");
        Consulta k = c.historial(10).get(0);
        comprobar(k.getMascota().getPropietario().getId() == 1 && k.getVeterinario().getId() == 20
                && k.getTratamiento().getIdTratamiento() == 40, "Al reabrir se recuperan todas las relaciones");
        comprobar(c.reporte().getCostoTotal().compareTo(new java.math.BigDecimal("45.50")) == 0, "Reporte con costo de S/ 45.50");

        System.out.println("--- Búsquedas desde la interfaz ---");
        Object pm = panel("MASCOTAS");
        navegar("Mascotas");
        pulsar(pm, "Buscar", "txtBuscar", "simon");
        comprobar(tabla(pm).getRowCount() == 1, "Buscar \"simon\" muestra a Simón");
        pulsar(pm, "Buscar", "txtBuscar", "zzz");
        comprobar(tabla(pm).getRowCount() == 0 && mensaje.contains("No se encontraron"), "Buscar sin coincidencias -> \"" + mensaje + "\"");
        pulsar(pm, "Mostrar todos");
        comprobar(tabla(pm).getRowCount() == 1, "Mostrar todos restablece la tabla");
        pulsar(panel("CLIENTES"), "Buscar", "txtBuscar", "ANA");
        comprobar(tabla(panel("CLIENTES")).getRowCount() == 1, "Buscar cliente sin distinguir mayúsculas");
        pulsar(panel("VETERINARIOS"), "Buscar", "txtBuscar", "jose");
        comprobar(tabla(panel("VETERINARIOS")).getRowCount() == 1, "Buscar veterinario sin tilde");
        pulsar(panel("CONSULTAS"), "Buscar", "txtBuscar", "jose");
        comprobar(tabla(panel("CONSULTAS")).getRowCount() == 1, "Buscar consulta por veterinario");
        pulsar(panel("TRATAMIENTOS"), "Buscar", "txtBuscar", "PREVENTIVO");
        comprobar(tabla(panel("TRATAMIENTOS")).getRowCount() == 1, "Buscar tratamiento por nombre");

        System.out.println("--- Validaciones desde la interfaz ---");
        pc = panel("CLIENTES");
        pulsar(pc, "Registrar cliente", "txtId", "2", "txtNombre", "X", "txtTelefono", "abc", "txtDireccion", "X");
        comprobar(lineas("clientes.txt").size() == 1 && mensaje.contains("7 a 9"), "Teléfono inválido -> \"" + mensaje + "\"");
        pulsar(pc, "Registrar cliente", "txtId", "x", "txtNombre", "X", "txtTelefono", "911111111", "txtDireccion", "X");
        comprobar(mensaje.contains("número entero"), "ID no numérico -> \"" + mensaje + "\"");
        pulsar(pc, "Registrar cliente", "txtId", "2", "txtNombre", "A;B", "txtTelefono", "911111111", "txtDireccion", "X");
        comprobar(lineas("clientes.txt").size() == 1 && mensaje.contains("punto y coma"), "Punto y coma -> \"" + mensaje + "\"");
        pulsar(panel("CONSULTAS"), "Registrar consulta", "txtId", "31", "txtFecha", "01/01/2999", "txtMotivo", "X", "txtDiagnostico", "X");
        comprobar(lineas("consultas.txt").size() == 1 && mensaje.contains("futura"), "Fecha futura -> \"" + mensaje + "\"");
        pt = panel("TRATAMIENTOS");
        pulsar(pt, "Registrar tratamiento", "txtId", "41", "txtNombre", "X", "txtDescripcion", "X", "txtDuracion", "X", "txtCosto", "10");
        comprobar(mensaje.contains("No hay consultas pendientes"), "Sin consultas pendientes no se registra tratamiento -> \"" + mensaje + "\"");
        pulsar(panel("CONSULTAS"), "Registrar consulta", "txtId", "31", "txtFecha", "02/12/2026", "txtMotivo", "Control", "txtDiagnostico", "Bien", "txtObservaciones", "");
        comprobar(lineas("consultas.txt").size() == 2, "Consulta sin observaciones se acepta");
        navegar("Tratamientos");
        pulsar(pt, "Registrar tratamiento", "txtId", "41", "txtNombre", "X", "txtDescripcion", "X", "txtDuracion", "X", "txtCosto", "45,50");
        comprobar(lineas("tratamientos.txt").size() == 1 && mensaje.contains("punto"), "Costo con coma -> \"" + mensaje + "\"");
        comprobar(controlador().historial(10).get(0).getIdConsulta() == 31, "Historial ordenado del más reciente al más antiguo");

        System.out.println("--- Modo de solo consulta ---");
        Files.writeString(carpeta.resolve("clientes.txt"), "1;Ana Demo;9000\n");
        enPantalla(() -> ventana.dispose());
        abrir();
        navegar("Clientes");
        pulsar(panel("CLIENTES"), "Registrar cliente", "txtId", "1", "txtNombre", "Otra persona", "txtTelefono", "911111111", "txtDireccion", "X");
        comprobar(lineas("clientes.txt").equals(List.of("1;Ana Demo;9000")) && mensaje.contains("solo consulta"), "Con datos dañados no se permite reutilizar un ID -> \"" + mensaje + "\"");
    }

    static void resolucion() throws Exception {
        abrir();
        Thread.sleep(500);
        Dimension pantalla = Toolkit.getDefaultToolkit().getScreenSize();
        String nombre = pantalla.width + "x" + pantalla.height;
        Rectangle limites = ventana.getBounds();
        comprobar(new Rectangle(pantalla).contains(limites), nombre + ": la ventana cabe completa (" + limites.width + "x" + limites.height + ")");
        Map<String, String> botones = Map.of("CLIENTES", "Registrar cliente", "MASCOTAS", "Registrar mascota", "VETERINARIOS", "Registrar veterinario",
                "CONSULTAS", "Registrar consulta", "TRATAMIENTOS", "Registrar tratamiento");
        Map<String, String> menu = Map.of("CLIENTES", "Clientes", "MASCOTAS", "Mascotas", "VETERINARIOS", "Veterinarios", "CONSULTAS", "Consultas", "TRATAMIENTOS", "Tratamientos");
        for (String seccion : new TreeSet<>(botones.keySet())) {
            navegar(menu.get(seccion));
            Thread.sleep(150);
            boolean[] visible = new boolean[2];
            enPantalla(() -> {
                JPanel p = (JPanel) panel(seccion);
                JButton b = buscar(p, JButton.class, botones.get(seccion));
                b.scrollRectToVisible(new Rectangle(b.getSize()));
                visible[0] = b.getVisibleRect().equals(new Rectangle(b.getSize()));
                JTable t = buscar(p, JTable.class, null);
                JComponent marco = (JComponent) t.getParent().getParent();
                marco.scrollRectToVisible(new Rectangle(marco.getSize()));
                visible[1] = marco.getVisibleRect().height >= 100;
            });
            comprobar(visible[0] && visible[1], nombre + ": en " + menu.get(seccion) + " se alcanzan el botón y la tabla");
        }
        JButton salir = buscar(ventana.getContentPane(), JButton.class, "Salir del sistema");
        comprobar(salir.getVisibleRect().equals(new Rectangle(salir.getSize())), nombre + ": el botón Salir es visible");
    }
}
