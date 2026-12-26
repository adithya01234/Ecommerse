package com.auracart.repository;

import com.auracart.dto.CollectionSummary;
import com.auracart.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Spring Data JPA repository for Product queries, pagination, and collection stats.
 */
public interface ProductRepository extends JpaRepository<Product, Long> {

    List<Product> findByCategoryIgnoreCase(String category);

    List<Product> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCase(String name, String description);

    List<Product> findByCategoryIgnoreCaseAndNameContainingIgnoreCase(String category, String name);

    /**
     * Single clean JPQL query supporting optional category, collection, and search filtering
     * with SQL LIMIT/OFFSET pagination via Pageable.
     */
    @Query("""
           SELECT p FROM Product p
           WHERE (:category IS NULL OR LOWER(p.category) = LOWER(:category))
             AND (:collection IS NULL OR LOWER(p.collectionName) = LOWER(:collection))
             AND (:search IS NULL OR LOWER(p.name) LIKE LOWER(CONCAT('%', :search, '%'))
                  OR LOWER(p.description) LIKE LOWER(CONCAT('%', :search, '%')))
           """)
    Page<Product> searchCatalog(
            @Param("category") String category,
            @Param("collection") String collection,
            @Param("search") String search,
            Pageable pageable);

    /**
     * Groups products by collection_name using SQL GROUP BY to show collection counts.
     */
    @Query("""
           SELECT new com.auracart.dto.CollectionSummary(p.collectionName, COUNT(p))
           FROM Product p
           GROUP BY p.collectionName
           ORDER BY p.collectionName ASC
           """)
    List<CollectionSummary> summarizeCollections();
}
