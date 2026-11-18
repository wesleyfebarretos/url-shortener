package io.github.wesleyfebarretos.urlshortener.api.repositories;

import io.github.wesleyfebarretos.urlshortener.api.entities.UrlEntity;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@RequiredArgsConstructor
public class UrlRepositoryCustomImpl implements UrlRepositoryCustom {
    @PersistenceContext
    private EntityManager entityManager;


    @Override
    @Transactional
    public UrlEntity insert(UrlEntity url) {
        entityManager.persist(url);
        entityManager.flush();
        return url;
    }
}
