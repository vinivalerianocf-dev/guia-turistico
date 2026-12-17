
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;

// Acesso a tabela 'capitais' (e 'atracoes') via JDBC.
public class RepositorioCapitais {

    private static final String SELECT_CAPITAIS =
            "SELECT id, nome, pais, idioma, fuso, moeda_nome, moeda_conversao, tomada_tipo, tomada_tensao, "
            + "preco_passagem, tempo_voo, aeroporto_partida, aeroporto_chegada, lat, lon FROM capitais";

    public static ArrayList<GuiaTuristico> listarTodas(Connection conn) throws SQLException {
        ArrayList<GuiaTuristico> lista = new ArrayList<>();
        try (PreparedStatement stm = conn.prepareStatement(SELECT_CAPITAIS + " ORDER BY id");
             ResultSet rs = stm.executeQuery()) {
            while (rs.next())
                lista.add(montar(conn, rs));
        }
        return lista;
    }

    // Busca pelo comeco do nome, sem diferenciar maiusculas ("par" encontra Paris).
    // Devolve null se nao encontrar.
    public static GuiaTuristico pesquisar(Connection conn, String nome) throws SQLException {
        String sql = SELECT_CAPITAIS + " WHERE nome LIKE ? ORDER BY nome LIMIT 1";
        try (PreparedStatement stm = conn.prepareStatement(sql)) {
            stm.setString(1, nome.trim() + "%");
            try (ResultSet rs = stm.executeQuery()) {
                if (rs.next())
                    return montar(conn, rs);
            }
        }
        return null;
    }

    // Nome exato (o banco nao diferencia maiusculas: "paris" = "Paris").
    public static boolean existe(Connection conn, String nome) throws SQLException {
        try (PreparedStatement stm = conn.prepareStatement("SELECT id FROM capitais WHERE nome = ?")) {
            stm.setString(1, nome.trim());
            try (ResultSet rs = stm.executeQuery()) {
                return rs.next();
            }
        }
    }

    // Insere a capital e suas atracoes numa unica transacao: ou grava tudo, ou nada (rollback).
    public static void inserir(Connection conn, GuiaTuristico g) throws SQLException {
        InfoCapital c = g.info_cidade;
        InfoVoo v = g.info_voo;
        String sqlCapital = "INSERT INTO capitais (nome, pais, idioma, fuso, moeda_nome, moeda_conversao, "
                + "tomada_tipo, tomada_tensao, preco_passagem, tempo_voo, aeroporto_chegada, lat, lon) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        conn.setAutoCommit(false);
        try {
            int id;
            try (PreparedStatement stm = conn.prepareStatement(sqlCapital, Statement.RETURN_GENERATED_KEYS)) {
                stm.setString(1, c.nome.trim());
                stm.setString(2, c.pais.trim());
                stm.setString(3, c.idioma.trim());
                stm.setDouble(4, c.fuso);
                stm.setString(5, c.moeda.nome.trim());
                stm.setDouble(6, c.moeda.conversao);
                stm.setString(7, c.tomada.tipo.trim());
                stm.setInt(8, c.tomada.tensao);
                stm.setDouble(9, v.preco_passagem);
                stm.setDouble(10, v.tempo_voo);
                stm.setString(11, v.aeroporto_chegada.trim());
                stm.setDouble(12, c.lat);
                stm.setDouble(13, c.lon);
                stm.executeUpdate();
                try (ResultSet chaves = stm.getGeneratedKeys()) {
                    chaves.next();
                    id = chaves.getInt(1);
                }
            }
            try (PreparedStatement stm = conn.prepareStatement(
                    "INSERT INTO atracoes (capital_id, ordem, nome) VALUES (?, ?, ?)")) {
                for (int i = 0; i < c.atracoes.length; i++) {
                    stm.setInt(1, id);
                    stm.setInt(2, i + 1);
                    stm.setString(3, c.atracoes[i].trim());
                    stm.executeUpdate();
                }
            }
            conn.commit();
        } catch (SQLException e) {
            conn.rollback();
            throw e;
        } finally {
            conn.setAutoCommit(true);
        }
    }

    // [NOVO - ADMIN] Remove a capital pelo nome exato. As atracoes dela saem junto pelo
    // ON DELETE CASCADE da chave estrangeira (garantido pelo banco/schema.sql).
    // Devolve false se a capital nao existe mais (ex.: outro administrador ja removeu).
    public static boolean remover(Connection conn, String nome) throws SQLException {
        try (PreparedStatement stm = conn.prepareStatement("DELETE FROM capitais WHERE nome = ?")) {
            stm.setString(1, nome.trim());
            return stm.executeUpdate() > 0;
        }
    }

    // O servidor nao confia no cliente: confere de novo os dados antes de gravar
    // (campos preenchidos, tamanho maximo das colunas e faixas numericas).
    public static boolean dadosValidos(GuiaTuristico g) {
        if (g == null || g.info_cidade == null || g.info_voo == null)
            return false;
        InfoCapital c = g.info_cidade;
        InfoVoo v = g.info_voo;
        if (c.moeda == null || c.tomada == null || c.atracoes == null || c.atracoes.length > 5)
            return false;
        if (!texto(c.nome, 100) || !texto(c.pais, 100) || !texto(c.idioma, 50) || !texto(c.moeda.nome, 50)
                || !texto(c.tomada.tipo, 5) || !texto(v.aeroporto_chegada, 150))
            return false;
        for (String a : c.atracoes)
            if (!texto(a, 200))
                return false;
        return c.lat >= -90 && c.lat <= 90 && c.lon >= -180 && c.lon <= 180
                && c.fuso >= -12 && c.fuso <= 14 && c.moeda.conversao > 0
                && c.tomada.tensao > 0 && c.tomada.tensao <= 400
                && v.preco_passagem >= 0 && v.tempo_voo > 0 && v.tempo_voo <= 48;
    }

    private static boolean texto(String s, int max) {
        return s != null && !s.trim().isEmpty() && s.trim().length() <= max;
    }

    private static GuiaTuristico montar(Connection conn, ResultSet rs) throws SQLException {
        Moeda moeda = new Moeda(rs.getString("moeda_nome"), rs.getDouble("moeda_conversao"));
        Tomada tomada = new Tomada(rs.getString("tomada_tipo"), rs.getInt("tomada_tensao"));
        String[] atracoes = carregarAtracoes(conn, rs.getInt("id"));

        InfoCapital capital = new InfoCapital(rs.getString("nome"), rs.getString("pais"), rs.getString("idioma"),
                moeda, atracoes, rs.getDouble("fuso"), tomada, rs.getDouble("lat"), rs.getDouble("lon"));
        InfoVoo voo = new InfoVoo(rs.getDouble("preco_passagem"), rs.getDouble("tempo_voo"),
                rs.getString("aeroporto_partida"), rs.getString("aeroporto_chegada"));
        return new GuiaTuristico(capital, voo);
    }

    private static String[] carregarAtracoes(Connection conn, int capitalId) throws SQLException {
        ArrayList<String> lista = new ArrayList<>();
        try (PreparedStatement stm = conn.prepareStatement(
                "SELECT nome FROM atracoes WHERE capital_id = ? ORDER BY ordem")) {
            stm.setInt(1, capitalId);
            try (ResultSet rs = stm.executeQuery()) {
                while (rs.next())
                    lista.add(rs.getString("nome"));
            }
        }
        return lista.toArray(new String[0]);
    }
}
