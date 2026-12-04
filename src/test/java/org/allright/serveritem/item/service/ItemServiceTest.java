package org.allright.serveritem.item.service;

import org.allright.serveritem.global.dto.PageResponse;
import org.allright.serveritem.global.exception.BusinessException;
import org.allright.serveritem.item.domain.Item;
import org.allright.serveritem.item.dto.ItemResponse;
import org.allright.serveritem.item.exception.ItemErrorCode;
import org.allright.serveritem.item.repository.ItemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    private static final OffsetDateTime CREATED_AT =
            OffsetDateTime.of(2026, 11, 1, 10, 0, 0, 0, ZoneOffset.ofHours(9));

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private ItemService itemService;

    private Item createItem(String sku) {
        return Item.builder()
                .sku(sku)
                .name("엔진오일 5W-30 1L")
                .category("엔진/오일")
                .unit("EA")
                .unitPrice(8500)
                .safetyStock(50)
                .active(true)
                .barcode("8801234567890")
                .at(CREATED_AT)
                .build()
                ;
    }

    @Nested
    @DisplayName("getItems")
    class GetItems {

        @Test
        @DisplayName("성공: Page 정보와 아이템 필드를 PageResponse로 변환한다.")
        void 페이지_변환() {
            Pageable pageable = PageRequest.of(1, 20, Sort.by("sku"));
            Page<Item> page = new PageImpl<>(List.of(
                    createItem("ENG-OIL-5W30-1L")), pageable, 42);

            given(itemRepository.findAll(pageable)).willReturn(page);

            PageResponse<ItemResponse> result = itemService.getItems(pageable);

            assertThat(result.page()).isEqualTo(1);
            assertThat(result.size()).isEqualTo(20);
            assertThat(result.totalElements()).isEqualTo(42);
            assertThat(result.totalPages()).isEqualTo(3);
            assertThat(result.content()).hasSize(1);
            assertThat(result.content().get(0).sku()).isEqualTo("ENG-OIL-5W30-1L");
            assertThat(result.content().get(0).safetyStock()).isEqualTo(50);
            assertThat(result.content().get(0).barcode()).isEqualTo("8801234567890");
            assertThat(result.content().get(0).description()).isNull();
        }

        @Test
        @DisplayName("성공: 데이터가 없으면 빈 content을 반환한다.")
        void 빈_페이지() {
            Pageable pageable = PageRequest.of(0, 20);
            given(itemRepository.findAll(pageable)).willReturn(Page.empty(pageable));

            PageResponse<ItemResponse> result = itemService.getItems(pageable);

            assertThat(result.content()).isEmpty();
            assertThat(result.totalElements()).isZero();
        }
    }

    @Nested
    @DisplayName("getItem")

    class GetItem {

        @Test
        @DisplayName("성공: SKU 상세 정보를 반환한다.")
        void sku_detail_반환() {
            String sku = "ENG-OIL-5W30-1L";
            given(itemRepository.findBySku(sku)).willReturn(Optional.of(createItem(sku)));

            ItemResponse result  = itemService.getItem(sku);

            assertThat(result.sku()).isEqualTo(sku);
            assertThat(result.name()).isEqualTo("엔진오일 5W-30 1L");
            assertThat(result.safetyStock()).isEqualTo(50);
            assertThat(result.barcode()).isEqualTo("8801234567890");
            assertThat(result.description()).isNull();
            assertThat(result.createdAt()).isEqualTo(CREATED_AT);
        }

        @Test
        @DisplayName("실패: 존재하지 않는 SKU - ITEM_NOT_FOUND")
        void 존재하지_않는_sku() {
            String sku = "UNKNOWN-SKU";
            given(itemRepository.findBySku(sku)).willReturn(Optional.empty());

            assertThatThrownBy(() -> itemService.getItem(sku))
                    .isInstanceOf(BusinessException.class)
                    .extracting("errorCode")
                    .isEqualTo(ItemErrorCode.ITEM_NOT_FOUND);
        }
    }
}