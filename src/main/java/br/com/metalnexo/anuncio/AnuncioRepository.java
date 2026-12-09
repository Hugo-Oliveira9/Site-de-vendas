package br.com.metalnexo.anuncio;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface AnuncioRepository extends JpaRepository<Anuncio, Long> {

    List<Anuncio> findAllByOrderByCriadoEmDesc();

    List<Anuncio> findByUsuarioIdOrderByCriadoEmDesc(Long usuarioId);

    List<Anuncio> findByExpiraEmIsNull();

    List<Anuncio> findByStatusAndExpiraEmLessThanEqual(StatusAnuncio status, LocalDateTime agora);

    List<Anuncio> findByStatusAndAvisoExpiracaoEnviadoEmIsNullAndExpiraEmGreaterThanAndExpiraEmLessThanEqual(
            StatusAnuncio status,
            LocalDateTime agora,
            LocalDateTime limiteAviso);

    List<Anuncio> findByExclusaoPrevistaEmLessThanEqual(LocalDateTime agora);

    @Query("""
            SELECT a FROM Anuncio a
            WHERE ((a.status IS NULL OR a.status = :statusAtivo)
                   OR (:incluirVendidos = true AND a.status = :statusVendido))
              AND (:categoria = '' OR LOWER(a.categoria) = :categoria)
              AND (:estado = '' OR LOWER(a.estado) = :estado)
              AND (:tipoMetal = '' OR LOWER(COALESCE(a.tipoMetal, '')) = :tipoMetal)
              AND (:condicao = '' OR LOWER(COALESCE(a.condicao, '')) = :condicao)
              AND (:busca = ''
                   OR LOWER(a.titulo) LIKE :busca
                   OR LOWER(a.categoria) LIKE :busca
                   OR LOWER(a.descricao) LIKE :busca
                   OR LOWER(a.cidade) LIKE :busca
                   OR LOWER(a.vendedor) LIKE :busca
                   OR LOWER(COALESCE(a.tipoMetal, '')) LIKE :busca)
            """)
    Page<Anuncio> buscar(
            @Param("busca") String busca,
            @Param("categoria") String categoria,
            @Param("estado") String estado,
            @Param("tipoMetal") String tipoMetal,
            @Param("condicao") String condicao,
            @Param("incluirVendidos") boolean incluirVendidos,
            @Param("statusAtivo") StatusAnuncio statusAtivo,
            @Param("statusVendido") StatusAnuncio statusVendido,
            Pageable pageable);
}
