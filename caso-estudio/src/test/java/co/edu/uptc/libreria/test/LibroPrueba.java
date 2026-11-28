package co.edu.uptc.libreria.test;

import java.util.List;
import junit.framework.TestCase;
import co.edu.uptc.libreria.modelo.Libro;
import co.edu.uptc.libreria.negocio.GestionLibro;
import co.edu.uptc.libreria.persistencia.LocalLibro;

public class LibroPrueba extends TestCase {

    private GestionLibro gestionLibro;
    private Libro libroBase;

    @Override
    protected void setUp() throws Exception {
        super.setUp();
        gestionLibro = new GestionLibro(new LocalLibro());

        libroBase = new Libro();
        libroBase.setCodigo(101);
        libroBase.setTitulo("Cien años de soledad");
        libroBase.setAutor("Gabriel García Márquez");
        libroBase.setEditorial("Sudamericana");
        libroBase.setAnioPublicacion("1967");
        libroBase.setGenero("Novela");
        libroBase.setPrecio(50000.0);
        libroBase.setStock(10);
    }

    public void testToStringRetornaTitulo() {
        assertEquals("Cien años de soledad", libroBase.toString());
    }

    public void testCalcularIvaSinDescuento() {
        double iva = libroBase.calcularIva(50000.0, 0.0);
        assertEquals(9500.0, iva, 0.001);
    }

    public void testCalcularIvaConDescuento() {
        double iva = libroBase.calcularIva(100000.0, 10000.0);
        assertEquals(17100.0, iva, 0.001);
    }

    public void testCalcularTotalConIva() {
        double subtotal = 100000.0;
        double descuento = 10000.0;
        double iva = libroBase.calcularIva(subtotal, descuento);
        double total = libroBase.calcularTotalconIva(subtotal, descuento, iva);

        assertEquals(107100.0, total, 0.001);
    }

    public void testGuardarYListarLibros() {
        gestionLibro.guardarLibro(libroBase);

        List<Libro> libros = gestionLibro.listarLibros();
        assertNotNull(libros);
        assertEquals(1, libros.size());
        assertEquals(101, libros.get(0).getCodigo());
        assertEquals("Cien años de soledad", libros.get(0).getTitulo());
    }

    public void testActualizarLibro() {
        gestionLibro.guardarLibro(libroBase);

        libroBase.setTitulo("Cien años de soledad (Edición Especial)");
        libroBase.setPrecio(65000.0);
        libroBase.setStock(5);
        gestionLibro.actualizarLibro(libroBase);

        Libro actualizado = gestionLibro.listarLibros().get(0);
        assertEquals("Cien años de soledad (Edición Especial)", actualizado.getTitulo());
        assertEquals(65000.0, actualizado.getPrecio(), 0.001);
        assertEquals(5, actualizado.getStock());
    }

    public void testEliminarLibro() {
        gestionLibro.guardarLibro(libroBase);
        assertEquals(1, gestionLibro.listarLibros().size());

        gestionLibro.eliminarLibro("101");
        assertEquals(0, gestionLibro.listarLibros().size());
    }
}