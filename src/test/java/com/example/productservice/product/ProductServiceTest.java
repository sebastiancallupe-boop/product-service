package com.example.productservice.product;

import static org.mockito.ArgumentMatchers.any;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.example.productservice.shared.BadRequestException;
import com.example.productservice.shared.ResourceNotFoundException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {

    @Mock
    private ProductRepository repository;

    @InjectMocks
    private ProductService service;

    @Test
    void findAllReturnsMappedResponses() {
        when(repository.findAll()).thenReturn(Flux.just(product(1L)));

        StepVerifier.create(service.findAll())
                .expectNextMatches(response -> response.id().equals(1L)
                        && response.name().equals("Keyboard")
                        && response.active())
                .verifyComplete();
    }

    @Test
    void findByIdReturnsProductWhenExists() {
        when(repository.findById(1L)).thenReturn(Mono.just(product(1L)));

        StepVerifier.create(service.findById(1L))
                .expectNextMatches(response -> response.id().equals(1L))
                .verifyComplete();
    }

    @Test
    void findByIdFailsWhenProductDoesNotExist() {
        when(repository.findById(99L)).thenReturn(Mono.empty());

        StepVerifier.create(service.findById(99L))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void createValidatesAndSavesProduct() {
        Product saved = product(10L);
        when(repository.save(any(Product.class))).thenReturn(Mono.just(saved));

        ProductRequest request = new ProductRequest(" Keyboard ", "  Nice  ", BigDecimal.TEN, 4, null);

        StepVerifier.create(service.create(request))
                .expectNextMatches(response -> response.id().equals(10L))
                .verifyComplete();

        ArgumentCaptor<Product> captor = ArgumentCaptor.forClass(Product.class);
        verify(repository).save(captor.capture());
        Product captured = captor.getValue();
        assertEquals("Keyboard", captured.name());
        assertEquals("Nice", captured.description());
        assertTrue(captured.active());
    }

    @Test
    void createRejectsInvalidRequest() {
        ProductRequest request = new ProductRequest(" ", null, BigDecimal.valueOf(-1), -3, true);

        StepVerifier.create(service.create(request))
                .expectError(BadRequestException.class)
                .verify();
    }

    @Test
    void updateSavesExistingProduct() {
        when(repository.findById(1L)).thenReturn(Mono.just(product(1L)));
        when(repository.save(any(Product.class))).thenAnswer(invocation -> Mono.just(invocation.getArgument(0)));

        ProductRequest request = new ProductRequest("Mouse", "Wireless", BigDecimal.valueOf(20), 7, false);

        StepVerifier.create(service.update(1L, request))
                .expectNextMatches(response -> response.id().equals(1L)
                        && response.name().equals("Mouse")
                        && !response.active())
                .verifyComplete();
    }

    @Test
    void updateFailsWhenProductDoesNotExist() {
        when(repository.findById(1L)).thenReturn(Mono.empty());

        ProductRequest request = new ProductRequest("Mouse", "Wireless", BigDecimal.valueOf(20), 7, false);

        StepVerifier.create(service.update(1L, request))
                .expectError(ResourceNotFoundException.class)
                .verify();
    }

    @Test
    void deleteRemovesExistingProduct() {
        Product product = product(1L);
        when(repository.findById(1L)).thenReturn(Mono.just(product));
        when(repository.delete(product)).thenReturn(Mono.empty());

        StepVerifier.create(service.delete(1L))
                .verifyComplete();

        verify(repository).delete(product);
    }

    private Product product(Long id) {
        return new Product(
                id,
                "Keyboard",
                "Mechanical",
                BigDecimal.valueOf(89.90),
                10,
                true
        );
    }
}
