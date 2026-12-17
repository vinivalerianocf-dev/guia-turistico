import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.sql.Connection;
import java.sql.SQLIntegrityConstraintViolationException;

// Conversa com UM cliente. Roda numa Thread propria, criada pelo Servidor a cada conexao.
public class AtendimentoCliente {

    // [ADMIN] Quem esta logado NESTA conexao. Cada cliente tem sua Thread e sua Sessao,
    // entao o login de um nao vale para o outro.
    private static class Sessao {
        String login; // null = ninguem logado ainda
    }

    public static void atender(Socket cliente) {
        String endereco = "" + cliente.getRemoteSocketAddress();
        Log.registrar("Cliente conectou: " + endereco);
        try {
            ObjectOutputStream saida = new ObjectOutputStream(cliente.getOutputStream());
            saida.flush();
            ObjectInputStream entrada = new ObjectInputStream(cliente.getInputStream());
            Sessao sessao = new Sessao();

            while (true) {
                Requisicao req = (Requisicao) entrada.readObject(); // espera o proximo pedido
                Resposta resp = processar(req, endereco, sessao);
                saida.writeObject(resp);  // sempre responde, senao o cliente fica esperando
                saida.flush();
                saida.reset();
            }
        } catch (EOFException e) {
            // cliente fechou a conexao normalmente
        } catch (Exception e) {
            Log.registrar("Erro na conexao com " + endereco + ": " + e.getMessage());
        } finally {
            try {
                cliente.close();
            } catch (IOException e) {
            }
            Log.registrar("Cliente desconectou: " + endereco);
        }
    }

    // [ADMIN] Pedido administrativo de quem nao e administrador (ex.: requisicao montada a mao).
    private static Resposta negar(String acao, Sessao sessao, String endereco) {
        Log.registrar("ACESSO NEGADO: " + acao + " por " + (sessao.login == null ? "(nao logado)" : sessao.login)
                + " (" + endereco + ")");
        return Resposta.falha("erro.permissao");
    }

    private static Resposta processar(Requisicao req, String endereco, Sessao sessao) {
        try (Connection conn = ConexaoBD.conectar()) {
            switch (req.tipo) {
                case Requisicao.LOGIN: {
                    Usuario usuario = RepositorioUsuarios.autenticar(conn, req.dados[0], req.dados[1]);
                    if (usuario == null) {
                        sessao.login = null;
                        Log.registrar("Login recusado: " + req.dados[0] + " (" + endereco + ")");
                        return Resposta.falha("erro.login.invalido");
                    }
                    sessao.login = usuario.login; // [ADMIN] a partir daqui o servidor sabe quem pede
                    Log.registrar("Login: " + usuario.login + (usuario.admin ? " [ADMIN]" : "") + " (" + endereco + ")");
                    return Resposta.sucesso(usuario);
                }
                case Requisicao.CADASTRAR: {
                    if (RepositorioUsuarios.existe(conn, req.dados[1]))
                        return Resposta.falha("erro.login.existe");
                    RepositorioUsuarios.cadastrar(conn, req.dados[0], req.dados[1], req.dados[2]);
                    Log.registrar("Novo usuario cadastrado: " + req.dados[1]);
                    return Resposta.sucesso(null);
                }
                case Requisicao.LISTAR_CAPITAIS:
                    return Resposta.sucesso(RepositorioCapitais.listarTodas(conn));

                case Requisicao.PESQUISAR: {
                    GuiaTuristico guia = RepositorioCapitais.pesquisar(conn, req.dados[0]);
                    if (guia == null)
                        return Resposta.falha("erro.capital.nao.encontrada");
                    return Resposta.sucesso(guia);
                }
                case Requisicao.CADASTRAR_CAPITAL: {
                    if (!RepositorioUsuarios.ehAdmin(conn, sessao.login)) // [ADMIN] validado no backend
                        return negar("cadastrar capital", sessao, endereco);
                    if (!RepositorioCapitais.dadosValidos(req.capital))
                        return Resposta.falha("erro.dados.invalidos");
                    if (RepositorioCapitais.existe(conn, req.capital.info_cidade.nome))
                        return Resposta.falha("erro.capital.existe");
                    RepositorioCapitais.inserir(conn, req.capital);
                    Log.registrar("Nova capital cadastrada: " + req.capital.info_cidade.nome
                            + " (" + req.capital.info_cidade.lat + ", " + req.capital.info_cidade.lon + ") por " + endereco);
                    return Resposta.sucesso(null);
                }
                case Requisicao.REMOVER_CAPITAL: { // [NOVO - ADMIN]
                    if (!RepositorioUsuarios.ehAdmin(conn, sessao.login))
                        return negar("remover capital", sessao, endereco);
                    if (req.dados.length < 1 || !RepositorioCapitais.remover(conn, req.dados[0]))
                        return Resposta.falha("erro.capital.nao.encontrada");
                    Log.registrar("Capital removida: " + req.dados[0] + " por " + sessao.login + " (" + endereco + ")");
                    return Resposta.sucesso(null);
                }
                default:
                    return Resposta.falha("erro.servidor");
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            // dois clientes cadastrando a mesma capital ao mesmo tempo: o UNIQUE do banco barra o segundo
            return Resposta.falha("erro.capital.existe");
        } catch (Exception e) {
            Log.registrar("Erro ao processar requisicao " + req.tipo + ": " + e.getMessage());
            return Resposta.falha("erro.servidor");
        }
    }
}
