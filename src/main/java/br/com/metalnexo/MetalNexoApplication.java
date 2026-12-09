package br.com.metalnexo;

import br.com.metalnexo.anuncio.Anuncio;
import br.com.metalnexo.anuncio.AnuncioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.scheduling.annotation.EnableScheduling;

import java.math.BigDecimal;

@SpringBootApplication
@EnableScheduling
public class MetalNexoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MetalNexoApplication.class, args);
    }

    @Bean
    @ConditionalOnProperty(name = "metalnexo.seed.enabled", havingValue = "true", matchIfMissing = true)
    CommandLineRunner carregarAnunciosDeExemplo(AnuncioRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                repository.save(new Anuncio(
                        "Retalho de chapa de aço carbono", "Retalhos",
                        "Lote organizado de retalhos planos, espessuras variadas. Material limpo e pronto para retirada.",
                        new BigDecimal("8.50"), new BigDecimal("120"), "kg",
                        "Guarulhos", "SP", "Metalúrgica Horizonte", "5511000000000",
                        "Aço carbono", "Sobra nova", "Retirada no local"));
                repository.save(new Anuncio(
                        "Chapa galvanizada sob medida", "Chapas",
                        "Chapas novas com corte de sobra. Medidas variadas, consulte o lote disponível.",
                        new BigDecimal("12.90"), new BigDecimal("45"), "kg",
                        "Campinas", "SP", "Aço & Cia", "5511000000000",
                        "Galvanizado", "Sobra nova", "Retirada ou entrega"));
                repository.save(new Anuncio(
                        "Tubo metálico retangular", "Tubos",
                        "Tubos de aço carbono provenientes de sobra industrial. Peças inspecionadas e separadas.",
                        new BigDecimal("18.00"), new BigDecimal("32"), "un",
                        "Santo André", "SP", "Ferro Norte", "5511000000000",
                        "Aço carbono", "Sobra nova", "Retirada ou entrega"));
                repository.save(new Anuncio(
                        "Perfis de aço em bom estado", "Perfis",
                        "Perfis metálicos de diferentes comprimentos. Venda por lote ou unidade.",
                        new BigDecimal("15.00"), new BigDecimal("80"), "kg",
                        "Sorocaba", "SP", "Oficina do Aço", "5511000000000",
                        "Aço carbono", "Usado", "Retirada no local"));
                repository.save(new Anuncio(
                        "Rebarba de alumínio separada", "Rebarbas",
                        "Rebarbas de alumínio sem mistura com outros metais. Ideal para reaproveitamento.",
                        new BigDecimal("7.20"), new BigDecimal("200"), "kg",
                        "Jundiaí", "SP", "Recicla Metal", "5511000000000",
                        "Alumínio", "Rebarba / Sucata", "Retirada no local"));
                repository.save(new Anuncio(
                        "Cantoneira de aço - lote", "Perfis",
                        "Lote de cantoneiras de aço carbono com pequenos cortes. Retirada combinada.",
                        new BigDecimal("9.80"), new BigDecimal("60"), "kg",
                        "Osasco", "SP", "Metalúrgica Central", "5511000000000",
                        "Aço carbono", "Sobra nova", "Retirada no local"));
                return;
            }

            // Preenche metadados técnicos nos anúncios de exemplo antigos já gravados no H2 local
            repository.findAll().forEach(anuncio -> {
                boolean alterado = false;
                if (anuncio.getTipoMetal() == null) {
                    String tituloLower = anuncio.getTitulo().toLowerCase();
                    if (tituloLower.contains("alumínio")) {
                        anuncio.setTipoMetal("Alumínio");
                    } else if (tituloLower.contains("galvanizada")) {
                        anuncio.setTipoMetal("Galvanizado");
                    } else if (tituloLower.contains("inox")) {
                        anuncio.setTipoMetal("Aço inox");
                    } else {
                        anuncio.setTipoMetal("Aço carbono");
                    }
                    alterado = true;
                }
                if (anuncio.getCondicao() == null) {
                    if ("Rebarbas".equalsIgnoreCase(anuncio.getCategoria())) {
                        anuncio.setCondicao("Rebarba / Sucata");
                    } else if (anuncio.getTitulo().toLowerCase().contains("bom estado")) {
                        anuncio.setCondicao("Usado");
                    } else {
                        anuncio.setCondicao("Sobra nova");
                    }
                    alterado = true;
                }
                if (anuncio.getModalidadeEntrega() == null) {
                    anuncio.setModalidadeEntrega("Retirada no local");
                    alterado = true;
                }
                if (anuncio.getStatus() == null) {
                    anuncio.setStatus(br.com.metalnexo.anuncio.StatusAnuncio.ATIVO);
                    alterado = true;
                }
                if (alterado) {
                    repository.save(anuncio);
                }
            });
        };
    }
}
