package io.github.wesleyfebarretos.urlshortener.idgenerator.integration.http;

import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
public class HealthTest extends HttpBaseIntegrationTest {
    private final MockMvc mockMvc;

    @Test
    @DisplayName("It should report liveness as UP")
    void livenessProbe() throws Exception {
        mockMvc.perform(get("/livez").accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("It should report readiness as UP when the database is available")
    void readinessProbe() throws Exception {
        mockMvc.perform(get("/readyz").accept(MediaType.APPLICATION_JSON))
                .andDo(print())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.status").value("UP"))
                .andExpect(status().isOk());
    }

    @Nested
    @DisplayName("When dependencies are down")
    @TestPropertySource(properties = {
            "spring.datasource.hikari.connection-timeout=1000",
            "management.endpoint.health.group.readiness.show-components=always"
    })@DirtiesContext
    @RequiredArgsConstructor(onConstructor_ = @__(@Autowired))
    class DependenciesDown {
        private final MockMvc mockMvc;
        private final PostgreSQLContainer postgres;

        @Test
        @DisplayName("it should be alive but not ready")
        void aliveButNotReady() throws Exception {
            postgres.stop();

            mockMvc.perform(get("/readyz"))
                    .andExpect(status().isServiceUnavailable())
                    .andExpect(jsonPath("$.components.db.status").value("DOWN"));

            mockMvc.perform(get("/livez")).andExpect(status().isOk());
        }
    }
}
