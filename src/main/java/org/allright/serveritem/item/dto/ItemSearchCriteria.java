package org.allright.serveritem.item.dto;

import org.allright.serveritem.item.domain.ItemCategory;

// request DTO와 Specs 간 중간 연결다리
public record ItemSearchCriteria(
        String keyword,
        ItemCategory category,
        Boolean active
) { }
