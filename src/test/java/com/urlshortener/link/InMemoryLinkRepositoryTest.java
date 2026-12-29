package com.urlshortener.link;
import java.time.Instant;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class InMemoryLinkRepositoryTest {
    private final InMemoryLinkRepository repository = new InMemoryLinkRepository();

    private Link link(String code, String originalUrl) {
        return new Link(code, originalUrl, Instant.now());
    }
    @Test
    void findsSavedLink(){
        Link link = link("abc1234", "http://example.com");
        repository.save(link);
        repository.findByCode("abc1234").orElseThrow();
    }

    @Test
    void returnsEmptyForUnknownCode() {
        assertTrue(repository.findByCode("unknown").isEmpty());
    }

    @Test
    void doesNotOverwriteTakenCode() {
        Link firstLink = link("abc1234", "http://example.com");
        Link secondLink = link("abc1234", "http://example.org");
        assertTrue(repository.save(firstLink));
        assertFalse(repository.save(secondLink));
        assertEquals("http://example.com", repository.findByCode("abc1234").orElseThrow().originalUrl());
    }

}