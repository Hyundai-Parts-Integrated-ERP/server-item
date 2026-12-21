package org.allright.serveritem.item.controller;

import org.allright.serveritem.item.domain.ItemCategory;
import org.allright.serveritem.global.auth.AuthHeaders;
import org.allright.serveritem.global.dto.PageResponse;
import org.allright.serveritem.global.exception.BusinessException;
import org.allright.serveritem.global.exception.CommonErrorCode;
import org.allright.serveritem.global.exception.ErrorResponse;
import org.allright.serveritem.item.dto.request.ItemActiveChangeRequest;
import org.allright.serveritem.item.dto.request.ItemCreateRequest;
import org.allright.serveritem.item.dto.response.ItemResponse;
import org.allright.serveritem.item.dto.request.ItemUpdateRequest;
import org.allright.serveritem.item.exception.ItemErrorCode;
import org.allright.serveritem.item.service.ItemService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.ParameterizedTest;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;

import static org.allright.serveritem.global.auth.AuthHeaders.EMPLOYEE_NUMBER;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ItemController.class)
class ItemControllerTest {

    private static final String ITEMS_URL = "/api/v1/item/items";
    private static final OffsetDateTime CREATED_AT =
            OffsetDateTime.of(2026, 11, 1, 10, 0, 0, 0, ZoneOffset.ofHours(9));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ItemService itemService;

