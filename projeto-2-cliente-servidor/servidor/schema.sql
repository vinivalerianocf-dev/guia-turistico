-- Guia Turistico - banco de dados (MySQL)
-- SCRIPT UNICO: serve para banco novo E para banco que ja existe. Rode inteiro, de uma vez.
--   * Banco novo: cria o banco, as tabelas, as 10 capitais e a conta do administrador.
--   * Banco que ja existe: NAO apaga nada. So acrescenta o que falta do Modo Administrador
--     (coluna admin, conta admin, ON DELETE CASCADE). Capitais, atracoes e usuarios continuam.
-- Pode ser rodado mais de uma vez sem erro.
-- Quer comecar do zero, apagando tudo? Rode antes, a mao: DROP DATABASE guia_turistico;

-- le este arquivo como UTF-8 (senao os acentos de "França", "Japão"... chegam corrompidos)
SET NAMES utf8mb4;

CREATE DATABASE IF NOT EXISTS guia_turistico
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE guia_turistico;

-- Banco novo? (a tabela capitais ainda nao existe) -> so nesse caso as 10 capitais sao inseridas no fim.
SET @banco_novo := (SELECT COUNT(*) = 0 FROM information_schema.TABLES
                    WHERE TABLE_SCHEMA = 'guia_turistico' AND TABLE_NAME = 'capitais');

-- ===================================================================== tabelas

CREATE TABLE IF NOT EXISTS capitais (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    nome              VARCHAR(100)  NOT NULL UNIQUE,
    pais              VARCHAR(100)  NOT NULL,
    idioma            VARCHAR(50)   NOT NULL,
    fuso              DOUBLE        NOT NULL,  -- UTC; aceita fracao (5.5 = UTC+5:30)
    moeda_nome        VARCHAR(50)   NOT NULL,
    moeda_conversao   DOUBLE        NOT NULL,
    tomada_tipo       VARCHAR(5)    NOT NULL,
    tomada_tensao     INT           NOT NULL,
    preco_passagem    DOUBLE        NOT NULL,
    tempo_voo         DOUBLE        NOT NULL,
    aeroporto_partida VARCHAR(150)  NOT NULL DEFAULT 'Aeroporto de Guarulhos (GRU)',
    aeroporto_chegada VARCHAR(150)  NOT NULL,
    lat               DOUBLE        NOT NULL,
    lon               DOUBLE        NOT NULL
);

-- remover uma capital apaga tambem as atracoes dela (ON DELETE CASCADE)
CREATE TABLE IF NOT EXISTS atracoes (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    capital_id  INT          NOT NULL,
    ordem       INT          NOT NULL,
    nome        VARCHAR(200) NOT NULL,
    CONSTRAINT fk_atracoes_capital
        FOREIGN KEY (capital_id) REFERENCES capitais(id)
        ON DELETE CASCADE
);

-- senha: cifrada com AES pelo servidor e guardada em hexadecimal (nunca em texto puro)
CREATE TABLE IF NOT EXISTS usuarios (
    id             INT AUTO_INCREMENT PRIMARY KEY,
    login          VARCHAR(50)  NOT NULL UNIQUE,
    nome           VARCHAR(100) NOT NULL,
    senha          VARCHAR(128) NOT NULL,
    data_cadastro  DATETIME     NOT NULL,
    ultimo_acesso  DATETIME     NULL,
    admin          BOOLEAN      NOT NULL DEFAULT FALSE  -- [ADMIN] TRUE = Modo Administrador
);

-- ===================================================================== [ADMIN] banco que ja existia
-- (num banco novo os dois passos abaixo nao fazem nada: as tabelas acima ja vem assim)

-- Permissao: coluna 'admin' em usuarios. Todos os usuarios atuais ficam como comuns (FALSE).
-- (o MySQL nao tem "ADD COLUMN IF NOT EXISTS", entao conferimos antes no information_schema)
SET @existe := (SELECT COUNT(*) FROM information_schema.COLUMNS
                WHERE TABLE_SCHEMA = 'guia_turistico' AND TABLE_NAME = 'usuarios' AND COLUMN_NAME = 'admin');
