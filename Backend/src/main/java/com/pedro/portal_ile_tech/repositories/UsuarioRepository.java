package com.pedro.portal_ile_tech.repositories;


import org.springframework.data.jpa.repository.JpaRepository;

import com.pedro.portal_ile_tech.model.entities.Usuario;

import java.util.Optional;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {

    Optional<Usuario> findByEmail(String email);

    boolean existsByEmail(String email);
}
