package org.allright.serveritem.item.controller.docs;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.allright.serveritem.global.dto.PageResponse;
import org.allright.serveritem.global.exception.ErrorResponse;
import org.allright.serveritem.item.dto.ItemResponse;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;


@Tag(name = "Item", description = "부품 마스터 조회 · 관리")
public interface ItemControllerDocs {

    String JSON = MediaType.APPLICATION_JSON_VALUE;

    @Operation(summary = "부품 목록 조회",
            description = """
                    부품 마스터 목록을 페이지 단위로 조회함
                    - `page`: 0부터 시작 (기본 0)
                    - `size`: 페이지당 개수 (기본 20, 최대 100이며 초과 시 100으로 제한됨)
                    - `sort`: `필드명,asc|desc` 형식이며 여러 번 지정 가능 (기본 `sku,asc`)
                      - 정렬 가능 필드: `sku`, `name`, `category`, `unitPrice`, `safetyStock`, `active`, `createdAt`, `updatedAt`
                    - 비활성(`active=false`) 부품도 함께 조회됨
                    - 액세스 토큰 검증은 Gateway에서 처리함
                    """)
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    useReturnTypeSchema = true,
                    content = @Content(
                            mediaType = JSON,
                            examples = @ExampleObject(name = "부품 목록", value = """
                                    {
                                        "content": [
                                            {
                                                "sku": "ENG-OIL-5W30-1L",
                                                "name": "엔진오일 5W-30 1L",
                                                "category": "엔진/오일",
                                                "unit": "EA",
                                                "unitPrice": 8500,
                                                "safetyStock": 50,
                                                "description": null,
                                                "barcode": "8801234567890",
                                                "active": true,
                                                "createdAt": "2026-11-01T10:00:00+09:00",
                                                "updatedAt": "2026-11-01T10:00:00+09:00",
                                                "version": 0
                                            }
                                        ],
                                        "page": 0,
                                        "size": 20,
                                        "totalElements": 1,
                                        "totalPages": 1
                                    }
                                    """)))
    })
    PageResponse<ItemResponse> getItems(@ParameterObject Pageable pageable);

    @Operation(summary = "부품 상세 조회",
            description = """
                SKU로 부품 하나를 조회함
                - 비활성(`active=false`) 부품도 조회됨
                - 액세스 토큰 검증은 Gateway에서 처리함
                """)
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ItemResponse.class))),

            @ApiResponse(
                    responseCode = "404",
                    description = "- `ITEM_NOT_FOUND`: 해당 SKU의 부품이 없는 경우",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "ITEM_NOT_FOUND", value = """
                                {
                                    "code": "ITEM_NOT_FOUND",
                                    "message": "부품을 찾을 수 없습니다.",
                                    "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47"
                                }
                                """)))
    })
    ItemResponse getItem(String sku);
}
