package com.mycompany.veterinaria;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.Rectangle;
import java.net.URL;
import java.util.LinkedHashMap;
import java.util.Map;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

/**
 * Ventana principal: crea el controlador, carga los datos y permite navegar entre pantallas.
 *
 * @serial exclude
 */
public class VentanaPrincipal extends JFrame {

    private static final long serialVersionUID = 1L;

    private final transient ControladorVeterinaria controlador =
            new ControladorVeterinaria(new GestionVeterinaria());
    private final CardLayout tarjetas = new CardLayout();
    private final JPanel contenido = new JPanel(tarjetas);
    private final transient Map<String, PanelBase> paneles = new LinkedHashMap<>();
    private final transient Map<String, JButton> botones = new LinkedHashMap<>();
    private final transient Map<String, String> titulos = new LinkedHashMap<>();
    private final JLabel lblTitulo = Estilo.etiqueta("", Font.BOLD, 20, Estilo.TEXTO);

    /** Crea la ventana y carga los archivos de datos. */
    public VentanaPrincipal() {
        super("Mister Can | Sistema de gestión veterinaria");
        controlador.iniciar();
        JPanel opciones = new JPanel();
        opciones.setLayout(new BoxLayout(opciones, BoxLayout.Y_AXIS));
        opciones.setBackground(Estilo.VERDE_OSCURO);
        opciones.setBorder(new EmptyBorder(4, 10, 4, 10));
        agregarPantalla(opciones, "INICIO", "Inicio", new PanelInicio(controlador, this::navegarA));
        agregarPantalla(opciones, "CLIENTES", "Clientes", new PanelClientes(controlador));
        agregarPantalla(opciones, "MASCOTAS", "Mascotas", new PanelMascotas(controlador));
        agregarPantalla(opciones, "VETERINARIOS", "Veterinarios", new PanelVeterinarios(controlador));
        agregarPantalla(opciones, "CONSULTAS", "Consultas", new PanelConsultas(controlador));
        agregarPantalla(opciones, "TRATAMIENTOS", "Tratamientos", new PanelTratamientos(controlador));
        agregarPantalla(opciones, "HISTORIAL", "Historial médico", new PanelHistorial(controlador));
        agregarPantalla(opciones, "REPORTES", "Reportes", new PanelReportes(controlador));

        JPanel principal = new JPanel(new BorderLayout());
        principal.add(encabezado(), BorderLayout.NORTH);
        principal.add(contenido, BorderLayout.CENTER);
        add(menu(opciones), BorderLayout.WEST);
        add(principal, BorderLayout.CENTER);

        Rectangle area = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        setMinimumSize(new Dimension(Math.min(860, area.width), Math.min(560, area.height)));
        setSize(Math.min(1200, area.width), Math.min(760, area.height));
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        navegarA("INICIO");
    }

    private void agregarPantalla(JPanel opciones, String seccion, String titulo, PanelBase panel) {
        paneles.put(seccion, panel);
        titulos.put(seccion, titulo);
        contenido.add(panel, seccion);
        JButton boton = Estilo.boton(titulo, Estilo.VERDE_OSCURO, Color.WHITE);
        boton.setHorizontalAlignment(SwingConstants.LEFT);
        boton.setAlignmentX(Component.LEFT_ALIGNMENT);
        boton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        boton.addActionListener(e -> navegarA(seccion));
        botones.put(seccion, boton);
        opciones.add(boton);
        opciones.add(Box.createVerticalStrut(4));
    }

    private JPanel menu(JPanel opciones) {
        JPanel textos = new JPanel();
        textos.setLayout(new BoxLayout(textos, BoxLayout.Y_AXIS));
        textos.setOpaque(false);
        textos.add(Estilo.etiqueta("MISTER CAN", Font.BOLD, 16, Color.WHITE));
        textos.add(Estilo.etiqueta("Sistema veterinario", Font.PLAIN, 11, new Color(204, 222, 212)));
        JPanel identidad = new JPanel(new BorderLayout(10, 0));
        identidad.setOpaque(false);
        identidad.setBorder(new EmptyBorder(14, 12, 12, 12));
        identidad.add(logo(), BorderLayout.WEST);
        identidad.add(textos, BorderLayout.CENTER);

        JButton salir = Estilo.boton("Salir del sistema", Estilo.ROJO, Color.WHITE);
        salir.addActionListener(e -> confirmarSalida());
        JPanel pie = new JPanel(new BorderLayout());
        pie.setOpaque(false);
        pie.setBorder(new EmptyBorder(10, 12, 14, 12));
        pie.add(salir, BorderLayout.CENTER);

        JScrollPane desplazable = new JScrollPane(opciones);
        desplazable.setBorder(null);
        desplazable.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        desplazable.getVerticalScrollBar().setUnitIncrement(16);
        JPanel menu = new JPanel(new BorderLayout());
        menu.setBackground(Estilo.VERDE_OSCURO);
        menu.setPreferredSize(new Dimension(205, 0));
        menu.add(identidad, BorderLayout.NORTH);
        menu.add(desplazable, BorderLayout.CENTER);
        menu.add(pie, BorderLayout.SOUTH);
        return menu;
    }

