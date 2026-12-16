package org.allright.serveritem.item.domain;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.OffsetDateTime;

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
    private ItemCategory category;

    @Column(nullable = false, length = 10)
    private String unit;

    @Column(nullable = false)
    private int unitPrice;

    @Column(nullable = false)
    private int safetyStock;

    @Column(nullable = false)
    private boolean active = true;

    private String description;

    @Column(unique = true, length = 50)
    private String barcode;

    @Version
    private long version;

    @Column(nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(nullable = false)
    private OffsetDateTime updatedAt;

    @Builder
    private Item(
            String sku, String name, ItemCategory category, String unit, int unitPrice,
            int safetyStock, boolean active, String description, String barcode,
            OffsetDateTime at
    ) {
        this.sku = sku;
        this.name = name;
        this.category = category;
        this.unit = unit;
        this.unitPrice = unitPrice;
        this.safetyStock = safetyStock;
        this.active = active;
        this.description = description;
        this.barcode = barcode;
        this.createdAt = at;
        this.updatedAt = at;
    }

    public void changeActive(boolean active, OffsetDateTime at) {
        this.active = active;
        this.updatedAt = at;
    }

    public void update(String name, ItemCategory category, int unitPrice, int safetyStock,
                       String description, String barcode, OffsetDateTime at) {
        this.name = name;
        this.category = category;
        this.unitPrice = unitPrice;
        this.safetyStock = safetyStock;
        this.description = description;
        this.barcode = barcode;
        this.updatedAt = at;
    }
}
