package com.example.SpringDataDemo.service;

import com.example.SpringDataDemo.dto.ProductDto;
import com.example.SpringDataDemo.dto.ProductRequestDto;
import com.example.SpringDataDemo.entities.Product;
import com.example.SpringDataDemo.exception.ProductNotFoundException;
import com.example.SpringDataDemo.repository.ProductRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ProductService {
    private final ProductRepository productRepository;

    public List<ProductDto> getAdminProducts() {
        return productRepository.findAll().stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    public List<ProductDto> getAllProducts() {
        return productRepository.findAllByActiveTrueOrderByNameAsc().stream()
                .map(this::map)
                .collect(Collectors.toList());
    }

    @Cacheable(value = "products", key = "#id")
    public ProductDto getProductById(Long id) {
        log.info("Getting product from DB for id {}", id);
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));
        return map(product);
    }

    @Transactional
    public ProductDto createProduct(ProductRequestDto requestDto) {
        if (productRepository.existsByNameIgnoreCase(requestDto.getName())) {
            throw new IllegalArgumentException("Product with name '" + requestDto.getName() + "' already exists");
        }

        Product product = new Product();
        product.setName(requestDto.getName());
        product.setPrice(requestDto.getPrice());
        if (requestDto.getActive() != null) {
            product.setActive(requestDto.getActive());
        }

        Product savedProduct = productRepository.save(product);
        return map(savedProduct);
    }

    @CacheEvict(value = "products", key = "#id")
    @Transactional
    public ProductDto updateProduct(Long id, ProductRequestDto requestDto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        if (productRepository.existsByNameIgnoreCaseAndIdNot(requestDto.getName(), id)) {
            throw new IllegalArgumentException("Product with name '" + requestDto.getName() + "' already exists");
        }

        product.setName(requestDto.getName());
        product.setPrice(requestDto.getPrice());
        if (requestDto.getActive() != null) {
            product.setActive(requestDto.getActive());
        }

        Product updatedProduct = productRepository.save(product);
        return map(updatedProduct);
    }

    public void deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found with ID: " + id));

        // Soft Delete
        product.setActive(false);
        productRepository.save(product);

        // Hard Delete (Commented out as requested)
        // productRepository.delete(product);
    }

    private ProductDto map(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getActive()
        );
    }
}
