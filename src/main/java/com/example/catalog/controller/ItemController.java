package com.example.catalog.controller;

import com.example.catalog.service.ItemService;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Web layer: catalog REST endpoint.
 * <p>
 * {@code @RestController} = {@code @Controller} + {@code @ResponseBody}:
 * the returned value is serialized directly into the response body
 * (here, as JSON thanks to Jackson).
 */
@RestController
public class ItemController {

    private final ItemService itemService;

    public ItemController(ItemService itemService) {
        this.itemService = itemService;
    }

    /**
     * GET /titles?rating={value}
     * <p>
     * Returns, as UTF-8 encoded JSON, the titles of the items whose average
     * rating is lower than {@code rating}.
     * <p>
     * {@code produces = "application/json;charset=UTF-8"} ensures that titles
     * containing accents or "ñ" are serialized correctly.
     *
     * @param rating rating threshold (exclusive)
     * @return list of titles as JSON
     */
    @GetMapping(value = "/titles", produces = MediaType.APPLICATION_JSON_VALUE + ";charset=UTF-8")
    public List<String> getTitles(@RequestParam Double rating) {
        return itemService.getTitles(rating);
    }
}
