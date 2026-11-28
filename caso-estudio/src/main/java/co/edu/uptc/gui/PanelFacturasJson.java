package co.edu.uptc.gui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionListener;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import co.edu.uptc.modelo.dto.CompraDtos.FacturaDto;

/**
 * Vista de facturas persistidas en el archivo facturas.json.
 * Esta vista no consulta PostgreSQL y solo presenta los recibos locales.
 */
public class PanelFacturasJson extends JPanel {
    private static final long serialVersionUID = 1L;
    public static final String CMD_ELIMINAR_FACTURA = "ELIMINAR_FACTURA_JSON";
    public static final String CMD_ACTUALIZAR_FACTURAS = "ACTUALIZAR_FACTURAS_JSON";
    private final DefaultTableModel modelo;
    private final JTable tabla;

    public PanelFacturasJson(ActionListener eventos) {
        setLayout(new BorderLayout(10, 10));
        modelo = new DefaultTableModel(new Object[]{"ID factura", "Fecha", "Cliente", "Correo", "Total"}, 0) {
            @Override public boolean isCellEditable(int row, int column) { return false; }
        };
        tabla = new JTable(modelo);
        tabla.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JLabel("Facturas guardadas"), BorderLayout.NORTH);
        add(new JScrollPane(tabla), BorderLayout.CENTER);
        JPanel acciones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton actualizar = new JButton("Actualizar");
        actualizar.setActionCommand(CMD_ACTUALIZAR_FACTURAS);
        actualizar.addActionListener(eventos);
        JButton eliminar = new JButton("Eliminar factura");
        eliminar.setActionCommand(CMD_ELIMINAR_FACTURA);
        eliminar.addActionListener(eventos);
        acciones.add(actualizar);
        acciones.add(eliminar);
        add(acciones, BorderLayout.SOUTH);
    }

    public void mostrarFacturas(List<FacturaDto> facturas) {
        modelo.setRowCount(0);
        if (facturas == null) return;
        for (FacturaDto factura : facturas) {
            modelo.addRow(new Object[]{factura.idVenta(), factura.fecha(), factura.clienteNombre(),
                    factura.clienteCorreo(), String.format("%.2f", factura.total())});
        }
    }

    public int getIdSeleccionado() {
        int fila = tabla.getSelectedRow();
        return fila < 0 ? 0 : ((Number) modelo.getValueAt(fila, 0)).intValue();
    }
}
