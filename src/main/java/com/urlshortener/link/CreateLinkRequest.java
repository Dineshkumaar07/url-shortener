package com.urlshortener.link;

import jakarta.validation.constraints.NotBlank;

public record CreateLinkRequest(@NotBlank String url) {}
