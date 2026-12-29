package com.urlshortener.link;
import java.util.Optional;

public interface LinkRepository {

    boolean save(Link link);

    Optional<Link> findByCode(String code);
}