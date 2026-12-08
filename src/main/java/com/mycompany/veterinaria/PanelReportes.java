package com.mycompany.veterinaria;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.util.Locale;
import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla con los indicadores y el detalle de las consultas.
 *
 * @serial exclude
 */
public class PanelReportes extends PanelBase {

    private static final long serialVersionUID = 1L;

    private final JLabel lblTotal = indicador();
    private final JLabel lblConTratamiento = indicador();
    private final JLabel lblSinTratamiento = indicador();
    private final JLabel lblCosto = indicador();
    private final DefaultTableModel modelo = Estilo.modelo("ID", "Fecha", "Mascota", "Veterinario",
            "Motivo", "Diagnóstico", "Tratamiento", "Costo (S/)");

    /**
     * Crea la pantalla.
     *
     * @param controlador controlador del sistema
     */
    public PanelReportes(ControladorVeterinaria controlador) {
        super(controlador);
        JPanel indicadores = new JPanel(new GridLayout(1, 4, 12, 0));
        indicadores.setOpaque(false);
        indicadores.add(recuadro("Total de consultas", lblTotal));
        indicadores.add(recuadro("Con tratamiento", lblConTratamiento));
        indicadores.add(recuadro("Sin tratamiento", lblSinTratamiento));
        indicadores.add(recuadro("Costo registrado", lblCosto));
        distribuir(indicadores, tarjeta("Detalle de consultas",
                conBarras(Estilo.tabla(modelo, 50, 90, 110, 130, 150, 150, 150, 90))));
        actualizarDatos();
    }

    private static JLabel indicador() {
        return Estilo.etiqueta("0", Font.BOLD, 22, Estilo.VERDE);
    }

    private static JPanel recuadro(String titulo, JLabel valor) {
        JPanel recuadro = new JPanel(new GridLayout(2, 1, 0, 4));
        recuadro.setBackground(Color.WHITE);
        recuadro.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Estilo.LINEA), new EmptyBorder(12, 14, 12, 14)));
        recuadro.add(Estilo.etiqueta(titulo, Font.PLAIN, 12, Estilo.SECUNDARIO));
        recuadro.add(valor);
        return recuadro;
    }

    @Override
    public final void actualizarDatos() {
        ReporteConsultas reporte = controlador.reporte();
        lblTotal.setText(String.valueOf(reporte.getTotal()));
        lblConTratamiento.setText(String.valueOf(reporte.getConTratamiento()));
        lblSinTratamiento.setText(String.valueOf(reporte.getSinTratamiento()));
        lblCosto.setText(String.format(Locale.US, "S/ %.2f", reporte.getCostoTotal()));
        llenar(modelo, reporte.getConsultas(), c -> {
            Tratamiento t = c.getTratamiento();
            return new Object[]{c.getIdConsulta(), c.getFecha(), c.getMascota().getNombre(),
                c.getVeterinario().getNombre(), c.getMotivo(), c.getDiagnostico(),
                t == null ? "Sin tratamiento" : t.getNombre(),
                t == null ? "-" : String.format(Locale.US, "%.2f", t.getCosto())};
        });
    }
}
