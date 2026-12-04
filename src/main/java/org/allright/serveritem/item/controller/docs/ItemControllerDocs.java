package org.allright.serveritem.item.controller.docs;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.allright.serveritem.global.dto.PageResponse;
import org.allright.serveritem.item.dto.ItemResponse;
import org.springframework.data.domain.Pageable;


@Tag(name = "Item", description = "부품 관리")
public interface ItemControllerDocs {
    PageResponse<ItemResponse> getItems(Pageable pageable);
}
