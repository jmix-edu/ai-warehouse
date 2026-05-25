package com.company.aiwarehouse.agent.dto;

import com.company.aiwarehouse.entity.Warehouse;

public record WarehouseDto(String id, String name, String city) {
    public static WarehouseDto from(Warehouse w) {
        return new WarehouseDto(
                w.getId().toString(),
                w.getName(),
                w.getCity());
    }
}
