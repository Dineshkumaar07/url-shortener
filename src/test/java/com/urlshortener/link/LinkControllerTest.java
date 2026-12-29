package com.urlshortener.link;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

// loads only the web layer: the service is faked, the validator is real
@WebMvcTest({LinkController.class, RedirectController.class})
@Import(UrlValidator.class)
class LinkControllerTest {
    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LinkService service;

    private final Link link = new Link("abc1234", "http://google.com", Instant.now());

    @Test
    void createsLink() throws Exception {
        when(service.createLink("http://google.com")).thenReturn(link);

        mockMvc.perform(post("/api/links").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"url\":\"http://google.com\"}"))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost:8080/abc1234"))
                .andExpect(jsonPath("$.code").value("abc1234"))
                .andExpect(jsonPath("$.shortUrl").value("http://localhost:8080/abc1234"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"{}", "{\"url\":\"\"}", "{\"url\":\"javascript:alert(1)\"}", "not json"})
    void rejectsBadRequest(String body) throws Exception {
        mockMvc.perform(post("/api/links").contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isBadRequest());

        verify(service, never()).createLink(any());
    }

    @Test
    void redirectsKnownCode() throws Exception {
        when(service.getLinkByCode("abc1234")).thenReturn(Optional.of(link));

        mockMvc.perform(get("/abc1234"))
                .andExpect(status().isFound())
                .andExpect(header().string("Location", "http://google.com"));
    }

    @Test
    void returnsNotFoundForUnknownCode() throws Exception {
        when(service.getLinkByCode("unknown")).thenReturn(Optional.empty());

        mockMvc.perform(get("/unknown")).andExpect(status().isNotFound());
    }
}
