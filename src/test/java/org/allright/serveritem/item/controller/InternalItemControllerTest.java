package org.allright.serveritem.item.controller;

import org.allright.serveritem.item.domain.ItemCategory;
import org.allright.serveritem.global.auth.AuthHeaders;
import org.allright.serveritem.item.dto.response.ItemLookupResponse;
import org.allright.serveritem.item.service.InternalItemService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

import static org.hamcrest.Matchers.hasSize;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(InternalItemController.class)
class InternalItemControllerTest {

    private static final String LOOKUP_URL = "/internal/items/lookup";
    private static final String TOKEN = "test-internal-token";

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private InternalItemService internalItemService;

    // 올바른 내부 토큰이 붙은 lookup 요청
    private MockHttpServletRequestBuilder lookup() {
        return post(LOOKUP_URL).header(AuthHeaders.INTERNAL_TOKEN, TOKEN);
    }

    private ItemLookupResponse createLookupResponse(String sku, boolean active) {
        return ItemLookupResponse.builder()
                .sku(sku)
                .name("엔진오일 5W-30 1L")
                .unit("EA")
                .category(ItemCategory.ENGINE_OIL)
                .unitPrice(8500)
                .safetyStock(50)
                .active(active)
                .build();
    }

    private String skusJson(List<String> skus) {
        return skus.stream()
                .map(sku -> "\"" + sku + "\"")
                .collect(Collectors.joining(",", "{\"skus\":[", "]}"));
    }

    @Nested
    @DisplayName("내부 토큰 검증")
    class InternalToken {

        @Test
        @DisplayName("실패: X-Internal-Token 헤더가 없으면 401, UNAUTHENTICATED")
        void 토큰_누락() throws Exception {
            mockMvc.perform(post(LOOKUP_URL)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(skusJson(List.of("ENG-OIL-5W30-1L"))))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"))
                    .andExpect(jsonPath("$.message").value("인증이 필요합니다."))
                    .andExpect(jsonPath("$.traceId").isNotEmpty());

            verifyNoInteractions(internalItemService);
        }

        @Test
        @DisplayName("실패: X-Internal-Token 값이 틀리면 401, UNAUTHENTICATED")
        void 토큰_불일치() throws Exception {
            mockMvc.perform(post(LOOKUP_URL)
                            .header(AuthHeaders.INTERNAL_TOKEN, "wrong-token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(skusJson(List.of("ENG-OIL-5W30-1L"))))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

            verifyNoInteractions(internalItemService);
        }

        @Test
        @DisplayName("실패: X-Internal-Token 값이 빈 문자열이면 401, UNAUTHENTICATED")
        void 토큰_빈값() throws Exception {
            mockMvc.perform(post(LOOKUP_URL)
                            .header(AuthHeaders.INTERNAL_TOKEN, "")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(skusJson(List.of("ENG-OIL-5W30-1L"))))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

            verifyNoInteractions(internalItemService);
        }

        @Test
        @DisplayName("실패: 토큰이 틀리면 요청 바디가 잘못돼도 400이 아니라 401이 먼저 반환된다")
        void 토큰_검증이_바디_검증보다_먼저() throws Exception {
            mockMvc.perform(post(LOOKUP_URL)
                            .header(AuthHeaders.INTERNAL_TOKEN, "wrong-token")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"skus\":[]}"))
                    .andExpect(status().isUnauthorized())
                    .andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

            verifyNoInteractions(internalItemService);
        }
    }

    @Nested
    @DisplayName("POST /internal/items/lookup")
    class GetItemsBySkus {

        @Test
        @DisplayName("성공: 요청한 SKU 목록을 그대로 서비스에 전달하고 조회 결과를 반환한다")
        void 일괄_조회_성공() throws Exception {
            List<String> skus = List.of("ENG-OIL-5W30-1L", "ENG-OIL-0W20-4L");
            given(internalItemService.getItemsBySkus(skus)).willReturn(List.of(
                    createLookupResponse("ENG-OIL-5W30-1L", true),
                    createLookupResponse("ENG-OIL-0W20-4L", false)));

            mockMvc.perform(lookup()
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(skusJson(skus)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(2)))
                    .andExpect(jsonPath("$[0].sku").value("ENG-OIL-5W30-1L"))
                    .andExpect(jsonPath("$[0].name").value("엔진오일 5W-30 1L"))
                    .andExpect(jsonPath("$[0].unit").value("EA"))
                    .andExpect(jsonPath("$[0].category").value("엔진/오일"))
                    .andExpect(jsonPath("$[0].unitPrice").value(8500))
                    .andExpect(jsonPath("$[0].safetyStock").value(50))
                    .andExpect(jsonPath("$[0].active").value(true))
                    .andExpect(jsonPath("$[1].active").value(false));

            verify(internalItemService).getItemsBySkus(skus);
        }

