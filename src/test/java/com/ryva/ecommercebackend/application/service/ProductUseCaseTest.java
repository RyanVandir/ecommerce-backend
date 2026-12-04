package com.ryva.ecommercebackend.application.service;

import com.ryva.ecommercebackend.application.port.out.ProductPersistencePort;
import com.ryva.ecommercebackend.domain.exception.ProductAlreadyExistsException;
import com.ryva.ecommercebackend.domain.exception.ProductNotFoundException;
import com.ryva.ecommercebackend.domain.model.Product;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.AdditionalAnswers;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProductUseCaseTest {

    @Mock
    private ProductPersistencePort persistence;

    @InjectMocks
    private ProductUseCase useCase;

    private Product createdProduct() {
        return Product.create("Notebook",
                "Notebook Intel i7",
                "NOTE-001",
                new BigDecimal("3500.00")
        );
    }

    @Test
    void shouldRegisterProduct() {
        //Arrange
        Product product = createdProduct();
        when(persistence.save(any(Product.class))).
                thenAnswer(AdditionalAnswers.returnsFirstArg());
        //Act
        Product result = useCase.register(product);
        //Assert
        assertAll(
                () -> assertNotNull(result),
                () -> assertTrue(result.isActive()),
                () -> assertEquals(product.getName(), result.getName()),
                () -> assertEquals(product.getPrice(), result.getPrice()),
                () -> assertEquals(product.getSku(), result.getSku())
        );
        //verify
        verify(persistence).save(any(Product.class));
    }

    @Test
    void shouldThrowExceptionWhenSkuExist() {
        //Arrange
        Product product = createdProduct();
        when(persistence.existsBySku(product.getSku())).
                thenReturn(true);
        //Assert + Act
        assertThrows(
                ProductAlreadyExistsException.class,
                () -> useCase.register(product)
        );
        //verify
        verify(persistence).existsBySku(product.getSku());

        verify(persistence, never()).save(any(Product.class));
    }

    @Test
    void shouldReturnProductWhenIdExist() {
        //Arrange
        Product product = createdProduct();
        UUID id = product.getId();
        when(persistence.findById(id))
                .thenReturn(Optional.of(product));
        //Act
        Product result = useCase.findById(product.getId());
        //Assert
        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(id, product.getId()),
                () -> assertEquals(product.getName(), result.getName()),
                () -> assertEquals(product.getPrice(), result.getPrice()),
                () -> assertEquals(product.getSku(), result.getSku())
        );
        //verify
        verify(persistence).findById(id);
    }

    @Test
    void shouldThrowExceptionWhenProductDoesNotExist() {
        //Arrange
        UUID id = UUID.randomUUID();
        when(persistence.findById(id))
                .thenReturn(Optional.empty());
        //Assert + Act
        assertThrows(
                ProductNotFoundException.class,
                () -> useCase.findById(id)
        );
        //verify
        verify(persistence).findById(id);
    }

    @Test
    void shouldReturnProductList() {
        //Arrange
        Product product = createdProduct();
        List<Product> list = List.of(product);
        when(persistence.findAll())
                .thenReturn(List.copyOf(list));
        //Act
        List<Product> result = useCase.findAll();
        //Assert
        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(product, result.getFirst()),
                () -> assertEquals("NOTE-001", result.getFirst().getSku())
        );
        //verify
        verify(persistence).findAll();
    }

    @Test
    void shouldReturnProductListIsEmpty() {
        //Arrange
        List<Product> list = List.of();
        when(persistence.findAll())
                .thenReturn(List.copyOf(list));
        //Act
        List<Product> result = useCase.findAll();
        //Assert
        assertAll(
                () -> assertNotNull(result),
                () -> assertEquals(list, result)
        );
        //verify
        verify(persistence).findAll();
    }

    @Test
    void shouldUpdateExistingProduct() {
        //Arrange
        Product product = createdProduct();
        UUID id = product.getId();
        Product productUpdate = Product.create("Controle",
                "Controle XBOX Series X",
                "CNTRL-002",
                new BigDecimal("300.00"));

        when(persistence.findById(id))
                .thenReturn(Optional.of(product));

        when(persistence.existsBySkuAndIdNot(productUpdate.getSku(), id)).
                thenReturn(false);

        when(persistence.save(any(Product.class))).
                thenAnswer(AdditionalAnswers.returnsFirstArg());
        //Act
        Product result = useCase.update(id, productUpdate);
        //Assert
        assertNotNull(result);
        assertAll(
                () -> assertEquals(id, result.getId()),
                () -> assertEquals("Controle", result.getName()),
                () -> assertEquals("Controle XBOX Series X", result.getDescription()),
                () -> assertEquals("CNTRL-002", result.getSku()),
                () -> assertEquals(new BigDecimal("300.00"), result.getPrice())
        );
        //verify
        verify(persistence).findById(id);

        verify(persistence).existsBySkuAndIdNot(productUpdate.getSku(), id);

        verify(persistence).save(result);
    }

    @Test
    void shouldThrowExceptionWhenIdDoesNotExist() {
        //Arrange
        UUID id = UUID.randomUUID();
        Product productUpdate = Product.create("Controle",
                "Controle XBOX Series X",
                "CNTRL-002",
                new BigDecimal("300.00"));

        when(persistence.findById(id))
                .thenReturn(Optional.empty());

        //Assert + Act
        assertThrows(
                ProductNotFoundException.class,
                () -> useCase.update(id, productUpdate)
        );

        //verify
        verify(persistence).findById(id);
        verify(persistence, never()).save(any(Product.class));
    }

    @Test
    void shouldUpdateWithDeSameSku() {
        //Arrange
        Product product = createdProduct();
        UUID id = product.getId();
        String sku = product.getSku();
        Product productUpdate = Product.create("Controle",
                "Controle XBOX Series X",
                sku,
                new BigDecimal("300.00"));

        when(persistence.findById(id))
                .thenReturn(Optional.of(product));

        when(persistence.existsBySkuAndIdNot(productUpdate.getSku(), id)).
                thenReturn(false);

        when(persistence.save(any(Product.class))).
                thenAnswer(AdditionalAnswers.returnsFirstArg());
        //Act
        Product result = useCase.update(id, productUpdate);
        //Assert
        assertNotNull(result);
        assertAll(
                () -> assertEquals(id, result.getId()),
                () -> assertEquals("Controle", result.getName()),
                () -> assertEquals("Controle XBOX Series X", result.getDescription()),
                () -> assertEquals(sku, result.getSku()),
                () -> assertEquals(new BigDecimal("300.00"), result.getPrice())
        );
        //verify
        verify(persistence).findById(id);

        verify(persistence).existsBySkuAndIdNot(productUpdate.getSku(), id);

        verify(persistence).save(result);
    }

    @Test
    void shouldUpdateWithNewSku() {
        //Arrange
        Product product = createdProduct();
        UUID id = product.getId();
        String sku = "CMOD-360";
        Product productUpdate = Product.create("Controle",
                "Controle XBOX Series X",
                sku,
                new BigDecimal("300.00"));

        when(persistence.findById(id))
                .thenReturn(Optional.of(product));

        when(persistence.existsBySkuAndIdNot(productUpdate.getSku(), id)).
                thenReturn(false);

        when(persistence.save(any(Product.class))).
                thenAnswer(AdditionalAnswers.returnsFirstArg());
        //Act
        Product result = useCase.update(id, productUpdate);
        //Assert
        assertNotNull(result);
        assertAll(
                () -> assertEquals(id, result.getId()),
                () -> assertEquals("Controle", result.getName()),
                () -> assertEquals("Controle XBOX Series X", result.getDescription()),
                () -> assertEquals(sku, result.getSku()),
                () -> assertEquals(new BigDecimal("300.00"), result.getPrice())
        );
        //verify
        verify(persistence).findById(id);

        verify(persistence).existsBySkuAndIdNot(productUpdate.getSku(), id);

        verify(persistence).save(result);
    }

    @Test
    void shouldConflictWithAnotherProductSku() {
        //Arrange
        Product product = createdProduct();
        UUID id = product.getId();
        String sku = "CELL-024";
        Product productUpdate = Product.create("Controle",
                "Controle XBOX Series X",
                sku,
                new BigDecimal("300.00"));

        when(persistence.findById(id))
                .thenReturn(Optional.of(product));

        when(persistence.existsBySkuAndIdNot(sku, id)).thenReturn(true);

        //Assert + Act
        assertThrows(ProductAlreadyExistsException.class,
                () -> useCase.update(id, productUpdate));

        //verify
        verify(persistence).findById(id);
        verify(persistence).existsBySkuAndIdNot(sku, id);
        verify(persistence, never()).save(any(Product.class));
    }

    @Test
    void shouldDeactivateProduct() {
        //Arrange
        Product product = createdProduct();
        UUID id = product.getId();

        when(persistence.findById(id)).thenReturn(Optional.of(product));

        //Act
        useCase.changeStatus(id, false);

        //Assert
        assertAll(
                () -> assertFalse(product.isActive())
        );

        //verify
        verify(persistence).findById(id);
        verify(persistence).save(product);
    }

    @Test
    void shouldActivateProduct() {
        //Arrange
        Product product = createdProduct();
        UUID id = product.getId();
        product.deactivate();

        when(persistence.findById(id)).thenReturn(Optional.of(product));

        //Act
        useCase.changeStatus(id, true);

        //Assert
        assertAll(
                () -> assertTrue(product.isActive())
        );

        //verify
        verify(persistence).findById(id);
        verify(persistence).save(product);
    }

    @Test
    void shouldThrowExceptionWhenChangeStatusNonExistProduct() {
        //Arrange
        UUID id = UUID.randomUUID();

        when(persistence.findById(id))
                .thenReturn(Optional.empty());

        //Assert + Act
        assertThrows(
                ProductNotFoundException.class,
                () -> useCase.changeStatus(id, false)
        );

        //verify
        verify(persistence).findById(id);
        verify(persistence, never()).save(any(Product.class));
    }

    @Test
    void shouldDeleteProduct() {
        //Arrange
        Product product = createdProduct();
        UUID id = product.getId();

        when(persistence.delete(id))
                .thenReturn(Optional.of(product));

        //Assert + Act
        assertDoesNotThrow(() -> useCase.delete(id));

        //verify
        verify(persistence).delete(id);
    }

    @Test
    void shouldThrowExceptionDeleteNonExistId() {
        //Arrange
        UUID id = UUID.randomUUID();

        when(persistence.delete(id))
                .thenReturn(Optional.empty());

        //Assert + Act
        assertThrows(ProductNotFoundException.class,
                () -> useCase.delete(id));

        //verify
        verify(persistence).delete(id);
    }

    @Test
    void shouldThrowExceptionWhenPersistenceFailsToDelete() {
        //Arrange
        UUID id = UUID.randomUUID();

        when(persistence.delete(id))
                .thenThrow(new RuntimeException("Erro ao excluir produto"));

        //Assert + Act
        assertThrows(RuntimeException.class,
                () -> useCase.delete(id));

        //verify
        verify(persistence).delete(id);
    }
}