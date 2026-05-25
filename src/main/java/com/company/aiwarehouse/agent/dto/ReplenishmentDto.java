package com.company.aiwarehouse.agent.dto;

import com.company.aiwarehouse.entity.ReplenishmentRequest;

public record ReplenishmentDto(
        String id,
        String productName,
        String warehouseName,
        int quantity,
        String status,
        String reason) {
    public static ReplenishmentDto from(ReplenishmentRequest r) {
        return new ReplenishmentDto(
                r.getId().toString(),
                r.getProduct().getName(),
                r.getWarehouse().getName(),
                r.getQuantity(),
                r.getStatus(),
                r.getReason());
    }
}
