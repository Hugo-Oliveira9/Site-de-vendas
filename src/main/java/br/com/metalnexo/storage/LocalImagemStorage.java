package br.com.metalnexo.storage;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.UUID;

@Component
public class LocalImagemStorage implements ImagemStorage {

    private static final long MAX_BYTES = 5L * 1024 * 1024;
    private static final String URL_PREFIX = "/uploads/";

    private final Path diretorioBase;

    public LocalImagemStorage(@Value("${metalnexo.uploads.dir:uploads}") String uploadsDir) {
        this.diretorioBase = Paths.get(uploadsDir).toAbsolutePath().normalize();
    }

    @Override
    public String salvar(MultipartFile arquivo) {
        if (arquivo == null || arquivo.isEmpty()) {
            throw new IllegalArgumentException("Selecione uma imagem para enviar.");
        }
        if (arquivo.getSize() > MAX_BYTES) {
            throw new IllegalArgumentException("A imagem deve ter no máximo 5 MB.");
        }

        byte[] dados;
        try {
            dados = arquivo.getBytes();
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível ler o arquivo enviado.", ex);
        }

        if (dados.length > MAX_BYTES) {
            throw new IllegalArgumentException("A imagem deve ter no máximo 5 MB.");
        }

        String extensao = detectarExtensaoValida(dados);
        String nomeArquivo = UUID.randomUUID() + extensao;

        try {
            Files.createDirectories(diretorioBase);
            Path destino = diretorioBase.resolve(nomeArquivo).normalize();
            if (!destino.startsWith(diretorioBase)) {
                throw new IllegalArgumentException("Caminho de arquivo inválido.");
            }
            Files.write(destino, dados);
            return URL_PREFIX + nomeArquivo;
        } catch (IOException ex) {
            throw new IllegalStateException("Não foi possível salvar a imagem no servidor.", ex);
        }
    }

    @Override
    public void remover(String imagemUrl) {
        if (imagemUrl == null || !imagemUrl.startsWith(URL_PREFIX)) {
            return;
        }
        String nomeArquivo = imagemUrl.substring(URL_PREFIX.length());
        if (nomeArquivo.isBlank() || nomeArquivo.contains("/") || nomeArquivo.contains("\\")) {
            return;
        }
        Path alvo = diretorioBase.resolve(nomeArquivo).normalize();
        if (alvo.startsWith(diretorioBase)) {
            try {
                Files.deleteIfExists(alvo);
            } catch (IOException ignored) {
                // Falha ao limpar imagem anterior não deve impedir a atualização
            }
        }
    }

    private String detectarExtensaoValida(byte[] dados) {
        if (ehJpeg(dados)) {
            return ".jpg";
        }
        if (ehPng(dados)) {
            return ".png";
        }
        if (ehWebp(dados)) {
            return ".webp";
        }
        throw new IllegalArgumentException("Formato de imagem inválido. Envie JPG, PNG ou WebP.");
    }

    private boolean ehJpeg(byte[] d) {
        return d.length >= 3
                && (d[0] & 0xFF) == 0xFF
                && (d[1] & 0xFF) == 0xD8
                && (d[2] & 0xFF) == 0xFF;
    }

    private boolean ehPng(byte[] d) {
        return d.length >= 8
                && (d[0] & 0xFF) == 0x89
                && d[1] == 0x50
                && d[2] == 0x4E
                && d[3] == 0x47
                && d[4] == 0x0D
                && d[5] == 0x0A
                && d[6] == 0x1A
                && d[7] == 0x0A;
    }

    private boolean ehWebp(byte[] d) {
        return d.length >= 12
                && d[0] == 'R' && d[1] == 'I' && d[2] == 'F' && d[3] == 'F'
                && d[8] == 'W' && d[9] == 'E' && d[10] == 'B' && d[11] == 'P';
    }
}
