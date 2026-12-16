package org.allright.serveritem.item.domain;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// DB: ENUM <-> "엔진/오일"
// autoApply = true 로 해놓으면 엔티티에서 ItemCategory 타입 필드를 만났을 때 이 변환기를 자동으로 사용한다.
@Converter(autoApply = true)
public class ItemCategoryConverter implements AttributeConverter<ItemCategory, String> {

    @Override
    public String convertToDatabaseColumn(ItemCategory category) {
        return category == null ? null : category.getLabel();       // BRAKE -> "제동"
    }

    @Override
    public ItemCategory convertToEntityAttribute(String label) {
        return label == null ? null : ItemCategory.from(label);     // "제동" -> BRAKE
    }
}
