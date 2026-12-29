package com.urlshortener.link;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.Optional;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryLinkRepository implements LinkRepository {
    private final Map<String, Link> storage = new ConcurrentHashMap<>();

    @Override
    public boolean save(Link link) {
        Link existing = storage.putIfAbsent(link.code(), link);
        return existing == null;
    }

    @Override
    public Optional<Link> findByCode(String code) {
        return Optional.ofNullable(storage.get(code));
    }
}