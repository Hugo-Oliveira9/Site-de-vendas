package br.com.metalnexo.anuncio;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnuncioRepository extends JpaRepository<Anuncio, Long> {

    List<Anuncio> findAllByOrderByCriadoEmDesc();

    List<Anuncio> findByCategoriaIgnoreCaseOrderByCriadoEmDesc(String categoria);

    @Query("""
            SELECT a FROM Anuncio a
            WHERE (:incluirVendidos = true OR a.status IS NULL OR a.status = :statusAtivo)
              AND (:categoria IS NULL OR LOWER(a.categoria) = LOWER(:categoria))
              AND (:estado IS NULL OR LOWER(a.estado) = LOWER(:estado))
              AND (:tipoMetal IS NULL OR LOWER(COALESCE(a.tipoMetal, '')) = LOWER(:tipoMetal))
              AND (:condicao IS NULL OR LOWER(COALESCE(a.condicao, '')) = LOWER(:condicao))
              AND (:busca IS NULL
                   OR LOWER(a.titulo) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR LOWER(a.categoria) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR LOWER(a.descricao) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR LOWER(a.cidade) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR LOWER(a.vendedor) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR LOWER(COALESCE(a.tipoMetal, '')) LIKE LOWER(CONCAT('%', :busca, '%')))
            """)
    Page<Anuncio> buscar(
            @Param("busca") String busca,
            @Param("categoria") String categoria,
            @Param("estado") String estado,
            @Param("tipoMetal") String tipoMetal,
            @Param("condicao") String condicao,
            @Param("incluirVendidos") boolean incluirVendidos,
            @Param("statusAtivo") StatusAnuncio statusAtivo,
            Pageable pageable);
}
