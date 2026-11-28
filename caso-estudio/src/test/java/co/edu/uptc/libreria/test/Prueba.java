package co.edu.uptc.libreria.test;

import junit.framework.Test;
import junit.framework.TestCase;
import junit.framework.TestSuite;
import co.edu.uptc.libreria.test.CarritoPrueba;
import co.edu.uptc.libreria.test.ClientePrueba;
import co.edu.uptc.libreria.test.LibroPrueba;

public class Prueba extends TestCase{
	
	public Prueba(String testName) {
		super(testName);
	}
	
	public static Test suite() {
		TestSuite suite = new TestSuite("Prueba Completa Tienda de libros");
		suite.addTestSuite(LibroPrueba.class);
		suite.addTestSuite(ClientePrueba.class);
		suite.addTestSuite(CarritoPrueba.class);
		return suite;
	}

}
