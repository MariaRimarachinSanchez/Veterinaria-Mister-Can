package com.mycompany.veterinaria;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.swing.JComboBox;
import javax.swing.JTextField;
import javax.swing.table.DefaultTableModel;

/**
 * Pantalla para registrar, listar y buscar tratamientos de las consultas.
 *
 * @serial exclude
 */
public class PanelTratamientos extends PanelBase {

    private static final long serialVersionUID = 1L;

    private final JTextField txtId = new JTextField();
    private final JComboBox<Consulta> cmbConsulta = lista(Consulta.class,
            c -> c.getIdConsulta() + " - " + c.getMascota().getNombre() + " (" + c.getFecha() + ")");
    private final JTextField txtNombre = new JTextField();
    private final JTextField txtDescripcion = new JTextField();
    private final JTextField txtDuracion = new JTextField();
    private final JTextField txtCosto = new JTextField();
    private final JTextField txtBuscar = new JTextField();
    private final DefaultTableModel modelo = Estilo.modelo(
            "ID", "Nombre", "Descripción", "Duración", "Costo (S/)", "Consulta", "Mascota");

    /**
     * Crea la pantalla.
     *
     * @param controlador controlador del sistema
     */
    public PanelTratamientos(ControladorVeterinaria controlador) {
        super(controlador);
        distribuir(
                formulario("Nuevo tratamiento", "Registrar tratamiento", this::registrar, this::limpiar,
                        "ID", txtId, "Consulta sin tratamiento", cmbConsulta,
                        "Nombre", txtNombre, "Descripción", txtDescripcion,
                        "Duración", txtDuracion, "Costo en soles (ej. 45.50)", txtCosto),
                listado("Tratamientos registrados", Estilo.tabla(modelo, 50, 150, 200, 90, 90, 80, 110),
                        "Buscar por nombre", txtBuscar, "No se encontraron tratamientos."));
        actualizarDatos();
    }

    private void registrar() {
        Consulta consulta = elegido(cmbConsulta, "No hay consultas pendientes de tratamiento.");
        String costo = txtCosto.getText().trim();
        if (!costo.matches("[0-9]+(\\.[0-9]{1,2})?")) {
            throw new DatoInvalidoException("Costo: use números con punto y hasta dos decimales.");
        }
        Tratamiento tratamiento = new Tratamiento(entero(txtId, "ID"), txtNombre.getText(),
                txtDescripcion.getText(), txtDuracion.getText(), Double.parseDouble(costo));
        controlador.registrarTratamiento(consulta.getIdConsulta(), tratamiento);
        txtBuscar.setText("");
        limpiar();
        actualizarDatos();
        informar("Tratamiento registrado correctamente.");
    }

    private void limpiar() {
        txtId.setText("");
        txtNombre.setText("");
        txtDescripcion.setText("");
        txtDuracion.setText("");
        txtCosto.setText("");
        txtId.requestFocusInWindow();
    }

    @Override
    public final void actualizarDatos() {
        List<Consulta> pendientes = new ArrayList<>();
        Map<Integer, Consulta> consultaPorTratamiento = new HashMap<>();
        for (Consulta consulta : controlador.buscarConsultas("")) {
            if (consulta.getTratamiento() == null) {
                pendientes.add(consulta);
            } else {
                consultaPorTratamiento.put(consulta.getTratamiento().getIdTratamiento(), consulta);
            }
        }
        opciones(cmbConsulta, pendientes);
        llenar(modelo, controlador.buscarTratamientos(txtBuscar.getText()), t -> {
            Consulta consulta = consultaPorTratamiento.get(t.getIdTratamiento());
            return new Object[]{t.getIdTratamiento(), t.getNombre(), t.getDescripcion(), t.getDuracion(),
                String.format(Locale.US, "%.2f", t.getCosto()), consulta.getIdConsulta(),
                consulta.getMascota().getNombre()};
        });
    }
}
