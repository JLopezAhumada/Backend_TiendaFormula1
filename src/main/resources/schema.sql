-- Fotos adicionales de cada producto (la principal sigue en productos.imagen).
-- Se crea sola al arrancar si no existe, así no hay que correr nada a mano en Supabase.
CREATE TABLE IF NOT EXISTS producto_imagenes (
    producto_id BIGINT  NOT NULL REFERENCES productos(id) ON DELETE CASCADE,
    orden       INTEGER NOT NULL,
    url         TEXT    NOT NULL,
    PRIMARY KEY (producto_id, orden)
);
