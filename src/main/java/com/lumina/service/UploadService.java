package com.lumina.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Set;
import java.util.UUID;

@Service
public class UploadService {

    private static final Set<String> EXTENSOES = Set.of("jpg", "jpeg", "png", "webp", "gif");

    private final Path dir;

    public UploadService(@Value("${lumina.upload-dir:uploads}") String diretorio) throws IOException {
        this.dir = Paths.get(diretorio).toAbsolutePath().normalize();
        Files.createDirectories(this.dir);
    }

    public Path getDir() {
        return dir;
    }

    /** Salva a imagem com nome aleatorio e devolve o nome do arquivo gravado. */
    public String salvar(MultipartFile arquivo) throws IOException {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new RegraNegocioException("Selecione uma imagem.");
        }
        String original = arquivo.getOriginalFilename() == null ? "" : arquivo.getOriginalFilename().toLowerCase();
        String ext = original.contains(".") ? original.substring(original.lastIndexOf('.') + 1) : "";
        if (!EXTENSOES.contains(ext)) {
            throw new RegraNegocioException("Formato invalido. Use JPG, PNG, WEBP ou GIF.");
        }
        String nome = UUID.randomUUID() + "." + ext;
        arquivo.transferTo(dir.resolve(nome));
        return nome;
    }
}
