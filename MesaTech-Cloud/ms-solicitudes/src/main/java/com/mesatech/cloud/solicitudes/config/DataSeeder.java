package com.mesatech.cloud.solicitudes.config;

import com.mesatech.cloud.solicitudes.entity.Categoria;
import com.mesatech.cloud.solicitudes.entity.Prioridad;
import com.mesatech.cloud.solicitudes.repository.CategoriaRepository;
import com.mesatech.cloud.solicitudes.repository.PrioridadRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedSolicitudes(CategoriaRepository catRepo, PrioridadRepository priRepo) {
        return args -> {
            if (catRepo.count() == 0) {
                catRepo.save(crearCat(1L, "Hardware", "Fallas de equipos y periféricos"));
                catRepo.save(crearCat(2L, "Software", "Errores de aplicaciones y sistemas"));
                catRepo.save(crearCat(3L, "Redes", "Problemas de conectividad y enrutamiento"));
            }
            if (priRepo.count() == 0) {
                priRepo.save(crearPri(1L, "BAJA", 1));
                priRepo.save(crearPri(2L, "MEDIA", 2));
                priRepo.save(crearPri(3L, "ALTA", 3));
                priRepo.save(crearPri(4L, "CRITICA", 4));
            }
        };
    }

    private Categoria crearCat(Long id, String nombre, String desc) {
        Categoria c = new Categoria();
        c.setId(id);
        c.setNombre(nombre);
        c.setDescripcion(desc);
        c.setActivo(true);
        return c;
    }

    private Prioridad crearPri(Long id, String nombre, int nivel) {
        Prioridad p = new Prioridad();
        p.setId(id);
        p.setNombre(nombre);
        p.setNivel(nivel);
        p.setActivo(true);
        return p;
    }
}