SET @cmd := IF(@existe = 0, 'ALTER TABLE usuarios ADD COLUMN admin BOOLEAN NOT NULL DEFAULT FALSE', 'DO 0');
PREPARE passo FROM @cmd;
EXECUTE passo;
DEALLOCATE PREPARE passo;

-- Gerenciamento das cidades: garante o ON DELETE CASCADE entre atracoes e capitais
-- (recria a chave estrangeira; os registros nao mudam).
SET @existe := (SELECT COUNT(*) FROM information_schema.TABLE_CONSTRAINTS
                WHERE CONSTRAINT_SCHEMA = 'guia_turistico' AND TABLE_NAME = 'atracoes'
                  AND CONSTRAINT_NAME = 'fk_atracoes_capital' AND CONSTRAINT_TYPE = 'FOREIGN KEY');
SET @cmd := IF(@existe = 1, 'ALTER TABLE atracoes DROP FOREIGN KEY fk_atracoes_capital', 'DO 0');
PREPARE passo FROM @cmd;
EXECUTE passo;
DEALLOCATE PREPARE passo;

ALTER TABLE atracoes
    ADD CONSTRAINT fk_atracoes_capital
        FOREIGN KEY (capital_id) REFERENCES capitais(id)
        ON DELETE CASCADE;

-- ===================================================================== dados iniciais (so banco novo)
-- Ficam primeiro em tabelas temporarias e so passam para as tabelas reais se @banco_novo = 1.
-- Assim, rodar de novo nao traz de volta uma capital que o administrador removeu.

CREATE TEMPORARY TABLE capitais_iniciais LIKE capitais;
CREATE TEMPORARY TABLE atracoes_iniciais LIKE atracoes;

INSERT INTO capitais_iniciais
    (id, nome, pais, idioma, fuso, moeda_nome, moeda_conversao,
     tomada_tipo, tomada_tensao, preco_passagem, tempo_voo, aeroporto_chegada, lat, lon)
VALUES
(1,  'Paris',            'França',      'Frances',   1, 'Euro',              5.7900, 'C', 230, 5500.00, 11.5, 'Aeroporto Charles de Gaulle (CDG)',       48.8566,    2.3522),
(2,  'Tokyo',            'Japão',       'Japones',   9, 'Iene',              0.0360, 'A', 100, 7800.00, 24.0, 'Aeroporto de Haneda (HND)',               35.6762,  139.6503),
(3,  'Roma',             'Itália',      'Italiano',  1, 'Euro',              5.7900, 'C', 230, 5200.00, 12.0, 'Aeroporto Fiumicino (FCO)',               41.9028,   12.4964),
(4,  'Brasilia',         'Brasil',      'Portugues',-3, 'Real',              1.0000, 'N', 220,  450.00,  1.7, 'Aeroporto JK (BSB)',                     -15.7939,  -47.8828),
(5,  'Lisboa',           'Portugal',    'Portugues', 0, 'Euro',              5.7900, 'C', 230, 4500.00,  9.5, 'Aeroporto Humberto Delgado (LIS)',        38.7223,   -9.1393),
(6,  'Buenos Aires',     'Argentina',   'Espanhol', -3, 'Peso Argentino',    0.0056, 'I', 220, 1800.00,  3.0, 'Aeroporto de Ezeiza (EZE)',              -34.6037,  -58.3816),
(7,  'Londres',          'Reino Unido', 'Ingles',    0, 'Libra',             6.4500, 'G', 230, 5800.00, 11.0, 'Aeroporto de Heathrow (LHR)',             51.5074,   -0.1278),
(8,  'Cairo',            'Egito',       'Arabe',     2, 'Libra Egipcia',     0.1100, 'C', 220, 6300.00, 15.0, 'Aeroporto Internacional do Cairo (CAI)',  30.0444,   31.2357),
(9,  'Sydney',           'Austrália',   'Ingles',   10, 'Dolar Australiano', 3.3500, 'I', 230, 9500.00, 27.0, 'Aeroporto de Kingsford Smith (SYD)',     -33.8688,  151.2093),
(10, 'Cidade do Mexico', 'México',      'Espanhol', -6, 'Peso Mexicano',     0.2900, 'A', 127, 3800.00, 10.5, 'Aeroporto Benito Juarez (MEX)',           19.4326,  -99.1332);

