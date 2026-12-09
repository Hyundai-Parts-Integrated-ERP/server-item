package org.allright.serveritem.item.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.allright.serveritem.global.dto.PageResponse;
import org.allright.serveritem.global.exception.BusinessException;
import org.allright.serveritem.global.exception.CommonErrorCode;
import org.allright.serveritem.global.exception.ErrorResponse;
import org.allright.serveritem.item.domain.Item;
import org.allright.serveritem.item.dto.ItemActiveChangeRequest;
import org.allright.serveritem.item.dto.ItemCreateRequest;
import org.allright.serveritem.item.dto.ItemResponse;
import org.allright.serveritem.item.dto.ItemUpdateRequest;
import org.allright.serveritem.item.exception.ItemErrorCode;
import org.allright.serveritem.item.repository.ItemRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class ItemService {

    private final ItemRepository itemRepository;
    private final Clock clock;

    // page=1&size=10 이 들어오면 Spring이 이 값들을 Pageable 객체로 바꿔준다.
    // 이때 findAll(pageable)을 호출하면 쿼리가 두 번 실행된다.
    //      1. 해당 page에 해당하는 데이터를 가져오고, (SELECT * FROM items ORDER BY sku LIMIT 10 OFFSET 10)
    //      2. 전체 페이지 계산 용으로 전체 개수를 가져온다.   (SELECT COUNT(*) FROM items)

    @Transactional(readOnly = true)
    public PageResponse<ItemResponse> getItems(Pageable pageable) {
        Page<ItemResponse> page = itemRepository.findAll(pageable)
                .map(ItemResponse::from);

        return PageResponse.from(page);
    }

    @Transactional(readOnly = true)
    public ItemResponse getItem(String sku) {
        Item item = itemRepository.findBySku(sku)
                .orElseThrow(() -> new BusinessException(ItemErrorCode.ITEM_NOT_FOUND));

        return ItemResponse.from(item);
    }

    @Transactional
    public ItemResponse changeItemActive(String employeeNumber, String sku,
                                         ItemActiveChangeRequest req) {
        Item item = itemRepository.findBySku(sku)
                .orElseThrow(() -> new BusinessException(ItemErrorCode.ITEM_NOT_FOUND));

        // 이미 있는 상태면 변경하지 않음 (version 증가 없음)
        if (item.isActive() == req.active()) {
            log.debug("부품 활성 상태 변경 생략 (이미 동일) sku={} active={}", sku, req.active());
            return ItemResponse.from(item);
        }

        // 버전 충돌 확인 (Long 이므로 Object 비교 사용)
        if (!Objects.equals(item.getVersion(), req.version())) {
            log.info("부품 활성 상태 변경 버전 충돌 sku={} requestVersion={} currentVersion={}",
                    sku, req.version(), item.getVersion());
            throw new BusinessException(CommonErrorCode.CONCURRENT_MODIFICATION);
        }

        item.changeActive(req.active(), OffsetDateTime.now(clock));
        itemRepository.flush();     // version 증가

        log.info("부품 활성 상태 변경 employeeNumber={} sku={} active={} version={}",
                employeeNumber, sku, req.active(), item.getVersion());

        return ItemResponse.from(item);
    }

    // @Transactional을 의도적으로 붙이지 않는다.
    // 붙인다면 해당 메서드는 메서드 안의 모든 DB 작업이 하나의 트랜잭션으로 묶인다.
    // 이때 saveAndFlush()에서 unique 제약 위반이 일어난다면 PostgreSQL은 그 트랜잭션을 막아버려서
    // catch 안에서 existsBySku(), existsByBarcode()로 원인을 다시 조회할 수 없다. (500 발생)
    // 그러나 @Transactional이 없으면 레포지토리 메서드마다 트랜잭션이 따로 열리므로
    // 저장이 실패해도 catch 재조회는 새 트랜잭션에서 정상 실행된다.
    // 실패한 뒤, 다시 시도하거나 다시 확인을 해야 하는 경우 일부러 트랜잭션을 나누는 건 흔한 패턴 중 하나이다. (get-or-create)
    public ItemResponse createItem(String employeeNumber, ItemCreateRequest req) {
        if (itemRepository.existsBySku(req.sku())) {
            throw new BusinessException(ItemErrorCode.DUPLICATE_SKU);
        }

        String barcode = req.barcode() == null || req.barcode().isBlank()
                ? null
                : req.barcode().trim();
        if (barcode != null && itemRepository.existsByBarcode(barcode)) {
            throw new BusinessException(ItemErrorCode.DUPLICATE_BARCODE);
        }

        Item item = Item.builder()
                .sku(req.sku())
                .name(req.name().trim())
                .category(req.category().trim())
                .unit(req.unit().trim())
                .unitPrice(req.unitPrice())
                .safetyStock(req.safetyStock())
                .barcode(barcode)
                .description(trimToNull(req.description()))
                .active(true)
                .at(OffsetDateTime.now(clock))
                .build();

        // 동시 등록 시 500이 나오는 것을 방지. (DataIntegrityViolationException: unique 제약에 걸림)
        // save() 로도 충분하지만, 그 의도를 드러내기 위해 saveAndFlush() 사용
        try {
            itemRepository.saveAndFlush(item);
        } catch(DataIntegrityViolationException e) {
            log.info("부품 등록 unique 제약 위반 employeeNumber={} sku={} barcode={}",
                    employeeNumber, req.sku(), barcode);

            String message = e.getMostSpecificCause().getMessage();
            if (message != null && message.contains("(barcode)")) {
                throw new BusinessException(ItemErrorCode.DUPLICATE_BARCODE);
            }
            throw new BusinessException(ItemErrorCode.DUPLICATE_SKU);
        }

        log.info("부품 등록 성공 employeeNumber={} sku={}", employeeNumber, req.sku());
        return ItemResponse.from(item);
    }

    @Transactional
    public ItemResponse updateItem(String employeeNumber, String sku, ItemUpdateRequest req) {
        Item item = itemRepository.findBySku(sku)
                .orElseThrow(() -> new BusinessException(ItemErrorCode.ITEM_NOT_FOUND));

        // 버전 충돌 확인 (Long 이므로 Object 비교 사용)
        if (!Objects.equals(item.getVersion(), req.version())) {
            log.info("부품 수정 버전 충돌 sku={} requestVersion={} currentVersion={}",
                    sku, req.version(), item.getVersion());
            throw new BusinessException(CommonErrorCode.CONCURRENT_MODIFICATION);
        }

        // 요청으로 온 바코드를 다른 부품이 사용하고 있는지 확인
        String barcode = trimToNull(req.barcode());
        if (barcode != null && itemRepository.existsByBarcodeAndSkuNot(barcode, sku)) {
            throw new BusinessException(ItemErrorCode.DUPLICATE_BARCODE);
        }

        item.update(req.name().trim(), req.category().trim(), req.unitPrice(), req.safetyStock(),
                trimToNull(req.description()), barcode, OffsetDateTime.now(clock));

        try {
            itemRepository.saveAndFlush(item);
        } catch (ObjectOptimisticLockingFailureException e) {
            // version 검사를 동시에 통과한 뒤, 늦게 저장한 쪽이 @Version에 막힌 경우
            log.info("부품 수정 충돌 employeeNumber={} sku={} requestVersion={}",
                    employeeNumber, sku, req.version());
            throw new BusinessException(CommonErrorCode.CONCURRENT_MODIFICATION);
        } catch (DataIntegrityViolationException e) {
            log.info("부품 수정 바코드 unique 제약 위반 employeeNumber={} sku={} barcode={} version={}",
                    employeeNumber, sku, barcode, item.getVersion());
            throw new BusinessException(ItemErrorCode.DUPLICATE_BARCODE);
        }

        log.info("부품 수정 완료 employeeNumber={} sku={} version={}", employeeNumber, sku, item.getVersion());
        return ItemResponse.from(item);
    }

    @Transactional(readOnly = true)
    public ItemResponse getItemByCode(String code) {
        String normalized = code == null ? "" : code.trim();

        if (normalized.isEmpty()) {
            throw new BusinessException(CommonErrorCode.VALIDATION_ERROR,
                    List.of(new ErrorResponse.FieldViolation("code", "필수 입력값입니다.")));
        }

        Item item = itemRepository.findByBarcode(normalized)
                .or(() -> itemRepository.findBySku(normalized))
                .orElseThrow(() -> new BusinessException(ItemErrorCode.ITEM_NOT_FOUND));

        return ItemResponse.from(item);
    }

    private static String trimToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
