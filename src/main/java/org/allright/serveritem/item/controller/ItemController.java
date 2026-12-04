package org.allright.serveritem.item.controller;

import lombok.RequiredArgsConstructor;
import org.allright.serveritem.global.dto.PageResponse;
import org.allright.serveritem.item.controller.docs.ItemControllerDocs;
import org.allright.serveritem.item.dto.ItemResponse;
import org.allright.serveritem.item.service.ItemService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/item/items")
public class ItemController implements ItemControllerDocs {

    private final ItemService itemService;

    // PageDefault(): 클라이언트가 파라미터를 빼먹었을 때 사용할 기본값이다. (page=0&size=20&sort=sku,asc)
    @Override
    @GetMapping
    public PageResponse<ItemResponse> getItems(
            @PageableDefault(size = 20, sort = "sku") Pageable pageable
    ) {
        return itemService.getItems(pageable);
    }

    @Override
    @GetMapping("/{sku}")
    public ItemResponse getItem(@PathVariable String sku) {
        return itemService.getItem(sku);
    }
}
