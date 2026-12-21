package org.allright.serveritem.item.dto.request;

import jakarta.validation.constraints.*;
import org.allright.serveritem.item.domain.ItemCategory;

public record ItemCreateRequest(
        @NotBlank @Size(max = 50)
        @Pattern(regexp = "^[A-Z0-9]+(-[A-Z0-9]+)*$", message = "SKU는 대문자·숫자·하이픈 조합이어야 합니다.")
        String sku,
        @NotBlank @Size(max = 100) String name,
        @NotNull ItemCategory category,
        @NotBlank @Size(max = 10) String unit,
        @NotNull @Positive Integer unitPrice,
        @NotNull @PositiveOrZero Integer safetyStock,
        @Size(max = 50) String barcode,
        @Size(max = 255) String description
) {
}
