

import java.io.Serializable;

// O que o cliente pede ao servidor.
public class Requisicao implements Serializable {
    public static final int LOGIN = 1;             // dados: login, senha
    public static final int CADASTRAR = 2;         // dados: nome, login, senha
    public static final int LISTAR_CAPITAIS = 3;   // dados: (nenhum)
    public static final int PESQUISAR = 4;         // dados: nome da capital
    public static final int CADASTRAR_CAPITAL = 5; // capital: a nova capital preenchida  [ADMIN: so administrador]
    public static final int REMOVER_CAPITAL = 6;   // dados: nome da capital  [NOVO - ADMIN: so administrador]

    public int tipo;
    public String[] dados;
    public GuiaTuristico capital;

    public Requisicao(int tipo, String... dados) {
        this.tipo = tipo;
        this.dados = dados;
    }

    public Requisicao(int tipo, GuiaTuristico capital) {
        this.tipo = tipo;
        this.dados = new String[0];
        this.capital = capital;
    }
}
