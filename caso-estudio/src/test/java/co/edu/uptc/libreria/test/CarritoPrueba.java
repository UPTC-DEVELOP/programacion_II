package co.edu.uptc.libreria.test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import junit.framework.TestCase;
import co.edu.uptc.libreria.interfaces.ICarritoPersistencia;
import co.edu.uptc.libreria.modelo.ItemCarrito;
import co.edu.uptc.libreria.modelo.Libro;
import co.edu.uptc.libreria.negocio.CalculadoraCarrito;
import co.edu.uptc.libreria.negocio.GestionCarrito;
import co.edu.uptc.libreria.persistencia.ServicioAuditoria;

public class CarritoPrueba extends TestCase {

    private CalculadoraCarrito calculadora;
    private PersistenciaCarritoMemoria persistenciaEnMemoria;
    private GestionCarrito gestionCarrito;
    private Libro libro1;
    private Libro libro2;

   
    private static class PersistenciaCarritoMemoria implements ICarritoPersistencia {
        private List<ItemCarrito> almacen = new ArrayList<>();

        @Override
        public void guardar(List<ItemCarrito> items) {
            this.almacen = new ArrayList<>(items);
        }

        @Override
        public List<ItemCarrito> cargar() {
            return new ArrayList<>(almacen);
        }
    }

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        calculadora = new CalculadoraCarrito();
        persistenciaEnMemoria = new PersistenciaCarritoMemoria();
        gestionCarrito = new GestionCarrito(persistenciaEnMemoria, new ServicioAuditoria());

        libro1 = new Libro();
        libro1.setCodigo(1);
        libro1.setTitulo("El Principito");
        libro1.setAutor("Antoine de Saint-Exupéry");
        libro1.setPrecio(40000.0);
        libro1.setStock(20);

        libro2 = new Libro();
        libro2.setCodigo(2);
        libro2.setTitulo("1984");
        libro2.setAutor("George Orwell");
        libro2.setPrecio(20000.0);
        libro2.setStock(15);
    }

    public void testItemCarritoSubtotal() {
        ItemCarrito item = new ItemCarrito(libro1, 3, 40000.0);
        assertEquals(120000.0, item.getSubtotal(), 0.001);
    }

    public void testCalculadoraClienteRegular() {
        List<ItemCarrito> items = Arrays.asList(
                new ItemCarrito(libro1, 2, 40000.0),
                new ItemCarrito(libro2, 1, 20000.0)
        );

        double subtotal = calculadora.calcularSubtotal(items);
        double descuento = calculadora.calcularDescuento(subtotal, false);
        double iva = calculadora.calcularIva(subtotal, descuento);
        double total = calculadora.calcularTotalconIva(subtotal, descuento, iva);

        assertEquals(100000.0, subtotal, 0.001);
        assertEquals(0.0, descuento, 0.001);
        assertEquals(19000.0, iva, 0.001);
        assertEquals(119000.0, total, 0.001);
    }

    public void testCalculadoraClientePremium() {
        List<ItemCarrito> items = Arrays.asList(
                new ItemCarrito(libro1, 2, 40000.0),
                new ItemCarrito(libro2, 1, 20000.0) 
        );

        double subtotal = calculadora.calcularSubtotal(items);
        double descuento = calculadora.calcularDescuento(subtotal, true);
        double iva = calculadora.calcularIva(subtotal, descuento);
        double total = calculadora.calcularTotalconIva(subtotal, descuento, iva);

        assertEquals(100000.0, subtotal, 0.001);
        assertEquals(10000.0, descuento, 0.001);
        assertEquals(17100.0, iva, 0.001);
        assertEquals(107100.0, total, 0.001);
    }

    public void testAgregarYAcumularCantidadEnCarrito() {
        gestionCarrito.agregarLibro(libro1, libro1.getPrecio(), 2);
        gestionCarrito.agregarLibro(libro1, libro1.getPrecio(), 3);

        List<ItemCarrito> guardados = persistenciaEnMemoria.cargar();
        assertEquals(1, guardados.size());
        assertEquals(5, guardados.get(0).getCantidad());
    }

    public void testActualizarCantidadPositivaYCero() {
        gestionCarrito.agregarLibro(libro1, libro1.getPrecio(), 2);

        gestionCarrito.actualizarCantidad("1", 4);
        assertEquals(4, persistenciaEnMemoria.cargar().get(0).getCantidad());

        
        gestionCarrito.actualizarCantidad("1", 0);
        assertEquals(0, persistenciaEnMemoria.cargar().size());
    }

    public void testVaciarCarrito() {
        gestionCarrito.agregarLibro(libro1, libro1.getPrecio(), 1);
        gestionCarrito.agregarLibro(libro2, libro2.getPrecio(), 2);
        assertEquals(2, persistenciaEnMemoria.cargar().size());

        gestionCarrito.vaciarCarrito();
        assertEquals(0, persistenciaEnMemoria.cargar().size());
    }
}
