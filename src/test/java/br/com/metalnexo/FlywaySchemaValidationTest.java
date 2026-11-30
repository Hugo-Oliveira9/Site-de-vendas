package br.com.metalnexo;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:metalnexo-flyway-test;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1",
        "spring.flyway.enabled=true",
        "spring.jpa.hibernate.ddl-auto=validate",
        "metalnexo.seed.enabled=false",
        "metalnexo.uploads.dir=target/test-uploads-flyway",
        "metalnexo.ratelimit.enabled=true",
        "metalnexo.ratelimit.max-requests-per-minute=2",
        "metalnexo.cors.allowed-origins=https://*.vercel.app"
})
@AutoConfigureMockMvc
class FlywaySchemaValidationTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void aplicaMigracaoFlywayValidaSchemaHibernateEExpoeHealthCheck() throws Exception {
        // Sem seed em produção, o banco começa vazio
        mockMvc.perform(get("/api/anuncios"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));

        // Health check do Actuator responde UP
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));
    }

    @Test
    void aplicaRateLimitEmRequisicoesDeEscritaExcessivas() throws Exception {
        String ipTeste = "198.51.100.42";

        // 2 primeiras requisições passam pelo limite (mesmo retornando 400 por payload vazio)
        mockMvc.perform(post("/api/anuncios")
                        .header("X-Forwarded-For", ipTeste)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/anuncios")
                        .header("X-Forwarded-For", ipTeste)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());

        // 3ª requisição no mesmo minuto é bloqueada com 429
        mockMvc.perform(post("/api/anuncios")
                        .header("X-Forwarded-For", ipTeste)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isTooManyRequests())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void permitePreflightCorsParaFrontendVercel() throws Exception {
        mockMvc.perform(options("/api/anuncios/1")
                        .header("Origin", "https://metalnexo.vercel.app")
                        .header("Access-Control-Request-Method", "DELETE")
                        .header("Access-Control-Request-Headers", "X-Codigo-Gerenciamento"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "https://metalnexo.vercel.app"));
    }
}
