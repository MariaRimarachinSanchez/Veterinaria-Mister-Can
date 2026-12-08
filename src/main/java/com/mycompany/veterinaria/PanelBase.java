package com.mycompany.veterinaria;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;
import java.util.function.Function;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Base de las pantallas del sistema. Reúne la distribución, los mensajes y los formularios
 * comunes; cada pantalla define cómo actualizar sus datos.
 *
 * @serial exclude
 */
public abstract class PanelBase extends JPanel {

    private static final long serialVersionUID = 1L;

    /** Controlador al que las pantallas envían todas sus solicitudes. */
    protected final transient ControladorVeterinaria controlador;

    private final JPanel contenido = new PanelDesplazable(new BorderLayout(0, 12));

    /**
     * Crea la pantalla.
     *
     * @param controlador controlador del sistema
     */
    protected PanelBase(ControladorVeterinaria controlador) {
        super(new BorderLayout());
        this.controlador = controlador;
        contenido.setBackground(Estilo.FONDO);
        contenido.setBorder(new EmptyBorder(14, 16, 14, 16));
        JScrollPane desplazamiento = new JScrollPane(contenido);
        desplazamiento.setBorder(null);
        add(desplazamiento, BorderLayout.CENTER);
    }

    /** Vuelve a mostrar los datos registrados; se llama cada vez que se abre la pantalla. */
    public abstract void actualizarDatos();

    // ---------- Distribución ----------

    /**
     * Coloca las zonas de la pantalla.
     *
     * @param superior formulario o resumen
     * @param central tabla
     */
    protected void distribuir(JComponent superior, JComponent central) {
        contenido.add(superior, BorderLayout.NORTH);
        contenido.add(central, BorderLayout.CENTER);
    }

