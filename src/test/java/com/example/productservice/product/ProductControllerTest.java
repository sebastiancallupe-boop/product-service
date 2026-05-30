package com.example.productservice.product;

import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.WebFluxTest;
import org.springframework.http.MediaType;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.reactive.server.WebTestClient;

import com.example.productservice.shared.ResourceNotFoundException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@WebFluxTest(ProductController.class)
class ProductControllerTest {

    @Autowired
    private WebTestClient webTestClient;

    @MockBean
    private ProductService service;

    @Test
    void findAllReturnsProducts() {
        when(service.findAll()).thenReturn(Flux.just(response(1L)));

        webTestClient.get()
                .uri("/api/products")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$[0].id").isEqualTo(1)
                .jsonPath("$[0].name").isEqualTo("Keyboard");
    }

    @Test
    void findByIdReturnsProduct() {
        when(service.findById(1L)).thenReturn(Mono.just(response(1L)));

        webTestClient.get()
                .uri("/api/products/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1);
    }

    @Test
    void createReturnsCreatedProduct() {
        ProductRequest request = request();
        when(service.create(request)).thenReturn(Mono.just(response(1L)));

        webTestClient.post()
                .uri("/api/products")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1);
    }

    @Test
    void updateReturnsUpdatedProduct() {
        ProductRequest request = request();
        when(service.update(1L, request)).thenReturn(Mono.just(response(1L)));

        webTestClient.put()
                .uri("/api/products/1")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(request)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.id").isEqualTo(1);
    }

    @Test
    void deleteReturnsNoContent() {
        when(service.delete(1L)).thenReturn(Mono.empty());

        webTestClient.delete()
                .uri("/api/products/1")
                .exchange()
                .expectStatus().isNoContent();
    }

    @Test
    void notFoundUsesGlobalErrorShape() {
        when(service.findById(99L)).thenReturn(Mono.error(new ResourceNotFoundException("Product 99 not found")));

        webTestClient.get()
                .uri("/api/products/99")
                .exchange()
                .expectStatus().isNotFound()
                .expectBody()
                .jsonPath("$.status").isEqualTo(404)
                .jsonPath("$.message").isEqualTo("Product 99 not found")
                .jsonPath("$.path").isEqualTo("/api/products/99");
    }

    private ProductRequest request() {
        return new ProductRequest("Keyboard", "Mechanical", BigDecimal.valueOf(89.90), 10, true);
    }

    private ProductResponse response(Long id) {
        return new ProductResponse(id, "Keyboard", "Mechanical", BigDecimal.valueOf(89.90), 10, true);
    }
}
