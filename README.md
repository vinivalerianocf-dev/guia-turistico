# Guia Turístico

Sistema em Java com informações de viagem sobre dez capitais: idioma, moeda, fuso horário, tipo de tomada, voo saindo de São Paulo e pontos turísticos. Projeto em grupo da disciplina Linguagem de Programação I (ECM251), do Instituto Mauá de Tecnologia, feito ao longo de 2026 com o Prof. Robson Calvetti.

<p align="center"><img src="docs/idiomas.png" alt="Interface em inglês, com o menu de idiomas aberto no Modo Administrador" width="720"></p>

## As duas versões

O projeto teve duas etapas, e as duas estão neste repositório:

| Pasta | Versão |
|---|---|
| [`projeto-1-desktop/`](projeto-1-desktop) | **Projeto I (1º semestre):** app desktop com telas em Swing feitas à mão, banco MySQL acessado por JDBC e um mapa-múndi com um botão para cada capital |
| [`projeto-2-cliente-servidor/`](projeto-2-cliente-servidor) | **Projeto II (2º semestre):** o mesmo guia transformado num sistema cliente-servidor |

No Projeto II:

- o servidor atende vários clientes ao mesmo tempo, com uma thread por conexão, e é o único que acessa o banco;
- cliente e servidor trocam objetos serializados por socket;
- há login e cadastro, com as senhas guardadas cifradas com AES;
- a interface funciona em português, inglês, espanhol, francês e italiano, com `ResourceBundle`;
- uma calculadora de viagem mostra a hora de chegada no fuso do destino;
- o mapa posiciona as cidades pela latitude e pela longitude reais (projeção de Miller);
- o modo administrador cadastra e remove capitais, e o servidor confere a permissão a cada pedido;
- o roteiro de uma capital pode ser exportado em `.txt`, e o servidor registra as atividades num log.

<p align="center"><img src="docs/capitais.png" alt="Tela Ver todas, com a tabela das capitais cadastradas" width="720"></p>

## Arquitetura do Projeto II

<p align="center"><img src="docs/arquitetura.png" alt="Arquitetura: clientes em Swing, servidor com uma thread por cliente e banco MySQL" width="720"></p>

O cliente cuida só das telas e não tem SQL: ele manda uma `Requisicao` pelo socket e espera a `Resposta`. O servidor lê a configuração, gera a chave de criptografia na primeira execução, abre o `ServerSocket` e cria uma thread para cada cliente. Todo acesso ao banco usa `PreparedStatement`, e o cadastro de uma capital com as suas atrações roda numa transação.

## Tecnologias

Java · Swing · MySQL · JDBC (MySQL Connector/J) · Sockets e threads · AES (`javax.crypto`) · `ResourceBundle` · VS Code

## Como rodar o Projeto II

Pré-requisitos: JDK 21, VS Code com o Extension Pack for Java, MySQL 8 e MySQL Workbench.

1. Baixe o [MySQL Connector/J](https://dev.mysql.com/downloads/connector/j/) (opção *Platform Independent*; o projeto usou a versão 8.4.0) e coloque o `.jar` em `projeto-2-cliente-servidor/servidor/lib/`.
2. No MySQL Workbench, execute `servidor/schema.sql` inteiro. Ele cria o banco `guia_turistico`, as tabelas, as dez capitais e a conta do administrador.
3. Copie `servidor/config_servidor.exemplo.txt` para `servidor/config_servidor.txt` e preencha o usuário e a senha do MySQL e a senha inicial do administrador.
4. Abra a pasta `servidor` no VS Code e rode `Servidor.java`. Ele precisa estar ligado antes dos clientes.
5. Abra a pasta `cliente` em outra janela do VS Code e rode `Cliente.java`. Crie uma conta ou entre como `admin`.

Os READMEs do [servidor](projeto-2-cliente-servidor/servidor) e do [cliente](projeto-2-cliente-servidor/cliente) têm mais detalhes, e o do [Projeto I](projeto-1-desktop) explica como rodar a versão desktop.

## Limitações

- Os outros clientes só veem uma capital nova ou removida quando entram de novo.
- A senha viaja pela rede sem criptografia; a cifra protege a senha guardada no banco.
- Não há tela para trocar a senha do administrador.
- A especificação pedia criptografia, então as senhas são cifradas com AES, que é reversível. Num sistema em produção, o indicado seria guardar só um hash da senha, com bcrypt ou Argon2, por exemplo.

## Equipe

- André Malki Pessôa
- Matheus Abrarpour
- Nicolas Kenzo Hayashida
- Vinícius Valeriano de Castro Ferreira

Minha parte foi a interface gráfica, a internacionalização, a comunicação entre o cliente e o servidor, o banco de dados e as datas.

As classes `CryptoAES` e `Impressora` vêm do material de aula da disciplina (TP17, Prof. Robson Calvetti). Os dados das capitais foram pesquisados nos sites da Decolar, da LATAM e do Trivago.
