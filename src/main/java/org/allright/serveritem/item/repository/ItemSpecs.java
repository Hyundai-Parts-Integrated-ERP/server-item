package org.allright.serveritem.item.repository;

import org.allright.serveritem.item.domain.Item;
import org.allright.serveritem.item.dto.ItemSearchCriteria;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.stream.Stream;

public final class ItemSpecs {

    private ItemSpecs() {}

    // 조건마다 Specification을 만들고, 값이 없는 조건(null) 빼고 AND
    public static Specification<Item> search(ItemSearchCriteria criteria) {
        List<Specification<Item>> specs = Stream.of(
                keyword(criteria.keyword()),
                eq("category", criteria.category()),
                active(criteria.active())
                )
                .filter(Objects::nonNull)
                .toList();

        return Specification.allOf(specs);
    }

    // 검색어의 %, _는 문자 그대로 검색한다.
    private static Specification<Item> keyword(String keyword) {
        if (keyword == null || keyword.isBlank()) return null;

        String escaped = keyword.trim().toLowerCase(Locale.ROOT)
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");

        String like = "%" + escaped + "%";
        return (root, query, cb) -> cb.or(
                cb.like(cb.lower(root.get("sku")), like, '\\'),
                cb.like(cb.lower(root.get("name")), like, '\\'));
    }

    private static Specification<Item> active(Boolean active) {
        if (active == null) return null;
        return (root, query, cb) ->
                cb.equal(root.get("active"), active);
    }

    private static Specification<Item> eq(String field, Object value) {
        if (value == null || (value instanceof String s && s.isBlank())) return null;

        return (root, query, cb) ->
                cb.equal(root.get(field), value);
    }
}
