package org.eventify.configuration;

import org.eventify.Repository.EventRepository;
import org.eventify.Repository.SiteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Config {
    // dejar el método vacío o borrar la clase,
    // ya que Flyway se encargará de insertar los datos reales en V2__insert_data.sql
}