INSERT INTO atracoes_iniciais (capital_id, ordem, nome) VALUES
-- Paris
(1, 1, 'Torre Eiffel'),
(1, 2, 'Arco do Triunfo'),
(1, 3, 'Museu do Louvre'),
(1, 4, 'Notre Dame'),
(1, 5, 'Champs-Elysees'),
-- Tokyo
(2, 1, 'Templo Senso-ji'),
(2, 2, 'Cruzamento de Shibuya'),
(2, 3, 'Tokyo Skytree'),
(2, 4, 'Palacio Imperial'),
(2, 5, 'Akihabara'),
-- Roma
(3, 1, 'Coliseu'),
(3, 2, 'Vaticano'),
(3, 3, 'Fontana di Trevi'),
(3, 4, 'Pantheon'),
(3, 5, 'Foro Romano'),
-- Brasilia
(4, 1, 'Congresso Nacional'),
(4, 2, 'Catedral de Brasilia'),
(4, 3, 'Palacio do Planalto'),
(4, 4, 'Torre de TV'),
(4, 5, 'Pontao do Lago Sul'),
-- Lisboa
(5, 1, 'Torre de Belem'),
(5, 2, 'Mosteiro dos Jeronimos'),
(5, 3, 'Bairro de Alfama'),
(5, 4, 'Castelo Sao Jorge'),
(5, 5, 'Elevador Santa Justa'),
-- Buenos Aires
(6, 1, 'La Boca'),
(6, 2, 'Cemiterio Recoleta'),
(6, 3, 'Teatro Colon'),
(6, 4, 'Casa Rosada'),
(6, 5, 'Puerto Madero'),
-- Londres
(7, 1, 'Big Ben'),
(7, 2, 'London Eye'),
(7, 3, 'Torre de Londres'),
(7, 4, 'Buckingham Palace'),
(7, 5, 'British Museum'),
-- Cairo
(8, 1, 'Piramides de Gize'),
(8, 2, 'Esfinge'),
(8, 3, 'Museu Egipcio'),
(8, 4, 'Cidadela de Saladino'),
(8, 5, 'Bazar Khan el-Khalili'),
-- Sydney
(9, 1, 'Opera House'),
(9, 2, 'Harbour Bridge'),
(9, 3, 'Bondi Beach'),
(9, 4, 'Taronga Zoo'),
(9, 5, 'Darling Harbour'),
-- Cidade do Mexico
(10, 1, 'Zocalo'),
(10, 2, 'Museu de Antropologia'),
(10, 3, 'Teotihuacan'),
(10, 4, 'Xochimilco'),
(10, 5, 'Castelo de Chapultepec');

INSERT INTO capitais SELECT * FROM capitais_iniciais WHERE @banco_novo = 1;
INSERT INTO atracoes (capital_id, ordem, nome)
    SELECT capital_id, ordem, nome FROM atracoes_iniciais WHERE @banco_novo = 1 ORDER BY id;

DROP TEMPORARY TABLE capitais_iniciais;
DROP TEMPORARY TABLE atracoes_iniciais;

-- ===================================================================== [ADMIN] conta do administrador
-- Login: admin. Senha vazia de proposito: ela precisa ser cifrada com a chave AES (chave.simetrica),
-- que so o servidor tem. Ao iniciar, o servidor cifra a 'senha_admin' do config_servidor.txt
-- (padrao: admin123) e grava. Enquanto estiver vazia, ninguem entra com essa conta.
-- Se ja existir um usuario 'admin', ele vira administrador e a senha volta para a do config
-- (rodar o script de novo + reiniciar o servidor = trocar a senha do admin).
INSERT INTO usuarios (login, nome, senha, data_cadastro, admin)
VALUES ('admin', 'Administrador', '', NOW(), TRUE)
ON DUPLICATE KEY UPDATE admin = TRUE, senha = '';
