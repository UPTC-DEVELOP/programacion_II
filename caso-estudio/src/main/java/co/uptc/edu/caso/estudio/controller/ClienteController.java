package co.uptc.edu.caso.estudio.controller;

import java.util.List;

import co.uptc.edu.caso.estudio.negocio.Cliente;
import co.uptc.edu.caso.estudio.service.ClienteService;

public class ClienteController {

    private final ClienteService servicio;

    public ClienteController(ClienteService servicio) {
        this.servicio = servicio;
    }

    public void registrar(Cliente cliente) {
        servicio.registrar(cliente);
    }

    public List<Cliente> listar() {
        return servicio.listar();
    }

    public Cliente buscarPorId(int idCliente) {
        return servicio.buscarPorId(idCliente);
    }

    public void actualizar(Cliente cliente) {
        servicio.actualizar(cliente);
    }

    public void eliminar(int idCliente) {
        servicio.eliminar(idCliente);
    }
}