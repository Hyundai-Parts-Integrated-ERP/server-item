package org.allright.serveritem.item.domain;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

import java.util.Arrays;
import java.util.Optional;

@Getter
@RequiredArgsConstructor
public enum ItemCategory {
    ENGINE_OIL("엔진/오일"),
    ENGINE_FILTER("엔진/필터"),
    IGNITION("점화"),
    BRAKE("제동"),
    SUSPENSION_STEERING("현가·조향"),
    DRIVETRAIN("동력전달"),
    ELECTRICAL("전장"),
    EXTERIOR_MISC("외장·기타");

    private final String label;

    @JsonValue      // 응답 JSON: "엔진/오일"
    public String getLabel() { return label; }

    @JsonCreator    // 요청 JSON: "엔진/오일" -> BRAKE 등
    public static ItemCategory from(String label) {
        return fromLabel(label).orElseThrow(() ->
                new IllegalArgumentException("알 수 없는 분류입니다: " + label));
    }

    public static Optional<ItemCategory> fromLabel(String label) {
        if (label == null) return Optional.empty();
        return Arrays.stream(values())
                .filter(category -> category.label.equals(label.trim()))
                .findFirst();
    }
}
