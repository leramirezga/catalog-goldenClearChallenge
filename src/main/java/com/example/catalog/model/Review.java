package com.example.catalog.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

/**
 * Review associated with an {@link Item} and written by a {@link User}.
 * <p>
 * Holds the numeric score ({@code rating}) used to compute each item's
 * average rating.
 */
@Entity
public class Review {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /** Review score (e.g. from 1 to 5). */
    private Double rating;

    /** Review author. Many reviews can belong to one user. */
    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    /** Reviewed item. Many reviews can belong to one item. */
    @ManyToOne
    @JoinColumn(name = "item_id")
    private Item item;

    protected Review() {
        // No-args constructor required by JPA
    }

    public Review(Double rating, User user, Item item) {
        this.rating = rating;
        this.user = user;
        this.item = item;
    }

    public Long getId() {
        return id;
    }

    public Double getRating() {
        return rating;
    }

    public void setRating(Double rating) {
        this.rating = rating;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Item getItem() {
        return item;
    }

    public void setItem(Item item) {
        this.item = item;
    }
}
