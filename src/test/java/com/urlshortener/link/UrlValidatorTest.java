package com.urlshortener.link;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

class UrlValidatorTest {
    // not localhost, so the "own domain" and "localhost" checks are tested separately
    private final UrlValidator validator = new UrlValidator("http://short.example");

    @ParameterizedTest
    @ValueSource(strings = {
            "http://google.com", "HTTPS://google.com/search?q=a", "http://8.8.8.8", "http://123.example.com"})
    void acceptsGoodUrls(String url) {
        assertTrue(validator.isValid(url));
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ", "not a url", "javascript:alert(1)", "ftp://x.com", "http://",
            "http://LOCALHOST", "http://localhost.", "http://short.example/abc",
            "http://127.0.0.1", "http://10.0.0.1", "http://192.168.1.1", "http://169.254.169.254",
            "http://0.0.0.0", "http://[::1]", "http://[fd00::1]", "http://999.999.999.999",
            "http://2130706433", "http://0x7f000001"})
    void rejectsBadUrls(String url) {
        assertFalse(validator.isValid(url));
    }

    @Test
    void acceptsUpTo2048Characters() {
        String prefix = "http://google.com/";
        String longest = prefix + "a".repeat(2048 - prefix.length());

        assertTrue(validator.isValid(longest));
        assertFalse(validator.isValid(longest + "a"));
    }
}
