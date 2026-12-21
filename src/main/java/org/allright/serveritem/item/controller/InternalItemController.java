package org.allright.serveritem.item.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.allright.serveritem.item.controller.docs.InternalItemControllerDocs;
import org.allright.serveritem.item.dto.request.ItemLookupRequest;
import org.allright.serveritem.item.dto.response.ItemLookupResponse;
import org.allright.serveritem.item.service.InternalItemService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/internal/items")
public class InternalItemController implements InternalItemControllerDocs {

    private final InternalItemService internalItemService;

    @PostMapping("/lookup")
    public List<ItemLookupResponse> getItemsBySkus(
            @Valid @RequestBody ItemLookupRequest req) {
        return internalItemService.getItemsBySkus(req.skus());
    }
}
