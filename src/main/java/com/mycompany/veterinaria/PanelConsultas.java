package com.mycompany.veterinaria;

import java.time.LocalDate;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla para registrar, listar y buscar consultas.
 *
 * @serial exclude
 */
public class PanelConsultas extends PanelBase {

    private static final long serialVersionUID = 1L;

    private final JTextField txtId = new JTextField();
    private final JTextField txtFecha = new JTextField();
    private final JComboBox<Mascota> cmbMascota =
            lista(Mascota.class, m -> m.getIdMascota() + " - " + m.getNombre());
    private final JComboBox<Veterinario> cmbVeterinario =
            lista(Veterinario.class, v -> v.getId() + " - " + v.getNombre());
    private final JTextField txtMotivo = new JTextField();
    private final JTextField txtDiagnostico = new JTextField();
    private final JTextField txtObservaciones = new JTextField();
    private final JTextField txtBuscar = new JTextField();
    private final DefaultTableModel modelo = Estilo.modelo(
            "ID", "Fecha", "Mascota", "Veterinario", "Motivo", "Diagnóstico", "Observaciones");

    /**
     * Crea la pantalla.
     *
     * @param controlador controlador del sistema
     */
    public PanelConsultas(ControladorVeterinaria controlador) {
        super(controlador);
        distribuir(
                formulario("Nueva consulta", "Registrar consulta", this::registrar, this::limpiar,
                        "ID", txtId, "Fecha (dd/MM/aaaa)", txtFecha,
                        "Mascota", cmbMascota, "Veterinario", cmbVeterinario,
                        "Motivo", txtMotivo, "Diagnóstico", txtDiagnostico,
                        "Observaciones (opcional)", txtObservaciones),
                listado("Consultas registradas", Estilo.tabla(modelo, 50, 90, 110, 130, 150, 150, 150),
                        "Buscar por mascota o veterinario", txtBuscar, "No se encontraron consultas."));
        limpiar();
        actualizarDatos();
    }

    private void registrar() {
        Mascota mascota = elegido(cmbMascota, "Primero registre una mascota.");
        Veterinario veterinario = elegido(cmbVeterinario, "Primero registre un veterinario.");
        Consulta consulta = new Consulta(entero(txtId, "ID"), txtFecha.getText(), txtMotivo.getText(),
                txtDiagnostico.getText(), txtObservaciones.getText());
        controlador.registrarConsulta(consulta, mascota.getIdMascota(), veterinario.getId());
        txtBuscar.setText("");
        limpiar();
        actualizarDatos();
        informar("Consulta registrada correctamente.");
    }

    private void limpiar() {
        txtId.setText("");
        txtFecha.setText(LocalDate.now().format(Validador.FORMATO_FECHA));
        txtMotivo.setText("");
        txtDiagnostico.setText("");
        txtObservaciones.setText("");
        txtId.requestFocusInWindow();
    }

    @Override
    public final void actualizarDatos() {
        opciones(cmbMascota, controlador.buscarMascotas(""));
        opciones(cmbVeterinario, controlador.buscarVeterinarios(""));
        llenar(modelo, controlador.buscarConsultas(txtBuscar.getText()), c -> new Object[]{
            c.getIdConsulta(), c.getFecha(), c.getMascota().getNombre(), c.getVeterinario().getNombre(),
            c.getMotivo(), c.getDiagnostico(), c.getObservaciones()});
    }
}
