package com.sakatsu.notes.visit;

import com.sakatsu.notes.common.BaseEntity;
import com.sakatsu.notes.sauna.Sauna;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;

/** 訪問記録(サウナの感想) */
@Entity
@Table(name = "visits")
public class Visit extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "sauna_id", nullable = false)
    private Sauna sauna;

    @Column(nullable = false)
    private LocalDate visitedOn;

    /** サウナ室の温度(℃) */
    private Integer saunaTemp;

    /** 水風呂の温度(℃) */
    private Integer waterTemp;

    /** セット数 */
    private Integer setCount;

    // 評価項目(各 1〜5)
    @Column(nullable = false)
    private int ratingSauna;
    @Column(nullable = false)
    private int ratingWater;
    @Column(nullable = false)
    private int ratingRest;
    @Column(nullable = false)
    private int ratingFacility;
    @Column(nullable = false)
    private int ratingTotonoi;

    /** 混雑度(1:空いている 〜 5:激混み) */
    private Integer crowdLevel;

    /** 総合評価(1〜5) */
    @Column(nullable = false)
    private int overall;

    private String comment;

    protected Visit() {
    }

    public Visit(Sauna sauna, VisitRequest req) {
        apply(sauna, req);
    }

    public void apply(Sauna sauna, VisitRequest req) {
        this.sauna = sauna;
        this.visitedOn = req.visitedOn();
        this.saunaTemp = req.saunaTemp();
        this.waterTemp = req.waterTemp();
        this.setCount = req.setCount();
        this.ratingSauna = req.ratingSauna();
        this.ratingWater = req.ratingWater();
        this.ratingRest = req.ratingRest();
        this.ratingFacility = req.ratingFacility();
        this.ratingTotonoi = req.ratingTotonoi();
        this.crowdLevel = req.crowdLevel();
        this.overall = req.overall();
        this.comment = (req.comment() == null || req.comment().isBlank()) ? null : req.comment();
    }

    public Sauna getSauna() {
        return sauna;
    }

    public LocalDate getVisitedOn() {
        return visitedOn;
    }

    public Integer getSaunaTemp() {
        return saunaTemp;
    }

    public Integer getWaterTemp() {
        return waterTemp;
    }

    public Integer getSetCount() {
        return setCount;
    }

    public int getRatingSauna() {
        return ratingSauna;
    }

    public int getRatingWater() {
        return ratingWater;
    }

    public int getRatingRest() {
        return ratingRest;
    }

    public int getRatingFacility() {
        return ratingFacility;
    }

    public int getRatingTotonoi() {
        return ratingTotonoi;
    }

    public Integer getCrowdLevel() {
        return crowdLevel;
    }

    public int getOverall() {
        return overall;
    }

    public String getComment() {
        return comment;
    }
}
