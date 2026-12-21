package org.allright.serveritem.item.dto.request;

import jakarta.validation.constraints.Size;

public record ItemSearchRequest(
        @Size(max = 50) String keyword,
        String category,     // 한글 label 그대로 받기
        Boolean active
) { }
