-- Datos 100% ficticios para laboratorio local.
DROP TABLE IF EXISTS usuarios;

CREATE TABLE usuarios (
    id            INT          PRIMARY KEY AUTO_INCREMENT,
    -- Sin UNIQUE a propósito: permite un username repetido para la demo.
    username      VARCHAR(50)  NOT NULL,
    email         VARCHAR(100) NOT NULL,
    rol           VARCHAR(20)  NOT NULL,
    -- Campo "sensible" SOLO para la demo: representa un dato privado que una
    -- búsqueda por nombre jamás debería exponer. Todos los valores son ficticios.
    info_sensible VARCHAR(100) NOT NULL
);

INSERT INTO usuarios (username, email, rol, info_sensible) VALUES ('alice', 'alice@lab.local', 'ADMIN',   'Salario ficticio: 5.000.000');
INSERT INTO usuarios (username, email, rol, info_sensible) VALUES ('bob',   'bob@lab.local',   'USER',    'Diagnostico ficticio: ninguno');
INSERT INTO usuarios (username, email, rol, info_sensible) VALUES ('carol', 'carol@lab.local', 'USER',    'Direccion ficticia: Calle Falsa 123');
INSERT INTO usuarios (username, email, rol, info_sensible) VALUES ('dave',  'dave@lab.local',  'AUDITOR', 'Observacion interna ficticia');
-- Usuario repetido: mismo username 'bob', pero otra cuenta (rol y datos distintos).
INSERT INTO usuarios (username, email, rol, info_sensible) VALUES ('bob',   'bob.admin@lab.local', 'ADMIN', 'Salario ficticio: 9.000.000');
