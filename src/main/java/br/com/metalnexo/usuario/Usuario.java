package br.com.metalnexo.usuario;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

import java.time.LocalDateTime;

@Entity
@Table(name = "usuarios")
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String nome;

    @Column(nullable = false, length = 160, unique = true)
    private String email;

    @Column(name = "senha_hash", nullable = false, length = 255)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_conta", nullable = false, length = 20)
    private TipoConta tipoConta;

    @Enumerated(EnumType.STRING)
    @Column(name = "perfil_documento", nullable = false, length = 20)
    private PerfilDocumento perfilDocumento;

    @Column(nullable = false, length = 14, unique = true)
    private String documento;

    @Column(length = 20)
    private String whatsapp;

    @Column(length = 80)
    private String cidade;

    @Column(length = 2)
    private String estado;

    @Column(name = "criado_em", nullable = false)
    private LocalDateTime criadoEm;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PlanoUsuario plano = PlanoUsuario.GRATUITO;

    @Column(name = "plano_premium_ate")
    private LocalDateTime planoPremiumAte;

    protected Usuario() {
    }

    public Usuario(
            String nome,
            String email,
            String senhaHash,
            TipoConta tipoConta,
            PerfilDocumento perfilDocumento,
            String documento,
            String whatsapp,
            String cidade,
            String estado) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = senhaHash;
        this.tipoConta = tipoConta;
        this.perfilDocumento = perfilDocumento;
        this.documento = documento;
        this.whatsapp = whatsapp;
        this.cidade = cidade;
        this.estado = estado;
    }

    @PrePersist
    void definirDataDeCriacao() {
        if (criadoEm == null) {
            criadoEm = LocalDateTime.now();
        }
        if (plano == null) {
            plano = PlanoUsuario.GRATUITO;
        }
    }

    public Long getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEmail() {
        return email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public TipoConta getTipoConta() {
        return tipoConta;
    }

    public PerfilDocumento getPerfilDocumento() {
        return perfilDocumento;
    }

    public String getDocumento() {
        return documento;
    }

    public String getWhatsapp() {
        return whatsapp;
    }

    public String getCidade() {
        return cidade;
    }

    public String getEstado() {
        return estado;
    }

    public LocalDateTime getCriadoEm() {
        return criadoEm;
    }

    public PlanoUsuario getPlano() {
        return plano != null ? plano : PlanoUsuario.GRATUITO;
    }

    public void setPlano(PlanoUsuario plano) {
        this.plano = plano != null ? plano : PlanoUsuario.GRATUITO;
    }

    public LocalDateTime getPlanoPremiumAte() {
        return planoPremiumAte;
    }

    public void setPlanoPremiumAte(LocalDateTime planoPremiumAte) {
        this.planoPremiumAte = planoPremiumAte;
    }

    public boolean isPremiumAtivo(LocalDateTime agora) {
        return getPlano() == PlanoUsuario.PREMIUM
                && (planoPremiumAte == null || planoPremiumAte.isAfter(agora));
    }
}
