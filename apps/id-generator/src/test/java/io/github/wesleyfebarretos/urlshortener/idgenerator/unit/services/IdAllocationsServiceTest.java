package io.github.wesleyfebarretos.urlshortener.idgenerator.unit.services;

import io.github.wesleyfebarretos.urlshortener.idgenerator.repositories.IdAllocationRepository;
import io.github.wesleyfebarretos.urlshortener.idgenerator.services.IdAllocationsService;
import io.github.wesleyfebarretos.urlshortener.idgenerator.testutils.ConcurrentCalls;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.concurrent.atomic.AtomicLong;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class IdAllocationsServiceTest {
    @Mock
    private IdAllocationRepository idAllocationRepository;

    @InjectMocks
    private IdAllocationsService idAllocationsService;

    @Test
    @DisplayName("It should generate unique ids under concurrent calls")
    void generateUniqueIdsConcurrently() throws Exception {
        var nextId = new AtomicLong(1);
        var blockSize = 10;

        when(idAllocationRepository.reserveBlock(anyLong())).thenAnswer(_ -> {
            long start = nextId.getAndAdd(blockSize);
            return new IdAllocationRepository.Block(start, start + blockSize - 1);
        });

        var workers = 20;
        var callsPerWorker = 500;

        List<Long> ids = ConcurrentCalls.run(workers, callsPerWorker, idAllocationsService::nextId);

        assertThat(ids).hasSize(workers * callsPerWorker).doesNotHaveDuplicates();
    }

    @Test
    @DisplayName("It should reserve a new block only when the current one is exhausted")
    void reserveNewBlockOnlyWhenExhausted() throws Exception {
        when(idAllocationRepository.reserveBlock(anyLong()))
                .thenReturn(new IdAllocationRepository.Block(1,2))
                .thenReturn(new IdAllocationRepository.Block(3,3))
                .thenReturn(new IdAllocationRepository.Block(4,5));

        idAllocationsService.nextId();
        idAllocationsService.nextId();
        verify(idAllocationRepository, times(1)).reserveBlock(anyLong());

        idAllocationsService.nextId();
        verify(idAllocationRepository, times(2)).reserveBlock(anyLong());

        idAllocationsService.nextId();
        idAllocationsService.nextId();
        verify(idAllocationRepository, times(3)).reserveBlock(anyLong());
    }

    @Test
    @DisplayName("it should recover after a failure to reserve next block")
    void recoverAfterReserveFailure() {
        when(idAllocationRepository.reserveBlock(anyLong()))
                .thenReturn(new IdAllocationRepository.Block(1,1))
                .thenThrow(new IllegalArgumentException("invalid block size"))
                .thenReturn(new IdAllocationRepository.Block(2,2));

        assertThat(idAllocationsService.nextId()).isEqualTo(1);
        assertThatThrownBy(idAllocationsService::nextId).isInstanceOf(IllegalArgumentException.class);
        assertThat(idAllocationsService.nextId()).isEqualTo(2);
    }
}
