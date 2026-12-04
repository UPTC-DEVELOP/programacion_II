
package co.edu.uptc.persistence.mariadb;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

import co.edu.uptc.exception.PersistenciaException;
import co.edu.uptc.model.Administrador;
import co.edu.uptc.model.Cliente;
import co.edu.uptc.model.ClientePremium;
import co.edu.uptc.model.ClienteRegular;
import co.edu.uptc.model.Rol;
import co.edu.uptc.model.Usuario;
import co.edu.uptc.persistence.Conexion;
import co.edu.uptc.persistence.UsuarioRepository;

/**
 * Repositorio JDBC para clientes y administradores
 * de la base de datos MariaDB.
 */
public class UsuarioMariaDbRepository implements UsuarioRepository {

    // Consulta unificada de clientes y administradores.
    private static final String SELECT_COLUMNAS =
            "SELECT nombre_completo, correo, contrasena_hash, rol, tipo_usuario, "
            + "direccion_envio, telefono FROM ("
            + "SELECT nombre_completo, correo_electronico AS correo, contrasena_hash, "
            + "'ADMINISTRADOR' AS rol, 'ADMINISTRADOR' AS tipo_usuario, "
            + "NULL AS direccion_envio, NULL AS telefono FROM administradores "
            + "UNION ALL "
            + "SELECT nombre_completo, correo_electronico AS correo, contrasena_hash, "
            + "'CLIENTE' AS rol, tipo_cliente AS tipo_usuario, "
            + "direccion_envio, telefono FROM clientes"
            + ") AS usuarios";

    @Override
    public List<Usuario> listar() {

        List<Usuario> usuarios = new ArrayList<>();

        String sql = SELECT_COLUMNAS
                + " ORDER BY nombre_completo, correo";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql);
             ResultSet resultado = sentencia.executeQuery()) {

            while (resultado.next()) {
                usuarios.add(mapearUsuario(resultado));
            }

            return usuarios;

        } catch (SQLException | RuntimeException e) {
            throw error("No se pudo listar los usuarios", e);
        }
    }

    @Override
    public Optional<Usuario> buscarPorCorreo(String correo) {

        String sql = SELECT_COLUMNAS + " WHERE correo = ?";

        try (Connection conexion = obtenerConexion();
             PreparedStatement sentencia = conexion.prepareStatement(sql)) {

            sentencia.setString(1, normalizarCorreo(correo));

            try (ResultSet resultado = sentencia.executeQuery()) {

                if (!resultado.next()) {
                    return Optional.empty();
                }

                Usuario usuario = mapearUsuario(resultado);

                // Evitar ambiguedad cuando un correo
                // aparece en ambas tablas.
                if (resultado.next()) {
                    throw new SQLException(
                            "Correo asociado a mas de una cuenta");
                }

                return Optional.of(usuario);
            }

        } catch (SQLException | RuntimeException e) {
            throw error("No se pudo buscar el usuario", e);
        }
    }

    @Override
    public void guardar(Usuario usuario) {

        try (Connection conexion = obtenerConexion()) {

            if (usuario instanceof Administrador
                    && usuario.getRol() == Rol.ADMINISTRADOR) {

                guardarAdministrador(conexion, usuario);

            } else if (usuario instanceof Cliente
                    && usuario.getRol() == Rol.CLIENTE) {

                guardarCliente(conexion, (Cliente) usuario);

            } else {

                throw new IllegalArgumentException(
                        "Tipo o rol de usuario no valido");
            }

        } catch (SQLException | RuntimeException e) {
            throw error("No se pudo guardar el usuario", e);
        }
    }

    // Registrar o actualizar un administrador.
    private static void guardarAdministrador(
            Connection conexion, Usuario usuario)
            throws SQLException {

        String sql = "INSERT INTO administradores "
                + "(correo_electronico, nombre_completo, contrasena_hash) "
                + "VALUES (?, ?, ?) ON DUPLICATE KEY UPDATE "
                + "nombre_completo = VALUES(nombre_completo), "
                + "contrasena_hash = VALUES(contrasena_hash)";

        try (PreparedStatement sentencia =
                conexion.prepareStatement(sql)) {

            sentencia.setString(1,
                    normalizarCorreo(usuario.getCorreo()));

            sentencia.setString(2,
                    usuario.getNombreCompleto());

            sentencia.setString(3,
                    usuario.getContrasenaHash());

            sentencia.executeUpdate();
        }
    }

    // Registrar o actualizar un cliente.
    private static void guardarCliente(
            Connection conexion, Cliente cliente)
            throws SQLException {

        String sql = "INSERT INTO clientes "
                + "(correo_electronico, nombre_completo, contrasena_hash, "
                + "direccion_envio, telefono, tipo_cliente) "
                + "VALUES (?, ?, ?, ?, ?, ?) "
                + "ON DUPLICATE KEY UPDATE "
                + "nombre_completo = VALUES(nombre_completo), "
                + "contrasena_hash = VALUES(contrasena_hash), "
                + "direccion_envio = VALUES(direccion_envio), "
                + "telefono = VALUES(telefono), "
                + "tipo_cliente = VALUES(tipo_cliente)";

        try (PreparedStatement sentencia =
                conexion.prepareStatement(sql)) {

            sentencia.setString(1,
                    normalizarCorreo(cliente.getCorreo()));

            sentencia.setString(2,
                    cliente.getNombreCompleto());

            sentencia.setString(3,
                    cliente.getContrasenaHash());

            sentencia.setString(4,
                    cliente.getDireccionEnvio());

            sentencia.setString(5,
                    cliente.getTelefono());

            sentencia.setString(6,
                    cliente instanceof ClientePremium
                            ? "PREMIUM" : "REGULAR");

            sentencia.executeUpdate();
        }
    }

    // Obtener y verificar la conexion JDBC.
    private Connection obtenerConexion() throws SQLException {

        Connection conexion = Conexion.obtenerConexion();

        if (conexion == null) {

            throw new SQLException(
                    "No hay conexion disponible con MariaDB");
        }

        return conexion;
    }

    // Convertir los registros SQL en objetos Java.
    private static Usuario mapearUsuario(ResultSet resultado)
            throws SQLException {

        String nombre =
                resultado.getString("nombre_completo");

        String correo =
                resultado.getString("correo");

        String hash =
                resultado.getString("contrasena_hash");

        Rol rol =
                Rol.valueOf(resultado.getString("rol"));

        if (rol == Rol.ADMINISTRADOR) {

            return new Administrador(nombre, correo, hash);
        }

        String tipo =
                resultado.getString("tipo_usuario");

        String direccion =
                resultado.getString("direccion_envio");

        String telefono =
                resultado.getString("telefono");

        if ("PREMIUM".equalsIgnoreCase(tipo)) {

            return new ClientePremium(
                    nombre, correo, hash, direccion, telefono);
        }

        if ("REGULAR".equalsIgnoreCase(tipo)) {

            return new ClienteRegular(
                    nombre, correo, hash, direccion, telefono);
        }

        throw new SQLException("Tipo de cliente no reconocido");
    }

    // Normalizar el correo antes de consultar o guardar.
    private static String normalizarCorreo(String correo) {

        return correo.trim().toLowerCase(Locale.ROOT);
    }

    // Controlar las excepciones de persistencia.
    private static PersistenciaException error(
            String mensaje, Exception causa) {

        return new PersistenciaException(mensaje, causa);
    }
}
