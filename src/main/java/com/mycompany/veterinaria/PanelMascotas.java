package com.mycompany.veterinaria;

import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla para registrar, listar y buscar mascotas.
 *
 * @serial exclude
 */
public class PanelMascotas extends PanelBase {

    private static final long serialVersionUID = 1L;

    private final JTextField txtId = new JTextField();
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtEspecie = new JTextField();
    private final JTextField txtRaza = new JTextField();
    private final JTextField txtEdad = new JTextField();
    private final JComboBox<Cliente> cmbPropietario =
            lista(Cliente.class, c -> c.getId() + " - " + c.getNombre());
    private final JTextField txtBuscar = new JTextField();
    private final DefaultTableModel modelo =
            Estilo.modelo("ID", "Nombre", "Especie", "Raza", "Edad", "Propietario");

    /**
     * Crea la pantalla.
     *
     * @param controlador controlador del sistema
     */
    public PanelMascotas(ControladorVeterinaria controlador) {
        super(controlador);
        distribuir(
                formulario("Nueva mascota", "Registrar mascota", this::registrar, this::limpiar,
                        "ID", txtId, "Nombre", txtNombre, "Especie", txtEspecie, "Raza", txtRaza,
                        "Edad en años (0 a 100)", txtEdad, "Propietario", cmbPropietario),
                listado("Mascotas registradas", Estilo.tabla(modelo, 60, 150, 110, 130, 60, 200),
                        "Buscar por nombre", txtBuscar, "No se encontraron mascotas."));
        actualizarDatos();
    }

    private void registrar() {
        Cliente propietario = elegido(cmbPropietario, "Primero registre un cliente.");
        Mascota mascota = new Mascota(entero(txtId, "ID"), txtNombre.getText(), txtEspecie.getText(),
                txtRaza.getText(), entero(txtEdad, "Edad"));
        controlador.registrarMascota(mascota, propietario.getId());
        txtBuscar.setText("");
        limpiar();
        actualizarDatos();
        informar("Mascota registrada correctamente.");
    }

    private void limpiar() {
        txtId.setText("");
        txtNombre.setText("");
        txtEspecie.setText("");
        txtRaza.setText("");
        txtEdad.setText("");
        txtId.requestFocusInWindow();
    }

    @Override
    public final void actualizarDatos() {
        opciones(cmbPropietario, controlador.buscarClientes(""));
        llenar(modelo, controlador.buscarMascotas(txtBuscar.getText()), m -> new Object[]{
            m.getIdMascota(), m.getNombre(), m.getEspecie(), m.getRaza(), m.getEdad(),
            m.getPropietario().getNombre()});
    }
}
