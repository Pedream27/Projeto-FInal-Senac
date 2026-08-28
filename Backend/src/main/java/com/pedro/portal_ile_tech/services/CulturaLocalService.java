package com.pedro.portal_ile_tech.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.pedro.portal_ile_tech.config.security.UsuarioDetailsImpl;
import com.pedro.portal_ile_tech.exeception.ResourceNotFoundException;
import com.pedro.portal_ile_tech.model.entities.CulturaLocal;
import com.pedro.portal_ile_tech.model.entities.Usuario;
import com.pedro.portal_ile_tech.model.enuns.Categoria;
import com.pedro.portal_ile_tech.model.enuns.Papel;
import com.pedro.portal_ile_tech.repositories.CulturaLocalRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CulturaLocalService {

    private final CulturaLocalRepository culturaLocalRepository;
    private final UsuarioService usuarioService;

    @Transactional(readOnly = true)
    public List<CulturaLocal> listarTodos() {
        return culturaLocalRepository.findAllByOrderByDataPublicacaoDesc();
    }

    @Transactional(readOnly = true)
    public List<CulturaLocal> listarPorCategoria(Categoria categoria) {
        return culturaLocalRepository.findByCategoriaOrderByDataPublicacaoDesc(categoria);
    }

    @Transactional(readOnly = true)
    public CulturaLocal buscarPorId(Long id) {
        return culturaLocalRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Artigo não encontrado: " + id));
    }

    @Transactional
    public CulturaLocal criar(Long autorId, CulturaLocal artigo) {
        Usuario autor = usuarioService.buscarPorId(autorId);
        artigo.setAutor(autor);
        return culturaLocalRepository.save(artigo);
    }

    @Transactional
    public CulturaLocal atualizar(Long id, CulturaLocal dados, UsuarioDetailsImpl usuarioLogado) {
        CulturaLocal artigo = buscarPorId(id);
        verificarAutorOuModerador(artigo, usuarioLogado);
        artigo.setTitulo(dados.getTitulo());
        artigo.setConteudo(dados.getConteudo());
        artigo.setCategoria(dados.getCategoria());
        return culturaLocalRepository.save(artigo);
    }

    @Transactional
    public void remover(Long id, UsuarioDetailsImpl usuarioLogado) {
        CulturaLocal artigo = buscarPorId(id);
        verificarAutorOuModerador(artigo, usuarioLogado);
        culturaLocalRepository.delete(artigo);
    }

    private void verificarAutorOuModerador(CulturaLocal artigo, UsuarioDetailsImpl usuarioLogado) {
        boolean ehAutor = artigo.getAutor().getId().equals(usuarioLogado.getId());
        boolean ehModerador = usuarioLogado.getPapel() == Papel.MODERADOR;
        if (!ehAutor && !ehModerador) {
            throw new AccessDeniedException("Apenas o autor do artigo ou um moderador pode fazer isso.");
        }
    }
}