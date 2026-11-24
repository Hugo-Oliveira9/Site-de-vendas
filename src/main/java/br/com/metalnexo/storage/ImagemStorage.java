package br.com.metalnexo.storage;

import org.springframework.web.multipart.MultipartFile;

public interface ImagemStorage {

    String salvar(MultipartFile arquivo);

    void remover(String imagemUrl);
}
