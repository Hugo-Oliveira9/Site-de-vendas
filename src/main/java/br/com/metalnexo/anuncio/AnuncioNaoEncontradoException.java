package br.com.metalnexo.anuncio;

public class AnuncioNaoEncontradoException extends RuntimeException {

    public AnuncioNaoEncontradoException(Long id) {
        super("Anúncio #" + id + " não encontrado.");
    }
}
