package com.mycompany.veterinaria;

import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla para registrar, listar y buscar veterinarios.
 *
 * @serial exclude
 */
public class PanelVeterinarios extends PanelBase {

    private static final long serialVersionUID = 1L;

    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtEspecialidad = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtBuscar = new JTextField();
    private final DefaultTableModel modelo =
            Estilo.modelo("ID", "Código", "Nombre", "Especialidad", "Teléfono");

    /**
     * Crea la pantalla.
     *
     * @param controlador controlador del sistema
     */
    public PanelVeterinarios(ControladorVeterinaria controlador) {
        super(controlador);
        distribuir(
                formulario("Nuevo veterinario", "Registrar veterinario", this::registrar, this::limpiar,
                        "ID", txtId, "Nombre completo", txtNombre,
                        "Especialidad", txtEspecialidad, "Teléfono (7 a 9 dígitos)", txtTelefono),
                listado("Veterinarios registrados", Estilo.tabla(modelo, 60, 90, 200, 190, 120),
                        "Buscar por nombre", txtBuscar, "No se encontraron veterinarios."));
        actualizarDatos();
    }

    private void registrar() {
        controlador.registrarVeterinario(new Veterinario(entero(txtId, "ID"), txtNombre.getText(),
                txtEspecialidad.getText(), txtTelefono.getText()));
        txtBuscar.setText("");
        limpiar();
        actualizarDatos();
        informar("Veterinario registrado correctamente.");
    }

    private void limpiar() {
        txtId.setText("");
        txtNombre.setText("");
        txtEspecialidad.setText("");
        txtTelefono.setText("");
        txtId.requestFocusInWindow();
    }

    @Override
    public final void actualizarDatos() {
        llenar(modelo, controlador.buscarVeterinarios(txtBuscar.getText()), v -> new Object[]{
            v.getId(), v.getCodigoEmpleado(), v.getNombre(), v.getEspecialidad(), v.getTelefono()});
    }
}
