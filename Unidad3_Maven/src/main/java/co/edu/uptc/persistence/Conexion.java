package co.edu.uptc.persistence;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Properties;

public class Conexion {
    private static final String URL_POR_DEFECTO =
            "jdbc:mariadb://localhost:3306/tienda_virtual_libros?useSSL=false&serverTimezone=UTC";
    private static final Properties CONFIGURACION = cargarConfiguracion();

    private static final String URL = obtenerConfiguracion(
            "db.url", "TIENDA_DB_URL", URL_POR_DEFECTO);
    private static final String USUARIO = obtenerConfiguracion(
            "db.user", "TIENDA_DB_USER", null);
    private static final String PASSWORD = obtenerConfiguracion(
            "db.password", "TIENDA_DB_PASSWORD", "");

    private static Properties cargarConfiguracion() {
        Properties propiedades = new Properties();

        try (InputStream entrada = Conexion.class.getClassLoader()
                .getResourceAsStream("db.properties")) {

            if (entrada != null) {
                propiedades.load(entrada);
            }

        } catch (IOException e) {
            System.err.println("No se pudo leer la configuracion de MariaDB: "
                    + e.getMessage());
        }

        return propiedades;
    }

    private static String obtenerConfiguracion(String clave, String variableEntorno,
                                               String valorPorDefecto) {
        String valor = CONFIGURACION.getProperty(clave);
        if (valor == null || valor.isBlank()) {
            valor = System.getProperty(clave);
        }
        if (valor == null || valor.isBlank()) {
            valor = System.getenv(variableEntorno);
        }
        if ((valor == null || valor.isBlank()) && valorPorDefecto != null) {
            return valorPorDefecto;
        }
        return valor;
    }

    public static Connection obtenerConexion() {
    	if (USUARIO == null || USUARIO.isBlank()) {
    	    System.err.println("Configure el usuario de MariaDB.");
    	    return null;
    	}

    	if (PASSWORD == null || PASSWORD.isBlank()) {
    	    System.err.println("Configure la contrasena de MariaDB.");
    	    return null;
    	}
    	try {
    	    return DriverManager.getConnection(URL, USUARIO, PASSWORD);

    	} catch (SQLException e) {
    	    System.err.println("No fue posible conectar con MariaDB.");
    	    System.err.println("Estado SQL: " + e.getSQLState());
    	    System.err.println("Codigo de error: " + e.getErrorCode());
    	    return null;
    	}
    }


    public static void main(String[] args) {

        try (Connection conn = obtenerConexion()) {

            if (conn == null) {
                System.err.println("NO SE PUDO CONECTAR CON MARIADB.");
                return;
            }

            String sql = "SELECT DATABASE()";

            try (PreparedStatement consulta = conn.prepareStatement(sql);
                 ResultSet resultado = consulta.executeQuery()) {

                if (resultado.next()) {
                    System.out.println("==============================");
                    System.out.println("CONEXION EXITOSA CON MARIADB");
                    System.out.println("Base de datos: "
                            + resultado.getString(1));
                    System.out.println("Estado: CONECTADO");
                    System.out.println("==============================");
                }
            }

        } catch (SQLException e) {
            System.err.println("Error durante la prueba de conexion.");
            System.err.println("Estado SQL: " + e.getSQLState());
            System.err.println("Codigo de error: " + e.getErrorCode());
        }
    }

}
