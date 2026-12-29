package com.urlshortener.link;

import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/links")
public class LinkController {
    private final LinkService service;
    private final UrlValidator validator;
    private final String baseUrl;

    public LinkController(LinkService service, UrlValidator validator,
                          @Value("${app.base-url}") String baseUrl) {
        this.service = service;
        this.validator = validator;
        this.baseUrl = baseUrl;
    }

    @PostMapping
    public ResponseEntity<LinkResponse> create(@Valid @RequestBody CreateLinkRequest request) {
        if (!validator.isValid(request.url())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "URL is not allowed");
        }
        Link link = service.createLink(request.url());
        String shortUrl = baseUrl + "/" + link.code();
        return ResponseEntity.created(URI.create(shortUrl))
                .body(new LinkResponse(link.code(), shortUrl, link.originalUrl(), link.createdAt()));
    }
}
