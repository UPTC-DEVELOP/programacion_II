
package co.edu.uptc;

import java.sql.Connection;
import java.sql.SQLException;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import co.edu.uptc.controller.ControladorPrincipal;
import co.edu.uptc.controller.LoginController;
import co.edu.uptc.persistence.Conexion;
import co.edu.uptc.persistence.CarritoRepository;
import co.edu.uptc.persistence.LibroRepository;
import co.edu.uptc.persistence.PedidoRepository;
import co.edu.uptc.persistence.RegistroOperaciones;
import co.edu.uptc.persistence.ResenaRepository;
import co.edu.uptc.persistence.UsuarioRepository;
import co.edu.uptc.persistence.json.PedidoJsonRepository;
import co.edu.uptc.persistence.json.ResenaJsonRepository;
import co.edu.uptc.persistence.mariadb.CarritoMariaDbRepository;
import co.edu.uptc.persistence.mariadb.LibroMariaDbRepository;
import co.edu.uptc.persistence.mariadb.UsuarioMariaDbRepository;
import co.edu.uptc.persistence.txt.RegistroOperacionesTxt;
import co.edu.uptc.service.AutenticacionService;
import co.edu.uptc.service.CarritoService;
import co.edu.uptc.service.CatalogoService;
import co.edu.uptc.service.CompraService;
import co.edu.uptc.service.DescuentoClienteFrecuente;
import co.edu.uptc.service.ReciboService;
import co.edu.uptc.service.ResenaService;
import co.edu.uptc.service.Sesion;
import co.edu.uptc.util.Rutas;
import co.edu.uptc.view.LoginFrame;
import co.edu.uptc.view.VentanaPrincipal;

public class Main {

    public static void main(String[] args) {

        // Verificar la conexion antes de iniciar la aplicacion.
        if (!verificarConexion()) {

            SwingUtilities.invokeLater(() ->
                JOptionPane.showMessageDialog(
                    null,
                    "No se pudo conectar con MariaDB. "
                    + "Revise la configuracion de la base de datos.",
                    "Error de conexion",
                    JOptionPane.ERROR_MESSAGE
                )
            );

            return;
        }

        SwingUtilities.invokeLater(() -> {

            // Repositorios de persistencia en MariaDB.
            LibroRepository libros =
                    new LibroMariaDbRepository();

            UsuarioRepository usuarios =
                    new UsuarioMariaDbRepository();

            CarritoRepository carritos =
                    new CarritoMariaDbRepository();

            // Repositorios que temporalmente utilizan JSON.
            PedidoRepository pedidos =
                    new PedidoJsonRepository(Rutas.pedidos());

            ResenaRepository resenasRepo =
                    new ResenaJsonRepository(Rutas.resenas());

            // Registro de operaciones en archivos de texto.
            RegistroOperaciones registro =
                    new RegistroOperacionesTxt(
                            Rutas.registroOperaciones());

            // Inicializacion de los servicios del sistema.
            Sesion sesion = new Sesion();

            AutenticacionService autenticacion =
                    new AutenticacionService(usuarios, registro);

            CatalogoService catalogo =
                    new CatalogoService(libros, pedidos, registro);

            CarritoService carrito =
                    new CarritoService(libros, carritos, registro);

            ReciboService recibos =
                    new ReciboService(Rutas.recibos());

            CompraService compras =
                    new CompraService(
                            libros,
                            pedidos,
                            carritos,
                            registro,
                            recibos,
                            sesion,
                            new DescuentoClienteFrecuente()
                    );

            ResenaService resenas =
                    new ResenaService(
                            resenasRepo, pedidos, registro);

            // Inicializacion de la interfaz grafica.
            LoginFrame login = new LoginFrame();

            new LoginController(
                    login,
                    autenticacion,
                    sesion,
                    () -> new ControladorPrincipal(
                            new VentanaPrincipal(),
                            sesion.getUsuarioActual(),
                            sesion,
                            autenticacion,
                            catalogo,
                            carrito,
                            compras,
                            resenas,
                            resenasRepo,
                            libros
                    )
            );

            login.setVisible(true);

        });
    }

    // Metodo encargado de verificar la conexion con MariaDB.
    private static boolean verificarConexion() {

        try (Connection conexion = Conexion.obtenerConexion()) {

            return conexion != null && conexion.isValid(3);

        } catch (SQLException e) {

            System.err.println(
                    "No se pudo verificar la conexion con MariaDB."
            );

            return false;
        }
    }
}
