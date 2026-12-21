package org.allright.serveritem.item.dto.request;

import jakarta.validation.constraints.NotNull;

public record ItemActiveChangeRequest(
     @NotNull Boolean active,
     @NotNull Long version
) {
}
