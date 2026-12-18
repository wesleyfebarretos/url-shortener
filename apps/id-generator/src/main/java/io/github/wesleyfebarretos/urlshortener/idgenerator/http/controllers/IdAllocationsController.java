package io.github.wesleyfebarretos.urlshortener.idgenerator.http.controllers;

import io.github.wesleyfebarretos.urlshortener.idgenerator.services.IdAllocationsService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/ids")
@Validated
public class IdAllocationsController {
    private final IdAllocationsService idAllocationsService;

    @PostMapping("/next")
    @ResponseStatus(HttpStatus.CREATED)
    NextIdResponse nextId() {
        return NextIdResponse.of(idAllocationsService.nextId());
    }

    record NextIdResponse(
            Data data
    ) {
        public static NextIdResponse of(long id) {
            return new NextIdResponse(new Data(id));
        }

        record Data(long id) {
        }
    }
}
