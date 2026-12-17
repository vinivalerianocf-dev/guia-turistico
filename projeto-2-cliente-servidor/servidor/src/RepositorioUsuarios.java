

import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.Date;

// Acesso a tabela 'usuarios'. A senha e guardada CIFRADA com AES (CryptoAES),
// em hexadecimal; nunca em texto puro.
public class RepositorioUsuarios {

    public static boolean existe(Connection conn, String login) throws SQLException {
        try (PreparedStatement stm = conn.prepareStatement("SELECT id FROM usuarios WHERE login = ?")) {
            stm.setString(1, login);
            try (ResultSet rs = stm.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static void cadastrar(Connection conn, String nome, String login, String senha) throws Exception {
        String sql = "INSERT INTO usuarios (login, nome, senha, data_cadastro) VALUES (?, ?, ?, NOW())";
        try (PreparedStatement stm = conn.prepareStatement(sql)) {
            stm.setString(1, login);
            stm.setString(2, nome);
            stm.setString(3, cifrar(senha));
            stm.executeUpdate();
        }
    }

    // Devolve o usuario se login e senha conferem, ou null.
    // O 'ultimoAcesso' devolvido e o ANTERIOR; em seguida grava o acesso de agora.
    public static Usuario autenticar(Connection conn, String login, String senha) throws Exception {
        Usuario usuario = null;
        String sql = "SELECT login, nome, senha, data_cadastro, ultimo_acesso, admin FROM usuarios WHERE login = ?";
        try (PreparedStatement stm = conn.prepareStatement(sql)) {
            stm.setString(1, login);
            try (ResultSet rs = stm.executeQuery()) {
                if (!rs.next())
                    return null;
                if (!cifrar(senha).equals(rs.getString("senha")))
                    return null;
                usuario = new Usuario(rs.getString("login"), rs.getString("nome"),
                        paraDate(rs.getTimestamp("data_cadastro")), paraDate(rs.getTimestamp("ultimo_acesso")));
                usuario.admin = rs.getBoolean("admin"); // [ADMIN] a permissao vem do banco, nunca do cliente
            }
        }
        try (PreparedStatement stm = conn.prepareStatement("UPDATE usuarios SET ultimo_acesso = NOW() WHERE login = ?")) {
            stm.setString(1, login);
            stm.executeUpdate();
        }
        return usuario;
    }

    // [ADMIN] Confere NO BANCO se o login tem permissao de administrador.
    // Chamado antes de toda operacao administrativa (cadastrar/remover capital).
    public static boolean ehAdmin(Connection conn, String login) throws SQLException {
        if (login == null)
            return false;
        try (PreparedStatement stm = conn.prepareStatement("SELECT admin FROM usuarios WHERE login = ?")) {
            stm.setString(1, login);
            try (ResultSet rs = stm.executeQuery()) {
                return rs.next() && rs.getBoolean("admin");
            }
        }
    }

    // [ADMIN] O script banco/schema.sql cria a conta 'admin' com senha vazia, porque a senha precisa
    // ser cifrada com a chave AES, que so o servidor tem. Na inicializacao o servidor cifra a
    // 'senha_admin' do config_servidor.txt e grava. Enquanto estiver vazia, ninguem entra (a cifra nunca e "").
    public static int prepararAdmin(Connection conn) throws Exception {
        String sql = "UPDATE usuarios SET senha = ? WHERE admin = TRUE AND senha = ''";
        try (PreparedStatement stm = conn.prepareStatement(sql)) {
            stm.setString(1, cifrar(ConfigServidor.senhaAdmin));
            return stm.executeUpdate();
        }
    }

    // Cifra a senha com a chave AES do servidor e devolve em hexadecimal.
    // Mesma senha + mesma chave = mesmo resultado, por isso o login compara cifra com cifra.
    private static String cifrar(String senha) throws Exception {
        CryptoAES caes = new CryptoAES();
        caes.geraCifra(senha.getBytes("UTF-8"), new File(Servidor.ARQUIVO_CHAVE));
        return Impressora.hexBytesToString(caes.getTextoCifrado());
    }

    private static Date paraDate(Timestamp ts) {
        return ts == null ? null : new Date(ts.getTime());
    }
}
