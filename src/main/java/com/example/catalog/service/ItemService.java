package com.example.catalog.service;

import com.example.catalog.dao.ItemRepository;
import com.example.catalog.model.Item;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service layer: holds the catalog's business logic.
 */
@Service
public class ItemService {

    private final ItemRepository itemRepository;

    /**
     * Constructor injection (preferred over field injection):
     * makes the dependency mandatory, immutable and easy to test.
     */
    public ItemService(ItemRepository itemRepository) {
        this.itemRepository = itemRepository;
    }

    /**
     * Retrieves the items whose average rating is lower than {@code rating}
     * and returns only their titles.
     * <p>
     * {@code @Transactional(readOnly = true)}: this operation only reads data.
     * With this flag Hibernate disables dirty checking (it does not track
     * changes to persist them) and some databases can route the query to
     * read-only replicas. It also keeps the session open while the entities
     * are traversed, avoiding LazyInitializationException.
     *
     * @param rating rating threshold (exclusive)
     * @return list of titles of the items matching the condition
     */
    @Transactional(readOnly = true)
    public List<String> getTitles(Double rating) {
        return itemRepository.findItemsWithAverageRatingLowerThan(rating)
                .stream()
                .map(Item::getTitle)
                .toList();
    }
}
