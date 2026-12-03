package br.com.metalnexo.usuario;

public enum TipoConta {
    EMPRESA("Empresa (CNPJ / ME)"),
    INDIVIDUAL("Individual (MEI / CPF)");

    private final String descricao;

    TipoConta(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
