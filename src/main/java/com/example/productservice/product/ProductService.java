package com.example.productservice.product;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Stream;

import org.springframework.stereotype.Service;

import com.example.productservice.shared.BadRequestException;
import com.example.productservice.shared.ResourceNotFoundException;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class ProductService {

    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public Flux<ProductResponse> findAll() {
        return repository.findAll()
                .map(ProductResponse::from);
    }

    public Mono<ProductResponse> findById(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product %d not found".formatted(id))))
                .map(ProductResponse::from);
    }

    public Mono<ProductResponse> create(ProductRequest request) {
        return Mono.just(request)
                .map(this::validate)
                .map(valid -> new Product(
                        null,
                        valid.name().trim(),
                        normalize(valid.description()),
                        valid.price(),
                        valid.stock(),
                        Optional.ofNullable(valid.active()).orElse(Boolean.TRUE)
                ))
                .flatMap(repository::save)
                .map(ProductResponse::from);
    }

    public Mono<ProductResponse> update(Long id, ProductRequest request) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product %d not found".formatted(id))))
                .zipWith(Mono.just(request).map(this::validate))
                .map(tuple -> {
                    Product current = tuple.getT1();
                    Product valid = toProduct(tuple.getT2());
                    return new Product(
                            current.id(),
                            valid.name(),
                            valid.description(),
                            valid.price(),
                            valid.stock(),
                            valid.active()
                    );
                })
                .flatMap(repository::save)
                .map(ProductResponse::from);
    }

    public Mono<Void> delete(Long id) {
        return repository.findById(id)
                .switchIfEmpty(Mono.error(new ResourceNotFoundException("Product %d not found".formatted(id))))
                .flatMap(repository::delete);
    }

    private ProductRequest validate(ProductRequest request) {
        if (request == null) {
            throw new BadRequestException("Request body is required");
        }

        boolean hasMissingRequiredField = Stream.of(request.name(), request.price(), request.stock())
                .anyMatch(Objects::isNull);
        if (hasMissingRequiredField) {
            throw new BadRequestException("Name, price and stock are required");
        }

        if (request.name().isBlank()) {
            throw new BadRequestException("Name must not be blank");
        }
        if (request.price().compareTo(BigDecimal.ZERO) < 0) {
            throw new BadRequestException("Price must be greater than or equal to zero");
        }
        if (request.stock() < 0) {
            throw new BadRequestException("Stock must be greater than or equal to zero");
        }

        return request;
    }

    private Product toProduct(ProductRequest request) {
        return new Product(
                null,
                request.name().trim(),
                normalize(request.description()),
                request.price(),
                request.stock(),
                Optional.ofNullable(request.active()).orElse(Boolean.TRUE)
        );
    }

    private String normalize(String value) {
        return Optional.ofNullable(value)
                .map(String::trim)
                .filter(text -> !text.isBlank())
                .orElse(null);
    }
}
