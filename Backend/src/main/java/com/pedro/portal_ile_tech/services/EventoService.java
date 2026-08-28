package com.pedro.portal_ile_tech.services;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.pedro.portal_ile_tech.config.security.UsuarioDetailsImpl;
import com.pedro.portal_ile_tech.exeception.ResourceNotFoundException;
import com.pedro.portal_ile_tech.model.entities.EntidadeBase;
import com.pedro.portal_ile_tech.model.entities.Evento;
import com.pedro.portal_ile_tech.model.enuns.Papel;
import com.pedro.portal_ile_tech.repositories.EventoRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EventoService {

    private final EventoRepository eventoRepository;
    private final EntidadeService entidadeService;
    private final FileStorageService fileStorageService;

    // Agenda pública de batuques e eventos comunitários
    @Transactional(readOnly = true)
    public List<Evento> listarProximos() {
        return eventoRepository.findByDataHoraAfterOrderByDataHoraAsc(LocalDateTime.now());
    }

    @Transactional(readOnly = true)
    public List<Evento> listarPorEntidade(Long entidadeId) {
        return eventoRepository.findByEntidade_IdOrderByDataHoraAsc(entidadeId);
    }

    @Transactional(readOnly = true)
    public Evento buscarPorId(Long id) {
        return eventoRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Evento não encontrado: " + id));
    }

    @Transactional
    public Evento criar(Long entidadeId, Evento evento, UsuarioDetailsImpl usuarioLogado) {
        EntidadeBase entidade = entidadeService.buscarPorId(entidadeId);
        verificarDonoOuModerador(entidade, usuarioLogado);
        evento.setEntidade(entidade);
        return eventoRepository.save(evento);
    }

    @Transactional
    public Evento atualizar(Long id, Evento dados, UsuarioDetailsImpl usuarioLogado) {
        Evento evento = buscarPorId(id);
        verificarDonoOuModerador(evento.getEntidade(), usuarioLogado);
        evento.setTitulo(dados.getTitulo());
        evento.setDescricao(dados.getDescricao());
        evento.setDataHora(dados.getDataHora());
        evento.setLocal(dados.getLocal());
        return eventoRepository.save(evento);
    }

    @Transactional
    public Evento adicionarFotos(Long id, List<MultipartFile> arquivos, UsuarioDetailsImpl usuarioLogado) {
        Evento evento = buscarPorId(id);
        verificarDonoOuModerador(evento.getEntidade(), usuarioLogado);

        List<String> caminhos = fileStorageService.salvarTodos(arquivos, "eventos/" + evento.getId());
        evento.getFotos().addAll(caminhos);
        return eventoRepository.save(evento);
    }

    @Transactional
    public void remover(Long id, UsuarioDetailsImpl usuarioLogado) {
        Evento evento = buscarPorId(id);
        verificarDonoOuModerador(evento.getEntidade(), usuarioLogado);
        eventoRepository.delete(evento);
    }

    private void verificarDonoOuModerador(EntidadeBase entidade, UsuarioDetailsImpl usuarioLogado) {
        boolean ehDono = entidade.getDono().getId().equals(usuarioLogado.getId());
        boolean ehModerador = usuarioLogado.getPapel() == Papel.MODERADOR;
        if (!ehDono && !ehModerador) {
            throw new AccessDeniedException("Apenas o dono deste perfil ou um moderador pode fazer isso.");
        }
    }
}