package com.auracart.service;

import com.auracart.dto.CollectionSummary;
import com.auracart.model.Product;
import com.auracart.repository.ProductRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class ProductService {

    private final ProductRepository productRepo;

    public ProductService(ProductRepository productRepo) {
        this.productRepo = productRepo;
    }

    public List<Product> listProducts(String category, String search) {
        String cat = category == null ? "" : category.trim();
        String term = search == null ? "" : search.trim();

        boolean hasCat = !cat.isEmpty() && !cat.equalsIgnoreCase("All");
        boolean hasTerm = !term.isEmpty();

        if (hasCat && hasTerm) {
            return productRepo.findByCategoryIgnoreCaseAndNameContainingIgnoreCase(cat, term);
        }
        if (hasCat) {
            return productRepo.findByCategoryIgnoreCase(cat);
        }
        if (hasTerm) {
            return productRepo.findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(term, term);
        }
        return productRepo.findAll();
    }

    public Page<Product> listPaged(String category, String collection, String search, int page, int size) {
        String catFilter = cleanFilter(category);
        String colFilter = cleanFilter(collection);
        String termFilter = (search == null || search.isBlank()) ? null : search.trim();

        int safePage = Math.max(page, 0);
        int safeSize = Math.min(Math.max(size, 1), 60);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by("id").ascending());

        return productRepo.searchCatalog(catFilter, colFilter, termFilter, pageable);
    }

    public List<CollectionSummary> listCollections() {
        return productRepo.summarizeCollections();
    }

    private String cleanFilter(String value) {
        if (value == null || value.isBlank() || value.trim().equalsIgnoreCase("All")) {
            return null;
        }
        return value.trim();
    }

    public Product fetchOne(Long id) {
        return productRepo.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No product found with ID " + id));
    }

    public Product create(Product draft) {
        draft.setId(null);
        return productRepo.save(draft);
    }

    public Product edit(Long id, Product changes) {
        Product current = fetchOne(id);
        current.setName(changes.getName());
        current.setCategory(changes.getCategory());
        current.setCollectionName(changes.getCollectionName());
        current.setDescription(changes.getDescription());
        current.setPrice(changes.getPrice());
        current.setStock(changes.getStock());
        current.setImageUrl(changes.getImageUrl());
        current.setFeatured(Boolean.TRUE.equals(changes.getFeatured()));
        return productRepo.save(current);
    }

    public void remove(Long id) {
        Product current = fetchOne(id);
        productRepo.delete(current);
    }
}
