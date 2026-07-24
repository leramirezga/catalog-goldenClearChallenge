package com.example.catalog;

import com.example.catalog.service.ItemService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test: boots the Spring context with the H2 database and the
 * {@code data.sql} data to verify the averaging logic.
 * <p>
 * Data: Teclado=4.0, Mouse=1.5, Monitor=5.0, Cable USB=0.0 (no reviews).
 */
@SpringBootTest
class ItemServiceTest {

    @Autowired
    private ItemService itemService;

    @Test
    void returnsItemsWithAverageLowerThan3() {
        List<String> titles = itemService.getTitles(3.0);

        // Mouse (1.5) and Cable USB (0.0) match; Teclado (4.0) and Monitor (5.0) do not.
        assertThat(titles).containsExactlyInAnyOrder("Mouse inalámbrico", "Cable USB");
    }

    @Test
    void itemWithoutReviewsCountsAsZero() {
        List<String> titles = itemService.getTitles(0.5);

        // Only Cable USB (0.0) is lower than 0.5.
        assertThat(titles).containsExactly("Cable USB");
    }

    @Test
    void highThresholdReturnsAll() {
        List<String> titles = itemService.getTitles(10.0);

        assertThat(titles).hasSize(4);
    }
}
