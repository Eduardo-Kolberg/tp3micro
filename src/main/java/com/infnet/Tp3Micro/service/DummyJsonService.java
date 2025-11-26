package com.infnet.Tp3Micro.service;

import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

@Service
public class DummyJsonService {
    private final WebClient client = WebClient.create("https://dummyjson.com");

    public Mono<String> getExternalData() {
        return client.get()
                .uri("/products/1")
                .retrieve()
                .bodyToMono(String.class);
    }
}
