package org.allright.serveritem.item.controller.docs;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.enums.ParameterIn;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.allright.serveritem.global.dto.PageResponse;
import org.allright.serveritem.global.exception.ErrorResponse;
import org.allright.serveritem.item.domain.ItemCategory;
import org.allright.serveritem.item.dto.request.ItemActiveChangeRequest;
import org.allright.serveritem.item.dto.request.ItemCreateRequest;
import org.allright.serveritem.item.dto.request.ItemSearchRequest;
import org.allright.serveritem.item.dto.request.ItemUpdateRequest;
import org.allright.serveritem.item.dto.response.ItemResponse;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;

import java.util.List;


@Tag(name = "Item", description = "부품 마스터 조회 · 관리")
public interface ItemControllerDocs {

    String JSON = MediaType.APPLICATION_JSON_VALUE;

    @Operation(summary = "부품 목록 조회",
            description = """
                    부품 마스터 목록을 검색·필터 조건과 함께 페이지 단위로 조회함

                    **검색·필터** (모두 선택값이며, 함께 보내면 AND로 적용됨)
                    - `keyword`: SKU 또는 부품명 부분 일치, 대소문자 무시 (최대 50자)
                    - `category`: 분류 정확 일치. `GET /items/categories`의 값(예: `제동`)을 그대로 보냄
                      - 분류 목록에 없는 값이면 빈 목록을 반환함
                    - `active`: `true`면 활성 부품만, `false`면 비활성 부품만. 생략하면 전체

                    **페이지·정렬**
                    - `page`: 0부터 시작 (기본 0)
                    - `size`: 페이지당 개수 (기본 20, 최대 100이며 초과 시 100으로 제한됨)
                    - `sort`: `필드명,asc|desc` 형식이며 여러 번 지정 가능 (기본 `sku,asc`)
                      - 정렬 가능 필드: `sku`, `name`, `category`, `unit`, `unitPrice`, `safetyStock`, `active`, `createdAt`, `updatedAt`
                      - 정렬 값이 같으면 등록 순서로 고정되어 페이지 사이에 행이 겹치거나 빠지지 않음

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
                                    """))),

            @ApiResponse(
                    responseCode = "400",
                    description = """
                        - `VALIDATION_ERROR`: 입력값이 올바르지 않은 경우
                          - `keyword`가 50자를 넘는 경우
                          - `sort`에 정렬 가능 필드가 아닌 값을 보낸 경우
                        """,
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "VALIDATION_ERROR", value = """
                                {
                                    "code": "VALIDATION_ERROR",
                                    "message": "입력값을 확인해 주세요.",
                                    "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47",
                                    "errors": [
                                        { "field": "sort", "reason": "정렬할 수 없는 항목입니다: barcode" }
                                    ]
                                }
                                """)))
    })
    PageResponse<ItemResponse> getItems(
            @Valid @ParameterObject
            ItemSearchRequest searchRequest,

            @ParameterObject Pageable pageable
    );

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

    @Operation(summary = "부품 활성 상태 변경",
            description = """
                부품의 활성 여부를 변경함 (본사 직원 전용)
                - `HQ_MANAGER`, `HQ_STAFF`, `ADMIN`만 호출할 수 있음
                - 요청의 `active` 값으로 상태를 지정하며, 이미 같은 상태면 변경 없이 현재 정보를 반환함 (version 증가 없음)
                - `version`은 조회 시 받은 값을 그대로 보내야 하며, 그 사이 다른 사용자가 수정했다면 409를 반환함
                - 변경 성공 시 응답의 `version`은 1 증가한 값이므로, 다음 수정 요청에는 응답의 `version`을 사용해야 함
                - 비활성 부품은 신규 발주·출고 대상에서 제외됨
                - 액세스 토큰 검증은 Gateway에서 처리하며, 사번·역할은 Gateway가 헤더로 전달함
                """)
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "변경 성공 (또는 이미 요청한 상태)",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ItemResponse.class))),

            @ApiResponse(
                    responseCode = "400",
                    description = "- `VALIDATION_ERROR`: `active` 또는 `version`이 없거나, JSON 형식이 잘못된 경우",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "VALIDATION_ERROR", value = """
                                {
                                    "code": "VALIDATION_ERROR",
                                    "message": "입력값을 확인해 주세요.",
                                    "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47",
                                    "errors": [
                                        { "field": "active", "reason": "널이어서는 안됩니다" }
                                    ]
                                }
                                """))),

            @ApiResponse(
                    responseCode = "403",
                    description = "- `FORBIDDEN`: 본사 직원(`HQ_MANAGER`, `HQ_STAFF`) 또는 `ADMIN`이 아닌 경우",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "FORBIDDEN", value = """
                                {
                                    "code": "FORBIDDEN",
                                    "message": "접근 권한이 없습니다.",
                                    "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47"
                                }
                                """))),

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
                                """))),

            @ApiResponse(
                    responseCode = "409",
                    description = "- `CONCURRENT_MODIFICATION`: 요청한 `version`이 현재 버전과 다른 경우 (다른 사용자가 먼저 수정함)",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "CONCURRENT_MODIFICATION", value = """
                                {
                                    "code": "CONCURRENT_MODIFICATION",
                                    "message": "다른 사용자가 먼저 수정했습니다. 최신 정보를 다시 조회한 뒤 시도해 주세요.",
                                    "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47"
                                }
                                """)))
    })
    ItemResponse changeItemActive(
            @Parameter(in = ParameterIn.HEADER, description = "사번. Gateway가 액세스 토큰에서 꺼내 넣으며 프론트는 보내지 않음", example = "HQ001")
            String employeeNumber,
            @Parameter(in = ParameterIn.HEADER, description = "역할. Gateway가 액세스 토큰에서 꺼내 넣으며 프론트는 보내지 않음", example = "HQ_STAFF")
            String role,
            @Parameter(in = ParameterIn.PATH, description = "부품 SKU", example = "ENG-OIL-5W30-1L")
            String sku,
            ItemActiveChangeRequest req);

    @Operation(summary = "부품 등록",
            description = """
                새 부품을 부품 마스터에 등록함 (본사 직원 전용)
                - `HQ_MANAGER`, `HQ_STAFF`, `ADMIN`만 호출할 수 있음
                - SKU는 시스템 내 유일하며, 등록 후에는 변경할 수 없음 (잘못 등록한 경우 비활성화 후 재등록)
                - SKU는 대문자·숫자·하이픈 조합만 허용 (예: `ENG-OIL-5W30-1L`)
                - 규격이 다르면 다른 SKU로 등록해야 함 (예: 1L와 4L는 별도 SKU)
                - `category`는 `GET /items/categories`의 값 중 하나여야 함 (예: `엔진/오일`)
                - 바코드는 선택이며, 입력한 경우 시스템 내 유일해야 함 (빈 문자열·공백은 미입력으로 처리)
                - 등록된 부품은 활성(`active=true`) 상태로 생성됨
                - 액세스 토큰 검증은 Gateway에서 처리하며, 사번·역할은 Gateway가 헤더로 전달함
                """)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    mediaType = JSON,
                    schema = @Schema(implementation = ItemCreateRequest.class),
                    examples = @ExampleObject(name = "부품 등록", value = """
                            {
                                "sku": "ENG-OIL-5W30-1L",
                                "name": "엔진오일 5W-30 1L",
                                "category": "엔진/오일",
                                "unit": "EA",
                                "unitPrice": 8500,
                                "safetyStock": 50,
                                "barcode": "8801234567890",
                                "description": "합성 엔진오일"
                            }
                            """)))
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "등록 성공",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ItemResponse.class),
                            examples = @ExampleObject(name = "등록된 부품", value = """
                                {
                                    "sku": "ENG-OIL-5W30-1L",
                                    "name": "엔진오일 5W-30 1L",
                                    "category": "엔진/오일",
                                    "unit": "EA",
                                    "unitPrice": 8500,
                                    "safetyStock": 50,
                                    "description": "합성 엔진오일",
                                    "barcode": "8801234567890",
                                    "active": true,
                                    "createdAt": "2026-12-07T14:00:00+09:00",
                                    "updatedAt": "2026-12-07T14:00:00+09:00",
                                    "version": 0
                                }
                                """))),

            @ApiResponse(
                    responseCode = "400",
                    description = """
                        - `VALIDATION_ERROR`: 입력값이 올바르지 않은 경우
                          - `sku`, `name`, `unit` 누락·공백, 길이 초과
                          - `category` 누락, 또는 분류 목록에 없는 값 (이 경우 JSON 형식 오류와 같이 `errors` 없이 응답함)
                          - `sku` 형식 오류 (대문자·숫자·하이픈 외 문자 포함)
                          - `unitPrice` 누락 또는 1 미만, `safetyStock` 누락 또는 음수
                          - JSON 형식 오류
                        """,
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "VALIDATION_ERROR", value = """
                                {
                                    "code": "VALIDATION_ERROR",
                                    "message": "입력값을 확인해 주세요.",
                                    "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47",
                                    "errors": [
                                        { "field": "sku", "reason": "SKU는 대문자·숫자·하이픈 조합이어야 합니다." }
                                    ]
                                }
                                """))),

            @ApiResponse(
                    responseCode = "403",
                    description = "- `FORBIDDEN`: 본사 직원(`HQ_MANAGER`, `HQ_STAFF`) 또는 `ADMIN`이 아닌 경우",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "FORBIDDEN", value = """
                                {
                                    "code": "FORBIDDEN",
                                    "message": "접근 권한이 없습니다.",
                                    "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47"
                                }
                                """))),

            @ApiResponse(
                    responseCode = "409",
                    description = """
                        - `DUPLICATE_SKU`: 이미 등록된 SKU인 경우 (동시 등록으로 충돌한 경우 포함)
                        - `DUPLICATE_BARCODE`: 이미 등록된 바코드인 경우
                        """,
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = {
                                    @ExampleObject(name = "DUPLICATE_SKU", value = """
                                        {
                                            "code": "DUPLICATE_SKU",
                                            "message": "이미 사용중인 SKU입니다.",
                                            "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47"
                                        }
                                        """),
                                    @ExampleObject(name = "DUPLICATE_BARCODE", value = """
                                        {
                                            "code": "DUPLICATE_BARCODE",
                                            "message": "이미 사용중인 바코드입니다.",
                                            "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47"
                                        }
                                        """)
                            }))
    })
    ItemResponse createItem(
            @Parameter(in = ParameterIn.HEADER, description = "사번. Gateway가 액세스 토큰에서 꺼내 넣으며 프론트는 보내지 않음", example = "HQ001")
            String employeeNumber,
            @Parameter(in = ParameterIn.HEADER, description = "역할. Gateway가 액세스 토큰에서 꺼내 넣으며 프론트는 보내지 않음", example = "HQ_STAFF")
            String role,
            ItemCreateRequest req
    );

    @Operation(summary = "부품 정보 수정",
            description = """
                부품의 이름·분류·단가·안전재고·설명·바코드를 수정함 (본사 직원 전용)
                - `HQ_MANAGER`, `HQ_STAFF`, `ADMIN`만 호출할 수 있음
                - 요청한 값으로 전체를 교체함 (설명·바코드를 비우거나 공백으로 보내면 삭제됨)
                - SKU·단위·등록일시는 수정할 수 없음 (단위가 다르면 새 SKU로 등록)
                - `category`는 `GET /items/categories`의 값 중 하나여야 함 (예: `엔진/오일`)
                - 활성 여부는 `PATCH /items/{sku}/active`로 변경함
                - 바코드는 다른 부품과 중복될 수 없음 (자기 자신의 기존 바코드는 그대로 유지 가능)
                - `version`은 조회 시 받은 값을 그대로 보내야 하며, 그 사이 다른 사용자가 수정했다면 409를 반환함
                - 수정 성공 시 응답의 `version`은 1 증가한 값이므로, 다음 수정 요청에는 응답의 `version`을 사용해야 함
                - 단가를 변경해도 이미 작성된 구매·발주 문서의 단가에는 영향이 없음
                - 액세스 토큰 검증은 Gateway에서 처리하며, 사번·역할은 Gateway가 헤더로 전달함
                """)
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            required = true,
            content = @Content(
                    mediaType = JSON,
                    schema = @Schema(implementation = ItemUpdateRequest.class),
                    examples = @ExampleObject(name = "부품 정보 수정", value = """
                            {
                                "name": "엔진오일 5W-30 1L (합성)",
                                "category": "엔진/오일",
                                "unitPrice": 9000,
                                "safetyStock": 60,
                                "description": "합성 엔진오일",
                                "barcode": "8801234567890",
                                "version": 3
                            }
                            """)))
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "수정 성공",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ItemResponse.class),
                            examples = @ExampleObject(name = "수정된 부품", value = """
                                {
                                    "sku": "ENG-OIL-5W30-1L",
                                    "name": "엔진오일 5W-30 1L (합성)",
                                    "category": "엔진/오일",
                                    "unit": "EA",
                                    "unitPrice": 9000,
                                    "safetyStock": 60,
                                    "description": "합성 엔진오일",
                                    "barcode": "8801234567890",
                                    "active": true,
                                    "createdAt": "2026-11-01T10:00:00+09:00",
                                    "updatedAt": "2026-12-07T17:40:00+09:00",
                                    "version": 4
                                }
                                """))),

            @ApiResponse(
                    responseCode = "400",
                    description = """
                        - `VALIDATION_ERROR`: 입력값이 올바르지 않은 경우
                          - `name` 누락·공백, 길이 초과
                          - `category` 누락, 또는 분류 목록에 없는 값 (이 경우 JSON 형식 오류와 같이 `errors` 없이 응답함)
                          - `unitPrice` 누락 또는 1 미만, `safetyStock` 누락 또는 음수
                          - `version` 누락
                          - JSON 형식 오류
                        """,
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "VALIDATION_ERROR", value = """
                                {
                                    "code": "VALIDATION_ERROR",
                                    "message": "입력값을 확인해 주세요.",
                                    "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47",
                                    "errors": [
                                        { "field": "unitPrice", "reason": "0보다 커야 합니다" }
                                    ]
                                }
                                """))),

            @ApiResponse(
                    responseCode = "403",
                    description = "- `FORBIDDEN`: 본사 직원(`HQ_MANAGER`, `HQ_STAFF`) 또는 `ADMIN`이 아닌 경우",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "FORBIDDEN", value = """
                                {
                                    "code": "FORBIDDEN",
                                    "message": "접근 권한이 없습니다.",
                                    "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47"
                                }
                                """))),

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
                                """))),

            @ApiResponse(
                    responseCode = "409",
                    description = """
                        - `CONCURRENT_MODIFICATION`: 요청한 `version`이 현재 버전과 다른 경우 (다른 사용자가 먼저 수정함)
                            - 같은 `version`으로 재시도하면 계속 실패하므로, 부품을 다시 조회해 최신 `version`으로 요청해야 함
                        - `DUPLICATE_BARCODE`: 다른 부품이 이미 사용 중인 바코드인 경우 (동시 수정으로 충돌한 경우 포함)
                        """,
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = {
                                    @ExampleObject(name = "CONCURRENT_MODIFICATION", value = """
                                        {
                                            "code": "CONCURRENT_MODIFICATION",
                                            "message": "다른 사용자가 먼저 수정했습니다. 최신 정보를 다시 조회한 뒤 시도해 주세요.",
                                            "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47"
                                        }
                                        """),
                                    @ExampleObject(name = "DUPLICATE_BARCODE", value = """
                                        {
                                            "code": "DUPLICATE_BARCODE",
                                            "message": "이미 사용중인 바코드입니다.",
                                            "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47"
                                        }
                                        """)
                            }))
    })
    ItemResponse updateItem(
            @Parameter(in = ParameterIn.HEADER, description = "사번. Gateway가 액세스 토큰에서 꺼내 넣으며 프론트는 보내지 않음", example = "HQ001")
            String employeeNumber,
            @Parameter(in = ParameterIn.HEADER, description = "역할. Gateway가 액세스 토큰에서 꺼내 넣으며 프론트는 보내지 않음", example = "HQ_STAFF")
            String role,
            @Parameter(in = ParameterIn.PATH, description = "부품 SKU", example = "ENG-OIL-5W30-1L")
            String sku,
            ItemUpdateRequest req);

    @Operation(summary = "코드로 부품 단건 조회 (바코드 스캔·코드 입력)",
            description = """
            스캔하거나 입력한 값 하나로 부품 하나를 조회함
            - 조회 순서: **바코드 정확 일치 → SKU 정확 일치** (스캔이 주 용도이므로 바코드 우선)
            - 부분 일치 검색이 아님. 결과는 항상 0건 또는 1건
            - 앞뒤 공백은 제거한 뒤 조회함
            - 비활성(`active=false`) 부품도 조회됨. 출고·발주 가능 여부는 호출하는 쪽에서 판단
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
                    responseCode = "400",
                    description = "- `VALIDATION_ERROR`: `code`가 없거나 빈 값인 경우",
                    content = @Content(
                            mediaType = JSON,
                            schema = @Schema(implementation = ErrorResponse.class),
                            examples = @ExampleObject(name = "VALIDATION_ERROR", value = """
                            {
                                "code": "VALIDATION_ERROR",
                                "message": "입력값을 확인해 주세요.",
                                "traceId": "3f2c8a1e-7b4d-4e9a-9c21-5d6f0b8e1a47",
                                "errors": [
                                    { "field": "code", "reason": "필수 입력값입니다." }
                                ]
                            }
                            """))),

            @ApiResponse(
                    responseCode = "404",
                    description = "- `ITEM_NOT_FOUND`: 바코드와 SKU 모두 일치하는 부품이 없는 경우",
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
    ItemResponse getItemByCode(
            @Parameter(in = ParameterIn.QUERY, required = true,
                    description = "스캔·입력 값 (바코드 또는 SKU)", example = "8801234567890")
            String code);

    @Operation(summary = "부품 분류 목록 조회",
            description = """
                부품 등록·수정과 목록 필터에서 사용할 수 있는 분류를 조회함
                - 고객사 분류 체계 8종이며, 정해진 순서로 반환함
                - 반환된 값을 부품 등록·수정의 `category`, 목록 조회의 `category` 파라미터에 그대로 사용함
                - 액세스 토큰 검증은 Gateway에서 처리함
                """)
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "조회 성공",
                    content = @Content(
                            mediaType = JSON,
                            examples = @ExampleObject(name = "분류 목록", value = """
                                ["엔진/오일", "엔진/필터", "점화", "제동", "현가·조향", "동력전달", "전장", "외장·기타"]
                                """)))
    })
    List<ItemCategory> getCategories();
}
