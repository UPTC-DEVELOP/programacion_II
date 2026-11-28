package co.edu.uptc.libreria.test;

import junit.framework.TestCase;
import co.edu.uptc.libreria.interfaces.IRegistroOperaciones;
import co.edu.uptc.libreria.modelo.Cliente;
import co.edu.uptc.libreria.modelo.enums.TipoCliente;
import co.edu.uptc.libreria.negocio.GestionCliente;
import co.edu.uptc.libreria.persistencia.LocalCliente;
import java.util.ArrayList;
import java.util.List;

public class ClientePrueba extends TestCase{
	
	private GestionCliente gestionCliente;
	private RegistroOperacionesMemoria registroMemoria;
	
	private static class RegistroOperacionesMemoria implements IRegistroOperaciones {
		
		private List<String> eventos = new ArrayList<String>();

		@Override
		public void registrar(String operacion, String detalle) {
			// TODO Auto-generated method stub
			eventos.add(operacion + ": " + detalle);
		}
		
		public List<String> getEventos() {
			return eventos;
		}
	}

	@Override
	protected void setUp() throws Exception {
		// TODO Auto-generated method stub
		super.setUp();
		registroMemoria = new RegistroOperacionesMemoria();
		gestionCliente = new GestionCliente(new LocalCliente(), registroMemoria);
	}
	
	private Cliente crearCliente(String nombre, String correo, String direccion, String telefono, TipoCliente tipo) {
		Cliente c = new Cliente();
		c.setNombreCompleto(nombre);
		c.setCorreo(correo);
		c.setDireccionEnvio(direccion);
		c.setTelefono(telefono);
		c.setTipo(tipo);
		return c;
	}
	
	public void testModeloToString() {
		Cliente c = crearCliente("José Martin Perez", "jose@gmail.com", "calle 10 #15-20", "3214567890", TipoCliente.PREMIUM);
		assertEquals("Regular", TipoCliente.REGULAR.toString());
		assertEquals("Premiun", TipoCliente.PREMIUM.toString());
		assertEquals("José Martin Perez", c.toString());
	}
	
	public void testRegistrarYBuscarConNormalizacion() {
		Cliente cliente = crearCliente(
				"José Martin Perez",
				"jose@gmail.com",
				"calle 10 #15-20",
				"3214567890",
				TipoCliente.PREMIUM);
		gestionCliente.registrarCliente(cliente);
		
		Cliente encontrado = gestionCliente.buscarCliente("jose@gmail.com");
		assertNotNull(encontrado);
		assertEquals("José Martin Perez", encontrado.getNombreCompleto());
		assertEquals("jose@gmail.com", encontrado.getCorreo());
		assertEquals("calle 10 #15-20", encontrado.getDireccionEnvio());
		assertEquals("3214567890", encontrado.getTelefono());
		assertEquals(1, registroMemoria.getEventos().size());
		assertTrue(registroMemoria.getEventos().get(0).startsWith("Registrar CLiente:"));
	}
	
	public void testRegistrarClienteDuplicadoLanzaExcepcion() {
		Cliente primero = crearCliente("José Martin Perez", "jose@gmail.com", "calle 10 #15-20", "3214567890", TipoCliente.PREMIUM);
		Cliente duplicado = crearCliente("José Perez", "Jose@gmail.com", "carrera 1 #1-20", "3124567890", TipoCliente.PREMIUM);
		
		gestionCliente.registrarCliente(primero);
		
		try {
			gestionCliente.registrarCliente(duplicado);
			fail("Debe lanzar IllegalArgumentException");
		} catch (IllegalArgumentException e) {
			assertEquals("Ya existe un cliente registrado con esos datos", e.getMessage());
		}
	}
	
	public void testRegistrarClienteNuloLanzaExcepcion() {
		try {
			gestionCliente.registrarCliente(null);
			fail("Debe lanzar IllegalArgumentException");
		} catch (IllegalArgumentException e) {
			assertEquals("No hay informacion del cliente", e.getMessage());
		}
	}
	
	public void testValidarCamposObligatorios() {
		
		try {
			gestionCliente.registrarCliente(crearCliente(" ", "cra@gmail.com", "cra 1", "3121111111", TipoCliente.REGULAR));
			fail("Debe fallar por nombre");
		} catch (IllegalArgumentException e) {
			assertEquals("El nombre es obligatorio", e.getMessage());
		}
		
		try {
			gestionCliente.registrarCliente(crearCliente("Juan", " ", "cra 1", "3121111111", TipoCliente.REGULAR));
			fail("Debe fallar por correo");
		} catch (IllegalArgumentException e) {
			assertEquals("El correo es obligatorio", e.getMessage());
		}
		
		try {
			gestionCliente.registrarCliente(crearCliente("Juan", "juan@gmail.com", " ", "3121111111", TipoCliente.REGULAR));
			fail("Debe fallar por direccion");
		} catch (IllegalArgumentException e) {
			assertEquals("La direccion es obligatoria", e.getMessage());
		}
		
		try {
			gestionCliente.registrarCliente(crearCliente("Juan", "juan@gmail.com", "cra 1", " ", TipoCliente.REGULAR));
			fail("Debe fallar por numero");
		} catch (IllegalArgumentException e) {
			assertEquals("EL numero es obligatorio", e.getMessage());
		}
		
		try {
			gestionCliente.registrarCliente(crearCliente("Juan", "juan@gmail.com", "cra 1", "3121111111", null));
			fail("Debe fallar por tipo de cliente");
		} catch (IllegalArgumentException e) {
			assertEquals("Debe poner el tipo de cliente", e.getMessage());
		}
	}
	
