package co.uptc.edu.caso.estudio.repository;

import java.util.List;

import co.uptc.edu.caso.estudio.negocio.Cliente;
import co.uptc.edu.caso.estudio.persistencia.ClienteDAO;

public class ClienteBDRepository implements ClienteRepository {

    private final ClienteDAO clienteDAO;

    public ClienteBDRepository() {
        clienteDAO = new ClienteDAO();
    }

    @Override
    public void guardar(Cliente cliente) {

        if (!clienteDAO.guardar(cliente)) {
            throw new RuntimeException(
                    "No se pudo guardar el cliente en la base de datos."
            );
        }
    }

    @Override
    public List<Cliente> listar() {
        return clienteDAO.listarTodos();
    }

    @Override
    public Cliente buscarPorId(int idCliente) {
        return clienteDAO.buscarPorId(idCliente);
    }

    @Override
    public void actualizar(Cliente cliente) {

        if (!clienteDAO.actualizar(cliente)) {
            throw new RuntimeException(
                    "No se pudo actualizar el cliente."
            );
        }
    }

    @Override
    public void eliminar(int idCliente) {

        if (!clienteDAO.eliminar(idCliente)) {
            throw new RuntimeException(
                    "No se pudo eliminar el cliente."
            );
        }
    }
}