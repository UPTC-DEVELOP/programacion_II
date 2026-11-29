package co.uptc.edu.caso.estudio.repository;

import java.util.ArrayList;
import java.util.List;

import co.uptc.edu.caso.estudio.negocio.Cliente;
import co.uptc.edu.caso.estudio.persistencia.GestorJson;

public class ClienteJsonRepository implements ClienteRepository {

    private final GestorJson gestorJson;

    public ClienteJsonRepository() {
        gestorJson = new GestorJson();
    }

    @Override
    public void guardar(Cliente cliente) {

        List<Cliente> clientes = gestorJson.leerClientes();

        for (Cliente c : clientes) {
            if (c.getIdCliente() == cliente.getIdCliente()) {
                throw new RuntimeException(
                        "Ya existe un cliente con ese ID en JSON."
                );
            }
        }

        clientes.add(cliente);
        gestorJson.guardarClientes(clientes);
    }

    @Override
    public List<Cliente> listar() {
        return gestorJson.leerClientes();
    }

    @Override
    public Cliente buscarPorId(int idCliente) {

        List<Cliente> clientes = gestorJson.leerClientes();

        for (Cliente c : clientes) {
            if (c.getIdCliente() == idCliente) {
                return c;
            }
        }

        return null;
    }

    @Override
    public void actualizar(Cliente cliente) {

        List<Cliente> clientes = gestorJson.leerClientes();

        for (int i = 0; i < clientes.size(); i++) {

            if (clientes.get(i).getIdCliente() == cliente.getIdCliente()) {
                clientes.set(i, cliente);
                gestorJson.guardarClientes(clientes);
                return;
            }
        }

        throw new RuntimeException(
                "No existe el cliente que se quiere actualizar."
        );
    }

    @Override
    public void eliminar(int idCliente) {

        List<Cliente> clientes = gestorJson.leerClientes();

        boolean eliminado = clientes.removeIf(
                c -> c.getIdCliente() == idCliente
        );

        if (!eliminado) {
            throw new RuntimeException(
                    "No existe el cliente que se quiere eliminar."
            );
        }

        gestorJson.guardarClientes(clientes);
    }
}