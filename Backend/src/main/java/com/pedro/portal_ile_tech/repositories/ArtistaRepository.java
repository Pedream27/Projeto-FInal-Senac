package com.pedro.portal_ile_tech.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pedro.portal_ile_tech.model.entities.Artista;

import java.util.List;

public interface ArtistaRepository extends JpaRepository<Artista, Long> {

    List<Artista> findByAreaAtuacaoIgnoreCase(String areaAtuacao);
}
