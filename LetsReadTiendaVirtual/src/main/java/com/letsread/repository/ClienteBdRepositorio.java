package com.letsread.repository;

import com.letsread.model.Cliente;
import com.letsread.model.ClienteFactory;
import com.letsread.persistence.ConexionJDBC;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/** Guarda los clientes en la tabla "clientes" de MariaDB (ver sql/schema.sql). */
public class ClienteBdRepositorio implements ClienteRepositorio {

    @Override
    public void guardar(Cliente c) {
        String sql = "INSERT INTO clientes (correo, tipo, nombre_completo, direccion, telefono, clave) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection con = ConexionJDBC.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getCorreo());
            ps.setString(2, c.getTipo());
            ps.setString(3, c.getNombreCompleto());
            ps.setString(4, c.getDireccion());
            ps.setString(5, c.getTelefono());
            ps.setString(6, c.getClave());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new IllegalStateException("Error al guardar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public Optional<Cliente> buscarPorCorreo(String correo) {
        String sql = "SELECT * FROM clientes WHERE correo = ?";
        try (Connection con = ConexionJDBC.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, correo);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? Optional.of(mapear(rs)) : Optional.empty();
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al buscar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public List<Cliente> listar() {
        List<Cliente> lista = new ArrayList<>();
        try (Connection con = ConexionJDBC.obtenerConexion();
             PreparedStatement ps = con.prepareStatement("SELECT * FROM clientes ORDER BY nombre_completo");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                lista.add(mapear(rs));
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al listar clientes: " + e.getMessage(), e);
        }
        return lista;
    }

    @Override
    public void actualizar(Cliente c) {
        String sql = "UPDATE clientes SET tipo = ?, nombre_completo = ?, direccion = ?, telefono = ?, clave = ? "
                   + "WHERE correo = ?";
        try (Connection con = ConexionJDBC.obtenerConexion();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, c.getTipo());
            ps.setString(2, c.getNombreCompleto());
            ps.setString(3, c.getDireccion());
            ps.setString(4, c.getTelefono());
            ps.setString(5, c.getClave());
            ps.setString(6, c.getCorreo());
            if (ps.executeUpdate() == 0) {
                throw new IllegalArgumentException("No existe un cliente con el correo " + c.getCorreo());
            }
        } catch (SQLException e) {
            throw new IllegalStateException("Error al actualizar el cliente: " + e.getMessage(), e);
        }
    }

    @Override
    public boolean eliminar(String correo) {
        try (Connection con = ConexionJDBC.obtenerConexion();
             PreparedStatement ps = con.prepareStatement("DELETE FROM clientes WHERE correo = ?")) {
            ps.setString(1, correo);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new IllegalStateException("Error al eliminar el cliente: " + e.getMessage(), e);
        }
    }

    private Cliente mapear(ResultSet rs) throws SQLException {
        return ClienteFactory.crear(rs.getString("tipo"), rs.getString("nombre_completo"),
                rs.getString("correo"), rs.getString("direccion"),
                rs.getString("telefono"), rs.getString("clave"));
    }
}