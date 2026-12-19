package io.github.wesleyfebarretos.urlshortener.idgenerator.integration.http;

import com.jayway.jsonpath.JsonPath;
import io.github.wesleyfebarretos.urlshortener.idgenerator.testutils.ConcurrentCalls;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.concurrent.Callable;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.greaterThan;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultHandlers.print;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class IdAllocationsControllerTest extends HttpBaseIntegrationTest{

    private final MockMvc mockMvc;

    @Test
    @DisplayName("It should generate a new id")
    void generateId() throws Exception {
        mockMvc.perform(post("/ids/next"))
                .andDo(print())
                .andExpect(content().contentTypeCompatibleWith(
                        MediaType.APPLICATION_JSON
                ))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.id").isNumber())
                .andExpect(jsonPath("$.data.id").value(greaterThan(0L), Long.class));
    }

    @Test
    @DisplayName("It should generate ids with no duplicates in concurrent requests")
    void generateIdsConcurrently() throws Exception {
        Callable<Long> generateId = () -> {
            String response = mockMvc.perform(post("/ids/next"))
                    .andExpect(content().contentTypeCompatibleWith(
                            MediaType.APPLICATION_JSON
                    ))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.data.id").isNumber())
                    .andExpect(jsonPath("$.data.id").value(greaterThan(0L), Long.class))
                    .andReturn()
                    .getResponse()
                    .getContentAsString();

            Number id = JsonPath.read(response, "$.data.id");

            return id.longValue();
        };

        int workers = 100;
        int callsPerWorker = 101;

        List<Long> ids = ConcurrentCalls.run(workers, callsPerWorker, generateId);

        assertThat(ids)
                .hasSize(workers * callsPerWorker)
                .allMatch(id -> id > 0)
                .doesNotHaveDuplicates()
                .containsExactlyInAnyOrderElementsOf(
                        LongStream.rangeClosed(1, workers * callsPerWorker).boxed().toList()
                );
    }
}
