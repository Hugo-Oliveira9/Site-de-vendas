package br.com.metalnexo.anuncio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AnuncioRepository extends JpaRepository<Anuncio, Long> {

    List<Anuncio> findAllByOrderByCriadoEmDesc();

    List<Anuncio> findByCategoriaIgnoreCaseOrderByCriadoEmDesc(String categoria);

    @Query("""
            SELECT a FROM Anuncio a
            WHERE (:categoria IS NULL OR LOWER(a.categoria) = LOWER(:categoria))
              AND (:estado IS NULL OR LOWER(a.estado) = LOWER(:estado))
              AND (:busca IS NULL
                   OR LOWER(a.titulo) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR LOWER(a.categoria) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR LOWER(a.descricao) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR LOWER(a.cidade) LIKE LOWER(CONCAT('%', :busca, '%'))
                   OR LOWER(a.vendedor) LIKE LOWER(CONCAT('%', :busca, '%')))
            ORDER BY a.criadoEm DESC
            """)
    List<Anuncio> buscar(
            @Param("busca") String busca,
            @Param("categoria") String categoria,
            @Param("estado") String estado);
}
