package org.allright.serveritem.item.repository;

import org.allright.serveritem.item.domain.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface ItemRepository extends JpaRepository<Item, Long>,
        JpaSpecificationExecutor<Item> {
    Optional<Item> findBySku(String sku);
    Optional<Item> findByBarcode(String barcode);

    // Lookup 작업은 요청 온 SKU 개수만큼 쿼리가 N번 실행되므로 매번 SELECT로 찾게 되면 성능이 떨어진다.
    // sku는 unique 제약이므로 인덱스가 존재한다. IN 쿼리르 사용하여 한 번만 조회하도록 한다.
    List<Item> findAllBySkuIn(Collection<String> skus);

    boolean existsBySku(String sku);
    boolean existsByBarcode(String barcode);

    // SELECT id FROM items WHERE barcode = ? AND sku != ?
    boolean existsByBarcodeAndSkuNot(String barcode, String sku);
}
