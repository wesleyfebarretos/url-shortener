package io.github.wesleyfebarretos.urlshortener.api.controllers.url;

//import com.spring.app.urlshorter.entity.UrlEntity;
//import com.spring.app.urlshorter.entity.UserEntity;
//import com.spring.app.urlshorter.service.UrlService;
//import io.jsonwebtoken.Claims;
//import jakarta.persistence.EntityManager;
//import jakarta.servlet.http.HttpServletRequest;
//import jakarta.validation.Valid;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.jdbc.core.namedparam.NamedParameterJdbcOperations;
//import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("urls")
@RequiredArgsConstructor
public class UrlController {
//    @GetMapping("/{shortCode}")
//    @ResponseStatus(HttpStatus.OK)
//    public ResponseEntity<Object> findOneByShortCode(@PathVariable String shortCode) {
//        return ResponseEntity.ok(Map.of("response", "ok"));
//    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<Object> save(HttpServletRequest req, @RequestBody Object body) {
        return ResponseEntity.ok(Map.of("url", body.toString()));
    }
//    private final UrlService urlService;
//    private final EntityManager entityManager;
//
//    @PostMapping
//    @ResponseStatus(HttpStatus.CREATED)
//    public SaveUrlResponse save(HttpServletRequest req, @RequestBody @Valid SaveUrlRequest url) {
//        Claims claims  =(Claims) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
//
//        UserEntity user = new UserEntity().setId(Long.valueOf(claims.get("id").toString()));
//
//        UrlEntity newUrl = UrlEntity.builder()url
//                .originalAddress(url.url())
//                .user(user)
//                .build();
//
//        String scheme = req.getScheme();             // http or https
//        String serverName = req.getServerName();     // domain or IP
//        int serverPort = req.getServerPort();        // port number
//
//        UrlEntity newEntity =  urlService.save(newUrl);
//
//        String shortUrl = scheme + "://" + serverName + (serverPort != 80 && serverPort != 443 ? ":" + serverPort : "");
//
//        return new SaveUrlResponse(shortUrl.concat("/" + newEntity.getShortCode()));
//    }
//
//    @GetMapping("/{shortCode}")
//    public ResponseEntity<Void> findOneByShortCode(@PathVariable String shortCode) {
//        UrlEntity url = urlService.findByShortCode(shortCode);
//
//        return ResponseEntity.status(HttpStatus.FOUND)
//                .location(URI.create(url.getOriginalAddress()))
//                .build();
//    }
}