    /**
     * Crea un recuadro blanco con título.
     *
     * @param titulo texto del encabezado
     * @param centro contenido principal
     * @return recuadro listo para usarse
     */
    protected static JPanel tarjeta(String titulo, JComponent centro) {
        JPanel tarjeta = new JPanel(new BorderLayout(0, 10));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.LINEA), new EmptyBorder(12, 14, 12, 14)));
        tarjeta.add(Estilo.etiqueta(titulo, Font.BOLD, 15, Estilo.VERDE_OSCURO), BorderLayout.NORTH);
        tarjeta.add(centro, BorderLayout.CENTER);
        return tarjeta;
    }

    /**
     * Crea el formulario de registro.
     *
     * @param titulo texto del encabezado
     * @param textoBoton texto del botón principal
     * @param registrar acción del botón principal
     * @param limpiar acción del botón Limpiar
     * @param campos etiquetas y componentes alternados
     * @return recuadro con el formulario
     */
    protected JPanel formulario(String titulo, String textoBoton, Runnable registrar, Runnable limpiar,
            Object... campos) {
        JPanel rejilla = new JPanel(new GridBagLayout());
        rejilla.setOpaque(false);
        for (int i = 0; i < campos.length; i += 2) {
            agregarCampo(rejilla, i / 2, (String) campos[i], (JComponent) campos[i + 1]);
        }
        JButton btnLimpiar = Estilo.botonSecundario("Limpiar");
        JButton btnRegistrar = Estilo.botonPrincipal(textoBoton);
        btnLimpiar.addActionListener(e -> limpiar.run());
        btnRegistrar.addActionListener(e -> intentar(registrar));
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnLimpiar);
        botones.add(btnRegistrar);
        JPanel tarjeta = tarjeta(titulo, rejilla);
        tarjeta.add(botones, BorderLayout.SOUTH);
        return tarjeta;
    }

    private static void agregarCampo(JPanel rejilla, int posicion, String texto, JComponent campo) {
        int columna = posicion % 2;
        GridBagConstraints c = new GridBagConstraints();
        c.gridx = columna;
        c.weightx = 1;
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridy = posicion / 2 * 2;
        c.insets = new Insets(4, columna * 14, 3, 0);
        JLabel etiqueta = Estilo.etiqueta(texto, Font.BOLD, 12, Estilo.TEXTO);
        etiqueta.setLabelFor(campo);
        rejilla.add(etiqueta, c);
        c.gridy++;
        c.insets = new Insets(0, columna * 14, 5, 0);
        campo.setFont(Estilo.fuente(Font.PLAIN, 13));
        campo.setPreferredSize(new Dimension(220, 32));
        campo.setMinimumSize(new Dimension(160, 32));
        rejilla.add(campo, c);
    }

    /**
     * Crea la sección de listado con su buscador.
     *
     * @param titulo texto del encabezado
     * @param tabla tabla de resultados
     * @param etiqueta texto junto al campo de búsqueda
     * @param campo campo de búsqueda
     * @param textoVacio mensaje cuando no hay coincidencias
     * @return recuadro con buscador y tabla
     */
    protected JPanel listado(String titulo, JTable tabla, String etiqueta, JTextField campo, String textoVacio) {
        JButton btnBuscar = Estilo.botonPrincipal("Buscar");
        JButton btnTodos = Estilo.botonSecundario("Mostrar todos");
        Runnable buscar = () -> {
            actualizarDatos();
            if (tabla.getRowCount() == 0) {
                informar(textoVacio);
            }
        };
        btnBuscar.addActionListener(e -> buscar.run());
        campo.addActionListener(e -> buscar.run());
        btnTodos.addActionListener(e -> {
            campo.setText("");
            actualizarDatos();
        });
        JPanel botones = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        botones.setOpaque(false);
        botones.add(btnBuscar);
        botones.add(btnTodos);
        campo.setFont(Estilo.fuente(Font.PLAIN, 13));
        JPanel barra = new JPanel(new BorderLayout(10, 0));
        barra.setOpaque(false);
        barra.add(Estilo.etiqueta(etiqueta, Font.BOLD, 12, Estilo.TEXTO), BorderLayout.WEST);
        barra.add(campo, BorderLayout.CENTER);
        barra.add(botones, BorderLayout.EAST);
        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(barra, BorderLayout.NORTH);
        centro.add(conBarras(tabla), BorderLayout.CENTER);
        return tarjeta(titulo, centro);
    }

    /**
     * Coloca una tabla dentro de barras de desplazamiento.
     *
     * @param tabla tabla de datos
     * @return componente con barras
     */
    protected static JScrollPane conBarras(JTable tabla) {
        JScrollPane barras = new JScrollPane(tabla);
        barras.setBorder(BorderFactory.createLineBorder(Estilo.LINEA));
        barras.getViewport().setBackground(Color.WHITE);
        barras.setPreferredSize(new Dimension(400, 170));
        return barras;
    }

    // ---------- Datos ----------

    /**
     * Llena una tabla.
     *
     * @param <T> tipo de los elementos
     * @param modelo modelo de la tabla
     * @param elementos datos
     * @param fila conversión de un elemento en columnas
     */
    protected static <T> void llenar(DefaultTableModel modelo, List<T> elementos, Function<T, Object[]> fila) {
        modelo.setRowCount(0);
        for (T elemento : elementos) {
            modelo.addRow(fila.apply(elemento));
        }
    }

    /**
     * Crea una lista desplegable que muestra el texto indicado de cada elemento.
     *
     * @param <T> tipo de los elementos
     * @param tipo clase de los elementos
     * @param texto texto visible de cada elemento
     * @return lista desplegable vacía
     */
    protected static <T> JComboBox<T> lista(Class<T> tipo, Function<T, String> texto) {
        JComboBox<T> combo = new JComboBox<>();
        combo.setBackground(Color.WHITE);
        combo.setRenderer(new DefaultListCellRenderer() {
            private static final long serialVersionUID = 1L;

            @Override
            public Component getListCellRendererComponent(JList<?> lista, Object valor, int indice,
                    boolean seleccionado, boolean foco) {
                super.getListCellRendererComponent(lista, valor, indice, seleccionado, foco);
                setText(tipo.isInstance(valor) ? texto.apply(tipo.cast(valor)) : "Sin registros");
                return this;
            }
        });
        return combo;
    }

    /**
     * Renueva las opciones de una lista desplegable y conserva la elección si aún existe.
     *
     * @param <T> tipo de los elementos
     * @param combo lista desplegable
     * @param elementos opciones nuevas
     */
    protected static <T> void opciones(JComboBox<T> combo, List<T> elementos) {
        Object anterior = combo.getSelectedItem();
        combo.removeAllItems();
        elementos.forEach(combo::addItem);
        if (anterior != null && elementos.contains(anterior)) {
            combo.setSelectedItem(anterior);
        }
    }

    /**
     * Obtiene la opción elegida.
     *
     * @param <T> tipo de los elementos
     * @param combo lista desplegable
     * @param mensaje explicación si no hay opciones
     * @return elemento elegido
     * @throws DatoInvalidoException si no hay elección
     */
    protected static <T> T elegido(JComboBox<T> combo, String mensaje) {
        int indice = combo.getSelectedIndex();
        if (indice < 0) {
            throw new DatoInvalidoException(mensaje);
        }
        return combo.getItemAt(indice);
    }

    /**
     * Lee un número entero.
     *
     * @param campo campo de texto
     * @param nombre nombre del dato para el mensaje
     * @return número leído
     * @throws DatoInvalidoException si no es un entero
     */
    protected static int entero(JTextField campo, String nombre) {
        try {
            return Integer.parseInt(campo.getText().trim());
        } catch (NumberFormatException e) {
            throw new DatoInvalidoException(nombre + ": escriba un número entero.");
        }
    }

    // ---------- Mensajes ----------

    private void intentar(Runnable accion) {
        try {
            accion.run();
        } catch (VeterinariaException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo registrar",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    /**
     * Muestra un mensaje informativo.
     *
     * @param mensaje texto del mensaje
     */
    protected void informar(String mensaje) {
        JOptionPane.showMessageDialog(this, mensaje, "Mister Can", JOptionPane.INFORMATION_MESSAGE);
    }
}
