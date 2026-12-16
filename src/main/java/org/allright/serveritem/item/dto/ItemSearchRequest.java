package org.allright.serveritem.item.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.allright.serveritem.item.domain.ItemCategory;

public record ItemSearchRequest(
        @Size(max = 50) String keyword,
        String category,     // 한글 label 그대로 받기
        Boolean active
) { }
