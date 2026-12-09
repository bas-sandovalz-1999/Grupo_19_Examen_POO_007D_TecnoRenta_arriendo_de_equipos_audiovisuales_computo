package cl.duoc.database;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;


public final class DatabaseConnection {
    private static final String ARCHIVO_CONFIG = "/db.properties";
    private static final Properties CONFIG = cargarConfiguracion();

    private DatabaseConnection() {
        // Clase de utilidad: no se instancia.
    }

    /**
     * Abre una conexión NUEVA. Quien la pida es responsable de cerrarla,
     * normalmente con try-with-resources.
     */
    public static Connection getConnection() throws SQLException {
        String url = valor("db.url", "TECNORENTA_DB_URL");
        String usuario = valor("db.usuario", "TECNORENTA_DB_USUARIO");
        String clave = valor("db.clave", "TECNORENTA_DB_CLAVE");
        return DriverManager.getConnection(url, usuario, clave);
    }

    private static String valor(String propiedad, String variableEntorno) {
        String deEntorno = System.getenv(variableEntorno);
        if (deEntorno != null && !deEntorno.isBlank()) {
            return deEntorno;
        }
        String deArchivo = CONFIG.getProperty(propiedad);
        if (deArchivo == null) {
            throw new IllegalStateException("Falta '" + propiedad + "' en db.properties");
        }
        return deArchivo;
    }

    private static Properties cargarConfiguracion() {
        try (InputStream in = DatabaseConnection.class.getResourceAsStream(ARCHIVO_CONFIG)) {
            if (in == null) {
                throw new IllegalStateException("No se encontró " + ARCHIVO_CONFIG + " en src/main/resources");
            }
            Properties propiedades = new Properties();
            propiedades.load(in);
            return propiedades;
        } catch (IOException e) {
            throw new IllegalStateException("No se pudo leer " + ARCHIVO_CONFIG, e);
        }
    }
}