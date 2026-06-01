-- Tabla: site
CREATE TABLE site (
    id         BIGINT AUTO_INCREMENT PRIMARY KEY,
    site_name  VARCHAR(150) NOT NULL,
    address    VARCHAR(40)  NOT NULL,
    city       VARCHAR(100) NOT NULL,
    is_active  BOOLEAN DEFAULT TRUE NOT NULL
);

-- Tabla: category
CREATE TABLE category (
    id          BIGINT AUTO_INCREMENT PRIMARY KEY,
    category    VARCHAR(60)  NOT NULL,
    description VARCHAR(500) NOT NULL,
    is_active   BOOLEAN DEFAULT TRUE NOT NULL
);

-- Tabla: events
CREATE TABLE events (
    id        BIGINT AUTO_INCREMENT PRIMARY KEY,
    name      VARCHAR(60) NOT NULL,
    site_id   BIGINT NOT NULL,
    is_active BOOLEAN DEFAULT TRUE NOT NULL,
    CONSTRAINT fk_events_site FOREIGN KEY (site_id) REFERENCES site(id)
);

-- Tabla: event_category (relación ManyToMany)
CREATE TABLE event_category (
    event_id    BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    PRIMARY KEY (event_id, category_id),
    CONSTRAINT fk_ec_event    FOREIGN KEY (event_id)    REFERENCES events(id),
    CONSTRAINT fk_ec_category FOREIGN KEY (category_id) REFERENCES category(id)
);
