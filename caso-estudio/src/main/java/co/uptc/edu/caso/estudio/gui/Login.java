package co.uptc.edu.caso.estudio.gui;

import java.awt.BorderLayout;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import co.uptc.edu.caso.estudio.controller.ClienteController;
import co.uptc.edu.caso.estudio.controller.CompraController;
import co.uptc.edu.caso.estudio.controller.LibroController;
import co.uptc.edu.caso.estudio.negocio.Cliente;

public class Login extends JFrame {

    private JTextField txtNombre;
    private JTextField txtCorreo;
    private JTextField txtDireccion;
    private JTextField txtTelefono;

    private JComboBox<String> cmbTipoCliente;

    private LibroController libroController;
    private CompraController compraController;
    private ClienteController clienteController;

    public Login() {

        setTitle("REGISTRO DE CLIENTE");

        setSize(500, 400);

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setLocationRelativeTo(null);

        setLayout(
                new BorderLayout(
                        10,
                        10
                )
        );

        // =========================
        // FORMULARIO
        // =========================

        JPanel panel =
                new JPanel(
                        new GridLayout(
                                5,
                                2,
                                10,
                                10
                        )
                );

        panel.setBorder(
                BorderFactory.createEmptyBorder(
                        20,
                        20,
                        20,
                        20
                )
        );

        panel.add(
                new JLabel("Nombre completo:")
        );

        txtNombre = new JTextField();
        panel.add(txtNombre);

        panel.add(
                new JLabel("Correo:")
        );

        txtCorreo = new JTextField();
        panel.add(txtCorreo);

        panel.add(
                new JLabel("Dirección:")
        );

        txtDireccion = new JTextField();
        panel.add(txtDireccion);

        panel.add(
                new JLabel("Teléfono:")
        );

        txtTelefono = new JTextField();
        panel.add(txtTelefono);

        panel.add(
                new JLabel("Tipo de cliente:")
        );

        cmbTipoCliente =
                new JComboBox<>(
                        new String[]{
                                "Regular",
                                "Premium"
                        }
                );

        panel.add(cmbTipoCliente);

        add(
                panel,
                BorderLayout.CENTER
        );

        // =========================
        // BOTONES
        // =========================

        JPanel botones = new JPanel();

        JButton btnRegistrar =
                new JButton("Registrar");

        JButton btnLimpiar =
                new JButton("Limpiar");

        JButton btnSalir =
                new JButton("Salir");

        botones.add(btnRegistrar);
        botones.add(btnLimpiar);
        botones.add(btnSalir);

        add(
                botones,
                BorderLayout.SOUTH
        );

        // =========================
        // REGISTRAR CLIENTE
        // =========================

        btnRegistrar.addActionListener(e -> {

            try {

                String nombre =
                        txtNombre.getText().trim();

                String correo =
                        txtCorreo.getText().trim();

                String direccion =
                        txtDireccion.getText().trim();

                String telefono =
                        txtTelefono.getText().trim();

                String tipo =
                        cmbTipoCliente
                                .getSelectedItem()
                                .toString();

                Cliente cliente =
                        new Cliente(
                                nombre,
                                correo,
                                direccion,
                                telefono,
                                tipo
                        );

                clienteController.registrar(
                        cliente
                );

                JOptionPane.showMessageDialog(
                        this,
                        "Cliente registrado correctamente."
                );

                limpiar();

                dispose();

                VentanaCompra ventana =
                        new VentanaCompra(
                                libroController,
                                compraController,
                                cliente
                        );

                ventana.setVisible(true);

            } catch (Exception ex) {

                JOptionPane.showMessageDialog(
                        this,
                        ex.getMessage(),
                        "Error",
                        JOptionPane.ERROR_MESSAGE
                );
            }
        });

        // =========================
        // LIMPIAR
        // =========================

        btnLimpiar.addActionListener(
                e -> limpiar()
        );

        // =========================
        // SALIR
        // =========================

        btnSalir.addActionListener(
                e -> System.exit(0)
        );
    }

    private void limpiar() {

        txtNombre.setText("");
        txtCorreo.setText("");
        txtDireccion.setText("");
        txtTelefono.setText("");

        cmbTipoCliente.setSelectedIndex(0);
    }

    // =========================
    // CONSTRUCTOR
    // =========================

    public Login(
            LibroController libroController,
            CompraController compraController,
            ClienteController clienteController) {

        this();

        this.libroController =
                libroController;

        this.compraController =
                compraController;

        this.clienteController =
                clienteController;
    }
}