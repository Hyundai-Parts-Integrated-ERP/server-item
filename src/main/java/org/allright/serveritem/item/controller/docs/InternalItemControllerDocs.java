package org.allright.serveritem.item.controller.docs;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.allright.serveritem.global.exception.ErrorResponse;
import org.allright.serveritem.item.dto.request.ItemLookupRequest;
import org.allright.serveritem.item.dto.response.ItemLookupResponse;

import java.util.List;

@Tag(name = "Item (Internal)", description = "서비스 간 내부 호출 전용")
public interface InternalItemControllerDocs {
    @Operation(summary = "SKU 목록으로 부품 일괄 조회",
            description = """
                      서비스 간 내부 호출 전용 API (Gateway를 통해 외부에서 접근 불가)
                    - 존재하지 않는 SKU는 에러 없이 응답에서 제외됨 → 누락 판단은 호출 측에서 처리
                    - 중복 SKU는 한 번만 반환됨
                    - 응답 순서는 요청 순서와 무관함
                    - 비활성(`active=false`) 부품도 포함되므로 호출 측에서 `active`로 판단
                    - `skus`는 1~500개, 빈 문자열 불가
                    """)
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "조회 성공 (없는 SKU는 제외)", useReturnTypeSchema = true),
            @ApiResponse(responseCode = "400",
                    description = "- `VALIDATION_ERROR`: `skus`가 비었거나 500개 초과, 빈 문자열 포함",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401",
                    description = "- `UNAUTHENTICATED`: `X-Internal-Token` 헤더가 없거나 값이 일치하지 않는 경우",
                    content = @Content(mediaType = "application/json",
                            schema = @Schema(implementation = ErrorResponse.class)))
    })
    List<ItemLookupResponse> getItemsBySkus(ItemLookupRequest req);
}
