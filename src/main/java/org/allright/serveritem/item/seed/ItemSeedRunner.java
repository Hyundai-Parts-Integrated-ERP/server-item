package org.allright.serveritem.item.seed;

import com.opencsv.CSVReader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.allright.serveritem.global.exception.BusinessException;
import org.allright.serveritem.item.domain.Item;
import org.allright.serveritem.item.repository.ItemRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.io.Resource;
import org.springframework.core.io.ResourceLoader;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.io.InputStreamReader;
import java.io.Reader;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import static java.nio.charset.StandardCharsets.UTF_8;

@Slf4j
@Component
@RequiredArgsConstructor
public class ItemSeedRunner implements CommandLineRunner {

    private final ItemRepository itemRepository;
    private final ResourceLoader resourceLoader;

    @Override
    @Transactional
    public void run(String... args) throws Exception {
        if (itemRepository.count() > 0) return;

        Resource csv = resourceLoader.getResource("classpath:seed/master/items.csv");
        try (Reader reader = new InputStreamReader(csv.getInputStream(), UTF_8);
             CSVReader csvReader = new CSVReader(reader)) {

            List<String[]> rows = csvReader.readAll();
            for (int i = 1; i < rows.size(); i++) {     // i = 1 부터 시작 -> 헤더 행을 건너 뛴다.
                String[] row = rows.get(i);

                String sku = row[0];
                String name = row[1];
                String category = row[2];
                String unit = row[3];
                int safeStock = Integer.parseInt(row[4]);
                int unitPrice = Integer.parseInt(row[5]);
                boolean active = Boolean.parseBoolean(row[6]);

                itemRepository.save(Item.builder()
                        .sku(sku)
                        .name(name)
                        .category(category)
                        .unit(unit)
                        .unitPrice(unitPrice)
                        .safeStock(safeStock)
                        .active(active)
                        .build()
                );

                log.info("마스터 사용자 시드 등록 sku={} name={}", sku, name);
            }
        }
    }
}
