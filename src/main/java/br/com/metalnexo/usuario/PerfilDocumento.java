package br.com.metalnexo.usuario;

public enum PerfilDocumento {
    CNPJ_ME("CNPJ · ME", TipoConta.EMPRESA),
    CNPJ_EMPRESA("CNPJ · Empresa", TipoConta.EMPRESA),
    MEI("MEI", TipoConta.INDIVIDUAL),
    CPF("CPF", TipoConta.INDIVIDUAL);

    private final String rotuloCurto;
    private final TipoConta tipoContaEsperado;

    PerfilDocumento(String rotuloCurto, TipoConta tipoContaEsperado) {
        this.rotuloCurto = rotuloCurto;
        this.tipoContaEsperado = tipoContaEsperado;
    }

    public String getRotuloCurto() {
        return rotuloCurto;
    }

    public TipoConta getTipoContaEsperado() {
        return tipoContaEsperado;
    }
}
