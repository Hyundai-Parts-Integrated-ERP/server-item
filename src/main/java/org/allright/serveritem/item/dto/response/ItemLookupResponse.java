package org.allright.serveritem.item.dto.response;

import lombok.Builder;
import org.allright.serveritem.item.domain.Item;
import org.allright.serveritem.item.domain.ItemCategory;

@Builder
public record ItemLookupResponse(
        String sku,
        String name,
        String unit,
        ItemCategory category,
        int unitPrice,
        int safetyStock,
        boolean active
) {
    public static ItemLookupResponse from(Item item) {
        return ItemLookupResponse.builder()
                .sku(item.getSku())
                .name(item.getName())
                .unit(item.getUnit())
                .category(item.getCategory())
                .unitPrice(item.getUnitPrice())
                .safetyStock(item.getSafetyStock())
                .active(item.isActive())
                .build();
    }
}
