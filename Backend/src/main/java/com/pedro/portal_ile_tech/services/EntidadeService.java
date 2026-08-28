package com.pedro.portal_ile_tech.services;


import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.pedro.portal_ile_tech.config.security.UsuarioDetailsImpl;
import com.pedro.portal_ile_tech.exeception.ResourceNotFoundException;
import com.pedro.portal_ile_tech.model.entities.Artista;
import com.pedro.portal_ile_tech.model.entities.EntidadeBase;
import com.pedro.portal_ile_tech.model.entities.IleTerreiro;
import com.pedro.portal_ile_tech.model.entities.Usuario;
import com.pedro.portal_ile_tech.model.enuns.Papel;
import com.pedro.portal_ile_tech.model.enuns.TipoEntidade;
import com.pedro.portal_ile_tech.repositories.ArtistaRepository;
import com.pedro.portal_ile_tech.repositories.EntidadeBaseRepository;
import com.pedro.portal_ile_tech.repositories.IleTerreiroRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EntidadeService {

    private final EntidadeBaseRepository entidadeBaseRepository;
    private final IleTerreiroRepository ileTerreiroRepository;
    private final ArtistaRepository artistaRepository;
    private final UsuarioService usuarioService;
    private final FileStorageService fileStorageService;

    @Transactional(readOnly = true)
    public List<EntidadeBase> listarTodas() {
        return entidadeBaseRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<EntidadeBase> listarPorTipo(TipoEntidade tipo) {
        return entidadeBaseRepository.findByTipo(tipo);
    }

    @Transactional(readOnly = true)
    public List<EntidadeBase> listarPendentesDeVerificacao() {
        return entidadeBaseRepository.findByVerificadoFalse();
    }

    @Transactional(readOnly = true)
    public EntidadeBase buscarPorId(Long id) {
        return entidadeBaseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Perfil cultural não encontrado: " + id));
    }

    @Transactional
    public IleTerreiro criarIleTerreiro(Long usuarioId, IleTerreiro ileTerreiro) {
        Usuario dono = usuarioService.buscarPorId(usuarioId);
        ileTerreiro.setDono(dono);
        ileTerreiro.setVerificado(false);
        return ileTerreiroRepository.save(ileTerreiro);
    }

    @Transactional
    public Artista criarArtista(Long usuarioId, Artista artista) {
        Usuario dono = usuarioService.buscarPorId(usuarioId);
        artista.setDono(dono);
        artista.setVerificado(false);
        return artistaRepository.save(artista);
    }

    // Processo de validação de autenticidade dos terreiros cadastrados
    @Transactional
    public EntidadeBase verificar(Long id) {
        EntidadeBase entidade = buscarPorId(id);
        entidade.setVerificado(true);
        return entidadeBaseRepository.save(entidade);
    }

    @Transactional
    public EntidadeBase adicionarFotos(Long id, List<MultipartFile> arquivos, UsuarioDetailsImpl usuarioLogado) {
        EntidadeBase entidade = buscarPorId(id);
        verificarDonoOuModerador(entidade, usuarioLogado);

        List<String> caminhos = fileStorageService.salvarTodos(arquivos, "entidades/" + entidade.getId());
        entidade.getGaleriaFotos().addAll(caminhos);
        return entidadeBaseRepository.save(entidade);
    }

    @Transactional
    public void remover(Long id, UsuarioDetailsImpl usuarioLogado) {
        EntidadeBase entidade = buscarPorId(id);
        verificarDonoOuModerador(entidade, usuarioLogado);
        entidadeBaseRepository.delete(entidade);
    }

    private void verificarDonoOuModerador(EntidadeBase entidade, UsuarioDetailsImpl usuarioLogado) {
        boolean ehDono = entidade.getDono().getId().equals(usuarioLogado.getId());
        boolean ehModerador = usuarioLogado.getPapel() == Papel.MODERADOR;
        if (!ehDono && !ehModerador) {
            throw new AccessDeniedException("Apenas o dono deste perfil ou um moderador pode fazer isso.");
        }
    }
}
