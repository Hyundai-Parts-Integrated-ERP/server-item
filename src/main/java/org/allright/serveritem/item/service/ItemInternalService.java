package org.allright.serveritem.item.service;

import lombok.RequiredArgsConstructor;
import org.allright.serveritem.global.exception.BusinessException;
import org.allright.serveritem.item.domain.Item;
import org.allright.serveritem.item.dto.ItemLookupResponse;
import org.allright.serveritem.item.exception.ItemErrorCode;
import org.allright.serveritem.item.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class ItemInternalService {

    private final ItemRepository itemRepository;

    @Transactional(readOnly = true)
    public List<ItemLookupResponse> getItemsBySkus(List<String> skus) {
        return itemRepository.findAllBySkuIn(skus).stream()
                .map(ItemLookupResponse::from)
                .toList();
    }
}
