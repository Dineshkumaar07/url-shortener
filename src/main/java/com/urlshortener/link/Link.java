package com.urlshortener.link;
import java.time.Instant;

public record Link(String code, String originalUrl, Instant createdAt) {}