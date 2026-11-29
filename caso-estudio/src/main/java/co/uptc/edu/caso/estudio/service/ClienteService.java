package co.uptc.edu.caso.estudio.service;

import java.util.List;

import co.uptc.edu.caso.estudio.negocio.Cliente;
import co.uptc.edu.caso.estudio.repository.ClienteRepository;

public class ClienteService {

    private final ClienteRepository repositorioBD;
    private final ClienteRepository repositorioJson;

    public ClienteService(
            ClienteRepository repositorioBD,
            ClienteRepository repositorioJson) {

        this.repositorioBD = repositorioBD;
        this.repositorioJson = repositorioJson;
    }

    public void registrar(Cliente cliente) {

        validarCliente(cliente);

        if (correoExiste(cliente.getCorreoElectronico(), 0)) {
            throw new IllegalArgumentException(
                    "El correo ya está registrado."
            );
        }

        repositorioBD.guardar(cliente);

        repositorioJson.guardar(cliente);
    }

    public List<Cliente> listar() {
        return repositorioBD.listar();
    }

    public Cliente buscarPorId(int idCliente) {

        if (idCliente <= 0) {
            throw new IllegalArgumentException(
                    "El ID debe ser mayor que cero."
            );
        }

        Cliente cliente = repositorioBD.buscarPorId(idCliente);

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no existe."
            );
        }

        return cliente;
    }

    public void actualizar(Cliente cliente) {

        validarCliente(cliente);

        if (cliente.getIdCliente() <= 0) {
            throw new IllegalArgumentException(
                    "El ID del cliente no es válido."
            );
        }

        Cliente existente =
                repositorioBD.buscarPorId(cliente.getIdCliente());

        if (existente == null) {
            throw new IllegalArgumentException(
                    "El cliente no existe."
            );
        }

        if (correoExiste(
                cliente.getCorreoElectronico(),
                cliente.getIdCliente())) {

            throw new IllegalArgumentException(
                    "El correo ya pertenece a otro cliente."
            );
        }

        repositorioBD.actualizar(cliente);

        repositorioJson.actualizar(cliente);
    }

    public void eliminar(int idCliente) {

        if (idCliente <= 0) {
            throw new IllegalArgumentException(
                    "El ID debe ser mayor que cero."
            );
        }

        Cliente cliente =
                repositorioBD.buscarPorId(idCliente);

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no existe."
            );
        }

        repositorioBD.eliminar(idCliente);

        repositorioJson.eliminar(idCliente);
    }

    private void validarCliente(Cliente cliente) {

        if (cliente == null) {
            throw new IllegalArgumentException(
                    "El cliente no puede ser nulo."
            );
        }

        if (cliente.getNombreCompleto() == null ||
                cliente.getNombreCompleto().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "El nombre es obligatorio."
            );
        }

        if (cliente.getCorreoElectronico() == null ||
                cliente.getCorreoElectronico().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "El correo es obligatorio."
            );
        }

        if (!cliente.getCorreoElectronico()
                .matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {

            throw new IllegalArgumentException(
                    "El correo no tiene un formato válido."
            );
        }

        if (cliente.getDireccion() == null ||
                cliente.getDireccion().trim().isEmpty()) {

            throw new IllegalArgumentException(
                    "La dirección es obligatoria."
            );
        }

        if (cliente.getTelefono() == null ||
                !cliente.getTelefono().matches("\\d{10}")) {

            throw new IllegalArgumentException(
                    "El teléfono debe tener 10 dígitos."
            );
        }

        if (cliente.getTipoCliente() == null ||
                (!cliente.getTipoCliente().equalsIgnoreCase("Regular")
                && !cliente.getTipoCliente().equalsIgnoreCase("Premium"))) {

            throw new IllegalArgumentException(
                    "El tipo de cliente debe ser Regular o Premium."
            );
        }
    }

    private boolean correoExiste(
            String correo,
            int idClienteActual) {

        List<Cliente> clientes = repositorioBD.listar();

        for (Cliente cliente : clientes) {

            if (cliente.getCorreoElectronico() != null
                    && cliente.getCorreoElectronico()
                    .equalsIgnoreCase(correo)
                    && cliente.getIdCliente() != idClienteActual) {

                return true;
            }
        }

        return false;
    }
}