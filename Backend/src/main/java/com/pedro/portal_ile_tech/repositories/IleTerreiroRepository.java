package com.pedro.portal_ile_tech.repositories;



import org.springframework.data.jpa.repository.JpaRepository;

import com.pedro.portal_ile_tech.model.entities.IleTerreiro;

import java.util.List;

public interface IleTerreiroRepository extends JpaRepository<IleTerreiro, Long> {

    List<IleTerreiro> findByNacaoTradicaoIgnoreCase(String nacaoTradicao);

    List<IleTerreiro> findByVerificadoTrue();
}