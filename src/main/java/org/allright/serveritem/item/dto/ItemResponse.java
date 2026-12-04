package org.allright.serveritem.item.dto;

import org.allright.serveritem.item.domain.Item;

import java.time.OffsetDateTime;

public record ItemResponse(
        String sku, String name, String category, String unit, int unitPrice,
        int safetyStock, String description, String barcode, boolean active,
        OffsetDateTime createdAt, OffsetDateTime updatedAt, long version
) {
    public static ItemResponse from(Item item) {
        return new ItemResponse(
                item.getSku(),
                item.getName(),
                item.getCategory(),
                item.getUnit(),
                item.getUnitPrice(),
                item.getSafetyStock(),
                item.getDescription(),
                item.getBarcode(),
                item.isActive(),
                item.getCreatedAt(),
                item.getUpdatedAt(),
                item.getVersion()
        );
    }
}
