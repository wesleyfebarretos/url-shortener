package io.github.wesleyfebarretos.urlshortener.api.repositories;

import io.github.wesleyfebarretos.urlshortener.api.entities.UrlEntity;

public interface UrlRepositoryCustom {
    UrlEntity insert(UrlEntity url);
}