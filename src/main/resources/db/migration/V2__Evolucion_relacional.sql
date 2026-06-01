-- Evolución Relacional: Nuevos campos de capacidad y fecha

-- Añadir capacidad al recinto
ALTER TABLE site ADD COLUMN capacity INT DEFAULT 100 NOT NULL;

-- Añadir fecha al evento
ALTER TABLE events ADD COLUMN event_date DATE DEFAULT CURRENT_DATE NOT NULL;
