package com.auracart;

import com.auracart.config.DataInitializer;
import com.auracart.model.Product;
import com.auracart.repository.OrderRepository;
import com.auracart.repository.ProductRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.*;

class DataInitializerTest {

    @Test
    void seedsOneProductPerUniqueImageAcross10Collections() {
        ProductRepository productRepo = mock(ProductRepository.class);
        OrderRepository orderRepo = mock(OrderRepository.class);
        when(productRepo.count()).thenReturn(0L);

        DataInitializer initializer = new DataInitializer(productRepo, orderRepo);
        initializer.run();

        @SuppressWarnings("unchecked")
        ArgumentCaptor<List<Product>> captor = ArgumentCaptor.forClass(List.class);
        verify(productRepo).saveAll(captor.capture());

        List<Product> seeded = captor.getValue();
        assertEquals(52, seeded.size());

        long uniqueImages = seeded.stream().map(Product::getImageUrl).distinct().count();
        assertEquals(seeded.size(), uniqueImages);

        Map<String, Long> perCollection = seeded.stream()
                .collect(Collectors.groupingBy(Product::getCollectionName, Collectors.counting()));
        assertEquals(10, perCollection.size());
    }
}
