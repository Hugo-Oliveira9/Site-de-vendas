package br.com.metalnexo.anuncio;

public enum PlanoAnuncio {
    BASICO("Básico"),
    PREMIUM("Premium");

    private final String rotulo;

    PlanoAnuncio(String rotulo) {
        this.rotulo = rotulo;
    }

    public String getRotulo() {
        return rotulo;
    }
}
