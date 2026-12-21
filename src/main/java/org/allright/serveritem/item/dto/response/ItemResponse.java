package org.allright.serveritem.item.dto.response;

import lombok.Builder;
import org.allright.serveritem.item.domain.Item;
import org.allright.serveritem.item.domain.ItemCategory;

import java.time.OffsetDateTime;

@Builder
public record ItemResponse(
        String sku, String name, ItemCategory category, String unit, int unitPrice,
        int safetyStock, String description, String barcode, boolean active,
        OffsetDateTime createdAt, OffsetDateTime updatedAt, long version
) {
    public static ItemResponse from(Item item) {
        return ItemResponse.builder()
                .sku(item.getSku())
                .name(item.getName())
                .category(item.getCategory())
                .unit(item.getUnit())
                .unitPrice(item.getUnitPrice())
                .safetyStock(item.getSafetyStock())
                .description(item.getDescription())
                .barcode(item.getBarcode())
                .active(item.isActive())
                .createdAt(item.getCreatedAt())
                .updatedAt(item.getUpdatedAt())
                .version(item.getVersion())
                .build();
    }
}
