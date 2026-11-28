package co.edu.uptc.interfaces;

import co.edu.uptc.modelo.dto.CompraDtos.FacturaDto;
import java.util.List;

/** Contrato para el espejo local de facturas. */
public interface IFacturaRepository {
    void guardar(FacturaDto factura);
    void eliminar(int idVenta);
    List<FacturaDto> listarPorCorreo(String correo);
}
