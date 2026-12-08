package com.mycompany.veterinaria;

import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla para registrar, listar y buscar clientes.
 *
 * @serial exclude
 */
public class PanelClientes extends PanelBase {

    private static final long serialVersionUID = 1L;

    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtTelefono = new JTextField();
    private final JTextField txtDireccion = new JTextField();
    private final JTextField txtBuscar = new JTextField();
    private final DefaultTableModel modelo = Estilo.modelo("ID", "Nombre", "Teléfono", "Dirección");

    /**
     * Crea la pantalla.
     *
     * @param controlador controlador del sistema
     */
    public PanelClientes(ControladorVeterinaria controlador) {
        super(controlador);
        distribuir(
                formulario("Nuevo cliente", "Registrar cliente", this::registrar, this::limpiar,
                        "ID", txtId, "Nombre completo", txtNombre,
                        "Teléfono (7 a 9 dígitos)", txtTelefono, "Dirección", txtDireccion),
                listado("Clientes registrados", Estilo.tabla(modelo, 60, 220, 120, 260),
                        "Buscar por nombre", txtBuscar, "No se encontraron clientes."));
        actualizarDatos();
    }

    private void registrar() {
        controlador.registrarCliente(new Cliente(entero(txtId, "ID"), txtNombre.getText(),
                txtTelefono.getText(), txtDireccion.getText()));
        txtBuscar.setText("");
        limpiar();
        actualizarDatos();
        informar("Cliente registrado correctamente.");
    }

    private void limpiar() {
        txtId.setText("");
        txtNombre.setText("");
        txtTelefono.setText("");
        txtDireccion.setText("");
        txtId.requestFocusInWindow();
    }

    @Override
    public final void actualizarDatos() {
        llenar(modelo, controlador.buscarClientes(txtBuscar.getText()), c -> new Object[]{
            c.getId(), c.getNombre(), c.getTelefono(), c.getDireccion()});
    }
}
