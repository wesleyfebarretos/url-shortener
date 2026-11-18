package io.github.wesleyfebarretos.urlshortener.api.services;

import io.github.wesleyfebarretos.urlshortener.api.repositories.UrlRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UrlSequenceService {
    /*
     * Starting the ID at this value ensures that its Base62 representation
     * contains at least 4 characters, making generated short codes
     * less predictable from the beginning.
     */
    private static final long INITIAL_ID = 4_000_000L;
    private static final String SEQUENCE_COUNTER_KEY = "url:{sequence}:counter";
    private static final String RECOVERY_LOCK_KEY = "url:{sequence}:recovery-lock";
    private static final String GENERATION_KEY = "url:{sequence}:generation";

    private final UrlRepository urlRepository;

    public long nextId() {
        String pseudoLogic = """
            INC ATOMIC SEQUENCE_COUNTER_KEY IF THE KEY DOESNT EXIST RETURNS NULL
            IF THE KEY IS NULL:
               TRY TO ACQUIRE THE LOCK:
                LOCK ACQUIRED? 
                    GET THE MAX ID IN DATABASE AND UPDATE THE SEQUENCE INCR WITH MAX(INITIAL_ID, MAX_ID)
                    RETURNS NEXT_ID
                RECOVERING ?
                    RETRY WITH JIT
                EVERYTHING OK ?
                    INCR AND RETURNS
        """;
        return 1L;
    }
}
