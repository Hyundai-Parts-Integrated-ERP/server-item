package org.allright.serveritem.item.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.allright.serveritem.item.controller.docs.ItemInternalControllerDocs;
import org.allright.serveritem.item.dto.ItemLookupRequest;
import org.allright.serveritem.item.dto.ItemLookupResponse;
import org.allright.serveritem.item.service.ItemInternalService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/items")
public class ItemInternalController implements ItemInternalControllerDocs {

    private final ItemInternalService itemInternalService;

    @PostMapping("/lookup")
    public List<ItemLookupResponse> getItemsBySkus(
            @Valid @RequestBody ItemLookupRequest req) {
        return itemInternalService.getItemsBySkus(req.skus());
    }
}
