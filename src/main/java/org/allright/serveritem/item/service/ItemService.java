package org.allright.serveritem.item.service;

import lombok.RequiredArgsConstructor;
import org.allright.serveritem.global.dto.PageResponse;
import org.allright.serveritem.global.exception.BusinessException;
import org.allright.serveritem.item.domain.Item;
import org.allright.serveritem.item.dto.ItemResponse;
import org.allright.serveritem.item.exception.ItemErrorCode;
import org.allright.serveritem.item.repository.ItemRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;

    // page=1&size=10 이 들어오면 Spring이 이 값들을 Pageable 객체로 바꿔준다.
    // 이때 findAll(pageable)을 호출하면 쿼리가 두 번 실행된다.
    //      1. 해당 page에 해당하는 데이터를 가져오고, (SELECT * FROM items ORDER BY sku LIMIT 10 OFFSET 10)
    //      2. 전체 페이지 계산 용으로 전체 개수를 가져온다.   (SELECT COUNT(*) FROM items)

    @Transactional(readOnly = true)
    public PageResponse<ItemResponse> getItems(Pageable pageable) {
        Page<ItemResponse> page = itemRepository.findAll(pageable)
                .map(ItemResponse::from);

        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public ItemResponse getItem(String sku) {
        Item item = itemRepository.findBySku(sku)
                .orElseThrow(() -> new BusinessException(ItemErrorCode.ITEM_NOT_FOUND));

        return ItemResponse.from(item);
    }
}
