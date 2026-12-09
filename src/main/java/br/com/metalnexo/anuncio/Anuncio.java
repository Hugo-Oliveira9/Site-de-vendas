package br.com.metalnexo.anuncio;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonInclude;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "anuncios")
public class Anuncio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String titulo;

    @NotBlank
    @Size(max = 40)
    @Column(nullable = false, length = 40)
    private String categoria;

    @NotBlank
    @Size(max = 1000)
    @Column(nullable = false, length = 1000)
    private String descricao;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal preco;

    @NotNull
    @DecimalMin(value = "0.01")
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal quantidade;

    @NotBlank
    @Size(max = 12)
    @Column(nullable = false, length = 12)
    private String unidade;

    @NotBlank
    @Size(max = 80)
    @Column(nullable = false, length = 80)
    private String cidade;

    @NotBlank
    @Size(min = 2, max = 2)
    @Column(nullable = false, length = 2)
    private String estado;

    @NotBlank
    @Size(max = 100)
    @Column(nullable = false, length = 100)
    private String vendedor;

    @NotBlank
    @Size(max = 20)
    @Column(nullable = false, length = 20)
    private String whatsapp;

    @Size(max = 255)
    @Column(length = 255)
    private String imagemUrl;

    @Size(max = 40)
    @Column(length = 40)
    private String tipoMetal;

    @Size(max = 30)
    @Column(length = 30)
    private String condicao;

    @Size(max = 30)
    @Column(length = 30)
    private String modalidadeEntrega;

    @Enumerated(EnumType.STRING)
    @Column(length = 20)
    private StatusAnuncio status = StatusAnuncio.ATIVO;

    @JsonIgnore
    @Column(length = 128)
    private String codigoGerenciamentoHash;

    @Transient
    @JsonInclude(JsonInclude.Include.NON_NULL)
    private String codigoGerenciamento;

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    @Column(name = "usuario_id")
    private Long usuarioId;

    @Size(max = 30)
    @Column(name = "vendedor_tipo_conta", length = 30)
    private String vendedorTipoConta;

    @Enumerated(EnumType.STRING)
    @Column(name = "plano_anuncio", nullable = false, length = 20)
    private PlanoAnuncio planoAnuncio = PlanoAnuncio.BASICO;

    @Column(name = "duracao_dias", nullable = false)
    private Integer duracaoDias = 15;

    @Column(name = "expira_em")
    private LocalDateTime expiraEm;

    @Column(name = "exclusao_prevista_em")
    private LocalDateTime exclusaoPrevistaEm;

    @Column(name = "aviso_expiracao_enviado_em")
    private LocalDateTime avisoExpiracaoEnviadoEm;

    protected Anuncio() {
    }

    public Anuncio(String titulo, String categoria, String descricao, BigDecimal preco,
                   BigDecimal quantidade, String unidade, String cidade, String estado,
                   String vendedor, String whatsapp) {
        this(titulo, categoria, descricao, preco, quantidade, unidade, cidade, estado,
                vendedor, whatsapp, null, null, null);
    }

    public Anuncio(String titulo, String categoria, String descricao, BigDecimal preco,
                   BigDecimal quantidade, String unidade, String cidade, String estado,
                   String vendedor, String whatsapp, String tipoMetal, String condicao,
                   String modalidadeEntrega) {
        this.titulo = titulo;
        this.categoria = categoria;
        this.descricao = descricao;
        this.preco = preco;
        this.quantidade = quantidade;
        this.unidade = unidade;
        this.cidade = cidade;
        this.estado = estado;
        this.vendedor = vendedor;
        this.whatsapp = whatsapp;
        this.tipoMetal = tipoMetal;
        this.condicao = condicao;
        this.modalidadeEntrega = modalidadeEntrega;
    }

    @PrePersist
    void definirDataDeCriacao() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }
        if (status == null) {
            status = StatusAnuncio.ATIVO;
        }
        if (planoAnuncio == null) {
            planoAnuncio = PlanoAnuncio.BASICO;
        }
        if (duracaoDias == null || duracaoDias <= 0) {
            duracaoDias = 15;
        }
        if (expiraEm == null) {
            expiraEm = criadoEm.plusDays(duracaoDias);
        }
        if (exclusaoPrevistaEm == null) {
            exclusaoPrevistaEm = expiraEm.plusDays(3);
        }
    }

    public Long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public String getCategoria() {
        return categoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public BigDecimal getPreco() {
        return preco;
    }

    public BigDecimal getQuantidade() {
        return quantidade;
    }

    public String getUnidade() {
        return unidade;
    }

    public String getCidade() {
        return cidade;
    }

    public String getEstado() {
        return estado;
    }

    public String getVendedor() {
        return vendedor;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public String getImagemUrl() {
        return imagemUrl;
    }

    public void setImagemUrl(String imagemUrl) {
        this.imagemUrl = imagemUrl;
    }

    public String getTipoMetal() {
        return tipoMetal;
    }

    public void setTipoMetal(String tipoMetal) {
        this.tipoMetal = tipoMetal;
    }

    public String getCondicao() {
        return condicao;
    }

    public void setCondicao(String condicao) {
        this.condicao = condicao;
    }

    public String getModalidadeEntrega() {
        return modalidadeEntrega;
    }

    public void setModalidadeEntrega(String modalidadeEntrega) {
        this.modalidadeEntrega = modalidadeEntrega;
    }

    public StatusAnuncio getStatus() {
        return status != null ? status : StatusAnuncio.ATIVO;
    }

    public void setStatus(StatusAnuncio status) {
        this.status = status;
    }

    public String getCodigoGerenciamentoHash() {
        return codigoGerenciamentoHash;
    }

    public void setCodigoGerenciamentoHash(String codigoGerenciamentoHash) {
        this.codigoGerenciamentoHash = codigoGerenciamentoHash;
    }

    public String getCodigoGerenciamento() {
        return codigoGerenciamento;
    }

    public void definirCodigoGerenciamentoVisivel(String codigoGerenciamento) {
        this.codigoGerenciamento = codigoGerenciamento;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public Long getUsuarioId() {
        return usuarioId;
    }

    public void setUsuarioId(Long usuarioId) {
        this.usuarioId = usuarioId;
    }

    public String getVendedorTipoConta() {
        return vendedorTipoConta;
    }

    public void setVendedorTipoConta(String vendedorTipoConta) {
        this.vendedorTipoConta = vendedorTipoConta;
    }

    public PlanoAnuncio getPlanoAnuncio() {
        return planoAnuncio != null ? planoAnuncio : PlanoAnuncio.BASICO;
    }

    public void setPlanoAnuncio(PlanoAnuncio planoAnuncio) {
        this.planoAnuncio = planoAnuncio != null ? planoAnuncio : PlanoAnuncio.BASICO;
    }

    public Integer getDuracaoDias() {
        return duracaoDias != null ? duracaoDias : 15;
    }

    public void setDuracaoDias(Integer duracaoDias) {
        this.duracaoDias = duracaoDias;
    }

    public LocalDateTime getExpiraEm() {
        return expiraEm;
    }

    public void setExpiraEm(LocalDateTime expiraEm) {
        this.expiraEm = expiraEm;
    }

    public LocalDateTime getExclusaoPrevistaEm() {
        return exclusaoPrevistaEm;
    }

    public void setExclusaoPrevistaEm(LocalDateTime exclusaoPrevistaEm) {
        this.exclusaoPrevistaEm = exclusaoPrevistaEm;
    }

    public LocalDateTime getAvisoExpiracaoEnviadoEm() {
        return avisoExpiracaoEnviadoEm;
    }

    public void setAvisoExpiracaoEnviadoEm(LocalDateTime avisoExpiracaoEnviadoEm) {
        this.avisoExpiracaoEnviadoEm = avisoExpiracaoEnviadoEm;
    }
}
