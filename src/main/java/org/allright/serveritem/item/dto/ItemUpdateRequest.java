package org.allright.serveritem.item.dto;

import jakarta.validation.constraints.*;

public record ItemUpdateRequest(
        @NotBlank @Size(max = 100) String name,
        @NotBlank @Size(max = 50) String category,
        @NotNull @Positive Integer unitPrice,
        @NotNull @PositiveOrZero Integer safetyStock,
        @Size(max = 255) String description,
        @Size(max = 50) String barcode,
        @NotNull Long version
) {
}
