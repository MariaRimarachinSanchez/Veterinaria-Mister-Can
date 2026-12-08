package com.mycompany.veterinaria;

import java.awt.BorderLayout;
import java.awt.Font;
import java.util.List;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla que muestra el historial médico de una mascota.
 *
 * @serial exclude
 */
public class PanelHistorial extends PanelBase {

    private static final long serialVersionUID = 1L;

    private final JComboBox<Mascota> cmbMascota =
            lista(Mascota.class, m -> m.getIdMascota() + " - " + m.getNombre());
    private final JLabel lblResumen = Estilo.etiqueta(" ", Font.PLAIN, 13, Estilo.TEXTO);
    private final DefaultTableModel modelo = Estilo.modelo("Consulta", "Fecha", "Veterinario", "Motivo",
            "Diagnóstico", "Observaciones", "Tratamiento", "Duración", "Costo (S/)");

    /**
     * Crea la pantalla.
     *
     * @param controlador controlador del sistema
     */
    public PanelHistorial(ControladorVeterinaria controlador) {
        super(controlador);
        JButton btnConsultar = Estilo.botonPrincipal("Consultar historial");
        btnConsultar.addActionListener(e -> consultar());
        cmbMascota.addActionListener(e -> consultar());
        cmbMascota.setFont(Estilo.fuente(Font.PLAIN, 13));
        JPanel seleccion = new JPanel(new BorderLayout(10, 10));
        seleccion.setOpaque(false);
        seleccion.add(cmbMascota, BorderLayout.CENTER);
        seleccion.add(btnConsultar, BorderLayout.EAST);
        seleccion.add(lblResumen, BorderLayout.SOUTH);
        JTable tabla = Estilo.tabla(modelo, 75, 90, 130, 150, 150, 150, 150, 90, 90);
        tabla.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        distribuir(tarjeta("Seleccione una mascota", seleccion),
                tarjeta("Consultas y tratamientos, del más reciente al más antiguo", conBarras(tabla)));
        actualizarDatos();
    }

    private void consultar() {
        Mascota mascota = (Mascota) cmbMascota.getSelectedItem();
        if (mascota == null) {
            modelo.setRowCount(0);
            lblResumen.setText("No hay mascotas registradas.");
            return;
        }
        List<Consulta> historial = controlador.historial(mascota.getIdMascota());
        lblResumen.setText(mascota.getNombre() + " | " + mascota.getEspecie() + ", " + mascota.getRaza()
                + " | Edad: " + mascota.getEdad() + " | Propietario: " + mascota.getPropietario().getNombre()
                + " | Consultas: " + historial.size());
        llenar(modelo, historial, c -> {
            Tratamiento t = c.getTratamiento();
            return new Object[]{c.getIdConsulta(), c.getFecha(), c.getVeterinario().getNombre(), c.getMotivo(),
                c.getDiagnostico(), c.getObservaciones(), t == null ? "Sin tratamiento" : t.getNombre(),
                t == null ? "-" : t.getDuracion(),
                t == null ? "-" : String.format(Locale.US, "%.2f", t.getCosto())};
        });
    }

    @Override
    public final void actualizarDatos() {
        opciones(cmbMascota, controlador.buscarMascotas(""));
        consultar();
    }
}
