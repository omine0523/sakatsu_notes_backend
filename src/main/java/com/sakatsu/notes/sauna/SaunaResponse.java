package com.sakatsu.notes.sauna;

import com.sakatsu.notes.visit.VisitStats;
import com.sakatsu.notes.wishlist.WishlistStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record SaunaResponse(
        Long id,
        String name,
        String prefecture,
        String area,
        String url,
        String memo,
        long visitCount,
        Double averageOverall,
        LocalDate lastVisitedOn,
        WishlistStatus wishlistStatus,
        LocalDateTime createdAt
) {

    public static SaunaResponse of(Sauna s, VisitStats stats, WishlistStatus wishlistStatus) {
        return new SaunaResponse(
                s.getId(),
                s.getName(),
                s.getPrefecture(),
                s.getArea(),
                s.getUrl(),
                s.getMemo(),
                stats == null ? 0 : stats.visitCount(),
                stats == null ? null : round1(stats.averageOverall()),
                stats == null ? null : stats.lastVisitedOn(),
                wishlistStatus,
                s.getCreatedAt()
        );
    }

    private static Double round1(Double v) {
        return v == null ? null : Math.round(v * 10) / 10.0;
    }
}
