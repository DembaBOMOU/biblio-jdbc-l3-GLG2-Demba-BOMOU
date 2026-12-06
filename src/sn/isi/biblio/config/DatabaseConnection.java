package sn.isi.biblio.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.ResourceBundle;

public class DatabaseConnection {
    public static Connection getConnection() {

        ResourceBundle config = ResourceBundle.getBundle("db");
        String url = config.getString("db.url");
        String user = config.getString("db.user");
        String password = config.getString("db.password");

        try {
            return DriverManager.getConnection(url, user , password);
        } catch (SQLException e) {
            throw new RuntimeException("Connexion à la base impossible", e);
        }
    }
}