    private JLabel logo() {
        JLabel logo = new JLabel("MC", SwingConstants.CENTER);
        logo.setOpaque(true);
        logo.setBackground(Color.WHITE);
        logo.setPreferredSize(new Dimension(54, 46));
        URL recurso = getClass().getResource("/imagenes/Logo.png");
        if (recurso != null) {
            logo.setText(null);
            logo.setIcon(new ImageIcon(new ImageIcon(recurso).getImage()
                    .getScaledInstance(54, 36, Image.SCALE_SMOOTH)));
        }
        return logo;
    }

    private JPanel encabezado() {
        JPanel encabezado = new JPanel(new BorderLayout());
        encabezado.setBackground(Color.WHITE);
        encabezado.setBorder(new EmptyBorder(14, 20, 14, 20));
        encabezado.add(lblTitulo, BorderLayout.WEST);
        if (controlador.isSoloConsulta()) {
            encabezado.add(Estilo.etiqueta("MODO DE SOLO CONSULTA", Font.BOLD, 12, Estilo.ROJO),
                    BorderLayout.EAST);
        }
        return encabezado;
    }

    /**
     * Abre una pantalla y actualiza sus datos.
     *
     * @param seccion nombre interno de la pantalla
     */
    private void navegarA(String seccion) {
        paneles.get(seccion).actualizarDatos();
        tarjetas.show(contenido, seccion);
        lblTitulo.setText(titulos.get(seccion));
        botones.forEach((clave, boton) ->
                boton.setBackground(clave.equals(seccion) ? Estilo.VERDE : Estilo.VERDE_OSCURO));
    }

    private void confirmarSalida() {
        int respuesta = JOptionPane.showConfirmDialog(this, "¿Desea salir del sistema?", "Confirmar salida",
                JOptionPane.YES_NO_OPTION);
        if (respuesta == JOptionPane.YES_OPTION) {
            System.exit(0);
        }
    }

    /** Informa las líneas de datos que no pudieron cargarse, si las hay. */
    public void mostrarIncidencias() {
        if (!controlador.isSoloConsulta()) {
            return;
        }
        JTextArea detalle = new JTextArea("Se encontraron problemas en los archivos de datos.\n"
                + "Para proteger la información, solo se permite consultar.\n"
                + "Corrija los archivos en " + ArchivoUtil.carpetaDatos() + " y reinicie.\n\n"
                + String.join("\n", controlador.getIncidencias()), 12, 60);
        detalle.setEditable(false);
        detalle.setLineWrap(true);
        detalle.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(detalle), "Incidencias al recuperar los datos",
                JOptionPane.WARNING_MESSAGE);
    }

    /** Activa FlatLaf si está disponible; en caso contrario usa la apariencia estándar. */
    public static void configurarApariencia() {
        try {
            Class.forName("com.formdev.flatlaf.FlatLightLaf").getMethod("setup").invoke(null);
        } catch (ReflectiveOperationException | LinkageError e) {
            System.out.println("FlatLaf no está disponible: se usa Swing estándar.");
        }
        UIManager.put("OptionPane.yesButtonText", "Sí");
        UIManager.put("OptionPane.noButtonText", "No");
        UIManager.put("OptionPane.okButtonText", "Aceptar");
    }

    /**
     * Inicia la aplicación gráfica.
     *
     * @param args no se utilizan
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            configurarApariencia();
            try {
                BloqueoDatos bloqueo = BloqueoDatos.adquirir();
                Runtime.getRuntime().addShutdownHook(new Thread(bloqueo::close));
            } catch (PersistenciaException e) {
                JOptionPane.showMessageDialog(null, e.getMessage(), "Mister Can", JOptionPane.ERROR_MESSAGE);
                return;
            }
            VentanaPrincipal ventana = new VentanaPrincipal();
            ventana.setVisible(true);
            ventana.mostrarIncidencias();
        });
    }
}
