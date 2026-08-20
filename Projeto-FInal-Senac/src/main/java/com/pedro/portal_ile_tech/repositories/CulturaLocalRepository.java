package com.pedro.portal_ile_tech.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pedro.portal_ile_tech.model.entities.CulturaLocal;
import com.pedro.portal_ile_tech.model.enuns.Categoria;

import java.util.List;

public interface CulturaLocalRepository extends JpaRepository<CulturaLocal, Long> {

    List<CulturaLocal> findByCategoriaOrderByDataPublicacaoDesc(Categoria categoria);

    List<CulturaLocal> findByAutor_IdOrderByDataPublicacaoDesc(Long autorId);

    List<CulturaLocal> findAllByOrderByDataPublicacaoDesc();
}