package io.github.wesleyfebarretos.urlshortener.idgenerator.repositories;

public interface IdAllocationRepository {
    Block reserveBlock(long blockSize);

    record Block(long startInclusive, long endInclusive) {
    }
}
