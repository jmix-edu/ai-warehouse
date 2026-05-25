package com.company.aiwarehouse.agent.dto;

import com.company.aiwarehouse.entity.StockItem;

public record StockDto(
        String productId,
        String productName,
        String warehouseId,
        String warehouseName,
        String warehouseCity,
        int quantity,
        int reserved,
        int available) {
    public static StockDto from(StockItem s) {
        int q = s.getQuantity() != null ? s.getQuantity() : 0;
        int r = s.getReserved() != null ? s.getReserved() : 0;
        return new StockDto(
                s.getProduct().getId().toString(),
                s.getProduct().getName(),
                s.getWarehouse().getId().toString(),
                s.getWarehouse().getName(),
                s.getWarehouse().getCity(),
                q, r, q - r);
    }
}
