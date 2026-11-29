package co.uptc.edu.caso.estudio;

import javax.swing.SwingUtilities;

import co.uptc.edu.caso.estudio.controller.ClienteController;
import co.uptc.edu.caso.estudio.controller.CompraController;
import co.uptc.edu.caso.estudio.controller.LibroController;
import co.uptc.edu.caso.estudio.gui.Login;
import co.uptc.edu.caso.estudio.persistencia.ConexionBD;
import co.uptc.edu.caso.estudio.repository.ClienteBDRepository;
import co.uptc.edu.caso.estudio.repository.ClienteJsonRepository;
import co.uptc.edu.caso.estudio.repository.CompraBDRepository;
import co.uptc.edu.caso.estudio.repository.CompraJsonRepository;
import co.uptc.edu.caso.estudio.repository.LibroBDRepository;
import co.uptc.edu.caso.estudio.service.ClienteService;
import co.uptc.edu.caso.estudio.service.CompraService;
import co.uptc.edu.caso.estudio.service.LibroService;

public class App {

    public static void main(String[] args) {

        ConexionBD.inicializarTablas();

        // =========================
        // LIBRO
        // =========================

        LibroBDRepository libroRepositorio =
                new LibroBDRepository("libro");

        LibroService libroServicio =
                new LibroService(libroRepositorio);

        LibroController libroController =
                new LibroController(libroServicio);

        // =========================
        // COMPRA
        // =========================

        CompraBDRepository compraRepositorioBD =
                new CompraBDRepository();

        CompraJsonRepository compraRepositorioJson =
                new CompraJsonRepository();

        CompraService compraServicio =
                new CompraService(
                        compraRepositorioBD,
                        compraRepositorioJson,
                        libroServicio
                );

        CompraController compraController =
                new CompraController(compraServicio);

        // =========================
        // CLIENTE
        // =========================

        ClienteBDRepository clienteRepositorioBD =
                new ClienteBDRepository();

        ClienteJsonRepository clienteRepositorioJson =
                new ClienteJsonRepository();

        ClienteService clienteServicio =
                new ClienteService(
                        clienteRepositorioBD,
                        clienteRepositorioJson
                );

        ClienteController clienteController =
                new ClienteController(clienteServicio);

        // =========================
        // INICIAR APLICACIÓN
        // =========================

        SwingUtilities.invokeLater(() -> {

            Login login =
                    new Login(
                            libroController,
                            compraController,
                            clienteController
                    );

            login.setVisible(true);
        });
    }
}