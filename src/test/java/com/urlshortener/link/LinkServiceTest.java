package com.urlshortener.link;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)   // makes @Mock work
class LinkServiceTest {
    @Mock
    private CodeGenerator codeGenerator;

    private final LinkRepository repository = new InMemoryLinkRepository();
    private LinkService service;

    @BeforeEach
    void setUp() {
        service = new LinkService(repository, codeGenerator);  // constructor injection pays off
    }

    @Test
    void retriesWhenCodeIsTaken() {
        repository.save(new Link("taken", "http://old.com", Instant.now()));
        when(codeGenerator.generate()).thenReturn("taken", "free");

        Link link = service.createLink("http://new.com");

        assertEquals("free", link.code());
        verify(codeGenerator, times(2)).generate();
    }

    @Test
    void succeedsOnTheFifthAttempt() {
        repository.save(new Link("taken", "http://old.com", Instant.now()));
        when(codeGenerator.generate()).thenReturn("taken", "taken", "taken", "taken", "free");

        Link link = service.createLink("http://new.com");

        assertEquals("free", link.code());
        verify(codeGenerator, times(5)).generate();
    }

    @Test
    void failsAfterMaxAttempts() {
        repository.save(new Link("taken", "http://old.com", Instant.now()));
        when(codeGenerator.generate()).thenReturn("taken", "taken", "taken", "taken", "taken");

        assertThrows(IllegalStateException.class, () -> service.createLink("http://new.com"));
        assertEquals("http://old.com", repository.findByCode("taken").orElseThrow().originalUrl());
        verify(codeGenerator, times(5)).generate();
    }
}