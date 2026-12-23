package com.example.productapi.service;

import com.example.productapi.dto.ProductRequest;
import com.example.productapi.dto.ProductResponse;
import com.example.productapi.exception.ResourceNotFoundException;
import com.example.productapi.model.Product;
import com.example.productapi.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProductService {
    private final ProductRepository repository;

    public ProductService(ProductRepository repository) {
        this.repository = repository;
    }

    public ProductResponse createProduct(ProductRequest request) {
        Product product = fromRequest(null, request);
        return mapToResponse(repository.save(product));
    }

    public List<ProductResponse> getAllProducts() {
        return repository.findAll().stream().map(this::mapToResponse).toList();
    }

    public ProductResponse getProductById(Long id) {
        return mapToResponse(findOrThrow(id));
    }

    public synchronized ProductResponse updateProduct(Long id, ProductRequest request) {
        findOrThrow(id);
        // Remplacement par une nouvelle instance pour éviter une modification partielle en mémoire.
        return mapToResponse(repository.save(fromRequest(id, request)));
    }

    public synchronized void deleteProduct(Long id) {
        findOrThrow(id);
        repository.deleteById(id);
    }

    private Product findOrThrow(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produit introuvable avec l'id: " + id));
    }

    private Product fromRequest(Long id, ProductRequest request) {
        return new Product(id, request.getName(), request.getDescription(),
                request.getPrice(), request.getQuantity());
    }

    private ProductResponse mapToResponse(Product product) {
        return new ProductResponse(product.getId(), product.getName(), product.getDescription(),
                product.getPrice(), product.getQuantity());
    }
}
