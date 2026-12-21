package org.allright.serveritem.item.service;

import lombok.RequiredArgsConstructor;
import org.allright.serveritem.item.dto.response.ItemLookupResponse;
import org.allright.serveritem.item.repository.ItemRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class InternalItemService {

    private final ItemRepository itemRepository;

    @Transactional(readOnly = true)
    public List<ItemLookupResponse> getItemsBySkus(List<String> skus) {
        return itemRepository.findAllBySkuIn(skus).stream()
                .map(ItemLookupResponse::from)
                .toList();
    }
}
