package br.com.metalnexo.usuario;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:metalnexo-auth-test;DB_CLOSE_DELAY=-1",
        "metalnexo.uploads.dir=target/test-uploads-auth",
        "metalnexo.ratelimit.enabled=false"
})
@AutoConfigureMockMvc
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void cadastraEmpresaCnpjMeELiberaValoresNaConsulta() throws Exception {
        // Visitante anônimo vê precoOculto=true e preco=null
        mockMvc.perform(get("/api/anuncios/paginado"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].precoOculto").value(true))
                .andExpect(jsonPath("$.itens[0].preco").value(nullValue()));

        String cadastroEmpresa = """
                {
                  "nome": "Metalúrgica Teste ME",
                  "email": "empresa-me@metalnexo.test",
                  "senha": "senhaSegura123",
                  "tipoConta": "EMPRESA",
                  "perfilDocumento": "CNPJ_ME",
                  "documento": "45.997.418/0001-53",
                  "whatsapp": "(11) 98888-7777",
                  "cidade": "Guarulhos",
                  "estado": "SP"
                }
                """;

        MvcResult cadastroResult = mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cadastroEmpresa))
                .andExpect(status().isCreated())
                .andExpect(header().string("Set-Cookie", containsString(AuthService.COOKIE_NOME + "=")))
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.usuario.tipoConta").value("EMPRESA"))
                .andExpect(jsonPath("$.usuario.perfilDocumento").value("CNPJ_ME"))
                .andExpect(jsonPath("$.usuario.documentoFormatado").value("45.997.418/0001-53"))
                .andReturn();

        Cookie sessionCookie = cadastroResult.getResponse().getCookie(AuthService.COOKIE_NOME);

        // Com cookie de sessão, preços ficam visíveis
        mockMvc.perform(get("/api/anuncios/paginado").cookie(sessionCookie))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.itens[0].precoOculto").value(false))
                .andExpect(jsonPath("$.itens[0].preco").isNumber());

        // Logout volta a ocultar os preços
        mockMvc.perform(post("/api/auth/logout").cookie(sessionCookie))
                .andExpect(status().isNoContent())
                .andExpect(header().string("Set-Cookie", containsString("Max-Age=0")));
    }

    @Test
    void cadastraUsuarioComumCpfEContaMeiComLogin() throws Exception {
        String cadastroCpf = """
                {
                  "nome": "Carlos Eduardo Ferreira",
                  "email": "carlos.cpf@metalnexo.test",
                  "senha": "minhasenha123",
                  "tipoConta": "INDIVIDUAL",
                  "perfilDocumento": "CPF",
                  "documento": "529.982.247-25"
                }
                """;

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cadastroCpf))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.tipoConta").value("INDIVIDUAL"))
                .andExpect(jsonPath("$.usuario.perfilRotulo").value("CPF"));

        String cadastroMei = """
                {
                  "nome": "Oficina Silva MEI",
                  "email": "oficina.mei@metalnexo.test",
                  "senha": "meiSenha123",
                  "tipoConta": "INDIVIDUAL",
                  "perfilDocumento": "MEI",
                  "documento": "19.131.243/0001-97"
                }
                """;

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(cadastroMei))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.tipoConta").value("INDIVIDUAL"))
                .andExpect(jsonPath("$.usuario.perfilRotulo").value("MEI"));

        // Login com senha errada retorna 401
        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"carlos.cpf@metalnexo.test\",\"senha\":\"errada\"}"))
                .andExpect(status().isUnauthorized());

        // Login válido retorna token e libera preços
        MvcResult loginResult = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"carlos.cpf@metalnexo.test\",\"senha\":\"minhasenha123\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true))
                .andReturn();

        String token = objectMapper.readTree(loginResult.getResponse().getContentAsString()).get("token").asText();

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.autenticado").value(true))
                .andExpect(jsonPath("$.usuario.email").value("carlos.cpf@metalnexo.test"));
    }

    @Test
    void rejeitaDocumentosInvalidosIncompatibilidadeEDuplicidade() throws Exception {
        // CNPJ inválido
        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Empresa Inválida",
                                  "email": "inv1@metalnexo.test",
                                  "senha": "senha123",
                                  "tipoConta": "EMPRESA",
                                  "perfilDocumento": "CNPJ_ME",
                                  "documento": "11.111.111/1111-11"
                                }
                                """))
                .andExpect(status().isBadRequest());

        // Tipo EMPRESA tentando usar perfil CPF
        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Empresa Incompatível",
                                  "email": "inv2@metalnexo.test",
                                  "senha": "senha123",
                                  "tipoConta": "EMPRESA",
                                  "perfilDocumento": "CPF",
                                  "documento": "52998224725"
                                }
                                """))
                .andExpect(status().isBadRequest());

        // Cadastro válido + duplicado retorna 409
        String valido = """
                {
                  "nome": "Aço Duplicado Ltda",
                  "email": "duplicado@metalnexo.test",
                  "senha": "senha123",
                  "tipoConta": "EMPRESA",
                  "perfilDocumento": "CNPJ_EMPRESA",
                  "documento": "27.865.757/0001-02"
                }
                """;
        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valido))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(valido))
                .andExpect(status().isConflict());
    }

    @Test
    void usuarioLogadoPublicaEGerenciaProprioAnuncioSemCodigo() throws Exception {
        MvcResult authResult = mockMvc.perform(post("/api/auth/cadastro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nome": "Serralheria Real Ltda",
                                  "email": "dono@metalnexo.test",
                                  "senha": "senha123",
                                  "tipoConta": "EMPRESA",
                                  "perfilDocumento": "CNPJ_ME",
                                  "documento": "33.000.167/0001-01"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String token = objectMapper.readTree(authResult.getResponse().getContentAsString()).get("token").asText();

        MvcResult created = mockMvc.perform(post("/api/anuncios")
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "titulo": "Lote do usuário logado",
                                  "categoria": "Chapas",
                                  "descricao": "Publicado com conta empresarial",
                                  "preco": 19.50,
                                  "quantidade": 50,
                                  "unidade": "kg",
                                  "cidade": "São Paulo",
                                  "estado": "SP",
                                  "vendedor": "Serralheria Real Ltda",
                                  "whatsapp": "11999990000"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.vendedorTipoConta").value("CNPJ · ME"))
                .andExpect(jsonPath("$.pertenceAoUsuario").value(true))
                .andReturn();

        long id = objectMapper.readTree(created.getResponse().getContentAsString()).get("id").asLong();

        // Dono logado marca como vendido sem precisar informar o código
        mockMvc.perform(patch("/api/anuncios/{id}/status", id)
                        .header("Authorization", "Bearer " + token)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"VENDIDO\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("VENDIDO"));

        // Dono logado exclui sem precisar informar o código
        mockMvc.perform(delete("/api/anuncios/{id}", id)
                        .header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }
}
