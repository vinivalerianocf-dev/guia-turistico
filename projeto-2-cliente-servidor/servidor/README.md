# Guia Turístico — Servidor (Projeto II)

Aplicativo do **servidor**: aceita os clientes por socket (uma thread por cliente) e é o único que acessa o MySQL, via JDBC. O cliente fica na pasta [`../cliente`](../cliente).

## Como rodar

1. **Driver:** baixe o [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (opção *Platform Independent*; o projeto usou a versão 8.4.0) e coloque o `.jar` na pasta `lib/`. Ele não vem no repositório.
2. **Banco:** rode o `schema.sql` no MySQL (pelo Workbench, por exemplo), inteiro, de uma vez.
   - Banco novo: cria o banco `guia_turistico`, as tabelas, as 10 capitais e a conta do administrador.
   - Banco que já existe: não apaga nada; só acrescenta o que falta do Modo Administrador.
   - Para começar do zero, rode antes `DROP DATABASE guia_turistico;`.
3. **Configuração:** copie o `config_servidor.exemplo.txt` para `config_servidor.txt` e preencha a porta, o endereço, o usuário e a senha do MySQL e a senha inicial do admin.
4. **Servidor:** abra esta pasta no VS Code e rode `Servidor.java`. Ele precisa estar ligado antes dos clientes.

## Modo Administrador

- Login: `admin`. Senha: a `senha_admin` do `config_servidor.txt` (o padrão do código, `admin123`, serve só para demonstração).
- Só o administrador cadastra e remove capitais. O servidor confere no banco, a cada pedido, se quem fez login naquela conexão é admin; se não for, recusa e grava `ACESSO NEGADO` no log.
- Para trocar a senha do admin: mude `senha_admin`, rode o `schema.sql` de novo e reinicie o servidor.

## Arquivos que o servidor usa

| Arquivo | Para que serve |
|---|---|
| `config_servidor.txt` | Porta, acesso ao MySQL e senha inicial do admin. Criado com valores padrão se não existir. |
| `chave.simetrica` | Chave AES que cifra as senhas. Gerada na primeira execução. **Não apague:** sem ela, as senhas já cadastradas deixam de conferir. |
| `log_servidor.txt` | Conexões, logins, cadastros, remoções e erros, com data e hora. |
| `schema.sql` | Script único do banco. |

Os três primeiros são criados na sua máquina e ficam fora do Git (veja o `.gitignore`), porque guardam senhas, a chave de criptografia e o log.
