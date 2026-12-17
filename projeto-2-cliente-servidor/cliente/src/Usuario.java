

import java.io.Serializable;
import java.util.Date;

// A senha nunca vai para o cliente: so os dados de exibicao.
public class Usuario implements Serializable {
    public String login;
    public String nome;
    public Date dataCadastro;
    public Date ultimoAcesso; // null = primeiro acesso
    // [ADMIN] true = Modo Administrador. Quem preenche e SO o servidor, lendo a coluna 'admin' do banco;
    // mesmo que alguem altere isto no cliente, o servidor confere de novo a cada operacao administrativa.
    public boolean admin;

    public Usuario(String login, String nome, Date dataCadastro, Date ultimoAcesso) {
        this.login = login;
        this.nome = nome;
        this.dataCadastro = dataCadastro;
        this.ultimoAcesso = ultimoAcesso;
    }
}
