package io.github.wesleyfebarretos.urlshortener.idgenerator.repositories;

import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class IdAllocationRepositoryImpl implements IdAllocationRepository {
    private final JdbcClient jdbcClient;

    @Override
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public Block reserveBlock(long blockSize) {
        if (blockSize <= 0) {
            throw new IllegalArgumentException(String.format("Block size must be positive, but was %d", blockSize));
        }

        return jdbcClient.sql(""" 
                        UPDATE
                            id_allocations
                        SET
                            next_id = next_id + :blockSize,
                            updated_at = DEFAULT
                        WHERE
                            name = :name
                        RETURNING
                            next_id - :blockSize AS start_inclusive,
                            next_id - 1 AS end_inclusive;
                        """)
                .param("name", "url-shortener")
                .param("blockSize", blockSize)
                .query((rs, _) -> new Block(
                        rs.getLong("start_inclusive"),
                        rs.getLong("end_inclusive")
                ))
                .optional()
                .orElseThrow(() -> new IllegalStateException(
                        "Required ID allocation 'url-shortener' is missing. " +
                                "Verify that the id-generator migrations were applied to this database."
                ));
    }
}
