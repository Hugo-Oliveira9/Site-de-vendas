package br.com.metalnexo.anuncio;

import br.com.metalnexo.usuario.PlanoUsuario;
import br.com.metalnexo.usuario.Usuario;
import br.com.metalnexo.usuario.UsuarioRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.LocalDateTime;

import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:metalnexo-expiracao-test;DB_CLOSE_DELAY=-1",
        "metalnexo.uploads.dir=target/test-uploads-expiracao",
        "metalnexo.ratelimit.enabled=false"
})
@AutoConfigureMockMvc
class AnuncioExpiracaoTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private AnuncioExpiracaoService expiracaoService;

    @Autowired
    private AnuncioRepository anuncioRepository;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Test
    void cicloCompletoDeExpiracaoAvisoExclusaoERenovacaoPremium() throws Exception {
        // 1. Endpoint público de planos retorna os prazos configurados
        mockMvc.perform(get("/api/planos"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.diasBasico").value(15))
                .andExpect(jsonPath("$.diasPremium").value(60))
                .andExpect(jsonPath("$.diasAvisoPrevio").value(3))
                .andExpect(jsonPath("$.diasCarenciaExclusao").value(3));

        // 2. Cadastra usuário comum e publica 2 anúncios (plano gratuito: 15 dias)
        MvcResult authRes = mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Oficina Expiração MEI",
                                  "email": "expiracao@metalnexo.test",
                                  "senha": "senha123",
                                  "tipoConta": "INDIVIDUAL",
                                  "perfilDocumento": "MEI",
                                  "documento": "19.131.243/0001-97"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        JsonNode authJson = objectMapper.readTree(authRes.getResponse().getContentAsString());
        String token = authJson.get("token").asText();
        long usuarioId = authJson.get("usuario").get("id").asLong();

        long idParaApagar = criarAnuncio(token, "Chapa temporária para apagar");
        long idParaRenovar = criarAnuncio(token, "Chapa temporária para renovar");

        // 3. Aos 13 dias: entra na janela de aviso prévio (faltam 2 dias para expirar)
        LocalDateTime agora = LocalDateTime.now();
        expiracaoService.processarExpiracoes(agora.plusDays(13));

        mockMvc.perform(get("/api/anuncios/meus").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expirandoEmBreveCount").value(2))
                .andExpect(jsonPath("$.expiradosCount").value(0));

        // 4. Aos 16 dias: os 2 anúncios expiram e saem do mural público, mas continuam visíveis em /meus com aviso de exclusão
        expiracaoService.processarExpiracoes(agora.plusDays(16));

        mockMvc.perform(get("/api/anuncios").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", not(hasItem((int) idParaApagar))))
                .andExpect(jsonPath("$[*].id", not(hasItem((int) idParaRenovar))));

        mockMvc.perform(get("/api/anuncios/meus").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.expiradosCount").value(2));

        // 5. Usuário gratuito tentando renovar recebe 402 Payment Required
        mockMvc.perform(post("/api/anuncios/{id}/renovar", idParaRenovar)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isPaymentRequired());

        // 6. Usuário assina Plano Premium -> consegue renovar o anúncio expirado para +60 dias
        Usuario usuario = usuarioRepository.findById(usuarioId).orElseThrow();
        usuario.setPlano(PlanoUsuario.PREMIUM);
        usuario.setPlanoPremiumAte(agora.plusDays(30));
        usuarioRepository.save(usuario);

        mockMvc.perform(post("/api/anuncios/{id}/renovar", idParaRenovar)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.planoAnuncio").value("PREMIUM"))
                .andExpect(jsonPath("$.duracaoDias").value(60));

        // Novo anúncio criado como Premium já nasce com 60 dias
        long idNovoPremium = criarAnuncio(token, "Tubo Premium 60 dias");
        Anuncio novoPremium = anuncioRepository.findById(idNovoPremium).orElseThrow();
        assertEquals(PlanoAnuncio.PREMIUM, novoPremium.getPlanoAnuncio());
        assertEquals(60, novoPremium.getDuracaoDias());
        assertNotNull(novoPremium.getExpiraEm());

        // 7. Aos 20 dias: anúncio não renovado é apagado definitivamente, enquanto o renovado permanece ativo
        expiracaoService.processarExpiracoes(agora.plusDays(20));

        mockMvc.perform(get("/api/anuncios/{id}", idParaApagar))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/anuncios/{id}", idParaRenovar))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    private long criarAnuncio(String token, String titulo) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/anuncios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "%s",
                                  "categoria": "Chapas",
                                  "descricao": "Material de teste para ciclo de expiração",
                                  "preco": 12.50,
                                  "quantidade": 40,
                                  "unidade": "kg",
                                  "cidade": "Campinas",
                                  "estado": "SP",
                                  "vendedor": "Oficina Expiração MEI",
                                  "whatsapp": "11988887777"
                                }
                                """.formatted(titulo)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.planoAnuncio").value("BASICO"))
                .andExpect(jsonPath("$.duracaoDias").value(15))
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asLong();
    }
}
