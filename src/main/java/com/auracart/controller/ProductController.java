package com.auracart.controller;

import com.auracart.dto.CollectionSummary;
import com.auracart.model.Product;
import com.auracart.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<Product> catalog(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String search) {
        return productService.listProducts(category, search);
    }

    @GetMapping("/paged")
    public Page<Product> pagedCatalog(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String collection,
            @RequestParam(required = false) String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "24") int size) {
        return productService.listPaged(category, collection, search, page, size);
    }

    @GetMapping("/collections")
    public List<CollectionSummary> collections() {
        return productService.listCollections();
    }

    @GetMapping("/{id}")
    public Product singleProduct(@PathVariable Long id) {
        return productService.fetchOne(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Product addProduct(@Valid @RequestBody Product product) {
        return productService.create(product);
    }

    @PutMapping("/{id}")
    public Product saveChanges(@PathVariable Long id, @Valid @RequestBody Product product) {
        return productService.edit(id, product);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteProduct(@PathVariable Long id) {
        productService.remove(id);
    }
}
