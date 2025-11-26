package com.infnet.Tp3Micro;

import com.infnet.Tp3Micro.model.Produto;
import com.infnet.Tp3Micro.repository.ProdutoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.r2dbc.core.DatabaseClient;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import reactor.test.StepVerifier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

@Testcontainers
@SpringBootTest
@ActiveProfiles("test")
public class ProdutoTestContainerIntegration {

    @Container
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:15")
            .withDatabaseName("testdb")
            .withUsername("testuser")
            .withPassword("testpassword");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.r2dbc.url",
            () -> "r2dbc:postgresql://" + postgres.getHost() + ":" + postgres.getFirstMappedPort() + "/testdb");
        registry.add("spring.r2dbc.username", () -> "testuser");
        registry.add("spring.r2dbc.password", () -> "testpassword");
    }

    @Autowired
    private ProdutoRepository produtoRepository;

    @Autowired
    private DatabaseClient databaseClient;

    @BeforeEach
    void setUp() {
        // Create table if not exists
        databaseClient.sql("CREATE TABLE IF NOT EXISTS products (" +
                "id SERIAL PRIMARY KEY, " +
                "name VARCHAR(255) NOT NULL, " +
                "price DOUBLE PRECISION NOT NULL)")
                .then()
                .block();

        // Clear all data
        produtoRepository.deleteAll().block();
    }

    @Test
    void testCreateProduto() {
        Produto produto = new Produto(null, "Notebook", 2500.0);

        StepVerifier.create(produtoRepository.save(produto))
                .assertNext(savedProduto -> {
                    assertNotNull(savedProduto.getId(), "Produto ID should not be null");
                    assertEquals("Notebook", savedProduto.getName());
                    assertEquals(2500.0, savedProduto.getPrice());
                })
                .verifyComplete();
    }

    @Test
    void testFindProdutoById() {
        Produto produto = new Produto(null, "Mouse", 50.0);

        StepVerifier.create(
                produtoRepository.save(produto)
                        .flatMap(saved -> produtoRepository.findById(saved.getId()))
        )
                .assertNext(foundProduto -> {
                    assertNotNull(foundProduto.getId());
                    assertEquals("Mouse", foundProduto.getName());
                    assertEquals(50.0, foundProduto.getPrice());
                })
                .verifyComplete();
    }

    @Test
    void testFindAllProdutos() {
        Produto produto1 = new Produto(null, "Teclado", 150.0);
        Produto produto2 = new Produto(null, "Monitor", 800.0);
        Produto produto3 = new Produto(null, "Webcam", 300.0);

        StepVerifier.create(
                produtoRepository.save(produto1)
                        .then(produtoRepository.save(produto2))
                        .then(produtoRepository.save(produto3))
                        .thenMany(produtoRepository.findAll())
        )
                .expectNextCount(3)
                .verifyComplete();
    }

    @Test
    void testUpdateProduto() {
        Produto produto = new Produto(null, "Headset", 200.0);

        StepVerifier.create(
                produtoRepository.save(produto)
                        .flatMap(saved -> {
                            saved.setPrice(180.0);
                            return produtoRepository.save(saved);
                        })
                        .flatMap(updated -> produtoRepository.findById(updated.getId()))
        )
                .assertNext(foundProduto -> {
                    assertEquals(180.0, foundProduto.getPrice());
                })
                .verifyComplete();
    }

    @Test
    void testDeleteProduto() {
        Produto produto = new Produto(null, "Mousepad", 25.0);

        StepVerifier.create(
                produtoRepository.save(produto)
                        .flatMap(saved -> produtoRepository.deleteById(saved.getId())
                                .then(produtoRepository.findById(saved.getId())))
        )
                .expectComplete()
                .verify();
    }

    @Test
    void testCountProdutos() {
        Produto produto1 = new Produto(null, "Item 1", 100.0);
        Produto produto2 = new Produto(null, "Item 2", 200.0);

        StepVerifier.create(
                produtoRepository.save(produto1)
                        .then(produtoRepository.save(produto2))
                        .then(produtoRepository.count())
        )
                .expectNext(2L)
                .verifyComplete();
    }
}
