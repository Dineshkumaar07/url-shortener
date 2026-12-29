package com.urlshortener.link;

import java.net.URI;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedirectController {
    private final LinkService service;

    public RedirectController(LinkService service) {
        this.service = service;
    }

    @GetMapping("/{code}")
    public ResponseEntity<Void> redirect(@PathVariable String code) {
        return service.getLinkByCode(code)
                .map(link -> ResponseEntity.status(HttpStatus.FOUND)
                        // toASCIIString encodes non-English characters, which headers cannot carry
                        .header(HttpHeaders.LOCATION, URI.create(link.originalUrl()).toASCIIString())
                        .<Void>build())
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