        @Test
        @DisplayName("성공: 일치하는 SKU가 하나도 없으면 404가 아니라 200과 빈 배열을 반환한다")
        void 조회_결과_없음() throws Exception {
            given(internalItemService.getItemsBySkus(anyList())).willReturn(List.of());

            mockMvc.perform(lookup()
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(skusJson(List.of("NOT-EXIST"))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$", hasSize(0)));
        }

        @Test
        @DisplayName("성공: SKU가 정확히 500개면 허용된다")
        void 최대_개수_경계값() throws Exception {
            List<String> skus = IntStream.rangeClosed(1, 500).mapToObj(i -> "SKU-" + i).toList();
            given(internalItemService.getItemsBySkus(anyList())).willReturn(List.of());

            mockMvc.perform(lookup()
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(skusJson(skus)))
                    .andExpect(status().isOk());
        }

        @Test
        @DisplayName("실패: skus가 빈 배열이면 400, VALIDATION_ERROR")
        void 빈_배열() throws Exception {
            mockMvc.perform(lookup()
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"skus\":[]}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.errors[0].field").value("skus"));

            verifyNoInteractions(internalItemService);
        }

        @Test
        @DisplayName("실패: skus 필드가 없으면 400, VALIDATION_ERROR")
        void skus_누락() throws Exception {
            mockMvc.perform(lookup()
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.errors[0].field").value("skus"));

            verifyNoInteractions(internalItemService);
        }

        @Test
        @DisplayName("실패: 빈 문자열 SKU가 포함되면 400, VALIDATION_ERROR")
        void 빈_문자열_SKU() throws Exception {
            mockMvc.perform(lookup()
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"skus\":[\"ENG-OIL-5W30-1L\", \" \"]}"))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

            verifyNoInteractions(internalItemService);
        }

        @Test
        @DisplayName("실패: SKU가 500개를 넘으면 400, VALIDATION_ERROR")
        void 최대_개수_초과() throws Exception {
            List<String> skus = IntStream.rangeClosed(1, 501).mapToObj(i -> "SKU-" + i).toList();

            mockMvc.perform(lookup()
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(skusJson(skus)))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"))
                    .andExpect(jsonPath("$.errors[0].field").value("skus"));

            verifyNoInteractions(internalItemService);
        }

        @Test
        @DisplayName("실패: 요청 바디가 없으면 400")
        void 바디_누락() throws Exception {
            mockMvc.perform(lookup().contentType(MediaType.APPLICATION_JSON))
                    .andExpect(status().isBadRequest())
                    .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

            verifyNoInteractions(internalItemService);
        }

        @Test
        @DisplayName("실패: JSON 형식이 잘못되면 400")
        void 잘못된_JSON() throws Exception {
            mockMvc.perform(lookup()
                            .contentType(MediaType.APPLICATION_JSON)
                            .content("{\"skus\": [\"ENG-OIL-5W30-1L\""))
                    .andExpect(status().isBadRequest());

            verifyNoInteractions(internalItemService);
        }

        @Test
        @DisplayName("실패: JSON이 아니면 415, UNSUPPORTED_MEDIA_TYPE")
        void 지원하지_않는_컨텐트_타입() throws Exception {
            mockMvc.perform(lookup()
                            .contentType(MediaType.TEXT_PLAIN)
                            .content("ENG-OIL-5W30-1L"))
                    .andExpect(status().isUnsupportedMediaType())
                    .andExpect(jsonPath("$.code").value("UNSUPPORTED_MEDIA_TYPE"));
        }

        @Test
        @DisplayName("실패: GET으로 호출하면 405, METHOD_NOT_ALLOWED")
        void 허용되지_않은_메서드() throws Exception {
            mockMvc.perform(get(LOOKUP_URL).header(AuthHeaders.INTERNAL_TOKEN, TOKEN))
                    .andExpect(status().isMethodNotAllowed())
                    .andExpect(jsonPath("$.code").value("METHOD_NOT_ALLOWED"));
        }
    }



}