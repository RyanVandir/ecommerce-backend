package com.ryva.ecommercebackend.application.service;

import com.ryva.ecommercebackend.application.port.in.ProductUseCasePort;
import com.ryva.ecommercebackend.application.port.out.ProductPersistencePort;
import com.ryva.ecommercebackend.domain.exception.ProductAlreadyExistsException;
import com.ryva.ecommercebackend.domain.exception.ProductNotFoundException;
import com.ryva.ecommercebackend.domain.model.Product;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ProductUseCase implements ProductUseCasePort {

    private final ProductPersistencePort persistence;

    @Override
    public Product register(Product product) {

        Product newProduct = Product.create(
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice()
        );

        if (persistence.existsBySku(newProduct.getSku())) {
            throw new ProductAlreadyExistsException("SKU já existente: " + newProduct.getSku());
        }

        return persistence.save(newProduct);
    }

    @Override
    public List<Product> findAll() {

        List<Product> products = persistence.findAll();

        if (products == null) {
            throw new ProductNotFoundException("Nenhum produto encontrado!");
        }

        return products;
    }

    @Override
    public Product findById(UUID id) {

        return persistence.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Produto não encontrado para o ID: " + id));
    }

    @Override
    public Product update(UUID id, Product product) {

        Product existProduct = findById(id);

        if (persistence.existsBySkuAndIdNot(product.getSku(), id)) {
            throw new ProductAlreadyExistsException("SKU já pertence a outro produto " + product.getSku());
        }

        existProduct.update(
                product.getName(),
                product.getDescription(),
                product.getSku(),
                product.getPrice()
        );

        return persistence.save(existProduct);
    }

    @Override
    public void changeStatus(UUID id, boolean active) {

        Product product = persistence.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Produto não encontrado para o ID: " + id));

        if (persistence.existsBySkuAndIdNot(product.getSku(), id)) {
            throw new ProductAlreadyExistsException("SKU já pertence a outro produto " + product.getSku());
        }

        if (active) {
            product.activate();
        } else {
            product.deactivate();
        }

        persistence.save(product);
    }

    @Override
    public void delete(UUID id) {
        persistence.delete(id)
                .orElseThrow(() -> new ProductNotFoundException("Produto não encontrado para ID: " + id));
    }
}
