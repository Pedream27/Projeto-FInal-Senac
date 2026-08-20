package com.pedro.portal_ile_tech.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.pedro.portal_ile_tech.exeception.ResourceNotFoundException;
import com.pedro.portal_ile_tech.model.entities.Usuario;
import com.pedro.portal_ile_tech.repositories.UsuarioRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final FileStorageService fileStorageService;

    // Cadastro de usuário é feito via AutenticacaoService#registrar (gera senha com hash + token).

    @Transactional(readOnly = true)
    public List<Usuario> listarTodos() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Usuario buscarPorId(Long id) {
        return usuarioRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário não encontrado: " + id));
    }

    @Transactional
    public Usuario atualizar(Long id, Usuario dados) {
        Usuario usuario = buscarPorId(id);
        usuario.setNome(dados.getNome());
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public Usuario atualizarFotoPerfil(Long id, MultipartFile arquivo) {
        Usuario usuario = buscarPorId(id);
        String caminho = fileStorageService.salvar(arquivo, "usuarios/" + usuario.getId());
        usuario.setFotoPerfil(caminho);
        return usuarioRepository.save(usuario);
    }

    @Transactional
    public void remover(Long id) {
        Usuario usuario = buscarPorId(id);
        usuarioRepository.delete(usuario);
    }
}