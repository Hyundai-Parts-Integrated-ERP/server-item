package org.allright.serveritem.item.service;

import org.allright.serveritem.global.dto.PageResponse;
import org.allright.serveritem.global.exception.BusinessException;
import org.allright.serveritem.global.exception.CommonErrorCode;
import org.allright.serveritem.item.domain.Item;
import org.allright.serveritem.item.dto.ItemActiveChangeRequest;
import org.allright.serveritem.item.dto.ItemCreateRequest;
import org.allright.serveritem.item.dto.ItemResponse;
import org.allright.serveritem.item.exception.ItemErrorCode;
import org.allright.serveritem.item.repository.ItemRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.*;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.*;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class ItemServiceTest {

    private static final OffsetDateTime CREATED_AT =
            OffsetDateTime.of(2026, 11, 1, 10, 0, 0, 0, ZoneOffset.ofHours(9));

    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-12-04T09:00:00Z"),
            ZoneId.of("Asia/Seoul"));

    private static final String EMPLOYEE_NUMBER = "HQ001";

    @Mock
    private ItemRepository itemRepository;

    private ItemService itemService;

    @BeforeEach
    void setUp() {
        itemService = new ItemService(itemRepository, CLOCK);
    }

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

    @Nested
    @DisplayName("changeItemActive")
    class ChangeItemActive {

        private static final String SKU = "ENG-OIL-5W30-1L";
        private static final String EMPLOYEE_NUMBER = "HQ001";

        // 실제 DB에서 읽어온 것처럼 version 조정
        private Item createItemWithVersion(long version) {
            Item item = createItem(SKU);
            ReflectionTestUtils.setField(item, "version", version);
            return item;
        }


        @Test
        @DisplayName("성공: 활성 부품을 비활성으로 변경한다.")
        void 비활성으로_변경() {
            Item item = createItemWithVersion(3L);
            given(itemRepository.findBySku(SKU)).willReturn(Optional.of(item));

            ItemResponse result = itemService.changeItemActive(
                    EMPLOYEE_NUMBER, SKU, new ItemActiveChangeRequest(false, 3L));

            assertThat(result.active()).isFalse();
            assertThat(item.isActive()).isFalse();
            assertThat(item.getUpdatedAt()).isEqualTo(OffsetDateTime.now(CLOCK));
            assertThat(item.getCreatedAt()).isEqualTo(CREATED_AT);
            verify(itemRepository).flush();
        }

        @Test
        @DisplayName("성공: 이미 요청한 상태면 현재 정보를 반환한다.")
        void 이미_같은_상태() {
            Item item = createItemWithVersion(3L);
            given(itemRepository.findBySku(SKU)).willReturn(Optional.of(item));

            ItemResponse result = itemService.changeItemActive(
                    EMPLOYEE_NUMBER, SKU, new ItemActiveChangeRequest(true, 3L));

            assertThat(result.active()).isTrue();
            assertThat(result.version()).isEqualTo(3L);
            assertThat(item.getUpdatedAt()).isEqualTo(CREATED_AT);
            verify(itemRepository, never()).flush();
        }

        @Test
        @DisplayName("실패: 요청 version과 현재 version이 다를 경우 - CONCURRENT_MODIFICATION")
        void 버전_충돌() {
            Item item = createItemWithVersion(4L);
            given(itemRepository.findBySku(SKU)).willReturn(Optional.of(item));

            assertThatThrownBy(() -> itemService.changeItemActive(
                    EMPLOYEE_NUMBER, SKU, new ItemActiveChangeRequest(false, 3L)))
                    .isInstanceOf(BusinessException.class)
                    .extracting("errorCode")
                    .isEqualTo(CommonErrorCode.CONCURRENT_MODIFICATION);

            assertThat(item.isActive()).isTrue();
            verify(itemRepository, never()).flush();
        }

        @Test
        @DisplayName("실패: 존재하지 않는 SKU - ITEM_NOT_FOUND")
        void 존재하지_않는_sku() {
            given(itemRepository.findBySku("UNKNOWN-SKU")).willReturn(Optional.empty());

            assertThatThrownBy(() -> itemService.changeItemActive(
                    EMPLOYEE_NUMBER, "UNKNOWN-SKU", new ItemActiveChangeRequest(false, 0L)))
                    .isInstanceOf(BusinessException.class)
                    .extracting("errorCode")
                    .isEqualTo(ItemErrorCode.ITEM_NOT_FOUND);


        }
    }

    @Nested
    @DisplayName("createItem")
    class CreateItem {

        private static final String SKU = "ENG-OIL-5W30-1L";

        private ItemCreateRequest createRequest(String barcode) {
            return new ItemCreateRequest(
                    SKU, "엔진오일 5W-30 1L", "엔진/오일", "EA",
                    8500, 50, barcode, "합성 엔진오일");
        }

        private Item captureSavedItem() {
            ArgumentCaptor<Item> captor = ArgumentCaptor.forClass(Item.class);
            verify(itemRepository).saveAndFlush(captor.capture());
            return captor.getValue();
        }

        @Test
        @DisplayName("성공: 요청 값으로 부품을 저장하고 활성 상태, 현재 시각으로 생성한다")
        void 등록_성공() {
            given(itemRepository.existsBySku(SKU)).willReturn(false);
            given(itemRepository.existsByBarcode("8801234567890")).willReturn(false);

            ItemResponse response = itemService.createItem(EMPLOYEE_NUMBER, createRequest("8801234567890"));

            Item saved = captureSavedItem();
            assertThat(saved.getSku()).isEqualTo(SKU);
            assertThat(saved.getName()).isEqualTo("엔진오일 5W-30 1L");
            assertThat(saved.getCategory()).isEqualTo("엔진/오일");
            assertThat(saved.getUnit()).isEqualTo("EA");
            assertThat(saved.getUnitPrice()).isEqualTo(8500);
            assertThat(saved.getSafetyStock()).isEqualTo(50);
            assertThat(saved.getBarcode()).isEqualTo("8801234567890");
            assertThat(saved.getDescription()).isEqualTo("합성 엔진오일");
            assertThat(saved.isActive()).isTrue();
            assertThat(saved.getCreatedAt()).isEqualTo(OffsetDateTime.now(CLOCK));
            assertThat(saved.getUpdatedAt()).isEqualTo(OffsetDateTime.now(CLOCK));

            assertThat(response.sku()).isEqualTo(SKU);
            assertThat(response.active()).isTrue();
        }

        @Test
        @DisplayName("성공: 바코드가 없으면 바코드 중복 검사를 하지 않고 null로 저장한다")
        void 바코드_없음() {
            given(itemRepository.existsBySku(SKU)).willReturn(false);

            itemService.createItem(EMPLOYEE_NUMBER, createRequest(null));

            verify(itemRepository, never()).existsByBarcode(anyString());
            assertThat(captureSavedItem().getBarcode()).isNull();
        }

        @Test
        @DisplayName("성공: 공백뿐인 바코드는 null로 저장한다")
        void 바코드_공백() {
            given(itemRepository.existsBySku(SKU)).willReturn(false);

            itemService.createItem(EMPLOYEE_NUMBER, createRequest("   "));

            verify(itemRepository, never()).existsByBarcode(anyString());
            assertThat(captureSavedItem().getBarcode()).isNull();
        }

        @Test
        @DisplayName("성공: 바코드 앞뒤 공백은 제거하고 저장한다")
        void 바코드_trim() {
            given(itemRepository.existsBySku(SKU)).willReturn(false);
            given(itemRepository.existsByBarcode("8801234567890")).willReturn(false);

            itemService.createItem(EMPLOYEE_NUMBER, createRequest("  8801234567890  "));

            assertThat(captureSavedItem().getBarcode()).isEqualTo("8801234567890");
        }

        @Test
        @DisplayName("실패: 이미 존재하는 SKU면 DUPLICATE_SKU 예외가 발생하고 저장하지 않는다")
        void SKU_중복() {
            given(itemRepository.existsBySku(SKU)).willReturn(true);

            assertThatThrownBy(() -> itemService.createItem(EMPLOYEE_NUMBER, createRequest("8801234567890")))
                    .isInstanceOf(BusinessException.class)
                    .extracting("errorCode")
                    .isEqualTo(ItemErrorCode.DUPLICATE_SKU);

            verify(itemRepository, never()).saveAndFlush(any());
        }

        @Test
        @DisplayName("실패: 이미 존재하는 바코드면 DUPLICATE_BARCODE 예외가 발생하고 저장하지 않는다")
        void 바코드_중복() {
            given(itemRepository.existsBySku(SKU)).willReturn(false);
            given(itemRepository.existsByBarcode("8801234567890")).willReturn(true);

            assertThatThrownBy(() -> itemService.createItem(EMPLOYEE_NUMBER, createRequest("8801234567890")))
                    .isInstanceOf(BusinessException.class)
                    .extracting("errorCode")
                    .isEqualTo(ItemErrorCode.DUPLICATE_BARCODE);

            verify(itemRepository, never()).saveAndFlush(any());
        }

        @Test
        @DisplayName("실패: 동시 등록으로 SKU unique 제약에 걸리면 DUPLICATE_SKU 예외로 변환한다")
        void 동시_등록_SKU_제약_위반() {
            // 1번째 호출(저장 전 검사): false, 2번째 호출(catch 안 재조회): true
            given(itemRepository.existsBySku(SKU)).willReturn(false, true);
            given(itemRepository.saveAndFlush(any(Item.class)))
                    .willThrow(new DataIntegrityViolationException("unique violation"));

            assertThatThrownBy(() -> itemService.createItem(EMPLOYEE_NUMBER, createRequest(null)))
                    .isInstanceOf(BusinessException.class)
                    .extracting("errorCode")
                    .isEqualTo(ItemErrorCode.DUPLICATE_SKU);
        }

        @Test
        @DisplayName("실패: 동시 등록으로 바코드 unique 제약에 걸리면 DUPLICATE_BARCODE 예외로 변환한다")
        void 동시_등록_바코드_제약_위반() {
            given(itemRepository.existsBySku(SKU)).willReturn(false, false);
            given(itemRepository.existsByBarcode("8801234567890")).willReturn(false, true);
            given(itemRepository.saveAndFlush(any(Item.class)))
                    .willThrow(new DataIntegrityViolationException("unique violation"));

            assertThatThrownBy(() -> itemService.createItem(EMPLOYEE_NUMBER, createRequest("8801234567890")))
                    .isInstanceOf(BusinessException.class)
                    .extracting("errorCode")
                    .isEqualTo(ItemErrorCode.DUPLICATE_BARCODE);
        }
    }
}