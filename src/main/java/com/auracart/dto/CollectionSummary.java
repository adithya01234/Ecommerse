package com.auracart.dto;

/**
 * Represents a collection name and how many products belong to it.
 */
public class CollectionSummary {

    private String collectionName;
    private long productCount;

    public CollectionSummary(String collectionName, long productCount) {
        this.collectionName = collectionName;
        this.productCount = productCount;
    }

    public String getCollectionName() {
        return collectionName;
    }

    public long getProductCount() {
        return productCount;
    }
}
