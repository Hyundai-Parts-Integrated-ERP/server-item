package org.allright.serveritem.item.dto.request;

import jakarta.validation.constraints.*;
import org.allright.serveritem.item.domain.ItemCategory;

public record ItemUpdateRequest(
        @NotBlank @Size(max = 100) String name,
        @NotNull ItemCategory category,
        @NotNull @Positive Integer unitPrice,
        @NotNull @PositiveOrZero Integer safetyStock,
        @Size(max = 255) String description,
        @Size(max = 50) String barcode,
        @NotNull Long version
) {
}
