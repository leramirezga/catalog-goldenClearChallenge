package com.example.catalog.model;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;

import java.util.ArrayList;
import java.util.List;

/**
 * Catalog item. Each item can have many {@link Review}s.
 * <p>
 * The average of its reviews' scores determines its "rating".
 */
@Entity
public class Item {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;

    /**
     * Reviews associated with this item.
     * {@code mappedBy = "item"} indicates the relationship is owned by the
     * {@code item} field of {@link Review} (the FK column lives in the review table).
     */
    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Review> reviews = new ArrayList<>();

    protected Item() {
        // No-args constructor required by JPA
    }

    public Item(String title) {
        this.title = title;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public List<Review> getReviews() {
        return reviews;
    }

    /** Helper to keep the bidirectional relationship consistent. */
    public void addReview(Review review) {
        reviews.add(review);
        review.setItem(this);
    }
}
