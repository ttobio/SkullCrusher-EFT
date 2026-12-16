CREATE TABLE IF NOT EXISTS clientes (

    rut TEXT PRIMARY KEY,
    nombre_completo TEXT NOT NULL,
    telefono TEXT NOT NULL
);

CREATE TABLE IF NOT EXISTS motos (

    codigo TEXT PRIMARY KEY,
    tipo TEXT NOT NULL,
    marca TEXT NOT NULL,
    modelo TEXT NOT NULL,
    anio INTEGER NOT NULL,
    cilindrada INTEGER NOT NULL,
    precio_base REAL NOT NULL,
    estado TEXT NOT NULL,
    velocidad_maxima INTEGER,
    tiene_abs_pro INTEGER,
    tipo_manillar TEXT,
    tiene_alforjas_cuero INTEGER,
    ruta_imagen TEXT,
    ruta_audio TEXT,
    rut_cliente TEXT NOT NULL,
    FOREIGN KEY (rut_cliente) REFERENCES clientes(rut)
);