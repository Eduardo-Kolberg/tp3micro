package com.infnet.Tp3Micro.router;


import com.infnet.Tp3Micro.handler.ProdutoHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.server.*;

@Configuration
public class ProdutoRouter {
    @Bean
    public RouterFunction<ServerResponse> routes(ProdutoHandler handler) {
        return RouterFunctions.route()
                .GET("/products", handler::list)
                .GET("/products/{id}", handler::get)
                .POST("/products", handler::create)
                .GET("/external", handler::external)
                .build();
    }
}
