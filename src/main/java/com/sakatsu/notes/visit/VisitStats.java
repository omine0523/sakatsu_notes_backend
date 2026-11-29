package com.sakatsu.notes.visit;

import java.time.LocalDate;

/** 施設ごとの訪問集計 */
public record VisitStats(Long saunaId, Long visitCount, Double averageOverall, LocalDate lastVisitedOn) {
}
