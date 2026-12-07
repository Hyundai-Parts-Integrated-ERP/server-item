package org.allright.serveritem.item.exception;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.allright.serveritem.global.exception.ErrorCode;
import org.springframework.http.HttpStatus;

@Getter
@RequiredArgsConstructor
public enum ItemErrorCode implements ErrorCode {

    // 조회
    ITEM_NOT_FOUND(
            HttpStatus.NOT_FOUND, "ITEM_NOT_FOUND", "부품을 찾을 수 없습니다."),

    // 등록
    DUPLICATE_SKU(
            HttpStatus.CONFLICT, "DUPLICATE_SKU", "이미 사용중인 SKU입니다."),
    DUPLICATE_BARCODE(
            HttpStatus.CONFLICT, "DUPLICATE_BARCODE", "이미 사용중인 바코드입니다.")

    ;

    private final HttpStatus status;
    private final String code;
    private final String message;
}
