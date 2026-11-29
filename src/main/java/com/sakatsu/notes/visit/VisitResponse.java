package com.sakatsu.notes.visit;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record VisitResponse(
        Long id,
        Long saunaId,
        String saunaName,
        LocalDate visitedOn,
        Integer saunaTemp,
        Integer waterTemp,
        Integer setCount,
        int ratingSauna,
        int ratingWater,
        int ratingRest,
        int ratingFacility,
        int ratingTotonoi,
        Integer crowdLevel,
        int overall,
        String comment,
        LocalDateTime createdAt
) {

    public static VisitResponse of(Visit v) {
        return new VisitResponse(
                v.getId(),
                v.getSauna().getId(),
                v.getSauna().getName(),
                v.getVisitedOn(),
                v.getSaunaTemp(),
                v.getWaterTemp(),
                v.getSetCount(),
                v.getRatingSauna(),
                v.getRatingWater(),
                v.getRatingRest(),
                v.getRatingFacility(),
                v.getRatingTotonoi(),
                v.getCrowdLevel(),
                v.getOverall(),
                v.getComment(),
                v.getCreatedAt()
        );
    }
}
