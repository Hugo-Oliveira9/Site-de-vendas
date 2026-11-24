package br.com.metalnexo.anuncio;

public class CodigoAcessoInvalidoException extends RuntimeException {

    public CodigoAcessoInvalidoException() {
        super("Código de gerenciamento inválido. Confira o código gerado ao publicar o anúncio.");
    }
}
