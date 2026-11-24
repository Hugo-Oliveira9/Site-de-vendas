package br.com.metalnexo.anuncio;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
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

    @Column(nullable = false)
    private LocalDateTime criadoEm;

    protected Anuncio() {
    }

    public Anuncio(String titulo, String categoria, String descricao, BigDecimal preco,
                   BigDecimal quantidade, String unidade, String cidade, String estado,
                   String vendedor, String whatsapp) {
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
    }

    @PrePersist
    void definirDataDeCriacao() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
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

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }
}
