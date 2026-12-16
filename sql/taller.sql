-- Ejecutar conectado con el usuario de la aplicación (F5)
CREATE TABLE cliente (
  rut VARCHAR2(12) PRIMARY KEY,
  nombre VARCHAR2(80 CHAR) NOT NULL
);
CREATE TABLE vehiculo (
  patente VARCHAR2(8) PRIMARY KEY,
  tipo VARCHAR2(4) NOT NULL CHECK (tipo IN ('Auto','Moto')),
  marca VARCHAR2(40 CHAR) NOT NULL,
  rut VARCHAR2(12) NOT NULL REFERENCES cliente(rut)
);
CREATE TABLE mecanico (
  id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  nombre VARCHAR2(80 CHAR) NOT NULL
);
CREATE TABLE orden (
  id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  patente VARCHAR2(8) NOT NULL REFERENCES vehiculo(patente),
  mecanico_id NUMBER NOT NULL REFERENCES mecanico(id),
  cerrada NUMBER(1) DEFAULT 0 NOT NULL CHECK (cerrada IN (0,1))
);
CREATE TABLE servicio (
  id NUMBER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
  orden_id NUMBER NOT NULL REFERENCES orden(id) ON DELETE CASCADE,
  nombre VARCHAR2(80 CHAR) NOT NULL,
  precio NUMBER(9) NOT NULL CHECK (precio > 0)
);
INSERT INTO mecanico (nombre) VALUES ('Ana Rojas');
INSERT INTO mecanico (nombre) VALUES ('Luis Soto');
COMMIT;
