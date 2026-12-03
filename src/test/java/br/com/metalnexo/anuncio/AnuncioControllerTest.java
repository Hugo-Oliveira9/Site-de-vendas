package br.com.metalnexo.anuncio;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.everyItem;
import static org.hamcrest.Matchers.greaterThanOrEqualTo;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.nullValue;
import static org.hamcrest.Matchers.startsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:metalnexo-test;DB_CLOSE_DELAY=-1",
        "metalnexo.uploads.dir=target/test-uploads",
        "metalnexo.ratelimit.enabled=false"
})
@AutoConfigureMockMvc
class AnuncioControllerTest {

    private static final byte[] PNG_MINIMO_VALIDO = new byte[] {
            (byte) 0x89, 0x50, 0x4E, 0x47, 0x0D, 0x0A, 0x1A, 0x0A,
            0x00, 0x00, 0x00, 0x0D, 0x49, 0x48, 0x44, 0x52
    };

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void listaAnunciosDeExemploComPrecosOcultosParaVisitante() throws Exception {
        mockMvc.perform(get("/api/anuncios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(6))))
                .andExpect(jsonPath("$[0].titulo").isNotEmpty())
                .andExpect(jsonPath("$[0].precoOculto").value(true))
                .andExpect(jsonPath("$[0].preco").value(nullValue()));
    }

    @Test
    void buscaAnuncioPorIdERetorna404QuandoInexistente() throws Exception {
        MvcResult listaResult = mockMvc.perform(get("/api/anuncios"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode lista = objectMapper.readTree(listaResult.getResponse().getContentAsString());
        long primeiroId = lista.get(0).get("id").asLong();

        mockMvc.perform(get("/api/anuncios/{id}", primeiroId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(primeiroId))
                .andExpect(jsonPath("$.titulo").isNotEmpty());

        mockMvc.perform(get("/api/anuncios/{id}", 999999L))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").isNotEmpty());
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
    void filtraPorTipoMetalCondicaoEOrdenacaoQuandoAutenticado() throws Exception {
        String cadastro = """
                {
                  "nome": "Empresa Teste Ordenacao Ltda",
                  "email": "ordenacao@metalnexo.test",
                  "senha": "segredo123",
                  "tipoConta": "EMPRESA",
                  "perfilDocumento": "CNPJ_ME",
                  "documento": "11.222.333/0001-81"
                }
                """;
        MvcResult authResult = mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cadastro))
                .andExpect(status().isCreated())
                .andReturn();
        String token = objectMapper.readTree(authResult.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(get("/api/anuncios")
                        .header("Authorization", "Bearer " + token)
                        .param("tipoMetal", "Alumínio")
                        .param("condicao", "Rebarba / Sucata"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(greaterThanOrEqualTo(1))))
                .andExpect(jsonPath("$[*].tipoMetal", everyItem(is("Alumínio"))))
                .andExpect(jsonPath("$[*].condicao", everyItem(is("Rebarba / Sucata"))))
                .andExpect(jsonPath("$[0].precoOculto").value(false));

        MvcResult ordenadoResult = mockMvc.perform(get("/api/anuncios")
                        .header("Authorization", "Bearer " + token)
                        .param("ordenar", "menor_preco"))
                .andExpect(status().isOk())
                .andReturn();
        JsonNode itens = objectMapper.readTree(ordenadoResult.getResponse().getContentAsString());
        double primeiroPreco = itens.get(0).get("preco").asDouble();
        double ultimoPreco = itens.get(itens.size() - 1).get("preco").asDouble();
        org.junit.jupiter.api.Assertions.assertTrue(primeiroPreco <= ultimoPreco);
    }

    @Test
    void listaAnunciosPaginados() throws Exception {
        mockMvc.perform(get("/api/anuncios/paginado")
                        .param("pagina", "0")
                        .param("tamanho", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(2)))
                .andExpect(jsonPath("$.pagina").value(0))
                .andExpect(jsonPath("$.tamanho").value(2))
                .andExpect(jsonPath("$.totalItens", greaterThanOrEqualTo(6)))
                .andExpect(jsonPath("$.totalPaginas", greaterThanOrEqualTo(3)))
                .andExpect(jsonPath("$.temAnterior").value(false))
                .andExpect(jsonPath("$.temProxima").value(true));

        mockMvc.perform(get("/api/anuncios/paginado")
                        .param("pagina", "1")
                        .param("tamanho", "2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens", hasSize(2)))
                .andExpect(jsonPath("$.temAnterior").value(true));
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
                  "whatsapp": "(11) 98765-4321",
                  "tipoMetal": "Aço inox",
                  "condicao": "Sobra nova",
                  "modalidadeEntrega": "Retirada ou entrega"
                }
                """;

        mockMvc.perform(post("/api/anuncios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(anuncio))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Retalho de teste"))
                .andExpect(jsonPath("$.estado").value("SP"))
                .andExpect(jsonPath("$.whatsapp").value("5511987654321"))
                .andExpect(jsonPath("$.tipoMetal").value("Aço inox"))
                .andExpect(jsonPath("$.condicao").value("Sobra nova"))
                .andExpect(jsonPath("$.modalidadeEntrega").value("Retirada ou entrega"));
    }

    @Test
    void fazUploadDeImagemValidaEAtualizaAnuncio() throws Exception {
        String anuncio = """
                {
                  "titulo": "Chapa com foto",
                  "categoria": "Chapas",
                  "descricao": "Lote com foto real do material",
                  "preco": 14.0,
                  "quantidade": 10,
                  "unidade": "kg",
                  "cidade": "Sorocaba",
                  "estado": "SP",
                  "vendedor": "Aço Forte",
                  "whatsapp": "11999998888"
                }
                """;

        MvcResult createdResult = mockMvc.perform(post("/api/anuncios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(anuncio))
                .andExpect(status().isCreated())
                .andReturn();

        long id = objectMapper.readTree(createdResult.getResponse().getContentAsString()).get("id").asLong();
        MockMultipartFile arquivoPng = new MockMultipartFile(
                "arquivo", "chapa.png", "image/png", PNG_MINIMO_VALIDO);

        MvcResult uploadResult = mockMvc.perform(multipart("/api/anuncios/{id}/imagem", id)
                        .file(arquivoPng))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.imagemUrl", startsWith("/uploads/")))
                .andReturn();

        String imagemUrl = objectMapper.readTree(uploadResult.getResponse().getContentAsString())
                .get("imagemUrl").asText();

        mockMvc.perform(get(imagemUrl))
                .andExpect(status().isOk());
    }

    @Test
    void rejeitaArquivoQueNaoEhImagemNoUpload() throws Exception {
        MvcResult listaResult = mockMvc.perform(get("/api/anuncios"))
                .andExpect(status().isOk())
                .andReturn();
        long id = objectMapper.readTree(listaResult.getResponse().getContentAsString()).get(0).get("id").asLong();

        MockMultipartFile arquivoFalso = new MockMultipartFile(
                "arquivo", "falso.jpg", "image/jpeg", "isto nao e uma imagem".getBytes());

        mockMvc.perform(multipart("/api/anuncios/{id}/imagem", id)
                        .file(arquivoFalso))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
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

    @Test
    void geraCodigoGerenciamentoSemExporNaConsultaEMarcaComoVendido() throws Exception {
        String anuncio = """
                {
                  "titulo": "Lote para controle de status",
                  "categoria": "Chapas",
                  "descricao": "Teste de ciclo de vida ativo/vendido",
                  "preco": 15.0,
                  "quantidade": 30,
                  "unidade": "kg",
                  "cidade": "Curitiba",
                  "estado": "PR",
                  "vendedor": "Sul Metais",
                  "whatsapp": "41999997777"
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/anuncios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(anuncio))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("ATIVO"))
                .andExpect(jsonPath("$.codigoGerenciamento", startsWith("MN-")))
                .andReturn();

        JsonNode json = objectMapper.readTree(created.getResponse().getContentAsString());
        long id = json.get("id").asLong();
        String codigo = json.get("codigoGerenciamento").asText();

        // Consulta pública nunca expõe código nem hash
        mockMvc.perform(get("/api/anuncios/{id}", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.codigoGerenciamento").doesNotExist())
                .andExpect(jsonPath("$.codigoGerenciamentoHash").doesNotExist());

        // Código inválido retorna 403
        mockMvc.perform(patch("/api/anuncios/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"MN-0000-0000\",\"status\":\"VENDIDO\"}"))
                .andExpect(status().isForbidden());

        // Código válido marca como VENDIDO
        mockMvc.perform(patch("/api/anuncios/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"" + codigo + "\",\"status\":\"VENDIDO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VENDIDO"));

        // Listagem padrão oculta vendidos, mas incluirVendidos=true exibe
        mockMvc.perform(get("/api/anuncios").param("busca", "controle de status"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", not(hasItem((int) id))));

        mockMvc.perform(get("/api/anuncios")
                        .param("busca", "controle de status")
                        .param("incluirVendidos", "true"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[*].id", hasItem((int) id)));

        // Código válido reativa o anúncio
        mockMvc.perform(patch("/api/anuncios/{id}/status", id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"codigo\":\"" + codigo.toLowerCase() + "\",\"status\":\"ATIVO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ATIVO"));
    }

    @Test
    void excluiAnuncioApenasComCodigoValido() throws Exception {
        String anuncio = """
                {
                  "titulo": "Lote temporário para exclusão",
                  "categoria": "Outros",
                  "descricao": "Será removido no teste",
                  "preco": 5.0,
                  "quantidade": 10,
                  "unidade": "kg",
                  "cidade": "Belo Horizonte",
                  "estado": "MG",
                  "vendedor": "Minas Aço",
                  "whatsapp": "31988887777"
                }
                """;

        MvcResult created = mockMvc.perform(post("/api/anuncios")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(anuncio))
                .andExpect(status().isCreated())
                .andReturn();

        JsonNode json = objectMapper.readTree(created.getResponse().getContentAsString());
        long id = json.get("id").asLong();
        String codigo = json.get("codigoGerenciamento").asText();

        mockMvc.perform(delete("/api/anuncios/{id}", id)
                        .header("X-Codigo-Gerenciamento", "MN-ERRADO"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/api/anuncios/{id}", id)
                        .header("X-Codigo-Gerenciamento", codigo))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/anuncios/{id}", id))
                .andExpect(status().isNotFound());
    }
}
