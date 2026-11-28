package co.edu.uptc.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import co.edu.uptc.modelo.Venta;

/** Vista administrativa de compras; no contiene reglas de persistencia. */
public class PanelGestionCompras extends JPanel {
    private static final long serialVersionUID = 1L;
    public static final String CMD_ELIMINAR = "ADMIN_ELIMINAR_COMPRA";
    public static final String CMD_ELIMINAR_CLIENTE = "CLIENTE_ELIMINAR_COMPRA";
    public static final String CMD_ACTUALIZAR = "ADMIN_ACTUALIZAR_COMPRAS";
    public static final String CMD_ACTUALIZAR_CLIENTE = "CLIENTE_ACTUALIZAR_COMPRAS";
    private final DefaultTableModel modelo;
    private final JTable tabla;

    public PanelGestionCompras(ActionListener eventos) {
        this(eventos, false);
    }

    /**
     * Crea la tabla para administrador o para cliente y asigna el comando de
     * eliminación correspondiente al propietario de la vista.
     */
    public PanelGestionCompras(ActionListener eventos, boolean vistaCliente) {
        setLayout(new BorderLayout(10, 10));
        modelo = new DefaultTableModel(new Object[]{"ID", "Cliente", "Fecha", "Total", "Estado"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JLabel("Gestión de compras y facturas"), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton actualizar = new JButton("Actualizar");
        actualizar.setActionCommand(vistaCliente ? CMD_ACTUALIZAR_CLIENTE : CMD_ACTUALIZAR);
        actualizar.addActionListener(eventos);
        JButton eliminar = new JButton("Eliminar compra");
        eliminar.setActionCommand(vistaCliente ? CMD_ELIMINAR_CLIENTE : CMD_ELIMINAR);
        eliminar.addActionListener(eventos);
        acciones.add(actualizar); acciones.add(eliminar); add(acciones, BorderLayout.SOUTH);
    }

    public void mostrarCompras(List<Venta> compras) {
        modelo.setRowCount(0);
        if (compras == null) return;
        for (Venta v : compras) modelo.addRow(new Object[]{v.getIdVenta(), v.getNombreCliente(),
                v.getFecha(), String.format("%.2f", v.getTotal()), v.getEstado()});
    }
    public int getIdSeleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? 0 : ((Number) modelo.getValueAt(fila, 0)).intValue();
    }
}
