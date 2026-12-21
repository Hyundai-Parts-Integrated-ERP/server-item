package org.allright.serveritem.item.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;

import java.util.List;

public record ItemLookupRequest(
        // max = 500 제한을 두어, 지나치게 긴 목록을 막는다.
        @NotEmpty @Size(max = 500) List<@NotBlank String> skus
) { }
