package com.example.catalog.dao;

import com.example.catalog.model.Item;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Persistence-layer repository for {@link Item}.
 * <p>
 * Extending {@link JpaRepository} gives us basic CRUD for free
 * (save, findAll, findById, delete...).
 */
public interface ItemRepository extends JpaRepository<Item, Long> {

    /**
     * Finds all items whose average rating is LOWER than the given
     * {@code rating}.
     * <p>
     * Query details (a single round-trip to the database):
     * <ul>
     *   <li><b>LEFT JOIN</b> on {@code i.reviews}: also includes items that
     *       have NO reviews (an INNER JOIN would drop them).</li>
     *   <li><b>GROUP BY i</b> + <b>AVG(r.rating)</b>: the aggregation (the
     *       average computation) is done by the database engine, not the app.</li>
     *   <li><b>COALESCE(AVG(r.rating), 0)</b>: if an item has no reviews,
     *       AVG returns NULL and we turn it into 0, satisfying the requirement
     *       ("no reviews => rating 0").</li>
     *   <li><b>HAVING ... &lt; :rating</b>: the average filter is applied
     *       after grouping, directly in the database.</li>
     * </ul>
     * {@code :rating} is a bind parameter: the value travels separately from
     * the SQL statement, so there is no injection risk.
     *
     * @param rating rating threshold (exclusive)
     * @return items whose average rating is strictly lower than {@code rating}
     */
    @Query("""
           SELECT i
           FROM Item i
           LEFT JOIN i.reviews r
           GROUP BY i
           HAVING COALESCE(AVG(r.rating), 0) < :rating
           """)
    List<Item> findItemsWithAverageRatingLowerThan(@Param("rating") Double rating);
}
