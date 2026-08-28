package com.pedro.portal_ile_tech.services;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
public class FileStorageService {

    @Value("${app.upload.dir}")
    private String uploadDir;

    private static final Set<String> EXTENSOES_PERMITIDAS = Set.of("jpg", "jpeg", "png", "webp", "gif");

    /**
     * Salva um arquivo dentro de uploadDir/subpasta e retorna o caminho relativo
     * (ex: "entidades/3/uuid.jpg"), que é servido publicamente em /files/**.
     */
    public String salvar(MultipartFile arquivo, String subpasta) {
        validar(arquivo);
        try {
            Path destinoDir = Paths.get(uploadDir, subpasta).toAbsolutePath().normalize();
            Files.createDirectories(destinoDir);

            String extensao = extensao(arquivo.getOriginalFilename());
            String nomeArquivo = UUID.randomUUID() + "." + extensao;
            Path destino = destinoDir.resolve(nomeArquivo);

            try (InputStream in = arquivo.getInputStream()) {
                Files.copy(in, destino, StandardCopyOption.REPLACE_EXISTING);
            }

            return subpasta + "/" + nomeArquivo;
        } catch (IOException ex) {
            throw new IllegalStateException("Falha ao salvar o arquivo: " + ex.getMessage(), ex);
        }
    }

    public List<String> salvarTodos(List<MultipartFile> arquivos, String subpasta) {
        return arquivos.stream().map(arquivo -> salvar(arquivo, subpasta)).collect(Collectors.toList());
    }

    public void remover(String caminhoRelativo) {
        try {
            Path caminho = Paths.get(uploadDir, caminhoRelativo).toAbsolutePath().normalize();
            Files.deleteIfExists(caminho);
        } catch (IOException ignored) {
            // remoção best-effort; não deve quebrar o fluxo principal
        }
    }

    private void validar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new IllegalArgumentException("Arquivo de imagem vazio ou ausente.");
        }
        String extensao = extensao(arquivo.getOriginalFilename());
        if (!EXTENSOES_PERMITIDAS.contains(extensao)) {
            throw new IllegalArgumentException("Formato de imagem não suportado. Use: " + EXTENSOES_PERMITIDAS);
        }
    }

    private String extensao(String nomeOriginal) {
        String nome = StringUtils.cleanPath(nomeOriginal == null ? "" : nomeOriginal);
        int ponto = nome.lastIndexOf('.');
        if (ponto == -1 || ponto == nome.length() - 1) {
            throw new IllegalArgumentException("Não foi possível determinar a extensão do arquivo.");
        }
        return nome.substring(ponto + 1).toLowerCase();
    }
}