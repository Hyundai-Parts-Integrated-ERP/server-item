package org.allright.serveritem.item.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.annotation.LastModifiedBy;

import java.time.LocalDateTime;

@Entity
@Table(name = "items", indexes = {
        @Index(name = "idx_items_category", columnList = "category"),
        @Index(name = "idx_items_active", columnList = "active")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false, updatable = false, length = 50)
    private String sku;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, length = 50)
    private String category;

    @Column(nullable = false, length = 10)
    private String unit;

    @Column(nullable = false)
    private int unitPrice;

    @Column(nullable = false)
    private int safeStock;

    @Column(nullable = false)
    private boolean active = true;

    private String description;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    void create() {
        if (createdAt == null) createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    void update() {
        updatedAt = LocalDateTime.now();
    }

    @Builder
    private Item(
            String sku, String name, String category, String unit, int unitPrice,
            int safeStock, boolean active
    ) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.safeStock = safeStock;
        this.active = active;
    }
}
