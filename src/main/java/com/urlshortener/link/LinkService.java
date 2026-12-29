package com.urlshortener.link;

import org.springframework.stereotype.Service;
import java.util.Optional;
import java.time.Instant;

@Service
public class LinkService {
    private final LinkRepository repository;
    private final CodeGenerator codeGenerator;
    private static final int MAX_ATTEMPTS = 5;
    public LinkService(LinkRepository repository, CodeGenerator codeGenerator) {
        this.repository = repository;
        this.codeGenerator = codeGenerator;
    }

    public Link createLink(String originalUrl) {
        for(int i = 1; i <= MAX_ATTEMPTS; i++){
            String code = codeGenerator.generate();
            Link link = new Link(code, originalUrl, Instant.now());
            if(repository.save(link)){
                return link;
            }
        }
        throw new IllegalStateException("Failed to generate unique code for link");
    }
    public Optional<Link> getLinkByCode(String code) {
        return repository.findByCode(code);
    }

}