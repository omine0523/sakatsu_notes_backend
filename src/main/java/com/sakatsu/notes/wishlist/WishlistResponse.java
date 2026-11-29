package com.sakatsu.notes.wishlist;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record WishlistResponse(
        Long id,
        Long saunaId,
        String saunaName,
        String prefecture,
        String area,
        WishlistStatus status,
        int priority,
        LocalDate plannedOn,
        String reason,
        LocalDateTime createdAt
) {

    public static WishlistResponse of(WishlistItem w) {
        return new WishlistResponse(
                w.getId(),
                w.getSauna().getId(),
                w.getSauna().getName(),
                w.getSauna().getPrefecture(),
                w.getSauna().getArea(),
                w.getStatus(),
                w.getPriority(),
                w.getPlannedOn(),
                w.getReason(),
                w.getCreatedAt()
        );
    }
}
