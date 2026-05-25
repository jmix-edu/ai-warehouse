package com.company.aiwarehouse.agent.dto;

import com.company.aiwarehouse.entity.Product;

public record ProductDto(String id, String name, String description, String category) {
    public static ProductDto from(Product p) {
        return new ProductDto(
                p.getId().toString(),
                p.getName(),
                p.getDescription(),
                p.getCategory());
    }
}
