package br.com.metalnexo.usuario;

public enum PlanoUsuario {
    GRATUITO("Plano Gratuito", 15),
    PREMIUM("Plano Premium", 60);

    private final String rotulo;
    private final int diasPorAnuncio;

    PlanoUsuario(String rotulo, int diasPorAnuncio) {
        this.rotulo = rotulo;
        this.diasPorAnuncio = diasPorAnuncio;
    }

    public String getRotulo() {
        return rotulo;
    }

    public int getDiasPorAnuncio() {
        return diasPorAnuncio;
    }
}
