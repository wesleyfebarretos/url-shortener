package io.github.wesleyfebarretos.urlshortener.api.services;


import io.github.wesleyfebarretos.urlshortener.api.entities.UrlEntity;
import io.github.wesleyfebarretos.urlshortener.api.repositories.UrlRepository;
import io.github.wesleyfebarretos.urlshortener.api.utils.Base62;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UrlService {
    private final UrlRepository urlRepository;

    private final StringRedisTemplate redisTemplate;

    @Transactional
    public UrlEntity save(UrlEntity url) {
        long id = redisTemplate.opsForValue().increment(SEQUENCE_KEY);

        if (id < INITIAL_ID) {
            long maxId = Math.max(INITIAL_ID, urlRepository.maxId());

            id = redisTemplate.opsForValue().increment(SEQUENCE_KEY, maxId);
        }

        String shortCode = Base62.encode(id);

        System.out.printf("Real short code %s\n", shortCode);

        url.setId(id);
        url.setShortCode(shortCode);

        return urlRepository.save(url);
    }
}
