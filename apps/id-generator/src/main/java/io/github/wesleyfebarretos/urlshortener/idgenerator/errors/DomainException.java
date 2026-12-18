package io.github.wesleyfebarretos.urlshortener.idgenerator.errors;

import lombok.Getter;

import java.util.LinkedHashMap;
import java.util.Map;

@Getter
public abstract class DomainException extends RuntimeException {
    private final ErrorCategory category;
    private final String code;
    private final Map<String, Object> properties = new LinkedHashMap<>();

    protected DomainException(ErrorCategory category, String code, String message) {
        super(message);
        this.category = category;
        this.code = code;
    }

    protected DomainException with(String key, Object value) {
        properties.put(key, value);
        return this;
    }

}