	public void testValidarFormatoCorreoInvalido() {
		String[] correosInvalidos = {"sinarroba.com", "usuario@sindominio", "@dominio.com", "con espacios@gmail.com"};
		
		for (String correo : correosInvalidos) {
			try {
				gestionCliente.registrarCliente(crearCliente("Juan", correo, "cra 1", "3214567890", TipoCliente.REGULAR));
				fail("debe rechazar el correo invalido: " + correo);
			} catch (IllegalArgumentException e) {
				assertEquals("El correo electronico es invalido", e.getMessage());
			}
		}
	}
	
	public void testValidarFormatoTelefonoInvalido() {
		String[] telefonosInvalidos = {"12345", "12345678901", "310abc7890", "310-456-7890"};
		
		for (String telefono : telefonosInvalidos) {
			try {
				gestionCliente.registrarCliente(crearCliente("Juan", "juan@gmail.com", "cra 1 #10", telefono, TipoCliente.REGULAR));
				fail("Debe rechazar el telefono invalido" + telefono);
			} catch (IllegalArgumentException e) {
				assertEquals("EL telefono es invalido", e.getMessage());
			}
		}
	}
	
	public void testActualizarClienteExistente() {
		Cliente cliente = crearCliente("Juan Perez", "Juap@gmail.com", "cra 10 #15-9", "3214567890", TipoCliente.PREMIUM);
		gestionCliente.registrarCliente(cliente);
		
		Cliente modificado = crearCliente("Juan Jorge Perez", "juanp@gmail.com", "cra 10 #15-90", "3216547890", TipoCliente.PREMIUM);
		gestionCliente.actualizarCliente(modificado);
		
		Cliente resultado = gestionCliente.buscarCliente("Juap@gmail.com");
		assertEquals("Juan Jorge Perez", resultado.getNombreCompleto());
		assertEquals("cra 10 #15-90", resultado.getDireccionEnvio());
		assertEquals("3216547890", resultado.getTelefono());
		assertEquals(TipoCliente.PREMIUM, resultado.getTipo());
		assertTrue(registroMemoria.getEventos().get(1).startsWith("Actualizar cliente:"));
	}
	
	public void testActualizarClienteInexistenteLanzaExcepcion() {
		Cliente inexistente = crearCliente("Juan Jose", "jose@gmail.com", "calle 3 #12", "3125467890", TipoCliente.REGULAR);
		
		try {
			gestionCliente.actualizarCliente(inexistente);
			fail("Debe fallar al actualizar un cliente que no existe");
		} catch (IllegalArgumentException e) {
			assertEquals("no existe el cliente con el correo ingresado", e.getMessage());
		}
	}
	
	public void testEliminarClienteExistenteYNoExistente() {
		Cliente cliente = crearCliente("Juan Perez", "juan@gmail.com", "cra 10#15-90", "3214567890", TipoCliente.PREMIUM);
		
		gestionCliente.eliminarCliente("juan@gmail.com");
		assertNull(gestionCliente.buscarCliente("juan@gmail.com"));
		assertEquals(0, gestionCliente.listarClientes().size());
		assertEquals("Eliminar cliente: juan@gmail.com", registroMemoria.getEventos().get(1));
		
		try {
			gestionCliente.eliminarCliente("juan@gmail.com");
			fail("Debe fallar al eliminar un cliente que ya no existe");
		} catch (IllegalArgumentException e) {
			assertEquals("No exite el cliente con ese correo", e.getMessage());
		}
	}
	
	public void testFiltrarClientes() {
		gestionCliente.registrarCliente(crearCliente("Juan Perez", "perez@gmail.com", "cra 10 #15-90", "3214567890", TipoCliente.REGULAR));
		gestionCliente.registrarCliente(crearCliente("Maria Jose", "maria@gmail.com", "cra 20 #1-10", "3451267890", TipoCliente.PREMIUM));
		
		assertEquals(2, gestionCliente.filtrarClientes(null).size());
		assertEquals(2, gestionCliente.filtrarClientes(" ").size());
		
		List<Cliente> porNombre = gestionCliente.filtrarClientes("Juan Perez");
		assertEquals(1, porNombre.size());
		assertEquals("perez@gmail.com", porNombre.get(0).getCorreo());
		
		List<Cliente> porCorreo = gestionCliente.filtrarClientes("gmail.com");
		assertEquals(1, porCorreo.size());
		assertEquals("maria@gmail.com", porCorreo.get(0).getCorreo());
		
		assertEquals(0, gestionCliente.filtrarClientes("Inexistentes").size());
	}
	
	
}
