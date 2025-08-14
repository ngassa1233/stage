package repository;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DataBase {
  private static final String url = "jdbc:mysql://172.17.0.3:3306/e-commerce?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
  private static final String user = "vanelle";
  private static final String password = "vanelle";
  private static Connection connection;

public static Connection connectDB() throws SQLException {
    try {
        Class.forName("com.mysql.cj.jdbc.Driver"); // Charge le driver
    } catch (ClassNotFoundException e) {
        throw new SQLException("MySQL JDBC Driver non trouvé !", e);
    }

    connection = DriverManager.getConnection(url, user, password);
    return connection;
}

    public static String getUrl() {
        return url;
    }

}
