package com.infnet.Tp3Micro.service;

import com.infnet.Tp3Micro.model.Produto;
import com.infnet.Tp3Micro.repository.ProdutoRepository;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ProdutoService {
    private final ProdutoRepository repo;

    public ProdutoService(ProdutoRepository repo) {
        this.repo = repo;
    }

    public Flux<Produto> getAll() {
        return repo.findAll();
    }

    public Mono<Produto> getById(Long id) {
        return repo.findById(id);
    }

    public Mono<Produto> create(Produto p) {
        return repo.save(p);
    }

    public Mono<Void> delete(Long id) {
        return repo.deleteById(id);
    }
}
