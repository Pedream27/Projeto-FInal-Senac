package com.pedro.portal_ile_tech.repositories;



import org.springframework.data.jpa.repository.JpaRepository;

import com.pedro.portal_ile_tech.model.entities.EntidadeBase;
import com.pedro.portal_ile_tech.model.enuns.TipoEntidade;

import java.util.List;

public interface EntidadeBaseRepository extends JpaRepository<EntidadeBase, Long> {


    List<EntidadeBase> findByTipo(TipoEntidade tipo);

    List<EntidadeBase> findByDono_Id(Long usuarioId);

    List<EntidadeBase> findByVerificadoFalse();
}
