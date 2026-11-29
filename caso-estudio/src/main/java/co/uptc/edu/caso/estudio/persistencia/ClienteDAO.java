package co.uptc.edu.caso.estudio.persistencia;

import co.uptc.edu.caso.estudio.negocio.Cliente;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ClienteDAO {

    public boolean guardar(Cliente cliente) {
        String sql = "INSERT INTO cliente "
                + "(nombre_completo, correo_electronico, direccion, telefono, tipo_cliente) "
                + "VALUES (?, ?, ?, ?, ?)";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getCorreoElectronico());
            ps.setString(3, cliente.getDireccion());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getTipoCliente());

            int filas = ps.executeUpdate();

            if (filas > 0) {

                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        cliente.setIdCliente(rs.getInt(1));
                    }
                }

                return true;
            }

        } catch (SQLException e) {
            System.err.println(
                    "Error al guardar cliente en BD: " + e.getMessage()
            );
        }

        return false;
    }

    public List<Cliente> listarTodos() {

        List<Cliente> lista = new ArrayList<>();

        String sql = "SELECT * FROM cliente";

        try (Connection con = ConexionBD.conectar();
             Statement st = con.createStatement();
             ResultSet rs = st.executeQuery(sql)) {

            while (rs.next()) {

                Cliente c = new Cliente();

                c.setIdCliente(
                        rs.getInt("id_cliente")
                );
                c.setNombreCompleto(
                        rs.getString("nombre_completo")
                );
                c.setCorreoElectronico(
                        rs.getString("correo_electronico")
                );
                c.setDireccion(
                        rs.getString("direccion")
                );
                c.setTelefono(
                        rs.getString("telefono")
                );
                c.setTipoCliente(
                        rs.getString("tipo_cliente")
                );

                lista.add(c);
            }

        } catch (SQLException e) {
            System.err.println(
                    "Error al listar clientes: " + e.getMessage()
            );
        }

        return lista;
    }

    public Cliente buscarPorId(int idCliente) {

        String sql = "SELECT * FROM cliente WHERE id_cliente = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {

                    Cliente c = new Cliente();

                    c.setIdCliente(
                            rs.getInt("id_cliente")
                    );
                    c.setNombreCompleto(
                            rs.getString("nombre_completo")
                    );
                    c.setCorreoElectronico(
                            rs.getString("correo_electronico")
                    );
                    c.setDireccion(
                            rs.getString("direccion")
                    );
                    c.setTelefono(
                            rs.getString("telefono")
                    );
                    c.setTipoCliente(
                            rs.getString("tipo_cliente")
                    );

                    return c;
                }
            }

        } catch (SQLException e) {
            System.err.println(
                    "Error al buscar cliente: " + e.getMessage()
            );
        }

        return null;
    }

    public boolean actualizar(Cliente cliente) {

        String sql = "UPDATE cliente SET "
                + "nombre_completo = ?, "
                + "correo_electronico = ?, "
                + "direccion = ?, "
                + "telefono = ?, "
                + "tipo_cliente = ? "
                + "WHERE id_cliente = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, cliente.getNombreCompleto());
            ps.setString(2, cliente.getCorreoElectronico());
            ps.setString(3, cliente.getDireccion());
            ps.setString(4, cliente.getTelefono());
            ps.setString(5, cliente.getTipoCliente());
            ps.setInt(6, cliente.getIdCliente());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println(
                    "Error al actualizar cliente en BD: " + e.getMessage()
            );
        }

        return false;
    }

    public boolean eliminar(int idCliente) {

        String sql = "DELETE FROM cliente WHERE id_cliente = ?";

        try (Connection con = ConexionBD.conectar();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, idCliente);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            System.err.println(
                    "Error al eliminar cliente en BD: " + e.getMessage()
            );
        }

        return false;
    }
}