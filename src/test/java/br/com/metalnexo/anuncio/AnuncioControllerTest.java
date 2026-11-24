package br.com.metalnexo.anuncio;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:metalnexo-test;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class AnuncioControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void listaAnunciosDeExemplo() throws Exception {
        mockMvc.perform(get("/api/anuncios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(6))))
                .andExpect(jsonPath("$[0].titulo").isNotEmpty());
    }

    @Test
    void filtraAnunciosPorCategoriaBuscaEEstado() throws Exception {
        mockMvc.perform(get("/api/anuncios")
                        .param("categoria", "Tubos")
                        .param("estado", "sp")
                        .param("busca", "retangular"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].categoria").value("Tubos"))
                .andExpect(jsonPath("$[0].estado").value("SP"));

        mockMvc.perform(get("/api/anuncios").param("estado", "RJ"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].estado", everyItem(is("RJ"))));
    }

    @Test
    void publicaAnuncioValidoNormalizandoEstadoEWhatsapp() throws Exception {
        String anuncio = """
                {
                  "titulo": "Retalho de teste",
                  "categoria": "Retalhos",
                  "descricao": "Lote de material para teste",
                  "preco": 8.5,
                  "quantidade": 20,
                  "unidade": "kg",
                  "cidade": "Campinas",
                  "estado": "sp",
                  "vendedor": "Empresa de teste",
                  "whatsapp": "(11) 98765-4321"
                }
                """;

        mockMvc.perform(post("/api/anuncios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(anuncio))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Retalho de teste"))
                .andExpect(jsonPath("$.estado").value("SP"))
                .andExpect(jsonPath("$.whatsapp").value("5511987654321"));
    }

    @Test
    void rejeitaAnuncioIncompletoComMensagemEstruturada() throws Exception {
        mockMvc.perform(post("/api/anuncios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty())
                .andExpect(jsonPath("$.errors.titulo").isNotEmpty())
                .andExpect(jsonPath("$.errors.whatsapp").isNotEmpty());
    }

    @Test
    void rejeitaWhatsappEUfInvalidos() throws Exception {
        String anuncioInvalido = """
                {
                  "titulo": "Chapa com dados inválidos",
                  "categoria": "Chapas",
                  "descricao": "Teste de validação de campos",
                  "preco": 10.0,
                  "quantidade": 5,
                  "unidade": "kg",
                  "cidade": "São Paulo",
                  "estado": "XX",
                  "vendedor": "Metal Teste",
                  "whatsapp": "abc-123"
                }
                """;

        mockMvc.perform(post("/api/anuncios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(anuncioInvalido))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.estado").isNotEmpty())
                .andExpect(jsonPath("$.errors.whatsapp").isNotEmpty());
    }
}
