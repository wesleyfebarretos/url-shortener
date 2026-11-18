package io.github.wesleyfebarretos.urlshortener.api.repositories;

import io.github.wesleyfebarretos.urlshortener.api.entities.UrlEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface UrlRepository extends JpaRepository<UrlEntity, Long>, UrlRepositoryCustom {
    @Query("SELECT COALESCE(MAX(u.id), 0) FROM UrlEntity u")
    Long maxId();
}