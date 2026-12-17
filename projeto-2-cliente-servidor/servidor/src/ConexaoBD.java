import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// Conexao JDBC com o MySQL (driver em lib/mysql-connector-j-8.4.0.jar).
public class ConexaoBD {
    public static Connection conectar() throws SQLException {
        return DriverManager.getConnection(ConfigServidor.url, ConfigServidor.usuario, ConfigServidor.senha);
    }
}
