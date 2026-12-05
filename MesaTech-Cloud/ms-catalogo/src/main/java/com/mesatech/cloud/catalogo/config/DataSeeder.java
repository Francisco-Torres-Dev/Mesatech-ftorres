package com.mesatech.cloud.catalogo.config;

import com.mesatech.cloud.catalogo.entity.Categoria;
import com.mesatech.cloud.catalogo.entity.Prioridad;
import com.mesatech.cloud.catalogo.repository.CategoriaRepository;
import com.mesatech.cloud.catalogo.repository.PrioridadRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedCatalogo(CategoriaRepository catRepo, PrioridadRepository priRepo) {
        return args -> {
            if (catRepo.count() == 0) {
                catRepo.save(crearCat("Hardware", "Fallas de equipos y periféricos"));
                catRepo.save(crearCat("Software", "Errores de aplicaciones y sistemas"));
                catRepo.save(crearCat("Redes", "Problemas de conectividad y enrutamiento"));
            }
            if (priRepo.count() == 0) {
                priRepo.save(crearPri("BAJA", 1));
                priRepo.save(crearPri("MEDIA", 2));
                priRepo.save(crearPri("ALTA", 3));
                priRepo.save(crearPri("CRITICA", 4));
            }
        };
    }

    private Categoria crearCat(String nombre, String desc) {
        Categoria c = new Categoria();
        c.setNombre(nombre);
        c.setDescripcion(desc);
        c.setActivo(true);
        return c;
    }

    private Prioridad crearPri(String nombre, int nivel) {
        Prioridad p = new Prioridad();
        p.setNombre(nombre);
        p.setNivel(nivel);
        p.setActivo(true);
        return p;
    }
}
