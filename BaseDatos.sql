CREATE DATABASE db_clientes;
CREATE DATABASE db_cuentas;

\c db_clientes;

CREATE TABLE IF NOT EXISTS clientes (
    id BIGSERIAL PRIMARY KEY,
    nombre VARCHAR(100) NOT NULL,
    genero VARCHAR(20),
    edad INTEGER,
    identificacion VARCHAR(20) NOT NULL,
    direccion VARCHAR(200),
    telefono VARCHAR(20),
    clienteid VARCHAR(50) UNIQUE NOT NULL,
    contrasena VARCHAR(100) NOT NULL,
    estado BOOLEAN DEFAULT TRUE
);

INSERT INTO clientes (nombre, genero, edad, identificacion, direccion, telefono, clienteid, contrasena, estado)
VALUES
    ('Jose Lema', 'Masculino', 30, '1234567890', 'Otavalo sn y principal', '098254785', 'joselema', '1234', true),
    ('Marianela Montalvo', 'Femenino', 28, '0987654321', 'Amazonas y NNUU', '097548965', 'marianelamontalvo', '5678', true),
    ('Juan Osorio', 'Masculino', 35, '1122334455', '13 de junio y equinoccial', '098874587', 'juanosorio', '1245', true);

\c db_cuentas;

CREATE TABLE IF NOT EXISTS cuentas (
    id BIGSERIAL PRIMARY KEY,
    numero_cuenta VARCHAR(20) UNIQUE NOT NULL,
    tipo_cuenta VARCHAR(20) NOT NULL,
    saldo_inicial DOUBLE PRECISION DEFAULT 0,
    saldo_disponible DOUBLE PRECISION DEFAULT 0,
    estado BOOLEAN DEFAULT TRUE,
    cliente_id BIGINT NOT NULL
);

CREATE TABLE IF NOT EXISTS movimientos (
    id BIGSERIAL PRIMARY KEY,
    fecha TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    tipo_movimiento VARCHAR(20) NOT NULL,
    valor DOUBLE PRECISION NOT NULL,
    saldo DOUBLE PRECISION NOT NULL,
    cuenta_id BIGINT NOT NULL,
    CONSTRAINT fk_movimiento_cuenta FOREIGN KEY (cuenta_id) REFERENCES cuentas(id)
);

INSERT INTO cuentas (numero_cuenta, tipo_cuenta, saldo_inicial, saldo_disponible, estado, cliente_id)
VALUES
    ('478758', 'Ahorros', 2000, 2000, true, 1),
    ('225487', 'Corriente', 100, 100, true, 2),
    ('495878', 'Ahorros', 0, 0, true, 3),
    ('496825', 'Ahorros', 540, 540, true, 2);
