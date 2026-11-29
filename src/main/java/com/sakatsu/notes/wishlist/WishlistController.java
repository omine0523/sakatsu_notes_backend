package com.sakatsu.notes.wishlist;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/wishlist")
public class WishlistController {

    private final WishlistService wishlistService;

    public WishlistController(WishlistService wishlistService) {
        this.wishlistService = wishlistService;
    }

    @GetMapping
    public List<WishlistResponse> list(@RequestParam(required = false) WishlistStatus status) {
        return wishlistService.findAll(status);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public WishlistResponse create(@Valid @RequestBody WishlistRequest req) {
        return wishlistService.create(req);
    }

    @PutMapping("/{id}")
    public WishlistResponse update(@PathVariable Long id, @Valid @RequestBody WishlistRequest req) {
        return wishlistService.update(id, req);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        wishlistService.delete(id);
    }
}
