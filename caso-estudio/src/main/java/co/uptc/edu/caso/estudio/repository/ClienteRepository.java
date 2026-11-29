package co.uptc.edu.caso.estudio.repository;

import java.util.List;
import co.uptc.edu.caso.estudio.negocio.Cliente;

public interface ClienteRepository {

    void guardar(Cliente cliente);

    List<Cliente> listar();

    Cliente buscarPorId(int idCliente);

    void actualizar(Cliente cliente);

    void eliminar(int idCliente);
}