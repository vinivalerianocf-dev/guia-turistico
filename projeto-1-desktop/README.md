# Guia Turístico — Projeto I (desktop)

Primeira versão do Guia Turístico: um app desktop em Java, com telas em Swing feitas à mão (sem editor gráfico), que lê os dados de dez capitais de um banco MySQL por JDBC. Tem busca por nome, escolha pela lista, uma tabela com todas as capitais e um mapa-múndi com um botão para cada cidade.

## Como rodar

1. Baixe o [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (opção *Platform Independent*; o projeto usou a versão 8.4.0) e coloque o `.jar` na pasta `lib/`.
2. No MySQL Workbench, execute o `script_banco_dados.sql`.
3. Copie o `config.exemplo.properties` para `config.properties` e preencha o usuário e a senha do seu MySQL. O `config.properties` fica fora do Git.
4. Abra esta pasta no VS Code e rode `Interface.java`, que tem o método `main`.
