package com.letsread.gui;

import com.letsread.model.Cliente;
import com.letsread.service.ClienteService;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

/** Ventana del administrador para consultar, actualizar y eliminar clientes. */
public class VentanaAdminClientes extends JFrame {
    private static final long serialVersionUID = 1L;

    private final ClienteService clienteService;

    private JTable tablaClientes;
    private DefaultTableModel modeloTabla;

    private JTextField txtCorreo, txtNombre, txtDireccion, txtTelefono, txtClave;
    private JComboBox<String> comboTipo;

    private String correoSeleccionado = null;

    public VentanaAdminClientes(ClienteService clienteService) {
        this.clienteService = clienteService;

        setTitle("Administración de Clientes - Let's Read");
        setSize(900, 520);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // 1. PANEL SUPERIOR: formulario de edición
        JPanel panelFormulario = new JPanel(new GridLayout(3, 4, 8, 8));
        panelFormulario.setBorder(BorderFactory.createTitledBorder(
                "Datos del Cliente (seleccione una fila para editar o eliminar)"));

        txtCorreo = new JTextField();
        txtCorreo.setEditable(false); // el correo identifica al cliente y no se modifica
        txtNombre = new JTextField();
        txtDireccion = new JTextField();
        txtTelefono = new JTextField();
        txtClave = new JTextField();
        comboTipo = new JComboBox<>(new String[]{"Regular", "Premium"});

        panelFormulario.add(new JLabel("Correo (no editable):")); panelFormulario.add(txtCorreo);
        panelFormulario.add(new JLabel("Tipo:")); panelFormulario.add(comboTipo);
        panelFormulario.add(new JLabel("Nombre completo:")); panelFormulario.add(txtNombre);
        panelFormulario.add(new JLabel("Dirección:")); panelFormulario.add(txtDireccion);
        panelFormulario.add(new JLabel("Teléfono:")); panelFormulario.add(txtTelefono);
        panelFormulario.add(new JLabel("Clave:")); panelFormulario.add(txtClave);

        add(panelFormulario, BorderLayout.NORTH);

        // 2. PANEL CENTRAL: listado de clientes
        String[] columnas = {"Correo", "Tipo", "Nombre", "Dirección", "Teléfono"};
        modeloTabla = new DefaultTableModel(columnas, 0) {
            private static final long serialVersionUID = 1L;

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tablaClientes = new JTable(modeloTabla);
        tablaClientes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tablaClientes.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && tablaClientes.getSelectedRow() != -1) {
                cargarClienteEnFormulario(tablaClientes.getSelectedRow());
            }
        });

        add(new JScrollPane(tablaClientes), BorderLayout.CENTER);

        // 3. PANEL INFERIOR: botones
        JPanel panelBotones = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        JButton btnActualizar = new JButton("Actualizar Seleccionado");
        JButton btnEliminar = new JButton("Eliminar Seleccionado");
        JButton btnLimpiar = new JButton("Limpiar Campos");
        JButton btnCerrar = new JButton("Cerrar");

        btnActualizar.addActionListener(e -> actualizarClienteSeleccionado());
        btnEliminar.addActionListener(e -> eliminarClienteSeleccionado());
        btnLimpiar.addActionListener(e -> limpiarCampos());
        btnCerrar.addActionListener(e -> dispose());

        panelBotones.add(btnActualizar);
        panelBotones.add(btnEliminar);
        panelBotones.add(btnLimpiar);
        panelBotones.add(btnCerrar);

        add(panelBotones, BorderLayout.SOUTH);

        listarClientes();
    }

    private void listarClientes() {
        modeloTabla.setRowCount(0);
        for (Cliente c : clienteService.listar()) {
            modeloTabla.addRow(new Object[]{
                c.getCorreo(),
                c.getTipo(),
                c.getNombreCompleto(),
                c.getDireccion(),
                c.getTelefono()
            });
        }
    }

    private void cargarClienteEnFormulario(int fila) {
        String correo = (String) modeloTabla.getValueAt(fila, 0);
        clienteService.buscar(correo).ifPresent(c -> {
            correoSeleccionado = c.getCorreo();
            txtCorreo.setText(c.getCorreo());
            comboTipo.setSelectedItem(c.getTipo());
            txtNombre.setText(c.getNombreCompleto());
            txtDireccion.setText(c.getDireccion());
            txtTelefono.setText(c.getTelefono());
            txtClave.setText(c.getClave());
        });
    }

    // ---------- U: Actualizar ----------
    private void actualizarClienteSeleccionado() {
        if (correoSeleccionado == null) {
            JOptionPane.showMessageDialog(this, "Seleccione primero un cliente de la tabla para actualizarlo.");
            return;
        }
        try {
            clienteService.actualizar(
                    correoSeleccionado,
                    (String) comboTipo.getSelectedItem(),
                    txtNombre.getText(),
                    txtDireccion.getText(),
                    txtTelefono.getText(),
                    txtClave.getText());
            listarClientes();
            limpiarCampos();
            JOptionPane.showMessageDialog(this, "Información del cliente actualizada correctamente.");
        } catch (IllegalArgumentException | IllegalStateException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al actualizar", JOptionPane.ERROR_MESSAGE);
        }
    }

    // ---------- D: Eliminar ----------
    private void eliminarClienteSeleccionado() {
        int fila = tablaClientes.getSelectedRow();
        if (fila == -1) {
            JOptionPane.showMessageDialog(this, "Seleccione un cliente de la tabla para eliminar.");
            return;
        }

        String correo = (String) modeloTabla.getValueAt(fila, 0);
        String nombre = (String) modeloTabla.getValueAt(fila, 2);

        int confirm = JOptionPane.showConfirmDialog(this,
                "¿Está seguro de eliminar al cliente \"" + nombre + "\" (" + correo + ")?",
                "Confirmar eliminación", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                clienteService.eliminar(correo);
                listarClientes();
                limpiarCampos();
                JOptionPane.showMessageDialog(this, "Cliente eliminado correctamente.");
            } catch (IllegalArgumentException | IllegalStateException ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error al eliminar", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void limpiarCampos() {
        correoSeleccionado = null;
        tablaClientes.clearSelection();
        txtCorreo.setText("");
        txtNombre.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");
        txtClave.setText("");
        comboTipo.setSelectedIndex(0);
    }
}