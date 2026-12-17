

import java.io.Serializable;

// O que o servidor devolve. Em caso de erro, 'erro' traz a CHAVE da mensagem
// (ex.: "erro.login.invalido"), que o cliente traduz para o idioma escolhido.
public class Resposta implements Serializable {
    public boolean ok;
    public String erro;
    public Object dados;

    public Resposta(boolean ok, String erro, Object dados) {
        this.ok = ok;
        this.erro = erro;
        this.dados = dados;
    }

    public static Resposta sucesso(Object dados) {
        return new Resposta(true, null, dados);
    }

    public static Resposta falha(String chaveErro) {
        return new Resposta(false, chaveErro, null);
    }
}
