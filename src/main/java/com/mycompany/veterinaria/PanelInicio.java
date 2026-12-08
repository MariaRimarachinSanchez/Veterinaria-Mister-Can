package com.mycompany.veterinaria;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;

/**
 * Pantalla inicial con accesos a los módulos y la cantidad de registros de cada uno.
 *
 * @serial exclude
 */
public class PanelInicio extends PanelBase {

    private static final long serialVersionUID = 1L;

    private final transient Map<String, JLabel> cantidades = new LinkedHashMap<>();
    private final transient Consumer<String> navegar;

    /**
     * Crea la pantalla.
     *
     * @param controlador controlador del sistema
     * @param navegar acción que abre un módulo según su nombre
     */
    public PanelInicio(ControladorVeterinaria controlador, Consumer<String> navegar) {
        super(controlador);
        this.navegar = navegar;
        JPanel accesos = new JPanel(new GridLayout(0, 3, 12, 12));
        accesos.setOpaque(false);
        accesos.add(acceso("CLIENTES", "Clientes", "Registra y consulta propietarios."));
        accesos.add(acceso("MASCOTAS", "Mascotas", "Registra y consulta pacientes."));
        accesos.add(acceso("VETERINARIOS", "Veterinarios", "Registra y consulta profesionales."));
        accesos.add(acceso("CONSULTAS", "Consultas", "Registra las atenciones."));
        accesos.add(acceso("TRATAMIENTOS", "Tratamientos", "Registra indicaciones y costos."));
        accesos.add(acceso("HISTORIAL", "Historial médico", "Revisa los antecedentes."));
        accesos.add(acceso("REPORTES", "Reportes", "Revisa los totales registrados."));
        JPanel centro = new JPanel(new BorderLayout(0, 10));
        centro.setOpaque(false);
        centro.add(accesos, BorderLayout.NORTH);
        centro.add(Estilo.etiqueta("Carpeta de datos: " + ArchivoUtil.carpetaDatos(),
                Font.PLAIN, 11, Estilo.SECUNDARIO), BorderLayout.SOUTH);
        distribuir(bienvenida(), centro);
        actualizarDatos();
    }

    private static JPanel bienvenida() {
        JPanel banner = new JPanel(new GridLayout(2, 1, 0, 4));
        banner.setBackground(Estilo.VERDE_OSCURO);
        banner.setBorder(new EmptyBorder(16, 20, 16, 20));
        banner.add(Estilo.etiqueta("Todo el cuidado veterinario, en un solo lugar", Font.BOLD, 20, Color.WHITE));
        banner.add(Estilo.etiqueta("Registra propietarios, mascotas y atenciones; consulta su historial.",
                Font.PLAIN, 13, new Color(214, 230, 221)));
        return banner;
    }

    private JPanel acceso(String seccion, String titulo, String descripcion) {
        JPanel tarjeta = new JPanel();
        tarjeta.setLayout(new BoxLayout(tarjeta, BoxLayout.Y_AXIS));
        tarjeta.setBackground(Color.WHITE);
        tarjeta.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.LINEA), new EmptyBorder(12, 14, 12, 14)));
        JLabel cantidad = Estilo.etiqueta(" ", Font.BOLD, 12, Estilo.VERDE);
        cantidades.put(seccion, cantidad);
        JButton abrir = Estilo.botonSecundario("Abrir");
        abrir.addActionListener(e -> navegar.accept(seccion));
        Component[] partes = {Estilo.etiqueta(titulo, Font.BOLD, 15, Estilo.TEXTO),
            Estilo.etiqueta(descripcion, Font.PLAIN, 12, Estilo.SECUNDARIO), cantidad, abrir};
        for (Component parte : partes) {
            ((javax.swing.JComponent) parte).setAlignmentX(LEFT_ALIGNMENT);
            tarjeta.add(parte);
            tarjeta.add(Box.createVerticalStrut(5));
        }
        return tarjeta;
    }

    private void cantidad(String seccion, int numero) {
        cantidades.get(seccion).setText(numero + (numero == 1 ? " registro" : " registros"));
    }

    @Override
    public final void actualizarDatos() {
        cantidad("CLIENTES", controlador.buscarClientes("").size());
        cantidad("MASCOTAS", controlador.buscarMascotas("").size());
        cantidad("VETERINARIOS", controlador.buscarVeterinarios("").size());
        cantidad("CONSULTAS", controlador.buscarConsultas("").size());
        cantidad("TRATAMIENTOS", controlador.buscarTratamientos("").size());
    }
}