    private final ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);

    private PageResponse<ItemResponse> emptyResponse() {
        return new PageResponse<>(List.of(), 0, 20, 0, 0);
    }

    private ItemResponse createItemResponse() {
        return ItemResponse.builder()
                .sku("ENG-OIL-5W30-1L")
                .name("엔진오일 5W-30 1L")
                .category(ItemCategory.ENGINE_OIL)
                .unit("EA")
                .unitPrice(8500)
                .safetyStock(50)
                .barcode("8801234567890")
                .active(true)
                .createdAt(CREATED_AT)
                .updatedAt(CREATED_AT)
                .version(0L)
                .build();
    }

    @Nested
    @DisplayName("GET /items")
    class GetItems {

        @Test
        @DisplayName("성공: 파라미터가 없으면 page=0, size=20, sku 오름차순이 적용된다")
        void 기본_페이지어블() throws Exception {
            given(itemService.getItems(any(), any())).willReturn(emptyResponse());

            mockMvc.perform(get(ITEMS_URL))
                    .andExpect(status().isOk());

            verify(itemService).getItems(any(), pageableCaptor.capture());
            Pageable pageable = pageableCaptor.getValue();
            assertThat(pageable.getPageNumber()).isZero();
            assertThat(pageable.getPageSize()).isEqualTo(20);
            assertThat(pageable.getSort().getOrderFor("sku").getDirection()).isEqualTo(Sort.Direction.ASC);
        }

        @Test
        @DisplayName("성공: page, size, sort 파라미터가 Pageable로 바인딩된다")
        void 커스텀_페이저블() throws Exception {
            given(itemService.getItems(any(), any())).willReturn(emptyResponse());

            mockMvc.perform(get(ITEMS_URL)
                            .param("page", "2")
                            .param("size", "10")
                            .param("sort", "unitPrice,desc"))
                    .andExpect(status().isOk());

            verify(itemService).getItems(any(), pageableCaptor.capture());
            Pageable pageable = pageableCaptor.getValue();
            assertThat(pageable.getPageNumber()).isEqualTo(2);
            assertThat(pageable.getPageSize()).isEqualTo(10);
            assertThat(pageable.getSort().getOrderFor("unitPrice").getDirection()).isEqualTo(Sort.Direction.DESC);
        }

        @Test
        @DisplayName("성공: size가 최대값을 넘으면 최대값으로 제한된다")
        void pageSize_최대값_제한() throws Exception {
            given(itemService.getItems(any(), any())).willReturn(emptyResponse());

            mockMvc.perform(get(ITEMS_URL).param("size", "10000"))
                    .andExpect(status().isOk());

            verify(itemService).getItems(any(), pageableCaptor.capture());
            assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(100);
        }

        @Test
        @DisplayName("성공: 응답 JSON이 content, page, size, totalElements, totalPages 구조다")
        void 반환_형태() throws Exception {
            ItemResponse item = createItemResponse();

            given(itemService.getItems(any(), any()))
                    .willReturn(new PageResponse<>(List.of(item), 0, 20, 1, 1));

            mockMvc.perform(get(ITEMS_URL))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.content[0].sku").value("ENG-OIL-5W30-1L"))
                    .andExpect(jsonPath("$.content[0].createdAt").value("2026-11-01T10:00:00+09:00"))
                    .andExpect(jsonPath("$.page").value(0))
                    .andExpect(jsonPath("$.size").value(20))
                    .andExpect(jsonPath("$.totalElements").value(1))
                    .andExpect(jsonPath("$.totalPages").value(1));
        }
    }

    @Nested
    @DisplayName("GET /items/{sku}")
    class GetItem {

        private static final String SKU = "ENG-OIL-5W30-1L";

        @Test
        @DisplayName("성공: 성공적으로 SKU 상세 정보를 응답한다. - 200")
        void SKU_응답() throws Exception {
            given(itemService.getItem(SKU)).willReturn(createItemResponse());

            mockMvc.perform(get(ITEMS_URL + "/{sku}", SKU))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sku").value(SKU))
                    .andExpect(jsonPath("$.name").value("엔진오일 5W-30 1L"))
                    .andExpect(jsonPath("$.unitPrice").value(8500))
                    .andExpect(jsonPath("$.safetyStock").value(50))
                    .andExpect(jsonPath("$.barcode").value("8801234567890"))
                    .andExpect(jsonPath("$.active").value(true))
                    .andExpect(jsonPath("$.createdAt").value("2026-11-01T10:00:00+09:00"));

            verify(itemService).getItem(SKU);
        }

        @Test
        @DisplayName("실패: 알 수 없는 SKU - 404, ITEM_NOT_FOUND")
        void 알_수_없는_SKU() throws Exception {
            given(itemService.getItem("UNKNOWN-SKU"))
                    .willThrow(new BusinessException(ItemErrorCode.ITEM_NOT_FOUND));

            mockMvc.perform(get(ITEMS_URL + "/{sku}", "UNKNOWN-SKU"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("ITEM_NOT_FOUND"))
                    .andExpect(jsonPath("$.message").value("부품을 찾을 수 없습니다."))
                    .andExpect(jsonPath("$.traceId").exists());
        }
    }

    @Nested
    @DisplayName("PATCH /items/{sku}/active")
    class ChangeItemActive {

        private static final String SKU = "ENG-OIL-5W30-1L";
        private static final String EMPLOYEE_NUMBER = "HQ001";

        private String body(Boolean active, Long version) {
            return """
                {"active": %s, "version": %s}
                """.formatted(active, version);
        }

        @ParameterizedTest(name = "{0}")
        @ValueSource(strings = {"HQ_MANAGER", "HQ_STAFF", "ADMIN"})
        @DisplayName("성공: 본사 직원 또는 ADMIN이 활성 상태를 변경한다. - 200")
        void 활성_상태_변경(String role) throws Exception {
            given(itemService.changeItemActive(eq(EMPLOYEE_NUMBER), eq(SKU), any()))
                    .willReturn(createItemResponse());

            mockMvc.perform(patch(ITEMS_URL + "/{sku}/active", SKU)
                            .header(AuthHeaders.EMPLOYEE_NUMBER, EMPLOYEE_NUMBER)
                            .header(AuthHeaders.ROLE, role)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body(false, 3L)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sku").value(SKU));

            ArgumentCaptor<ItemActiveChangeRequest> captor = ArgumentCaptor.forClass(ItemActiveChangeRequest.class);
            verify(itemService).changeItemActive(eq(EMPLOYEE_NUMBER), eq(SKU), captor.capture());
            assertThat(captor.getValue().active()).isFalse();
            assertThat(captor.getValue().version()).isEqualTo(3L);
        }

        @ParameterizedTest(name = "{0}")
        @ValueSource(strings = {"BRANCH_MANAGER", "BRANCH_STAFF"})
        @DisplayName("실패: 지점 사용자 - 403, FORBIDDEN")
        void 지점_사용자(String role) throws Exception {
            mockMvc.perform(patch(ITEMS_URL + "/{sku}/active", SKU)
                            .header(AuthHeaders.EMPLOYEE_NUMBER, "BR001")
                            .header(AuthHeaders.ROLE, role)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body(false, 3L)))
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: active 누락 - 400, VALIDATION_ERROR")
        void active_누락() throws Exception {
            mockMvc.perform(patch(ITEMS_URL + "/{sku}/active", SKU)
                            .header(AuthHeaders.EMPLOYEE_NUMBER, EMPLOYEE_NUMBER)
                            .header(AuthHeaders.ROLE, "HQ_STAFF")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body(null, 3L)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.errors[0].field").value("active"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: 알 수 없는 SKU - 404, ITEM_NOT_FOUND")
        void 알_수_없는_SKU() throws Exception {
            given(itemService.changeItemActive(any(), any(), any()))
                    .willThrow(new BusinessException(ItemErrorCode.ITEM_NOT_FOUND));

            mockMvc.perform(patch(ITEMS_URL + "/{sku}/active", "UNKNOWN-SKU")
                            .header(AuthHeaders.EMPLOYEE_NUMBER, EMPLOYEE_NUMBER)
                            .header(AuthHeaders.ROLE, "HQ_MANAGER")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body(false, 3L)))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("ITEM_NOT_FOUND"));
        }

        @Test
        @DisplayName("실패: 버전 충돌 - 409, CONCURRENT_MODIFICATION")
        void 버전_충돌() throws Exception {
            given(itemService.changeItemActive(any(), any(), any()))
                    .willThrow(new BusinessException(CommonErrorCode.CONCURRENT_MODIFICATION));

            mockMvc.perform(patch(ITEMS_URL + "/{sku}/active", SKU)
                            .header(AuthHeaders.EMPLOYEE_NUMBER, EMPLOYEE_NUMBER)
                            .header(AuthHeaders.ROLE, "HQ_STAFF")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(body(false, 3L)))
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("CONCURRENT_MODIFICATION"));
        }
    }

    @Nested
    @DisplayName("POST /items")
    class CreateItem {

        private static final String VALID_BODY = """
                {
                    "sku": "ENG-OIL-5W30-1L",
                    "name": "엔진오일 5W-30 1L",
                    "category": "엔진/오일",
                    "unit": "EA",
                    "unitPrice": 8500,
                    "safetyStock": 50,
                    "barcode": "8801234567890",
                    "description": null
                }
                """;

        private ResultActions postItem(String role, String body) throws Exception {
            return mockMvc.perform(post(ITEMS_URL)
                    .header(EMPLOYEE_NUMBER, EMPLOYEE_NUMBER)
                    .header(AuthHeaders.ROLE, role)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body));
        }

        @ParameterizedTest(name = "{0}")
        @ValueSource(strings = {"HQ_MANAGER", "HQ_STAFF", "ADMIN"})
        @DisplayName("성공: 본사 직원 또는 ADMIN이 등록하면 201과 등록된 부품을 반환한다")
        void 등록_성공(String role) throws Exception {
            given(itemService.createItem(eq(EMPLOYEE_NUMBER), any(ItemCreateRequest.class))).willReturn(createItemResponse());

            postItem(role, VALID_BODY)
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.sku").value("ENG-OIL-5W30-1L"))
                    .andExpect(jsonPath("$.active").value(true));

            verify(itemService).createItem(eq(EMPLOYEE_NUMBER), any(ItemCreateRequest.class));
        }

        @ParameterizedTest(name = "{0}")
        @ValueSource(strings = {"BRANCH_MANAGER", "BRANCH_STAFF"})
        @DisplayName("실패: 지점 사용자가 등록하면 403, FORBIDDEN")
        void 지점_권한_없음(String role) throws Exception {
            postItem(role, VALID_BODY)
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: SKU 형식이 잘못되면 400, VALIDATION_ERROR")
        void SKU_형식_오류() throws Exception {
            String body = VALID_BODY.replace("ENG-OIL-5W30-1L", "eng_oil 1l");

            postItem("HQ_STAFF", body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.errors[0].field").value("sku"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: 단가가 없으면 400, VALIDATION_ERROR (0으로 등록되지 않음)")
        void 단가_누락() throws Exception {
            String body = VALID_BODY.replace("\"unitPrice\": 8500,", "");

            postItem("HQ_STAFF", body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.errors[0].field").value("unitPrice"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: 단가가 0이면 400, VALIDATION_ERROR")
        void 단가_0원() throws Exception {
            String body = VALID_BODY.replace("\"unitPrice\": 8500", "\"unitPrice\": 0");

            postItem("HQ_STAFF", body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("unitPrice"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: 이름이 공백이면 400, VALIDATION_ERROR")
        void 이름_공백() throws Exception {
            String body = VALID_BODY.replace("\"엔진오일 5W-30 1L\"", "\"   \"");

            postItem("HQ_STAFF", body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("name"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: SKU가 중복이면 409, DUPLICATE_SKU")
        void SKU_중복() throws Exception {
            given(itemService.createItem(eq(EMPLOYEE_NUMBER), any(ItemCreateRequest.class)))
                    .willThrow(new BusinessException(ItemErrorCode.DUPLICATE_SKU));

            postItem("HQ_STAFF", VALID_BODY)
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("DUPLICATE_SKU"));
        }
    }

    @Nested
    @DisplayName("PATCH /items/{sku}")
    class UpdateItem {

        private static final String SKU = "ENG-OIL-5W30-1L";
        private static final String EMPLOYEE_NUMBER = "HQ001";

        private static final String VALID_BODY = """
                {
                    "name": "엔진오일 5W-30 1L (합성)",
                    "category": "엔진/오일",
                    "unitPrice": 9000,
                    "safetyStock": 60,
                    "description": "합성 엔진오일",
                    "barcode": "8801234567890",
                    "version": 3
                }
                """;

        private ResultActions patchItem(String role, String body) throws Exception {
            return mockMvc.perform(patch(ITEMS_URL + "/{sku}", SKU)
                    .header(AuthHeaders.EMPLOYEE_NUMBER, EMPLOYEE_NUMBER)
                    .header(AuthHeaders.ROLE, role)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(body));
        }

        @ParameterizedTest(name = "{0}")
        @ValueSource(strings = {"HQ_MANAGER", "HQ_STAFF", "ADMIN"})
        @DisplayName("성공: 본사 직원 또는 ADMIN이 수정하면 200과 수정된 부품을 반환한다")
        void 수정_성공(String role) throws Exception {
            given(itemService.updateItem(eq(EMPLOYEE_NUMBER), eq(SKU), any(ItemUpdateRequest.class)))
                    .willReturn(createItemResponse());

            patchItem(role, VALID_BODY)
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sku").value(SKU));

            verify(itemService).updateItem(eq(EMPLOYEE_NUMBER), eq(SKU), any(ItemUpdateRequest.class));
        }

        @ParameterizedTest(name = "{0}")
        @ValueSource(strings = {"BRANCH_MANAGER", "BRANCH_STAFF"})
        @DisplayName("실패: 지점 사용자가 수정하면 403, FORBIDDEN")
        void 지점_권한_없음(String role) throws Exception {
            patchItem(role, VALID_BODY)
                    .andExpect(status().isForbidden())
                    .andExpect(jsonPath("$.code").value("FORBIDDEN"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: version이 없으면 400, VALIDATION_ERROR")
        void 버전_누락() throws Exception {
            String body = VALID_BODY.replace(",\n    \"version\": 3", "");

            patchItem("HQ_STAFF", body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.errors[0].field").value("version"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: 단가가 0이면 400, VALIDATION_ERROR")
        void 단가_0원() throws Exception {
            String body = VALID_BODY.replace("\"unitPrice\": 9000", "\"unitPrice\": 0");

            patchItem("HQ_STAFF", body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("unitPrice"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: 이름이 공백이면 400, VALIDATION_ERROR")
        void 이름_공백() throws Exception {
            String body = VALID_BODY.replace("\"엔진오일 5W-30 1L (합성)\"", "\"   \"");

            patchItem("HQ_STAFF", body)
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.errors[0].field").value("name"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: 부품이 없으면 404, ITEM_NOT_FOUND")
        void 부품_없음() throws Exception {
            given(itemService.updateItem(eq(EMPLOYEE_NUMBER), eq(SKU), any(ItemUpdateRequest.class)))
                    .willThrow(new BusinessException(ItemErrorCode.ITEM_NOT_FOUND));

            patchItem("HQ_STAFF", VALID_BODY)
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("ITEM_NOT_FOUND"));
        }

        @Test
        @DisplayName("실패: 버전이 다르면 409, CONCURRENT_MODIFICATION")
        void 버전_충돌() throws Exception {
            given(itemService.updateItem(eq(EMPLOYEE_NUMBER), eq(SKU), any(ItemUpdateRequest.class)))
                    .willThrow(new BusinessException(CommonErrorCode.CONCURRENT_MODIFICATION));

            patchItem("HQ_STAFF", VALID_BODY)
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("CONCURRENT_MODIFICATION"));
        }

        @Test
        @DisplayName("실패: 바코드가 중복이면 409, DUPLICATE_BARCODE")
        void 바코드_중복() throws Exception {
            given(itemService.updateItem(eq(EMPLOYEE_NUMBER), eq(SKU), any(ItemUpdateRequest.class)))
                    .willThrow(new BusinessException(ItemErrorCode.DUPLICATE_BARCODE));

            patchItem("HQ_STAFF", VALID_BODY)
                    .andExpect(status().isConflict())
                    .andExpect(jsonPath("$.code").value("DUPLICATE_BARCODE"));
        }
    }

    @Nested
    @DisplayName("GET /items/lookup")
    class GetItemByCode {

        private static final String LOOKUP_URL = ITEMS_URL + "/lookup";
        private static final String BARCODE = "8801234567890";

        @Test
        @DisplayName("성공: code로 조회한 부품을 단건으로 응답한다. - 200")
        void 코드로_조회() throws Exception {
            given(itemService.getItemByCode(BARCODE)).willReturn(createItemResponse());

            mockMvc.perform(get(LOOKUP_URL).param("code", BARCODE))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.sku").value("ENG-OIL-5W30-1L"))
                    .andExpect(jsonPath("$.barcode").value(BARCODE))
                    .andExpect(jsonPath("$.active").value(true))
                    .andExpect(jsonPath("$.version").value(0));

            verify(itemService).getItemByCode(BARCODE);
        }

        @Test
        @DisplayName("성공: /lookup은 /{sku}가 아니라 코드 조회로 매칭된다.")
        void 경로_우선순위() throws Exception {
            given(itemService.getItemByCode(BARCODE)).willReturn(createItemResponse());

            mockMvc.perform(get(LOOKUP_URL).param("code", BARCODE))
                    .andExpect(status().isOk());

            verify(itemService, never()).getItem(any());
        }

        @Test
        @DisplayName("실패: code 파라미터가 없으면 - 400, VALIDATION_ERROR")
        void code_누락() throws Exception {
            mockMvc.perform(get(LOOKUP_URL))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.errors[0].field").value("code"));

            verifyNoInteractions(itemService);
        }

        @Test
        @DisplayName("실패: code가 빈 값이면 - 400, VALIDATION_ERROR")
        void code_빈값() throws Exception {
            given(itemService.getItemByCode(" "))
                    .willThrow(new BusinessException(CommonErrorCode.VALIDATION_ERROR,
                            List.of(new ErrorResponse.FieldViolation("code", "필수 입력값입니다."))));

            mockMvc.perform(get(LOOKUP_URL).param("code", " "))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.errors[0].field").value("code"));
        }

        @Test
        @DisplayName("실패: 일치하는 부품이 없으면 - 404, ITEM_NOT_FOUND")
        void 알_수_없는_코드() throws Exception {
            given(itemService.getItemByCode("UNKNOWN"))
                    .willThrow(new BusinessException(ItemErrorCode.ITEM_NOT_FOUND));

            mockMvc.perform(get(LOOKUP_URL).param("code", "UNKNOWN"))
                    .andExpect(status().isNotFound())
                    .andExpect(jsonPath("$.code").value("ITEM_NOT_FOUND"))
                    .andExpect(jsonPath("$.message").value("부품을 찾을 수 없습니다."))
                    .andExpect(jsonPath("$.traceId").exists());
        }
    }
}