package io.github.wesleyfebarretos.urlshortener.idgenerator.services;

import io.github.wesleyfebarretos.urlshortener.idgenerator.repositories.IdAllocationRepository;
import io.github.wesleyfebarretos.urlshortener.idgenerator.repositories.IdAllocationRepository.Block;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.OptionalLong;

@Service
@RequiredArgsConstructor
public class IdAllocationsService {
    private static final int BLOCK_SIZE = 10_000;
    private final IdAllocationRepository idAllocationRepository;
    private AllocationBlock allocationBlock;

    public synchronized long nextId() {
        if (allocationBlock == null) {
            allocationBlock = new AllocationBlock(idAllocationRepository.reserveBlock(BLOCK_SIZE));
        }

        OptionalLong nextId = allocationBlock.nextId();

        if (nextId.isEmpty()) {
            allocationBlock.reset(idAllocationRepository.reserveBlock(BLOCK_SIZE));
            nextId = allocationBlock.nextId();
        }

        return nextId.orElseThrow();
    }

    static class AllocationBlock {
        private long currentId;
        private long endInclusive;

        AllocationBlock(Block block) {
            reset(block);
        }

        void reset(Block block) {
            this.currentId = block.startInclusive();
            this.endInclusive = block.endInclusive();
        }

        OptionalLong nextId() {
            if (currentId <= endInclusive) {
                return OptionalLong.of(currentId++);
            }

            return OptionalLong.empty();
        }
    }
}
