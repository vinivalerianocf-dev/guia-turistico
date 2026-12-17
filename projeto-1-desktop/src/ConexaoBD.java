import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public class ConexaoBD {

    Properties props = new Properties();
    File arquivoConfig = new File("config.properties");

    private String URL = "jdbc:mysql://localhost:3306/guia_turistico";
    private String USER = "root";
    private String PASS = "aaa";
    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";

    public Connection conectar() throws SQLException {
        inicializarConfig();
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public void inicializarConfig() {
        if (!arquivoConfig.exists()) {
            try {
                System.out
                        .println("Arquivo de configuração não encontrado. Adicione credenciais em config.properties.");
                props.setProperty("url", "insira url");
                props.setProperty("usuario", "insira usuario");
                props.setProperty("senha", "insira senha");

                try (FileOutputStream out = new FileOutputStream(arquivoConfig)) {
                    props.store(out, "Configuracoes do Aplicativo");
                }
            } catch (IOException e) {
                System.err.println("Erro ao criar o arquivo: " + e.getMessage());
            }
        } else {
            try (FileInputStream in = new FileInputStream(arquivoConfig)) {
                props.load(in);
            } catch (IOException e) {
                System.err.println("Erro ao ler o arquivo de configuração: " + e.getMessage());
            }
            URL = props.getProperty("url");
            USER = props.getProperty("usuario");
            PASS = props.getProperty("senha");
        }
    }
}
