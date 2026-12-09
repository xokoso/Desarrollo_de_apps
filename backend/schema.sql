CREATE TABLE usuarios (
  id INT AUTO_INCREMENT PRIMARY KEY,
  username VARCHAR(100) UNIQUE,
  password VARCHAR(255),
  nombre_completo VARCHAR(150),
  rol VARCHAR(50),
  telefono VARCHAR(30)
);

CREATE TABLE alertas (
  id INT AUTO_INCREMENT PRIMARY KEY,
  cuartel VARCHAR(100),
  tipo_evento VARCHAR(100),
  valor VARCHAR(100),
  fecha VARCHAR(50),
  observaciones TEXT
);

CREATE TABLE sensores (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100),
  cuartel VARCHAR(100),
  valor VARCHAR(50),
  unidad VARCHAR(30),
  estado VARCHAR(50)
);

CREATE TABLE actuadores (
  id INT AUTO_INCREMENT PRIMARY KEY,
  nombre VARCHAR(100),
  activo TINYINT(1)
);

INSERT INTO sensores (nombre, cuartel, valor, unidad, estado) VALUES
('Humedad suelo','Norte','71','%','OK'),
('Humedad suelo','Central','68','%','OK'),
('Humedad suelo','Sur','64','%','OK'),
('Humedad suelo','Poniente','52','%','En mantención'),
('Temperatura','Norte','2,1','°C','OK'),
('Temperatura','Central','5,8','°C','OK'),
('Temperatura','Sur','6,2','°C','OK'),
('Temperatura','Poniente','5,4','°C','OK'),
('Humedad relativa','Predio','45','%','OK'),
('Radiación solar','Predio','182',' W/m²','OK'),
('Nivel de estanque','Estanque','78','%','OK'),
('Caudal','Principal','12',' L/s','OK'),
('Caudal','Poniente','0',' L/s','Error');

INSERT INTO actuadores (nombre, activo) VALUES
('Bomba Principal',1),('Electroválvulas',1),('Anti-Heladas',0);
