# Guia Turístico — Cliente (Projeto II)

Aplicativo do **cliente**: só as telas (Swing feito à mão). Não acessa o banco; pede tudo ao servidor por socket. O servidor fica na pasta [`../servidor`](../servidor).

## Como rodar

1. Ligue o servidor primeiro (veja o README do servidor).
2. Abra esta pasta no VS Code e rode `Cliente.java`.
3. Na primeira execução, o cliente cria o `config_cliente.txt` com o servidor em `127.0.0.1`, a porta `4000` e o idioma `pt_BR`. Se o servidor estiver em outro computador, troque o IP nesse arquivo. A porta precisa ser a mesma do `config_servidor.txt`.
4. Crie uma conta em **Criar conta** e entre. Para o Modo Administrador, entre com `admin` e a senha definida no servidor.

## O que o cliente faz

- Login e cadastro com senha (`JPasswordField`).
- Telas Início, Busca por nome, Escolher da lista (com calculadora de viagem), Ver todas (`JTable`) e Mapa.
- Menus Arquivo, Exibir, Idioma e Ajuda; o administrador tem também o menu Administrador.
- Cinco idiomas, trocados pelo menu ou na tela de login.
- Exportar o roteiro de uma capital para um arquivo `.txt`.
- Modo Administrador: cadastrar uma capital (com latitude e longitude reais, posicionada no mapa por cálculo) e remover capitais.
