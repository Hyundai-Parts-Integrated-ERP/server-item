package org.allright.serveritem.item.service;

import org.allright.serveritem.item.domain.ItemCategory;
import org.allright.serveritem.item.domain.Item;
import org.allright.serveritem.item.dto.response.ItemLookupResponse;
import org.allright.serveritem.item.repository.ItemRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class InternalItemServiceTest {

    private static final OffsetDateTime CREATED_AT =
            OffsetDateTime.of(2026, 11, 1, 10,
                    0, 0, 0, ZoneOffset.ofHours(9));

    @Mock
    private ItemRepository itemRepository;

    @InjectMocks
    private InternalItemService internalItemService;

    private Item createItem(String sku, boolean active) {
        return Item.builder()
                .sku(sku)
                .name("엔진오일 5W-30 1L")
                .category(ItemCategory.ENGINE_OIL)
                .unit("EA")
                .unitPrice(8500)
                .safetyStock(50)
                .active(active)
                .at(CREATED_AT)
                .build();
    }

    @Nested
    @DisplayName("getItemsBySkus")
    class GetItemsBySkus {

        @Test
        @DisplayName("성공: SKU 목록을 IN 쿼리 한 번으로 조회하고 응답 DTO로 변환한다")
        void 일괄_조회() {
            List<String> skus = List.of("ENG-OIL-5W30-1L", "ENG-OIL-0W20-4L");
            given(itemRepository.findAllBySkuIn(skus)).willReturn(List.of(
                    createItem("ENG-OIL-5W30-1L", true),
                    createItem("ENG-OIL-0W20-4L", true)));

            List<ItemLookupResponse> result = internalItemService.getItemsBySkus(skus);

            assertThat(result).extracting(ItemLookupResponse::sku)
                    .containsExactlyInAnyOrder("ENG-OIL-5W30-1L", "ENG-OIL-0W20-4L");
            verify(itemRepository).findAllBySkuIn(skus);
        }

        @Test
        @DisplayName("성공: 응답 DTO에 sku, name, unit, category, unitPrice, safetyStock, active가 그대로 매핑된다")
        void 필드_매핑() {
            List<String> skus = List.of("ENG-OIL-5W30-1L");
            given(itemRepository.findAllBySkuIn(skus))
                    .willReturn(List.of(createItem("ENG-OIL-5W30-1L", true)));

            ItemLookupResponse response = internalItemService.getItemsBySkus(skus).getFirst();

            assertThat(response.sku()).isEqualTo("ENG-OIL-5W30-1L");
            assertThat(response.name()).isEqualTo("엔진오일 5W-30 1L");
            assertThat(response.unit()).isEqualTo("EA");
            assertThat(response.category()).isEqualTo(ItemCategory.ENGINE_OIL);
            assertThat(response.unitPrice()).isEqualTo(8500);
            assertThat(response.safetyStock()).isEqualTo(50);
            assertThat(response.active()).isTrue();
        }

        @Test
        @DisplayName("성공: 존재하지 않는 SKU는 예외 없이 결과에서 제외된다")
        void 없는_SKU_제외() {
            List<String> skus = List.of("ENG-OIL-5W30-1L", "NOT-EXIST");
            given(itemRepository.findAllBySkuIn(skus))
                    .willReturn(List.of(createItem("ENG-OIL-5W30-1L", true)));

            List<ItemLookupResponse> result = internalItemService.getItemsBySkus(skus);

            assertThat(result).extracting(ItemLookupResponse::sku)
                    .containsExactly("ENG-OIL-5W30-1L");
        }

        @Test
        @DisplayName("성공: 일치하는 SKU가 없으면 빈 리스트를 반환한다")
        void 전부_없음() {
            List<String> skus = List.of("NOT-EXIST");
            given(itemRepository.findAllBySkuIn(skus)).willReturn(List.of());

            assertThat(internalItemService.getItemsBySkus(skus)).isEmpty();
        }

        @Test
        @DisplayName("성공: 비활성 부품도 걸러내지 않고 active=false로 반환한다")
        void 비활성_부품_포함() {
            List<String> skus = List.of("ENG-OIL-5W30-1L");
            given(itemRepository.findAllBySkuIn(skus))
                    .willReturn(List.of(createItem("ENG-OIL-5W30-1L", false)));

            List<ItemLookupResponse> result = internalItemService.getItemsBySkus(skus);

            assertThat(result).singleElement()
                    .extracting(ItemLookupResponse::active)
                    .isEqualTo(false);
        }
    }
}