package com.infnet.Tp3Micro.handler;

import com.infnet.Tp3Micro.model.Produto;
import com.infnet.Tp3Micro.service.DummyJsonService;
import com.infnet.Tp3Micro.service.ProdutoService;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
public class ProdutoHandler {
    private final ProdutoService service;
    private final DummyJsonService external;

    public ProdutoHandler(ProdutoService service, DummyJsonService external) {
        this.service = service;
        this.external = external;
    }

    public Mono<ServerResponse> list(ServerRequest req) {
        return ServerResponse.ok().body(service.getAll(), Produto.class);
    }

    public Mono<ServerResponse> get(ServerRequest req) {
        Long id = Long.valueOf(req.pathVariable("id"));
        return ServerResponse.ok().body(service.getById(id), Produto.class);
    }

    public Mono<ServerResponse> create(ServerRequest req) {
        return req.bodyToMono(Produto.class)
                .flatMap(service::create)
                .flatMap(p -> ServerResponse.ok().bodyValue(p));
    }

    public Mono<ServerResponse> external(ServerRequest req) {
        return ServerResponse.ok().body(external.getExternalData(), String.class);
    }
}

