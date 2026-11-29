package com.sakatsu.notes.wishlist;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface WishlistRepository extends JpaRepository<WishlistItem, Long> {

    Optional<WishlistItem> findBySaunaId(Long saunaId);

    boolean existsBySaunaId(Long saunaId);

    @Query("select w from WishlistItem w join fetch w.sauna")
    List<WishlistItem> findAllWithSauna();

    @Query("select w from WishlistItem w join fetch w.sauna where w.id = :id")
    Optional<WishlistItem> findByIdWithSauna(@Param("id") Long id);
}
