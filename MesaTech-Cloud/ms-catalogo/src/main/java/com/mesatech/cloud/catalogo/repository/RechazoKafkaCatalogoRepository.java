package com.mesatech.cloud.catalogo.repository;

import com.mesatech.cloud.catalogo.entity.RechazoKafkaCatalogo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RechazoKafkaCatalogoRepository extends JpaRepository<RechazoKafkaCatalogo, Long> {
    List<RechazoKafkaCatalogo> findAllByOrderByIdDesc();
}
