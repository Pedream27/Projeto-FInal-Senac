package com.pedro.portal_ile_tech.repositories;

import org.springframework.data.jpa.repository.JpaRepository;

import com.pedro.portal_ile_tech.model.entities.Evento;

import java.time.LocalDateTime;
import java.util.List;

public interface EventoRepository extends JpaRepository<Evento, Long> {

    // Agenda pública: próximos eventos ordenados por data
    List<Evento> findByDataHoraAfterOrderByDataHoraAsc(LocalDateTime agora);

    List<Evento> findByEntidade_IdOrderByDataHoraAsc(Long entidadeId);
}