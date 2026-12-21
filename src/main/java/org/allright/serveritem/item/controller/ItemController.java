package org.allright.serveritem.item.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.allright.serveritem.global.auth.AuthHeaders;
import org.allright.serveritem.global.dto.PageResponse;
import org.allright.serveritem.global.exception.BusinessException;
import org.allright.serveritem.global.exception.CommonErrorCode;
import org.allright.serveritem.item.controller.docs.ItemControllerDocs;
import org.allright.serveritem.item.domain.ItemCategory;
import org.allright.serveritem.item.domain.Role;
import org.allright.serveritem.item.dto.request.ItemActiveChangeRequest;
import org.allright.serveritem.item.dto.request.ItemCreateRequest;
import org.allright.serveritem.item.dto.request.ItemSearchRequest;
import org.allright.serveritem.item.dto.request.ItemUpdateRequest;
import org.allright.serveritem.item.dto.response.ItemResponse;
import org.allright.serveritem.item.service.ItemService;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/item/items")
public class ItemController implements ItemControllerDocs {

    private final ItemService itemService;

    // PageDefault(): 클라이언트가 파라미터를 빼먹었을 때 사용할 기본값이다. (page=0&size=20&sort=sku,asc)
    @Override
    @GetMapping
    public PageResponse<ItemResponse> getItems(
            @ModelAttribute ItemSearchRequest searchRequest,
            @PageableDefault(size = 20, sort = "sku") Pageable pageable
    ) {
        return itemService.getItems(searchRequest, pageable);
    }

    @Override
    @GetMapping("/{sku}")
    public ItemResponse getItem(@PathVariable String sku) {
        return itemService.getItem(sku);
    }

    @Override
    @PatchMapping("/{sku}/active")
    public ItemResponse changeItemActive(
            @RequestHeader(AuthHeaders.EMPLOYEE_NUMBER) String employeeNumber,
            @RequestHeader(AuthHeaders.ROLE) String role,
            @PathVariable String sku,
            @Valid @RequestBody ItemActiveChangeRequest req
    ) {
        requireItemManageRole(role);
        return itemService.changeItemActive(employeeNumber, sku, req);
    }

    @Override
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ItemResponse createItem(
            @RequestHeader(AuthHeaders.EMPLOYEE_NUMBER) String employeeNumber,
            @RequestHeader(AuthHeaders.ROLE) String role,
            @Valid @RequestBody ItemCreateRequest req
    ) {
        requireItemManageRole(role);
        return itemService.createItem(employeeNumber, req);
    }

    @Override
    @PatchMapping("/{sku}")
    public ItemResponse updateItem(
            @RequestHeader(AuthHeaders.EMPLOYEE_NUMBER) String employeeNumber,
            @RequestHeader(AuthHeaders.ROLE) String role,
            @PathVariable String sku,
            @Valid @RequestBody ItemUpdateRequest req
    ) {
        requireItemManageRole(role);
        return itemService.updateItem(employeeNumber, sku, req);
    }

    @Override
    @GetMapping("/lookup")
    public ItemResponse getItemByCode(@RequestParam String code) {
        return itemService.getItemByCode(code);
    }

    private void requireItemManageRole(String role) {
        if (!Role.HQ_MANAGER.name().equals(role)
                && !Role.HQ_STAFF.name().equals(role)
                && !Role.ADMIN.name().equals(role)
        ) {
            throw new BusinessException(CommonErrorCode.FORBIDDEN);
        }
    }

    @Override
    @GetMapping("/categories")
    public List<ItemCategory> getCategories() {
        return List.of(ItemCategory.values());
    }
}
