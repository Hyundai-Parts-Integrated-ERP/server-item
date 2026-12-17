-- 모바일 바코드 스캔 테스트용 바코드 3건
-- 이미 바코드가 있는 부품이나, 같은 바코드를 쓰는 부품은 건너뛴다.
UPDATE items i
SET barcode    = v.barcode,
    version    = i.version + 1,
    updated_at = now()
    FROM (VALUES
    ('ENG-OIL-5W30-1L',  '2000000000015'),
    ('BRK-PAD-RR-001',   '2000000000022'),
    ('ENG-OIL-15W40-4L', '2000000000039')
) AS v(sku, barcode)
WHERE i.sku = v.sku
  AND i.barcode IS NULL
  AND NOT EXISTS (SELECT 1 FROM items o WHERE o.barcode = v.barcode);