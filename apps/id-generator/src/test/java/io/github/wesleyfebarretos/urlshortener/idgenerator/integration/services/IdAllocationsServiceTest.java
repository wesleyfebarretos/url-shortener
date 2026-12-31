package io.github.wesleyfebarretos.urlshortener.idgenerator.integration.services;

import io.github.wesleyfebarretos.urlshortener.idgenerator.integration.http.HttpBaseIntegrationTest;
import io.github.wesleyfebarretos.urlshortener.idgenerator.repositories.IdAllocationRepository;
import io.github.wesleyfebarretos.urlshortener.idgenerator.testutils.ConcurrentCalls;
import lombok.RequiredArgsConstructor;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import io.github.wesleyfebarretos.urlshortener.idgenerator.services.IdAllocationsService;

import static org.assertj.core.api.Assertions.assertThat;

@RequiredArgsConstructor(onConstructor = @__(@Autowired))
public class IdAllocationsServiceTest extends HttpBaseIntegrationTest {
    private final IdAllocationRepository idAllocationRepository;

    @Test
    @DisplayName("It should generate unique ids across multiple instances")
    void generateUniqueIdsAcrossInstances() throws Exception {
        var instances = List.of(
                new IdAllocationsService(idAllocationRepository),
                new IdAllocationsService(idAllocationRepository)
        );

        var turn = new AtomicInteger();
        var workers = 20;
        var callsPerWorker = 1_100;

        List<Long> ids = ConcurrentCalls.run(workers, callsPerWorker,
                () -> instances.get(turn.getAndIncrement() % 2).nextId());

        assertThat(ids)
                .hasSize(workers * callsPerWorker)
                .doesNotHaveDuplicates();
    }
}
