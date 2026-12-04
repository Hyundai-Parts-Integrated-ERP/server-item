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
            HttpStatus.NOT_FOUND, "ITEM_NOT_FOUND", "부품을 찾을 수 없습니다.")

    ;

    private final HttpStatus status;
    private final String code;
    private final String message;
}
