DROP DATABASE IF EXISTS guia_turistico;

CREATE DATABASE guia_turistico
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE guia_turistico;


CREATE TABLE capitais (
    id                INT AUTO_INCREMENT PRIMARY KEY,
    nome              VARCHAR(100)  NOT NULL UNIQUE,
    idioma            VARCHAR(50)   NOT NULL,
    fuso              INT           NOT NULL,
    moeda_nome        VARCHAR(50)   NOT NULL,
    moeda_conversao   DOUBLE        NOT NULL,
    tomada_tipo       VARCHAR(5)    NOT NULL,
    tomada_tensao     INT           NOT NULL,
    preco_passagem    DOUBLE        NOT NULL,
    tempo_voo         DOUBLE        NOT NULL,
    aeroporto_partida VARCHAR(150)  NOT NULL DEFAULT 'Aeroporto de Guarulhos (GRU)',
    aeroporto_chegada VARCHAR(150)  NOT NULL
);

CREATE TABLE atracoes (
    id          INT AUTO_INCREMENT PRIMARY KEY,
    capital_id  INT          NOT NULL,
    ordem       INT          NOT NULL,
    nome        VARCHAR(200) NOT NULL,
    CONSTRAINT fk_atracoes_capital
        FOREIGN KEY (capital_id) REFERENCES capitais(id)
        ON DELETE CASCADE
);

INSERT INTO capitais
    (id, nome, idioma, fuso, moeda_nome, moeda_conversao,
     tomada_tipo, tomada_tensao, preco_passagem, tempo_voo, aeroporto_chegada)
VALUES
(1,  'Paris',            'Frances',   1, 'Euro',              5.7900, 'C', 230, 5500.00, 11.5, 'Aeroporto Charles de Gaulle (CDG)'),
(2,  'Tokyo',            'Japones',   9, 'Iene',              0.0360, 'A', 100, 7800.00, 24.0, 'Aeroporto de Haneda (HND)'),
(3,  'Roma',             'Italiano',  1, 'Euro',              5.7900, 'C', 230, 5200.00, 12.0, 'Aeroporto Fiumicino (FCO)'),
(4,  'Brasilia',         'Portugues',-3, 'Real',              1.0000, 'N', 220,  450.00,  1.7, 'Aeroporto JK (BSB)'),
(5,  'Lisboa',           'Portugues', 0, 'Euro',              5.7900, 'C', 230, 4500.00,  9.5, 'Aeroporto Humberto Delgado (LIS)'),
(6,  'Buenos Aires',     'Espanhol', -3, 'Peso Argentino',    0.0056, 'I', 220, 1800.00,  3.0, 'Aeroporto de Ezeiza (EZE)'),
(7,  'Londres',          'Ingles',    0, 'Libra',             6.4500, 'G', 230, 5800.00, 11.0, 'Aeroporto de Heathrow (LHR)'),
(8,  'Cairo',            'Arabe',     2, 'Libra Egipcia',     0.1100, 'C', 220, 6300.00, 15.0, 'Aeroporto Internacional do Cairo (CAI)'),
(9,  'Sydney',           'Ingles',   10, 'Dolar Australiano', 3.3500, 'I', 230, 9500.00, 27.0, 'Aeroporto de Kingsford Smith (SYD)'),
(10, 'Cidade do Mexico', 'Espanhol', -6, 'Peso Mexicano',     0.2900, 'A', 127, 3800.00, 10.5, 'Aeroporto Benito Juarez (MEX)');

INSERT INTO atracoes (capital_id, ordem, nome) VALUES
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


